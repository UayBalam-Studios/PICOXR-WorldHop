package com.uaybalam.globehop.ui.volumes.preview

import com.pico.spatial.core.container.SpatialViewContent
import com.uaybalam.globehop.ecs.PreviewProp
import com.uaybalam.globehop.ecs.PreviewShow
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

/** What the preview's pill says: the model loading, turnable, or not loaded. */
enum class PreviewLoad { LOADING, READY, FAILED }

/**
 * The landmark preview's state holder (D43): it shows what ShelfSession's preview names in [prop], loading it the first
 * time, and turns it on a drag or DBG `preview_turn <deg>`. Logs `preview_ready id ms cached`, `preview_failed id` and
 * `preview_turned id deg` (when a drag ends). Remembered at the volume's root, disposed when it goes. Main thread.
 */
class PreviewViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val prop = PreviewProp(app.landmarks::modelUri)

    private val _load = MutableStateFlow(PreviewLoad.LOADING)
    val load: StateFlow<PreviewLoad> = _load.asStateFlow()

    /** The SpatialView's content is ready: the stand goes in, and the shown landmark follows the selection. */
    fun attach(content: SpatialViewContent) {
        prop.attach(content)
        scope.launch {
            combine(app.shelf.preview, app.landmarks.shelf) { selection, catalog ->
                selection?.let { s -> catalog?.landmark(s.landmarkId)?.let { it to s.airport } }
            }.distinctUntilChanged { a, b -> a?.first?.id == b?.first?.id }
                .collectLatest { shown ->
                    val (landmark, iata) = shown ?: return@collectLatest
                    _load.value = PreviewLoad.LOADING
                    when (val result = prop.show(landmark, iata)) {
                        is PreviewShow.Shown -> {
                            _load.value = PreviewLoad.READY
                            GhLog.evt("preview_ready", "id" to landmark.id, "ms" to result.ms, "cached" to result.cached)
                        }
                        PreviewShow.Failed -> {
                            _load.value = PreviewLoad.FAILED
                            GhLog.evt("preview_failed", "id" to landmark.id)
                        }
                        PreviewShow.Overtaken -> Unit
                    }
                }
        }
        scope.launch {
            app.debugCommands.collect { command ->
                if (command.cmd == "preview_turn") {
                    command.arg?.trim()?.toDoubleOrNull()?.let { deg ->
                        prop.setYaw(deg)
                        GhLog.evt("preview_turned", "id" to prop.shownId, "deg" to deg, "source" to "debug")
                    }
                }
            }
        }
    }

    /** One drag event: [dxM] meters of hand travel across the view. */
    fun onDrag(dxM: Double) = prop.turnBy(dxM)

    fun onDragEnd() = GhLog.evt("preview_turned", "id" to prop.shownId, "deg" to prop.yawDeg, "source" to "drag")

    fun dispose() {
        scope.cancel()
        prop.destroy()
    }
}
