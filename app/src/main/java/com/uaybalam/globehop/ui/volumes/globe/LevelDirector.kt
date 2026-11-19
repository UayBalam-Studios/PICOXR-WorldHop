package com.uaybalam.globehop.ui.volumes.globe

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.globe.GlobeEffect
import com.uaybalam.globehop.core.globe.GlobeEvents
import com.uaybalam.globehop.core.globe.OrientationAnimator
import com.uaybalam.globehop.core.globe.ZoomGeometry
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.ecs.CapGroup
import com.uaybalam.globehop.ecs.GlobeAssembler
import com.uaybalam.globehop.ecs.LevelFade
import com.uaybalam.globehop.ecs.transform
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.pico.spatial.core.math.Quat as SdkQuat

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

    /** [level]'s patch round [focus] is about to show: its markers stand on its terrain (D45). Main thread. */
    suspend fun lift(level: Int, focus: LatLon)
}

/**
 * GlobeVolume's levels on the growing globe (FR-08, FR-12, SP-06, zoom-3d). The session's Rebuilds arrive in
 * [request] and the latest one wins.
 * - **A level change** hides the outgoing level's markers, then grows (or shrinks) the whole globe from its pose to
 *   the new level's over ZOOM_GROW_MS and turns it to the new focus, while the level's detail patch builds (a CapGroup
 *   with the region texture and the patch mesh; none at L0) and its markers are brought up to date ([LevelLayers]);
 *   the old patch's imagery rides the growth. A recenter keeps its level's markers, which turn with the globe.
 * - **The volume** fits the larger globe throughout: [onVolume] asks for the new level's size before a growth and
 *   after a shrink, so the sphere never meets the volume's walls.
 * - **Then** the patch hangs under L0Group through ZoomGeometry.patchTransform (unturned: it's built in the globe frame,
 *   D45), so it rides the globe; the hit sphere
 *   takes the level's size; and the patch and the level's markers crossfade in over the old patch over LEVEL_FADE_MS,
 *   at once when the Rebuild is instant or FADE_IN_PLACE is false.
 *   `globe_level_ready level ms tris dots labels main_ms collider` logs at the attach (ms from the request, PERF-03),
 *   and [onDone] sends TransitionDone after the fade. A target replaced while it builds is dropped unshown.
 * - **[refresh]** rebuilds the shown cap's patch imagery where a drag or a fly-to left the focus. It builds alongside
 *   and swaps in at once, only while no level change runs, so it never delays one (`globe_detail_ready level lat lon
 *   ms`). The markers don't wait for it (D42).
 *
 * [onGrowing] brackets each growth, so the route can step aside and come back sized for the new scale. Main thread.
 */
class LevelDirector(
    private val scope: CoroutineScope,
    private val globe: GlobeAssembler,
    private val zoom: ZoomGeometry,
    private val clock: () -> Long,
    private val buildCap: suspend (level: Int, focus: LatLon) -> CapGroup,
    private val layers: LevelLayers,
    private val onAnimationChanged: () -> Unit,
    private val onGrowing: (Boolean) -> Unit,
    private val onVolume: (sideM: Double) -> Unit,
    private val onCapShown: (CapGroup) -> Unit,
    private val onDone: (level: Int, focus: LatLon) -> Unit,
) {
    private class Target(val rebuild: GlobeEffect.Rebuild, val requestedMs: Long)

    /** A growth from [fromLevel]'s pose to [toLevel]'s, turning along [turn], over [durationMs] from [startMs]. */
    private class Growth(val fromLevel: Int, val toLevel: Int, val turn: OrientationAnimator, val startMs: Long, val durationMs: Long)

    /** The patch shown, or fading in; null at the Globe level. */
    var cap: CapGroup? = null
        private set

    /** The level the globe is posed at. */
    private var posedLevel = 0

    /** The level whose marker root is enabled, or null while none is (during a growth). */
    private var markersLevel: Int? = 0
    private var outgoingCap: CapGroup? = null
    private var pending: Target? = null
    private var job: Job? = null
    private var pendingRefresh: GlobeEffect.RefreshDetail? = null
    private var refreshJob: Job? = null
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

    /** True for the patch entities. They carry no collider, so taps land on the hit sphere. */
    fun contains(entity: Entity): Boolean = cap?.contains(entity) == true || outgoingCap?.contains(entity) == true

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

    fun refresh(refresh: GlobeEffect.RefreshDetail) {
        if (disposed) return
        pendingRefresh = refresh
        if (refreshJob?.isActive == true) return
        refreshJob =
            scope.launch {
                while (true) {
                    val next = pendingRefresh ?: break
                    pendingRefresh = null
                    runRefresh(next)
                }
            }
    }

    /** FrameDriver's per-frame step while the globe grows or a crossfade runs. */
    fun tick(nowMs: Long) {
        growth?.let { step(it, nowMs) }
        val running = fade ?: return
        if (running.tick(nowMs)) fadeEnded?.complete(Unit)
    }

    /** GlobeVolume closed: stops the work and destroys the patches; GlobeAssembler disposes the globe. */
    fun dispose() {
        disposed = true
        pending = null
        pendingRefresh = null
        job?.cancel()
        refreshJob?.cancel()
        growth = null
        grown = null
        fade = null
        fadeEnded = null
        cap?.dispose()
        cap = null
        outgoingCap?.dispose()
        outgoingCap = null
    }

    private suspend fun run(target: Target) {
        val (level, focus, instant) = target.rebuild
        // The outgoing level's markers step aside at once, or they'd balloon with the globe; the old patch's imagery
        // rides on. A recenter keeps its level's markers: they turn with the globe.
        if (level != posedLevel) {
            markersLevel?.let { layers.root(it).enabled = false }
            markersLevel = null
        }
        val done = startGrowth(posedLevel, level, focus, instant)
        // The patch's build finishes even if the volume closes meanwhile, so its resources are always released. The
        // level's markers are brought up to date alongside.
        val built =
            coroutineScope {
                val prepared = launch { layers.prepare(level) }
                val patch = if (level == 0) null else withContext(NonCancellable) { buildCap(level, focus).also { if (disposed) it.dispose() } }
                prepared.join()
                patch
            }
        done.await()
        if (disposed) return
        if (pending != null) {
            built?.dispose()
            return
        }
        globe.setHitSphere(zoom.radiusM(level))
        if (built != null) layers.lift(level, focus)
        val counts = layers.counts(level)
        ready(target, counts.triangles + (built?.stats?.triangles ?: 0), counts.dots, counts.labels, built?.stats?.mainMs ?: 0.0)
        val shown = cap
        cap = built
        outgoingCap = shown
        layers.onShown(level)
        val markers = if (markersLevel != level) listOf(layers.root(level)) else emptyList()
        markersLevel = level
        val incoming = listOfNotNull(built?.root) + markers
        val outgoing = listOfNotNull(shown?.root)
        if (incoming.isEmpty()) {
            // A recenter of the Globe level: its markers stay.
            outgoing.forEach { it.enabled = false }
        } else {
            crossfade(incoming, outgoing, instant) { built?.let { hang(it) } }
        }
        outgoingCap = null
        shown?.dispose()
        built?.let(onCapShown)
        onDone(level, focus)
    }

    private suspend fun runRefresh(refresh: GlobeEffect.RefreshDetail) {
        val (level, focus) = refresh
        if (level == 0 || level != posedLevel || job?.isActive == true) return
        val startMs = clock()
        val built = withContext(NonCancellable) { buildCap(level, focus).also { if (disposed) it.dispose() } }
        if (disposed) return
        // A level change started meanwhile, or a newer refresh waits: this patch is stale.
        if (job?.isActive == true || level != posedLevel || pendingRefresh != null) {
            built.dispose()
            return
        }
        layers.lift(level, focus)
        val shown = cap
        hang(built)
        shown?.dispose()
        cap = built
        GhLog.evt(GlobeEvents.detailReady(level, focus, clock() - startMs))
        onCapShown(built)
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

    /** One frame of [running]: L0Group's pose and orientation at its eased progress; the end lands the level. */
    private fun step(running: Growth, nowMs: Long) {
        val t = if (running.durationMs <= 0L) 1.0 else ((nowMs - running.startMs).toDouble() / running.durationMs).coerceIn(0.0, 1.0)
        globe.applyZoom(zoom.poseAt(running.fromLevel, running.toLevel, t))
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

    /**
     * Hangs [patch] under L0Group: it's built in the globe frame on R_k (D45), so it takes no turn, only the scale that
     * cancels L0Group's growth; it rides the globe from there.
     */
    private fun hang(patch: CapGroup) {
        val shrink = zoom.patchTransform(globe.shownPose).scale.toFloat()
        patch.root.transform
            .setQuaternion(SdkQuat(0f, 0f, 0f, 1f))
            .setScaleVector(Vector3(shrink, shrink, shrink))
        globe.l0Group.addChild(patch.root)
    }

    /**
     * Shows [incoming] over [outgoing], which ends disabled. [attach] runs once [incoming] is transparent, so it never
     * shows a frame at full opacity. Instant when asked, or when the opacity can't change in place.
     */
    private suspend fun crossfade(incoming: List<Entity>, outgoing: List<Entity>, instant: Boolean, attach: () -> Unit) {
        if (instant || !GlobeConfig.FADE_IN_PLACE) {
            attach()
            incoming.forEach { it.enabled = true }
            outgoing.forEach { it.enabled = false }
            return
        }
        val running = LevelFade(incoming, outgoing, clock())
        val ended = CompletableDeferred<Unit>()
        attach()
        incoming.forEach { it.enabled = true }
        fade = running
        fadeEnded = ended
        onAnimationChanged()
        try {
            ended.await()
        } finally {
            if (!disposed) {
                outgoing.forEach { it.enabled = false }
                running.finish()
                fade = null
                fadeEnded = null
                onAnimationChanged()
            }
        }
    }

    private fun ready(target: Target, triangles: Int, dots: Int, labels: Int, mainMs: Double) {
        GhLog.evt(
            "globe_level_ready",
            "level" to target.rebuild.level,
            "ms" to clock() - target.requestedMs,
            "tris" to triangles,
            "dots" to dots,
            "labels" to labels,
            "main_ms" to mainMs,
            "collider" to "sphere",
        )
    }

    private companion object {
        const val QUAT_SIZE = 4
    }
}
