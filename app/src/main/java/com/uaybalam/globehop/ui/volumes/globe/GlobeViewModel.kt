package com.uaybalam.globehop.ui.volumes.globe

import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.Entity
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.ecs.FrameDriver
import com.uaybalam.globehop.ecs.GlobeAssembler
import com.uaybalam.globehop.ecs.GlobeGestures
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * GlobeVolume's state holder for Phase 1: builds the Globe level, follows the session's focus, and runs DBG
 * `frame_probe` through FrameDriver. One instance per open volume. Main thread.
 */
class GlobeViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val assembler = GlobeAssembler(GlobeGeometry(), app.basemapSource)
    val gestures = GlobeGestures { app.debugHooks.gestureSink }

    private var frameProbeStartMs = 0L
    private var frameProbeFrom: LatLon? = null

    /** From the SpatialView's `initial`: build, attach, then follow the session. */
    fun attach(content: SpatialViewContent) {
        gestures.content = content
        scope.launch {
            val stats = assembler.build(content, app.globeSession.state.value.focus)
            GhLog.evt(
                "globe_ready",
                "level" to app.globeSession.state.value.level,
                "ms" to app.containers.msSinceGlobeRequest(),
                "tris" to stats.triangles,
                "textures" to stats.textures,
            )
            app.debugHooks.onGlobeAssembled(assembler)
            launch {
                app.globeSession.state.map { it.focus }.distinctUntilChanged().collect { focus ->
                    if (frameProbeFrom == null) assembler.applyFocus(focus)
                }
            }
            app.globeSession.state.map { it.frameProbe }.distinctUntilChanged().collect(::setFrameProbe)
        }
    }

    fun isGlobeEntity(entity: Entity): Boolean = assembler.contains(entity)

    fun dispose() {
        setFrameProbe(false)
        scope.cancel()
        if (assembler.isBuilt) app.debugHooks.onGlobeDisposed()
        assembler.dispose()
    }

    private fun setFrameProbe(on: Boolean) {
        if (on && frameProbeFrom == null) {
            frameProbeFrom = assembler.shownFocus
            frameProbeStartMs = android.os.SystemClock.uptimeMillis()
            FrameDriver.ticker = FrameDriver.Ticker(::frameProbeTick)
        } else if (!on && frameProbeFrom != null) {
            FrameDriver.ticker = null
            frameProbeFrom = null
            app.globeSession.settleFocus(assembler.shownFocus)
        }
    }

    /** λ0 advances at SPIN_DEG_PER_S from where the probe started; absolute time keeps it per-frame idempotent. */
    private fun frameProbeTick(nowMs: Long) {
        val from = frameProbeFrom ?: return
        val lon = from.lon + GlobeConfig.SPIN_DEG_PER_S * (nowMs - frameProbeStartMs) / MS_PER_S
        assembler.applyFocus(LatLon(from.lat, GlobeMath.wrap180(lon)))
    }

    private companion object {
        const val MS_PER_S = 1000.0
    }
}
