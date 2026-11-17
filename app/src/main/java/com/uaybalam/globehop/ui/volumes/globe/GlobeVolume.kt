package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialDragGesture
import com.pico.spatial.ui.foundation.gesture.detectSpatialScaleGesture
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.uaybalam.globehop.ecs.FrameDriver
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.logVolumeResizes
import com.uaybalam.globehop.ui.common.probeContainerSize

/**
 * GlobeVolume (SP-02, SP-06): a SpatialView filling the volume, the launch window since D41, with the tap, drag and
 * scale detectors targeted to L0Group and the cap entity (one `pointerInput` each). Its controls are Augments around it
 * (GlobeRoot). Closing it closes the app's other windows and returns the session to the Globe level.
 */
@Composable
fun GlobeVolume(viewModel: GlobeViewModel, modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val converter = LocalPhysicalLengthConverter.current

    ContainerLifecycle(
        container = ContainerIds.GLOBE,
        onShown = {
            app.containers.onGlobeShown()
            GhLog.evt("globe_opened", "ms" to app.containers.msSinceGlobeCreated())
            FrameDriver.acquire()
        },
        onGone = {
            viewModel.dispose()
            FrameDriver.release()
            app.containers.onGlobeGone()
            app.onGlobeClosed()
        },
        onForeground = viewModel::onForeground,
        onBackground = viewModel::onBackground,
    )
    viewModel.gestures.pxToMeters = { px ->
        converter.dpToLength(with(density) { px.toDp() }, LengthUnit.Meters).toDouble()
    }
    val target = remember { TargetEntity.any { viewModel.isGlobeEntity(it) } }

    Box(modifier = modifier.fillMaxSize().probeContainerSize(ContainerIds.GLOBE).logVolumeResizes()) {
        SpatialView(
            modifier =
                Modifier.fillMaxSize()
                    .pointerInput(Unit) {
                        detectSpatialTapGesture(context, target) { viewModel.gestures.onTap(it) }
                    }
                    .pointerInput(Unit) {
                        detectSpatialDragGesture(
                            context,
                            target,
                            onDragStart = { _, _ -> viewModel.gestures.onDragStart() },
                            onDragEnd = { viewModel.gestures.onDragEnd(cancelled = false) },
                            onDragCancel = { viewModel.gestures.onDragEnd(cancelled = true) },
                        ) {
                            viewModel.gestures.onDrag(it)
                        }
                    }
                    .pointerInput(Unit) {
                        detectSpatialScaleGesture(
                            context,
                            target,
                            onScaleStart = { viewModel.gestures.onScaleStart() },
                            onScaleEnd = { viewModel.gestures.onScaleEnd(cancelled = false) },
                            onScaleCancel = { viewModel.gestures.onScaleEnd(cancelled = true) },
                        ) {
                            viewModel.gestures.onScale(it)
                        }
                    },
            initial = { content, _ -> viewModel.attach(content) },
        )
    }
}
