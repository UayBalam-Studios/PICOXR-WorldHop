package com.uaybalam.globehop.ui.volumes.perch

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.pico.spatial.core.ecs.event.AnimationEvents
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.detectSpatialPointerEvent
import com.uaybalam.globehop.ecs.PerchProp
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.TourContent
import com.uaybalam.globehop.ui.common.rememberTourCopy
import com.uaybalam.globehop.ui.common.probeContainerSize

/**
 * Chupi's perch window (D50, the human's idea 2026-11-22): a fixed-scale volume left of the globe, the landmark
 * preview's kind, holding a branch ([PerchProp]). Chupi sits on it while it rests; you move the window by its window
 * bar, as any other, and Chupi goes with it. A pinch on Chupi here calls it, as in the room, and opens or closes its
 * chat box above the window (C4). CompanionSession runs it: this only hands over its entities and their clip events,
 * shows the chat box, and tells ContainerController when the window goes.
 */
@Composable
fun PerchVolume(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val perch = remember { PerchProp() }
    // Chupi and its branch toward you, inside a window that MainApp makes deeper by as much (2026-11-27).
    val forwardM by app.perchForwardM.collectAsStateWithLifecycle()
    LaunchedEffect(perch, forwardM) { perch.setForward(forwardM) }
    ContainerLifecycle(
        container = ContainerIds.PERCH,
        onShown = app.containers::onPerchShown,
        onGone = {
            app.companion.detachPerch(perch)
            perch.destroy()
            app.containers.onPerchGone()
        },
    )
    Box(modifier = modifier.fillMaxSize().probeContainerSize(ContainerIds.PERCH)) {
        SpatialView(
            modifier =
                Modifier.fillMaxSize()
                    .pointerInput(perch) {
                        detectSpatialPointerEvent(context = context) { events ->
                            for (e in events) {
                                if (e.isDownEvent() || e.isUpEvent()) app.companion.onPointer(VIEW_PERCH, e.isDownEvent(), e.kind.name, e.targetedEntity?.let(perch.chupi::isChupi))
                            }
                            false
                        }
                    },
            initial = { content, _ ->
                perch.attach(content)
                content.subscribe(AnimationEvents.Completed::class.java) { perch.chupi.onCompleted(it.playbackController) }
                app.companion.attachPerch(perch)
            },
        )
    }
    // Chupi's chat box, above the window while it's open (C4); the first-launch walk-through's card while it guides (D51).
    val card by app.tour.card.collectAsStateWithLifecycle()
    val copy = rememberTourCopy(app)
    ChatBubbleAugment(app.chupiChat, anchorDepth = PerchProp.chatAnchorDepth(forwardM)) {
        card?.let { TourContent(it, chupi = true, copy = copy, onShowMe = app.tour::showMe, onSkip = app.tour::skip, onDone = app.tour::finish) }
    }
}

private const val VIEW_PERCH = "perch"
