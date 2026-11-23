package com.uaybalam.globehop.ui.stage

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.pico.spatial.core.ecs.event.AnimationEvents
import com.pico.spatial.core.ecs.event.AudioEvents
import com.pico.spatial.tracking.hmd.HMDTrackingProvider
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.detectSpatialPointerEvent
import com.uaybalam.globehop.ecs.CompanionProp
import com.uaybalam.globehop.ecs.LandmarkProps
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle

/**
 * The room Stage's content (D50; the landmarks Stage of D37 until then): one SpatialView in the Stage's floor frame (the
 * origin on the floor under the user when the Stage opened, +y up, −z ahead) holding a trip's [LandmarkProps] and
 * Chupi ([CompanionProp]). Its frames drive Chupi (PostSystemUpdate), a pinch on Chupi calls it, and the head tracker
 * (Full Space only) tells Chupi where you are. It tells ContainerController when the Stage goes, whether GlobeHop or
 * the system closed it.
 */
@Composable
fun RoomStage() {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val props = remember { LandmarkProps(app.landmarks::modelUri) }
    val chupi = remember { CompanionProp() }
    val hmd = remember { HMDTrackingProvider() }
    ContainerLifecycle(container = ContainerIds.ROOM, onGone = app.containers::onRoomGone)
    DisposableEffect(hmd) {
        GhLog.evt("hmd_tracking", "state" to "start", "result" to runCatching { hmd.start() }.getOrNull(), "support" to runCatching { hmd.supportState }.getOrNull())
        onDispose { runCatching { hmd.stop() } }
    }
    DisposableEffect(props, chupi) {
        app.companion.attach(chupi, hmd)
        onDispose {
            app.companion.detach(chupi)
            props.destroy()
            chupi.destroy()
        }
    }
    SpatialView(
        modifier =
            Modifier.fillMaxSize()
                // Every pinch's press and release that reaches the room, logged (chupi_input), never consumed. A press
                // on Chupi released soon after is a tap (CompanionSession.onPointer): the SDK's tap gesture never fired.
                .pointerInput(Unit) {
                    detectSpatialPointerEvent(context = context) { events ->
                        for (e in events) {
                            if (e.isDownEvent() || e.isUpEvent()) app.companion.onPointer(VIEW_ROOM, e.isDownEvent(), e.kind.name, e.targetedEntity?.let(chupi::isChupi))
                        }
                        false
                    }
                },
        initial = { content, _ ->
            content.addEntity(props.root)
            content.addEntity(chupi.root)
            content.subscribe(AnimationEvents.PostSystemUpdate::class.java) { app.companion.onFrame() }
            content.subscribe(AnimationEvents.Completed::class.java) { chupi.onCompleted(it.playbackController) }
            content.subscribe(AudioEvents.PlaybackCompleted::class.java) { app.companionAudio.onCompleted(it.playbackController) }
        },
    )
    LaunchedEffect(props) { app.landmarkDirector.shown.collect { props.show(it) } }
}

private const val VIEW_ROOM = "room"
