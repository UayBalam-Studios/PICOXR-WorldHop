package com.uaybalam.globehop.ui.volumes.globe

import com.pico.spatial.core.ecs.Entity
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.globe.GlobeEffect
import com.uaybalam.globehop.core.globe.OrientationAnimator
import com.uaybalam.globehop.core.globe.ZoomGeometry
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.ecs.GlobeAssembler
import com.uaybalam.globehop.ecs.LevelFade
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** What a level's markers show, for `globe_level_ready`. */
class LevelCounts(val triangles: Int, val dots: Int, val labels: Int)

/**
 * Each level's markers (D42): a root under L0Group holding the level's dot-and-label layer and the trip's pins, ring
 * and labels, in the globe frame, so they turn with the globe and never wait for a patch.
 */
interface LevelLayers {
    fun root(level: Int): Entity

    /** Brings [level]'s markers up to date; LevelDirector runs it while the globe grows. Main thread. */
    suspend fun prepare(level: Int)

    fun counts(level: Int): LevelCounts

    /** [level]'s markers are about to show: its fade band. */
    fun onShown(level: Int)
}

/**
 * GlobeVolume's levels on the growing globe (FR-08, FR-12, SP-06, zoom-3d). The session's Rebuilds arrive in
 * [request] and the latest one wins. Since D48 the whole globe is equally sharp at every level (one texture set, no
 * detail patch), so nothing is built for a level and nothing is rebuilt when a drag or a fly-to moves the focus.
 * - **A level change** hides the outgoing level's markers, then grows (or shrinks) the whole globe from its pose to
 *   the new level's over ZOOM_GROW_MS and turns it to the new focus, while the level's markers are brought up to date
 *   ([LevelLayers]). The relief's strength eases from the old level's to the new one's along the growth
 *   ([GlobeAssembler.showShade]), so it changes while the globe grows, never while it turns. A recenter keeps its
 *   level's markers, which turn with the globe.
 * - **The volume** fits the larger globe throughout: [onVolume] asks for the new level's size before a growth and
 *   after a shrink, so the sphere never meets the volume's walls.
 * - **Then** the hit sphere takes the level's size, and the level's markers fade in over LEVEL_FADE_MS (at once when
 *   the Rebuild is instant or FADE_IN_PLACE is false). `globe_level_ready level ms tris dots labels collider` logs when
 *   they show (ms from the request, PERF-03), and [onDone] sends TransitionDone after the fade.
 *
 * [onGrowing] brackets each growth, so the route can step aside and come back sized for the new scale. Main thread.
 */
class LevelDirector(
    private val scope: CoroutineScope,
    private val globe: GlobeAssembler,
    private val zoom: ZoomGeometry,
    private val clock: () -> Long,
    private val layers: LevelLayers,
    private val onAnimationChanged: () -> Unit,
    private val onGrowing: (Boolean) -> Unit,
    private val onVolume: (sideM: Double) -> Unit,
    private val onDone: (level: Int, focus: LatLon) -> Unit,
) {
    private class Target(val rebuild: GlobeEffect.Rebuild, val requestedMs: Long)

    /** A growth from [fromLevel]'s pose to [toLevel]'s, turning along [turn], over [durationMs] from [startMs]. */
    private class Growth(val fromLevel: Int, val toLevel: Int, val turn: OrientationAnimator, val startMs: Long, val durationMs: Long)

    /** The level the globe is posed at. */
    private var posedLevel = 0

    /** The level whose marker root is enabled, or null while none is (during a growth). */
    private var markersLevel: Int? = 0
    private var pending: Target? = null
    private var job: Job? = null
    private var growth: Growth? = null
    private var grown: CompletableDeferred<Unit>? = null
    private var fade: LevelFade? = null
    private var fadeEnded: CompletableDeferred<Unit>? = null
    private var disposed = false
    private val orientation = DoubleArray(QUAT_SIZE)

    /** True while the globe grows; the session's focus waits for it. */
    val growing: Boolean get() = growth != null

    /** True while FrameDriver must tick: a growth or a crossfade. */
    val animating: Boolean get() = growth != null || fade != null

    fun request(rebuild: GlobeEffect.Rebuild) {
        if (disposed) return
        pending = Target(rebuild, clock())
        if (job?.isActive == true) return
        job =
            scope.launch {
                while (true) {
                    val next = pending ?: break
                    pending = null
                    run(next)
                }
            }
    }

    /** FrameDriver's per-frame step while the globe grows or a crossfade runs. */
    fun tick(nowMs: Long) {
        growth?.let { step(it, nowMs) }
        val running = fade ?: return
        if (running.tick(nowMs)) fadeEnded?.complete(Unit)
    }

    /** GlobeVolume closed: stops the work; GlobeAssembler disposes the globe. */
    fun dispose() {
        disposed = true
        pending = null
        job?.cancel()
        growth = null
        grown = null
        fade = null
        fadeEnded = null
    }

    private suspend fun run(target: Target) {
        val (level, focus, instant) = target.rebuild
        // The outgoing level's markers step aside at once, or they'd balloon with the globe. A recenter keeps its
        // level's markers: they turn with the globe.
        if (level != posedLevel) {
            markersLevel?.let { layers.root(it).enabled = false }
            markersLevel = null
        }
        val done = startGrowth(posedLevel, level, focus, instant)
        // The level's markers are brought up to date while the globe grows.
        layers.prepare(level)
        done.await()
        if (disposed || pending != null) return
        globe.setHitSphere(zoom.radiusM(level))
        val counts = layers.counts(level)
        ready(target, counts.triangles, counts.dots, counts.labels)
        layers.onShown(level)
        if (markersLevel != level) {
            markersLevel = level
            crossfade(listOf(layers.root(level)), instant)
        }
        onDone(level, focus)
    }

    /**
     * Starts growing from [fromLevel]'s pose to [toLevel]'s, turning to [focus]; at once when [instant]. A larger
     * level's volume comes first; a smaller one waits for the growth's end ([step]).
     */
    private fun startGrowth(fromLevel: Int, toLevel: Int, focus: LatLon, instant: Boolean): CompletableDeferred<Unit> {
        if (zoom.volumeM(toLevel) > zoom.volumeM(fromLevel)) onVolume(zoom.volumeM(toLevel))
        val done = CompletableDeferred<Unit>()
        val running = Growth(fromLevel, toLevel, OrientationAnimator(globe.shownFocus, focus), clock(), if (instant) 0L else GlobeConfig.ZOOM_GROW_MS)
        growth = running
        grown = done
        onAnimationChanged()
        onGrowing(true)
        if (instant) step(running, clock())
        return done
    }

    /** One frame of [running]: L0Group's pose, orientation and relief strength at its eased progress; the end lands the level. */
    private fun step(running: Growth, nowMs: Long) {
        val t = if (running.durationMs <= 0L) 1.0 else ((nowMs - running.startMs).toDouble() / running.durationMs).coerceIn(0.0, 1.0)
        globe.applyZoom(zoom.poseAt(running.fromLevel, running.toLevel, t))
        globe.showShade(running.fromLevel, running.toLevel, zoom.progressAt(t))
        running.turn.sampleInto((t * running.turn.durationMs).toLong(), orientation)
        globe.applyOrientation(orientation)
        if (t >= 1.0) {
            globe.applyFocus(running.turn.to)
            onVolume(zoom.volumeM(running.toLevel))
            posedLevel = running.toLevel
            growth = null
            onAnimationChanged()
            onGrowing(false)
            grown?.complete(Unit)
        }
    }

    /** Fades [incoming] in. Instant when asked, or when the opacity can't change in place. */
    private suspend fun crossfade(incoming: List<Entity>, instant: Boolean) {
        if (instant || !GlobeConfig.FADE_IN_PLACE) {
            incoming.forEach { it.enabled = true }
            return
        }
        val running = LevelFade(incoming, emptyList(), clock())
        val ended = CompletableDeferred<Unit>()
        incoming.forEach { it.enabled = true }
        fade = running
        fadeEnded = ended
        onAnimationChanged()
        try {
            ended.await()
        } finally {
            if (!disposed) {
                running.finish()
                fade = null
                fadeEnded = null
                onAnimationChanged()
            }
        }
    }

    private fun ready(target: Target, triangles: Int, dots: Int, labels: Int) {
        GhLog.evt(
            "globe_level_ready",
            "level" to target.rebuild.level,
            "ms" to clock() - target.requestedMs,
            "tris" to triangles,
            "dots" to dots,
            "labels" to labels,
            "collider" to "sphere",
        )
    }

    private companion object {
        const val QUAT_SIZE = 4
    }
}
