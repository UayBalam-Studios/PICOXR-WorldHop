package com.uaybalam.worldhop.ui.volumes.perch

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.pico.spatial.core.ecs.event.AnimationEvents
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.detectSpatialPointerEvent
import com.uaybalam.worldhop.ecs.PerchProp
import com.uaybalam.worldhop.platform.ContainerIds
import com.uaybalam.worldhop.platform.LocalAppContainer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.uaybalam.worldhop.ui.common.ContainerLifecycle
import com.uaybalam.worldhop.ui.common.FinderContent
import com.uaybalam.worldhop.ui.common.TourContent
import com.uaybalam.worldhop.ui.common.rememberTourCopy
import com.uaybalam.worldhop.ui.common.probeContainerSize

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
    ContainerLifecycle(
        container = ContainerIds.PERCH,
        onShown = app.containers::onPerchShown,
        onGone = {
            // Gone with the globe in front and no close of ours on its way: the player closed it, from its window bar.
            app.companion.detachPerch(perch, byPlayer = !app.containers.perchCloseAsked() && app.globeForeground.value)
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
    val finderReady by app.finder.available.collectAsStateWithLifecycle()
    val copy = rememberTourCopy(app)
    ChatBubbleAugment(app.chupiChat) {
        card?.let {
            TourContent(
                card = it,
                chupi = true,
                copy = copy,
                onShowMe = app.tour::showMe,
                onSkip = app.tour::skip,
                onDone = app.tour::finish,
                // The place step is Chupi's trip finder (D56) while its guide loaded.
                finder = if (finderReady) ({ FinderContent(inTour = true) }) else null,
            )
        }
    }
}

private const val VIEW_PERCH = "perch"
