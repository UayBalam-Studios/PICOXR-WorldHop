package com.uaybalam.worldhop.ui.volumes.globe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.companion.CardFootprint
import com.uaybalam.worldhop.core.globe.TourAlign
import com.uaybalam.worldhop.core.globe.TourLayout
import com.uaybalam.worldhop.core.globe.TourSizes
import com.uaybalam.worldhop.core.tour.TourCard
import com.uaybalam.worldhop.core.tour.TourPlacement
import com.uaybalam.worldhop.core.tour.TourStep
import com.uaybalam.worldhop.ui.common.TourContent
import com.uaybalam.worldhop.ui.common.TourCopy
import com.uaybalam.worldhop.ui.common.probeContainerSize
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.darkPanel
import com.uaybalam.worldhop.ui.windows.search.DockScaled
import com.uaybalam.worldhop.ui.windows.search.scaled

/**
 * The walk-through's card by the globe (D44; since D51 only while Chupi can't show it in its box over its perch, and
 * never over the globe: beside it, right of the dock, or under the dock):
 * one Augment of the globe, built to PICO's Coach Mark guidance
 * (`spatial-design_foundation_component_surface-content_coach-mark.md`: right of its parent, a title, subtext and at
 * most two actions, one at a time, never blocking). It sits where `:core`'s TourLayout puts it for the level and the
 * card: beside the globe (the welcome and steps 1–3), right of the dock with its pointer on Search (step 4), or over the
 * globe's upper right pointing at the results (the last card). It isn't focusable, so a dock field keeps the keyboard.
 * SpatialUI's Coachmark isn't used: its popup is focusable with no way to change that, and it only sits beside a
 * Compose element, never beside the globe.
 */
@Composable
fun TourCardAugment(
    card: TourCard,
    level: Int,
    volumeM: Double,
    copy: TourCopy,
    onShowMe: () -> Unit,
    onSkip: () -> Unit,
    onDone: () -> Unit,
    onFootprint: (CardFootprint?) -> Unit,
) {
    val converter = LocalPhysicalLengthConverter.current
    // Read outside DockScaled: a px here is a px there, and this density gives the dp the converter turns into meters.
    val density = LocalDensity.current
    val width = card.width()
    fun meters(dp: Dp): Double = converter.dpToLength(dp * UiConfig.DOCK_SCALE, LengthUnit.Meters).toDouble()
    val layout = remember { TourLayout() }
    val anchor = layout.anchor(card.placement, level, TourSizes(meters(width), meters(UiConfig.DOCK_WIDTH), meters(UiConfig.DOCK_HEIGHT)))
    val pointer = pointerFor(card, anchor.placement)
    val corner = if (card == TourCard.Welcome) UiConfig.TOUR_WELCOME_CORNER else UiConfig.TOUR_CARD_CORNER
    // Where the card is and how big it's drawn, for Chupi to keep clear of (the human's feedback, 2026-11-23).
    var drawn by remember(card) { mutableStateOf<Pair<Double, Double>?>(null) }
    val footprint = drawn?.let { (w, h) -> CardFootprint(anchor, w, h) }
    DisposableEffect(footprint) {
        footprint?.let(onFootprint)
        onDispose { onFootprint(null) }
    }
    // A new placement is a new Augment: its alignment is set when it's created. So is a new card: one resized to the next
    // card stretched the old one's text for a moment (the human, 2026-11-29).
    key(anchor.align, anchor.placement, card) {
        Augment(
            anchor = anchor.point.anchorIn(volumeM),
            alignment = anchor.align.toAugment(),
            offset = DpOffset3D(0.dp, 0.dp, 0.dp),
            cornerRadius = scaled(corner),
            enableMaterialBackground = false,
            focusable = false,
        ) {
            DockScaled {
                PointedCard(
                    pointer = pointer,
                    width = width,
                    corner = corner,
                    welcome = card == TourCard.Welcome,
                    modifier =
                        Modifier.onSizeChanged { size ->
                            if (size.width > 0 && size.height > 0) {
                                drawn =
                                    with(density) {
                                        converter.dpToLength(size.width.toDp(), LengthUnit.Meters).toDouble() to
                                            converter.dpToLength(size.height.toDp(), LengthUnit.Meters).toDouble()
                                    }
                            }
                        },
                ) {
                    TourContent(card, chupi = false, copy = copy, onShowMe = onShowMe, onSkip = onSkip, onDone = onDone)
                }
            }
        }
    }
}

/** The pointer: on the card's left, at the bottom, level with the dock's middle. */
private data class TourPointer(val alignment: Alignment.Vertical, val bottom: Dp)

/**
 * Only Search's card right of the dock points, left at Search (board 28). Since D51 the date panel hangs under the dock
 * and the results' card under it too, so neither has a pointer, and Search's card beside the globe (zoomed in) has none.
 */
private fun pointerFor(card: TourCard, placement: TourPlacement): TourPointer? =
    if (card == TourCard.Step(TourStep.SEARCH) && placement == TourPlacement.BESIDE_DOCK) {
        TourPointer(Alignment.Bottom, bottom = (UiConfig.DOCK_HEIGHT - UiConfig.TOUR_POINTER_HEIGHT) / 2)
    } else {
        null
    }

private fun TourCard.width(): Dp =
    when (this) {
        TourCard.Welcome -> UiConfig.TOUR_WELCOME_WIDTH
        is TourCard.Step -> if (step == TourStep.FROM || step == TourStep.TO) UiConfig.TOUR_STEP_WIDTH else UiConfig.TOUR_POINTED_WIDTH
        is TourCard.Done -> UiConfig.TOUR_POINTED_WIDTH
        TourCard.Saved -> UiConfig.TOUR_STEP_WIDTH
    }

private fun TourAlign.toAugment(): AugmentContentAlignment =
    when (this) {
        TourAlign.CENTER_LEFT -> AugmentContentAlignment.CenterLeft
        TourAlign.BOTTOM_LEFT -> AugmentContentAlignment.BottomLeft
        TourAlign.TOP_CENTER -> AugmentContentAlignment.TopCenter
    }

/** The card's dark panel, with its pointer beside it. */
@Composable
private fun PointedCard(
    pointer: TourPointer?,
    width: Dp,
    corner: Dp,
    welcome: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val padding =
        if (welcome) {
            PaddingValues(UiConfig.TOUR_WELCOME_PADDING)
        } else {
            PaddingValues(horizontal = UiConfig.TOUR_CARD_PADDING_H, vertical = UiConfig.TOUR_CARD_PADDING_V)
        }
    Row(modifier = modifier, verticalAlignment = pointer?.alignment ?: Alignment.Top) {
        if (pointer != null) Pointer(pointer)
        Column(
            modifier = Modifier.width(width).darkPanel(corner, GlobeHopColors.popupPanel).probeContainerSize(PROBE).padding(padding),
            verticalArrangement = Arrangement.spacedBy(if (welcome) UiConfig.TOUR_WELCOME_GAP else UiConfig.TOUR_CARD_GAP),
            content = content,
        )
    }
}

@Composable
private fun Pointer(pointer: TourPointer) {
    Box(
        modifier =
            Modifier.padding(bottom = pointer.bottom)
                .size(UiConfig.TOUR_POINTER_WIDTH, UiConfig.TOUR_POINTER_HEIGHT)
                .background(GlobeHopColors.popupPanel, POINTS_LEFT),
    )
}

private val POINTS_LEFT =
    GenericShape { size, _ ->
        moveTo(size.width, 0f)
        lineTo(0f, size.height / 2)
        lineTo(size.width, size.height)
        close()
    }

private const val PROBE = "tour"
