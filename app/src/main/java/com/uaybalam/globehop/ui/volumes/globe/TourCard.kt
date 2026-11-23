package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.companion.CardFootprint
import com.uaybalam.globehop.core.globe.TourAlign
import com.uaybalam.globehop.core.globe.TourLayout
import com.uaybalam.globehop.core.globe.TourSizes
import com.uaybalam.globehop.core.tour.TourCard
import com.uaybalam.globehop.core.tour.TourPlacement
import com.uaybalam.globehop.core.tour.TourResult
import com.uaybalam.globehop.core.tour.TourStep
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.darkPanel
import com.uaybalam.globehop.ui.windows.search.DockScaled
import com.uaybalam.globehop.ui.windows.search.scaled

/**
 * The first-flight tour's card (D44, boards 25–29 and 20): one Augment of the globe, built to PICO's Coach Mark guidance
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
    tripType: TripType,
    faresOff: Boolean,
    provider: String,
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
    // A new placement is a new Augment: its alignment is set when it's created.
    key(anchor.align, anchor.placement) {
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
                    when (card) {
                        TourCard.Welcome -> WelcomeContent(onShowMe = onShowMe, onSkip = onSkip)
                        is TourCard.Step -> StepContent(card.step, tripType, faresOff, provider, onSkip)
                        is TourCard.Done -> DoneContent(card.result, provider, onDone)
                    }
                }
            }
        }
    }
}

/** Which side the pointer is on, and where along it. */
private enum class PointerSide { LEFT, RIGHT }

private data class TourPointer(val side: PointerSide, val alignment: Alignment.Vertical, val top: Dp = 0.dp, val bottom: Dp = 0.dp)

/**
 * Step 3 points left at the date panel, near its top (board 20); step 4 left at Search, level with the dock's middle
 * (board 28); the last card right at the results (board 29). Step 4's card beside the globe (zoomed in) has none.
 */
private fun pointerFor(card: TourCard, placement: TourPlacement): TourPointer? =
    when {
        card == TourCard.Step(TourStep.DATES) -> TourPointer(PointerSide.LEFT, Alignment.Top, top = UiConfig.TOUR_POINTER_TOP)
        card == TourCard.Step(TourStep.SEARCH) && placement == TourPlacement.BESIDE_DOCK ->
            TourPointer(PointerSide.LEFT, Alignment.Bottom, bottom = (UiConfig.DOCK_HEIGHT - UiConfig.TOUR_POINTER_HEIGHT) / 2)
        card is TourCard.Done && placement == TourPlacement.OVER_GLOBE -> TourPointer(PointerSide.RIGHT, Alignment.CenterVertically)
        else -> null
    }

private fun TourCard.width(): Dp =
    when (this) {
        TourCard.Welcome -> UiConfig.TOUR_WELCOME_WIDTH
        is TourCard.Step -> if (step == TourStep.FROM || step == TourStep.TO) UiConfig.TOUR_STEP_WIDTH else UiConfig.TOUR_POINTED_WIDTH
        is TourCard.Done -> UiConfig.TOUR_POINTED_WIDTH
    }

private fun TourAlign.toAugment(): AugmentContentAlignment =
    when (this) {
        TourAlign.CENTER_LEFT -> AugmentContentAlignment.CenterLeft
        TourAlign.BOTTOM_LEFT -> AugmentContentAlignment.BottomLeft
        TourAlign.CENTER_RIGHT -> AugmentContentAlignment.CenterRight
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
        if (pointer?.side == PointerSide.LEFT) Pointer(pointer)
        Column(
            modifier = Modifier.width(width).darkPanel(corner, GlobeHopColors.popupPanel).probeContainerSize(PROBE).padding(padding),
            verticalArrangement = Arrangement.spacedBy(if (welcome) UiConfig.TOUR_WELCOME_GAP else UiConfig.TOUR_CARD_GAP),
            content = content,
        )
        if (pointer?.side == PointerSide.RIGHT) Pointer(pointer)
    }
}

@Composable
private fun Pointer(pointer: TourPointer) {
    Box(
        modifier =
            Modifier.padding(top = pointer.top, bottom = pointer.bottom)
                .size(UiConfig.TOUR_POINTER_WIDTH, UiConfig.TOUR_POINTER_HEIGHT)
                .background(GlobeHopColors.popupPanel, if (pointer.side == PointerSide.LEFT) POINTS_LEFT else POINTS_RIGHT),
    )
}

/** Board 25: the icon, the welcome, the four steps, Skip for now and Show me how. */
@Composable
private fun WelcomeContent(onShowMe: () -> Unit, onSkip: () -> Unit) {
    Image(
        painter = painterResource(R.mipmap.ic_spatial_launcher),
        contentDescription = stringResource(R.string.app_name),
        modifier = Modifier.size(UiConfig.TOUR_ICON),
    )
    Title(stringResource(R.string.tour_welcome_title))
    Body(stringResource(R.string.tour_welcome_body))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        for ((index, label) in listOf(R.string.from, R.string.to, R.string.tour_welcome_dates, R.string.dock_search).withIndex()) {
            StepLabel(number = index + 1, label = stringResource(label), modifier = Modifier.weight(1f))
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        TourButton(label = stringResource(R.string.tour_welcome_skip), primary = false, modifier = Modifier.weight(1f), onClick = onSkip)
        TourButton(label = stringResource(R.string.tour_welcome_start), primary = true, modifier = Modifier.weight(1f), onClick = onShowMe)
    }
    Note(stringResource(R.string.tour_welcome_note))
}

/** Boards 26, 27, 20 and 28: the step, Skip tour, what to do, how, and the progress. */
@Composable
private fun StepContent(step: TourStep, tripType: TripType, faresOff: Boolean, provider: String, onSkip: () -> Unit) {
    val stepLine = stringResource(R.string.tour_step, step.number, TourStep.COUNT)
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stepLine.uppercase(),
            style = PicoTheme.typography.labelSmall,
            color = GlobeHopColors.tourLabel,
            modifier = Modifier.weight(1f),
        )
        Button(
            onClick = onSkip,
            size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
            shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = PicoTheme.colorScheme.labelSecondary),
        ) {
            Text(text = stringResource(R.string.tour_skip))
        }
    }
    when (step) {
        TourStep.FROM -> {
            Title(stringResource(R.string.tour_from_title))
            Body(stringResource(R.string.tour_from_body))
            HintChips(R.drawable.ic_gh_pinch to R.string.tour_chip_pinch, R.drawable.ic_gh_keyboard to R.string.tour_chip_type)
        }
        TourStep.TO -> {
            Title(stringResource(R.string.tour_to_title))
            Body(stringResource(R.string.tour_to_body))
            HintChips(R.drawable.ic_gh_pinch to R.string.tour_chip_pinch, R.drawable.ic_gh_plus to R.string.tour_chip_zoom)
        }
        TourStep.DATES -> {
            Title(stringResource(R.string.tour_dates_title))
            Body(stringResource(R.string.tour_dates_body))
        }
        TourStep.SEARCH -> {
            Title(stringResource(R.string.tour_search_title))
            Body(
                when {
                    faresOff -> stringResource(R.string.tour_search_body_browser, provider)
                    tripType == TripType.ONE_WAY -> stringResource(R.string.tour_search_body_one_way)
                    else -> stringResource(R.string.tour_search_body_round)
                },
            )
        }
    }
    Progress(step, stepLine)
}

/** Board 29: what came of the search, three tips, and Done; without fares, the browser's card. */
@Composable
private fun DoneContent(result: TourResult, provider: String, onDone: () -> Unit) {
    Text(
        text = stringResource(R.string.tour_done_label).uppercase(),
        style = PicoTheme.typography.labelSmall,
        color = GlobeHopColors.tourLabel,
    )
    when (result) {
        TourResult.LOADING, TourResult.READY -> {
            Title(stringResource(if (result == TourResult.READY) R.string.tour_done_title else R.string.tour_done_title_loading))
            // The tips sit closer together than the card's parts, as board 29 lists them.
            Column(verticalArrangement = Arrangement.spacedBy(UiConfig.TOUR_TIP_GAP)) {
                Tip(R.drawable.ic_gh_arrow_up_right, stringResource(R.string.tour_done_tip_open))
                Tip(R.drawable.ic_gh_bookmark, stringResource(R.string.tour_done_tip_save))
                Tip(R.drawable.ic_gh_bookmark, stringResource(R.string.tour_done_tip_trips))
            }
        }
        TourResult.FAILED -> {
            Title(stringResource(R.string.tour_done_title_failed))
            Body(stringResource(R.string.tour_done_body_failed))
        }
        TourResult.BROWSER -> {
            Title(stringResource(R.string.tour_done_title_browser, provider))
            Tip(R.drawable.ic_gh_clock, stringResource(R.string.tour_done_tip_recents))
        }
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Note(stringResource(R.string.tour_done_note), Modifier.weight(1f))
        TourButton(label = stringResource(R.string.done), primary = true, onClick = onDone)
    }
}

/** The card's title, read out when it changes (a polite live region). */
@Composable
private fun Title(text: String) {
    Text(
        text = text,
        style = PicoTheme.typography.titleLarge,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun Body(text: String) {
    Text(text = text, style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelSecondary)
}

@Composable
private fun Note(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary, modifier = modifier)
}

/** The welcome's numbered steps: labels, not buttons (board 25 draws them as list items). */
@Composable
private fun StepLabel(number: Int, label: String, modifier: Modifier = Modifier) {
    Row(
        modifier =
            modifier.height(UiConfig.TOUR_STEP_CHIP_HEIGHT)
                .clip(RoundedCornerShape(UiConfig.TOUR_STEP_CHIP_CORNER))
                .background(GlobeHopColors.panelCard)
                .padding(horizontal = UiConfig.TOUR_STEP_CHIP_PADDING),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.TOUR_STEP_CHIP_PADDING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(UiConfig.TOUR_STEP_BADGE).clip(CircleShape).background(GlobeHopColors.segmentSelected),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = number.toString(), style = PicoTheme.typography.labelSmall, color = GlobeHopColors.onSegmentSelected)
        }
        Text(text = label, style = PicoTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** A step's ways to do it ("Pinch a dot", "Type a city", "Zoom in"): labels, as the boards draw them. */
@Composable
private fun HintChips(vararg chips: Pair<Int, Int>) {
    Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        for ((icon, label) in chips) {
            Row(
                modifier =
                    Modifier.height(UiConfig.TOUR_HINT_CHIP_HEIGHT)
                        .clip(RoundedCornerShape(UiConfig.TOUR_HINT_CHIP_HEIGHT / 2))
                        .background(GlobeHopColors.panelFill)
                        .padding(start = UiConfig.TOUR_HINT_CHIP_PADDING_START, end = UiConfig.TOUR_HINT_CHIP_PADDING_END),
                horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(UiConfig.DOCK_HINT_ICON))
                Text(text = stringResource(label), style = PicoTheme.typography.labelMedium)
            }
        }
    }
}

/** The four-part bar: the steps done in Cobalt Light, this one in white, the rest faint. */
@Composable
private fun Progress(step: TourStep, description: String) {
    Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(UiConfig.TOUR_PROGRESS_GAP),
    ) {
        for (each in TourStep.entries) {
            val color =
                when {
                    each.number < step.number -> GlobeHopColors.activeField
                    each == step -> GlobeHopColors.onPanel
                    else -> GlobeHopColors.panelFillStrong
                }
            Box(
                modifier =
                    Modifier.weight(1f)
                        .height(UiConfig.TOUR_PROGRESS_HEIGHT)
                        .clip(RoundedCornerShape(UiConfig.TOUR_PROGRESS_HEIGHT / 2))
                        .background(color),
            )
        }
    }
}

/** One of the last card's tips: its icon in a Cobalt Light circle, then the line. */
@Composable
private fun Tip(icon: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = UiConfig.TOUR_TIP_MIN_HEIGHT),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.TOUR_CARD_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(UiConfig.TOUR_TIP_BADGE).clip(CircleShape).background(GlobeHopColors.tourIconFill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(UiConfig.DOCK_HINT_ICON),
                tint = GlobeHopColors.activeField,
            )
        }
        Text(text = text, style = PicoTheme.typography.bodyMediumMultiline, modifier = Modifier.weight(1f))
    }
}

/** Show me how and Done in Jaguar Cobalt; Skip for now in the panel's fill. Round, MIN_TARGET tall. */
@Composable
private fun TourButton(label: String, primary: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
        colors =
            if (primary) {
                ButtonDefaults.buttonColors(containerColor = GlobeHopColors.action, contentColor = PicoTheme.colorScheme.labelPrimaryLight)
            } else {
                ButtonDefaults.buttonColors(containerColor = GlobeHopColors.panelFill, contentColor = PicoTheme.colorScheme.labelPrimary)
            },
    ) {
        Text(text = label, maxLines = 1)
    }
}

private val POINTS_LEFT =
    GenericShape { size, _ ->
        moveTo(size.width, 0f)
        lineTo(0f, size.height / 2)
        lineTo(size.width, size.height)
        close()
    }

private val POINTS_RIGHT =
    GenericShape { size, _ ->
        moveTo(0f, 0f)
        lineTo(size.width, size.height / 2)
        lineTo(0f, size.height)
        close()
    }

private const val PROBE = "tour"
