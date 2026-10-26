package com.uaybalam.globehop.ui.volumes.globe

import com.pico.spatial.core.ecs.Entity
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.globe.GlobeEffect
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.ecs.CapGroup
import com.uaybalam.globehop.ecs.GlobeAssembler
import com.uaybalam.globehop.ecs.LevelFade
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the Globe level shows, for `globe_level_ready` after a change to L0. */
class LevelCounts(val triangles: Int, val dots: Int, val labels: Int)

/**
 * GlobeVolume's level transitions (FR-08, FR-12, SP-06). The session's Rebuilds arrive in [request] and the latest
 * one wins. The director builds it (a CapGroup; L0Group stays built and is only turned and re-enabled), attaches it,
 * logs `globe_level_ready level ms tris dots labels main_ms collider` (ms from the request to the attach, PERF-03),
 * and crossfades from the shown group over LEVEL_FADE_MS, at once when the Rebuild is instant or FADE_IN_PLACE is
 * false. Then it disables L0Group or destroys the old cap and sends TransitionDone through [onDone]. A target
 * replaced while it builds is dropped unshown. Main thread.
 */
class LevelDirector(
    private val scope: CoroutineScope,
    private val globe: GlobeAssembler,
    private val clock: () -> Long,
    private val buildCap: suspend (level: Int, focus: LatLon) -> CapGroup,
    private val l0Counts: () -> LevelCounts,
    private val onFadeChanged: () -> Unit,
    private val onCapShown: (CapGroup) -> Unit,
    private val onDone: (level: Int, focus: LatLon) -> Unit,
) {
    private class Target(val rebuild: GlobeEffect.Rebuild, val requestedMs: Long)

    /** The cap shown, or fading in; null at the Globe level. */
    var cap: CapGroup? = null
        private set

    private var outgoingCap: CapGroup? = null
    private var pending: Target? = null
    private var job: Job? = null
    private var fade: LevelFade? = null
    private var fadeEnded: CompletableDeferred<Unit>? = null
    private var disposed = false

    val fading: Boolean get() = fade != null

    /** True for the cap entities the gestures target (SP-06), including one fading out. */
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

    /** FrameDriver's per-frame step while a crossfade runs. */
    fun tick(nowMs: Long) {
        val running = fade ?: return
        if (running.tick(nowMs)) fadeEnded?.complete(Unit)
    }

    /** GlobeVolume closed: stops the work and destroys the caps; GlobeAssembler disposes L0Group. */
    fun dispose() {
        disposed = true
        pending = null
        job?.cancel()
        fade = null
        fadeEnded = null
        cap?.dispose()
        cap = null
        outgoingCap?.dispose()
        outgoingCap = null
    }

    private suspend fun run(target: Target) {
        val (level, focus, instant) = target.rebuild
        val shown = cap
        if (level == 0) {
            globe.applyFocus(focus)
            val counts = l0Counts()
            ready(target, counts.triangles, counts.dots, counts.labels, mainMs = 0.0, collider = "sphere")
            if (shown != null) {
                cap = null
                outgoingCap = shown
                crossfade(globe.l0Group, shown.root, instant) { globe.l0Group.enabled = true }
                outgoingCap = null
                shown.dispose()
            }
            onDone(level, focus)
            return
        }
        if (shown != null && shown.level == level && shown.focus == focus) {
            onDone(level, focus)
            return
        }
        // The build finishes even if the volume closes meanwhile, so its resources are always released.
        val built = withContext(NonCancellable) { buildCap(level, focus).also { if (disposed) it.dispose() } }
        if (disposed) return
        if (pending != null) {
            built.dispose()
            return
        }
        val stats = built.stats
        ready(target, stats.triangles, stats.dots, stats.labels, stats.mainMs, stats.collider)
        cap = built
        outgoingCap = shown
        crossfade(built.root, shown?.root ?: globe.l0Group, instant) { globe.root.addChild(built.root) }
        outgoingCap = null
        shown?.dispose()
        onCapShown(built)
        onDone(level, focus)
    }

    /**
     * Attaches [incoming] through [attach] and fades it in over [outgoing], which ends disabled. Instant when asked,
     * or when the opacity can't change in place.
     */
    private suspend fun crossfade(incoming: Entity, outgoing: Entity, instant: Boolean, attach: () -> Unit) {
        if (instant || !GlobeConfig.FADE_IN_PLACE) {
            attach()
            outgoing.enabled = false
            return
        }
        val running = LevelFade(incoming, outgoing, clock())
        val ended = CompletableDeferred<Unit>()
        attach()
        fade = running
        fadeEnded = ended
        onFadeChanged()
        try {
            ended.await()
        } finally {
            if (!disposed) {
                outgoing.enabled = false
                running.finish()
                fade = null
                fadeEnded = null
                onFadeChanged()
            }
        }
    }

    private fun ready(target: Target, triangles: Int, dots: Int, labels: Int, mainMs: Double, collider: String) {
        GhLog.evt(
            "globe_level_ready",
            "level" to target.rebuild.level,
            "ms" to clock() - target.requestedMs,
            "tris" to triangles,
            "dots" to dots,
            "labels" to labels,
            "main_ms" to mainMs,
            "collider" to collider,
        )
    }
}
