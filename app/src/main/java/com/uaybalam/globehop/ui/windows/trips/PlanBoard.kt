package com.uaybalam.globehop.ui.windows.trips

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.ListItemDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.ScrollIndicator
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.VerticalDivider
import com.pico.spatial.ui.foundation.customscoll.rememberSpatialScrollBehavior
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.pico.spatial.ui.platform.LocalAudioEffectPlayer
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.itinerary.DropSpot
import com.uaybalam.globehop.core.itinerary.Itinerary
import com.uaybalam.globehop.core.itinerary.ItineraryDay
import com.uaybalam.globehop.core.itinerary.ItineraryStop
import com.uaybalam.globehop.core.itinerary.StopKind
import com.uaybalam.globehop.core.itinerary.StopRef
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.domain.PlanState
import com.uaybalam.globehop.ui.common.ToolIcon
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.fadingEdges
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * The plan (board 4b): the Number of days stepper with the flights' dates and Plan again; "Your plan · 8 days · 20
 * stops" with "Pinch and hold a stop to move it" and ‹ ›, which page PLAN_PAGE_SIZE days at a time (DBG `plan_page`
 * too); the day columns; and the foot strip. D39's edits: a stop held lifts and follows the hand (PlanDrag), its day
 * column tints and a "Drop here" slot opens where it would land, and the foot strip becomes the remove area; "Add a
 * stop" under each day opens the sheet; on an edited plan, Plan again asks for a second tap. Keyed by trip (PlanTab),
 * so paging and the drag start over for each one.
 */
@Composable
internal fun PlanBoard(
    trip: SavedTrip,
    ready: PlanState.Ready,
    days: Int,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    viewModel: TripsViewModel,
    /** The trip's home city in Chinese (D59), for the pinned flights: the plan keeps the city it was made with. */
    homeCity: String? = null,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val editor = viewModel.planEditor
    val itinerary = ready.itinerary
    val total = itinerary.days.size
    val drag by editor.drag.collectAsStateWithLifecycle()
    val armed by editor.planAgainArmed.collectAsStateWithLifecycle()
    val sheet by editor.addSheet.collectAsStateWithLifecycle()
    val live by viewModel.live.collectAsStateWithLifecycle()
    val guide by viewModel.planGuide.collectAsStateWithLifecycle()
    val lifted = drag?.takeIf { it.tripId == trip.id }
    val row = remember { ScrollState(0) }
    val dayScrolls = remember(total) { List(total) { ScrollState(0) } }
    val layout = remember { BoardLayout() }
    val audio = LocalAudioEffectPlayer.current
    val boardDrag = remember(layout, editor, audio) { BoardDrag(layout, editor, audio) }
    val stride = with(density) { (UiConfig.PLAN_DAY_WIDTH + UiConfig.PLAN_COLUMN_GAP).toPx() }
    SideEffect {
        boardDrag.trip = trip
        boardDrag.plan = itinerary
        boardDrag.slotExtent = with(density) { (UiConfig.PLAN_DROP_SLOT + UiConfig.PLAN_STOP_GAP).toPx() }
        boardDrag.gap = with(density) { UiConfig.PLAN_COLUMN_GAP.toPx() }
    }
    val scope = rememberCoroutineScope()
    val scrollBehavior = rememberSpatialScrollBehavior()
    val first by remember(row, stride) { derivedStateOf { (row.value / stride).roundToInt() } }
    val page: (Int) -> Unit = { delta ->
        val to = (first + delta).coerceIn(0, (total - 1).coerceAtLeast(0))
        scope.launch { row.animateScrollTo((to * stride).roundToInt()) }
    }
    val currentPage by rememberUpdatedState(page)
    LaunchedEffect(row, viewModel) { viewModel.planPages.collect { currentPage(it) } }
    // A stop just added: its day's column scrolls just far enough to show its card once it's laid out (D58: one of
    // Chupi's ideas lands at its own time, so it can be mid-column).
    val currentScrolls by rememberUpdatedState(dayScrolls)
    LaunchedEffect(editor) {
        editor.added.collect { ref ->
            withFrameNanos { }
            withFrameNanos { }
            val scroll = currentScrolls.getOrNull(ref.day) ?: return@collect
            val card = layout.boundsOf(layout.cards[ref], clip = false)
            val shown = layout.boundsOf(layout.viewports[ref.day], clip = true)
            val delta =
                when {
                    card == null || shown == null -> scroll.maxValue - scroll.value.toFloat()
                    card.bottom > shown.bottom -> card.bottom - shown.bottom
                    card.top < shown.top -> card.top - shown.top
                    else -> 0f
                }
            if (delta != 0f) scroll.animateScrollTo((scroll.value + delta).roundToInt().coerceIn(0, scroll.maxValue))
        }
    }
    // A real drag scrolls the row and the columns near their edges; DBG's frozen drag stays put.
    val handDrag = lifted != null && !lifted.debug
    LaunchedEffect(handDrag) {
        if (handDrag) {
            val band = with(density) { UiConfig.PLAN_EDGE_BAND.toPx() }
            val speed = with(density) { UiConfig.PLAN_EDGE_SPEED.toPx() }
            autoScroll(boardDrag, layout, row, dayScrolls, band, speed)
        }
    }
    val side = PaddingValues(start = UiConfig.TRIPS_DETAIL_PADDING, end = UiConfig.TRIPS_DETAIL_PADDING)
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(side).padding(top = UiConfig.PLAN_HEADER_TOP),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_HEADER_GAP),
        ) {
            Text(text = stringResource(R.string.plan_days_label), style = PicoTheme.typography.labelLarge)
            DaysStepper(days) { viewModel.onPlanDays(trip, it) }
            Text(
                text = rangeLine(trip, locale),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            val isArmed = armed == trip.id
            NeutralButton(
                text = stringResource(if (isArmed) R.string.plan_again_armed else R.string.plan_again),
                icon = R.drawable.ic_gh_refresh,
                iconTint = if (isArmed) GlobeHopColors.activeField else null,
            ) {
                viewModel.onPlanAgain(trip, days)
            }
        }
        ready.failure?.let { failure ->
            Notice(
                text = stringResource(R.string.plan_failed_again, failureText(failure, noKey = live && guide)),
                modifier = Modifier.padding(side).padding(top = UiConfig.ITEM_GAP),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(side).padding(top = UiConfig.PLAN_TITLE_TOP),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_TITLE_GAP)) {
                Text(text = stringResource(R.string.plan_title), style = PicoTheme.typography.titleSmall, modifier = Modifier.alignByBaseline())
                Text(
                    text =
                        stringResource(
                            R.string.plan_summary,
                            pluralStringResource(R.plurals.plan_days_n, total, total),
                            pluralStringResource(R.plurals.plan_stops_n, itinerary.stopCount, itinerary.stopCount),
                        ),
                    style = PicoTheme.typography.bodyLarge,
                    color = PicoTheme.colorScheme.labelSecondary,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_PAGER_GAP)) {
                Hint(lifted?.let { statusOf(it) })
                VerticalDivider(modifier = Modifier.height(UiConfig.PLAN_TITLE_DIVIDER))
                Pager(first, row.canScrollForward, total, page)
            }
        }
        // The board: the day row and the foot strip, under one gesture.
        Box(
            modifier =
                Modifier.fillMaxWidth()
                    .weight(1f)
                    .onGloballyPositioned { layout.board = it }
                    .pointerInput(boardDrag) { detectPlanDrag(boardDrag) },
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier =
                        Modifier.fillMaxWidth()
                            .weight(1f)
                            .padding(top = UiConfig.PLAN_ROW_TOP)
                            .onGloballyPositioned { layout.row = it }
                            .horizontalScroll(row, overscrollEffect = scrollBehavior, flingBehavior = scrollBehavior)
                            .padding(side),
                    horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_COLUMN_GAP),
                    verticalAlignment = Alignment.Top,
                ) {
                    itinerary.days.forEachIndexed { index, day ->
                        key(day.number) {
                            DayColumn(
                                index = index,
                                day = day,
                                drag = lifted,
                                scroll = dayScrolls[index],
                                layout = layout,
                                airport = airport,
                                units = units,
                                locale = locale,
                                photos = viewModel.photos,
                                onOpen = { stop -> viewModel.onOpenStop(context, trip, stop) },
                                onAdd = { viewModel.onAddStop(trip, index) },
                                homeCity = homeCity,
                            )
                        }
                    }
                }
                Foot(
                    usesPlaces = itinerary.usesPlaces(),
                    guide = itinerary.model == FinderConfig.GUIDE_MODEL,
                    datesOnly = trip.isPlan,
                    drag = lifted,
                    layout = layout,
                    modifier = Modifier.padding(side).padding(top = UiConfig.PLAN_FOOTER_TOP, bottom = UiConfig.PLAN_FOOTER_BOTTOM),
                )
            }
            LiftedStop(lifted, boardDrag, layout, airport, units, locale, viewModel.photos)
        }
    }
    sheet?.takeIf { it.tripId == trip.id }?.let { AddStopSheet(trip, it, itinerary, airport, units, locale, viewModel) }
}

/** Whether any stop is one of Things to do's places, for the footnote's wording. */
private fun Itinerary.usesPlaces(): Boolean = days.any { day -> day.stops.any { it.place != null } }

/** The live region's words while a stop is lifted: where it goes, from where. */
@Composable
private fun statusOf(drag: PlanDrag): String {
    val from = drag.from.day + 1
    return when (val over = drag.over) {
        null -> stringResource(R.string.plan_moving_nowhere, drag.stop.title, from)
        DropSpot.Remove -> stringResource(R.string.plan_removing, drag.stop.title)
        is DropSpot.InDay -> stringResource(R.string.plan_moving, drag.stop.title, from, over.day + 1)
    }
}

/**
 * "Pinch and hold a stop to move it" with the grip (board 4b). While a stop is lifted, a screen reader hears where it
 * would go instead (a polite live region); the words on screen stay.
 */
@Composable
private fun Hint(status: String?) {
    val hint = stringResource(R.string.plan_hint)
    Row(
        modifier =
            Modifier.clearAndSetSemantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = status ?: hint
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_HINT_GAP),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_gh_grip),
            contentDescription = null,
            tint = PicoTheme.colorScheme.labelSecondary,
            modifier = Modifier.size(UiConfig.PLAN_GRIP),
        )
        Text(text = hint, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
    }
}

/** "Days 1–3 of 8" with ‹ › (board 4b); ‹ is off at the first day and › once the last column shows. */
@Composable
private fun Pager(first: Int, more: Boolean, total: Int, page: (Int) -> Unit) {
    val from = (first + 1).coerceAtMost(total)
    val to = (first + UiConfig.PLAN_PAGE_SIZE).coerceAtMost(total)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_PAGER_GAP)) {
        Text(
            text = if (from >= to) stringResource(R.string.plan_page_one, from, total) else stringResource(R.string.plan_page, from, to, total),
            style = PicoTheme.typography.bodySmall,
            color = PicoTheme.colorScheme.labelSecondary,
        )
        ToolIcon(icon = R.drawable.ic_gh_chevron_left, label = R.string.plan_earlier, enabled = first > 0) { page(-UiConfig.PLAN_PAGE_SIZE) }
        ToolIcon(icon = R.drawable.ic_gh_chevron_right, label = R.string.plan_later, enabled = more) { page(UiConfig.PLAN_PAGE_SIZE) }
    }
}

/**
 * One day (board 4b): "Day 1", its date and "3 stops" over its stop cards, which scroll when they're taller than the
 * row, and "Add a stop". An empty day says it's free. While a stop is lifted: the column it's over tints and opens the
 * "Drop here" slot where it would land, the lifted card leaves its own column, and the counts show the move.
 */
@Composable
private fun DayColumn(
    index: Int,
    day: ItineraryDay,
    drag: PlanDrag?,
    scroll: ScrollState,
    layout: BoardLayout,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    photos: PhotoLoader,
    onOpen: (ItineraryStop) -> Unit,
    onAdd: () -> Unit,
    homeCity: String? = null,
) {
    val date = rememberDatePattern(locale, PATTERN_DAY)
    val over = (drag?.over as? DropSpot.InDay)?.takeIf { it.day == index }
    val lifted = drag?.from?.takeIf { it.day == index }?.index
    val shown = day.stops.withIndex().filter { it.index != lifted }
    val count = shown.size + if (over != null) 1 else 0
    Column(
        modifier =
            Modifier.width(UiConfig.PLAN_DAY_WIDTH)
                .onGloballyPositioned { layout.columns[index] = it }
                .clip(RoundedCornerShape(UiConfig.PLAN_DAY_CORNER))
                .background(if (over != null) GlobeHopColors.dropColumn else PicoTheme.colorScheme.fillTertiary)
                .padding(UiConfig.PLAN_DAY_PADDING),
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(start = UiConfig.PLAN_DAY_HEADER_SIDE, end = UiConfig.PLAN_DAY_HEADER_SIDE, bottom = UiConfig.PLAN_DAY_HEADER_BOTTOM),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_STOP_LINE_GAP)) {
                Text(text = stringResource(R.string.plan_day, day.number), style = PicoTheme.typography.titleSmall)
                Text(text = day.date.format(date), style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
            }
            Text(
                text = pluralStringResource(R.plurals.plan_stops_n, count, count),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
        if (shown.isEmpty() && over == null) {
            Text(
                text = stringResource(R.string.plan_free_day),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.padding(start = UiConfig.PLAN_DAY_HEADER_SIDE, end = UiConfig.PLAN_DAY_HEADER_SIDE),
            )
        } else {
            Box(modifier = Modifier.weight(1f, fill = false).onGloballyPositioned { layout.viewports[index] = it }) {
                // D58: a full day of meals and sights can run past the column; its edge fades while there's more.
                Column(
                    modifier = Modifier.fadingEdges(scroll, UiConfig.PLAN_COLUMN_FADE).verticalScroll(scroll),
                    verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_STOP_GAP),
                ) {
                    shown.forEachIndexed { position, (stopIndex, stop) ->
                        if (over?.index == position) DropSlot(layout)
                        key(stopIndex) {
                            val ref = StopRef(index, stopIndex)
                            val placed = Modifier.onGloballyPositioned { layout.cards[ref] = it }
                            if (stop.pinned) {
                                PinnedStopCard(stop, locale, placed, homeCity)
                            } else {
                                StopCard(stop, airport, units, locale, photos, placed, PicoTheme.colorScheme.fillSecondary, onOpen)
                            }
                        }
                    }
                    if (over != null && over.index >= shown.size) DropSlot(layout)
                }
                ScrollIndicator(state = scroll, orientation = Orientation.Vertical)
            }
        }
        AddStop(day.number, onAdd)
    }
}

/** Board 4b's "Drop here" slot, where the lifted stop would land. */
@Composable
private fun DropSlot(layout: BoardLayout) {
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(UiConfig.PLAN_DROP_SLOT)
                .onGloballyPositioned {
                    layout.slot = it
                    layout.anchorAt(it)
                }
                .clip(RoundedCornerShape(UiConfig.PLAN_STOP_CORNER))
                .background(GlobeHopColors.dropSlot),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = stringResource(R.string.plan_drop_here), style = PicoTheme.typography.labelLarge, color = GlobeHopColors.onDropSlot)
    }
}

/** "+ Add a stop" under a day's stops (board 4b), MIN_TARGET tall: it opens the sheet. */
@Composable
private fun AddStop(day: Int, onAdd: () -> Unit) {
    val label = stringResource(R.string.plan_add_stop_to, day)
    Row(
        modifier =
            Modifier.padding(top = UiConfig.PLAN_ADD_TOP)
                .fillMaxWidth()
                .height(UiConfig.MIN_TARGET)
                .clip(RoundedCornerShape(UiConfig.PLAN_STOP_CORNER))
                .spatialHoverEffect()
                .clickable(onClickLabel = label, role = Role.Button, onClick = onAdd)
                .padding(start = UiConfig.PLAN_STOP_PADDING, end = UiConfig.PLAN_STOP_PADDING),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_GRIP_GAP),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_gh_plus),
            contentDescription = null,
            tint = PicoTheme.colorScheme.labelSecondary,
            modifier = Modifier.size(UiConfig.SMALL_ICON),
        )
        Text(text = stringResource(R.string.plan_add_stop), style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
    }
}

/**
 * The strip under the day row, PLAN_FOOT tall: the AI footnote (from the dates rather than the flights for a plan saved
 * without flights, [datesOnly]), or a plan from Chupi's guide's ([guide], D57), or, while a stop is lifted, the remove
 * area ("Drop here to remove"), which fills while the stop is over it.
 */
@Composable
private fun Foot(usesPlaces: Boolean, guide: Boolean, datesOnly: Boolean, drag: PlanDrag?, layout: BoardLayout, modifier: Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().height(UiConfig.PLAN_FOOT).onGloballyPositioned { layout.foot = it },
        contentAlignment = Alignment.CenterStart,
    ) {
        if (drag == null) {
            Text(
                text =
                    stringResource(
                        when {
                            guide -> R.string.guide_credit
                            usesPlaces -> if (datesOnly) R.string.plan_footer_dates else R.string.plan_footer
                            else -> if (datesOnly) R.string.plan_footer_dates_only else R.string.plan_footer_flights
                        },
                    ),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        } else {
            val over = drag.over == DropSpot.Remove
            val content = if (over) GlobeHopColors.onDropSlot else PicoTheme.colorScheme.labelSecondary
            Row(
                modifier =
                    Modifier.fillMaxSize()
                        .onGloballyPositioned { if (over) layout.anchorAt(it, above = true) }
                        .clip(RoundedCornerShape(UiConfig.PLAN_STOP_CORNER))
                        .background(if (over) GlobeHopColors.dropSlot else PicoTheme.colorScheme.fillTertiary),
                horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_GRIP_GAP, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painter = painterResource(R.drawable.ic_gh_trash), contentDescription = null, tint = content, modifier = Modifier.size(UiConfig.SMALL_ICON))
                Text(text = stringResource(R.string.plan_drop_remove), style = PicoTheme.typography.labelLarge, color = content)
            }
        }
    }
}

/**
 * The lifted stop (board 4b): its card on the opaque [GlobeHopColors.draggedStop] plate, tilted PLAN_DRAG_TILT, with a
 * shadow, under the hand where it was taken. DBG's frozen drag draws it beside the slot (or the remove area); a card let
 * go over nothing fades in PLAN_DRAG_FADE_MS where it was.
 */
@Composable
private fun BoxScope.LiftedStop(
    drag: PlanDrag?,
    boardDrag: BoardDrag,
    layout: BoardLayout,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    photos: PhotoLoader,
) {
    val fade = boardDrag.fade
    val stop = drag?.stop ?: fade?.stop ?: return
    val alpha = remember(fade) { Animatable(1f) }
    LaunchedEffect(fade) {
        if (fade != null) {
            alpha.animateTo(0f, tween(UiConfig.PLAN_DRAG_FADE_MS))
            boardDrag.fade = null
        }
    }
    val density = LocalDensity.current
    val debugX = with(density) { UiConfig.PLAN_DRAG_DEBUG_X.toPx() }
    val debugY = with(density) { UiConfig.PLAN_DRAG_DEBUG_Y.toPx() }
    val shape = RoundedCornerShape(UiConfig.PLAN_STOP_CORNER)
    Box(
        modifier =
            Modifier.align(Alignment.TopStart)
                .offset {
                    val at =
                        when {
                            drag == null -> fade?.at
                            drag.debug -> layout.debugAnchor?.let { it + Offset(debugX, debugY) }
                            else -> boardDrag.pointer?.let { it - boardDrag.grab }
                        } ?: Offset.Zero
                    IntOffset(at.x.roundToInt(), at.y.roundToInt())
                }
                .width(UiConfig.PLAN_DAY_WIDTH - UiConfig.PLAN_DAY_PADDING * 2)
                .graphicsLayer {
                    rotationZ = UiConfig.PLAN_DRAG_TILT
                    this.alpha = if (drag == null) alpha.value else 1f
                }
                .shadow(UiConfig.PLAN_DRAG_SHADOW, shape)
                .clip(shape),
    ) {
        StopCard(stop, airport, units, locale, photos, Modifier, GlobeHopColors.draggedStop, onOpen = null)
    }
}

/**
 * One of the AI's stops (or the human's): the grip, the time of day over the title, and the detail line, which is the
 * note, else the place's kind, with the place's distance from the airport. A Things to do place shows its photo and
 * opens on Google Maps (D36) on a tap; a hold lifts any of them (D39). [onOpen] is null for the lifted copy.
 */
@Composable
private fun StopCard(
    stop: ItineraryStop,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    photos: PhotoLoader,
    modifier: Modifier,
    background: Color,
    onOpen: ((ItineraryStop) -> Unit)?,
) {
    val place = stop.place
    val detail = joinMeta(stop.note ?: place?.type, place?.let { placeDistance(it.toPlace(), airport, units, locale) })
    val shape = RoundedCornerShape(UiConfig.PLAN_STOP_CORNER)
    val openLabel = stringResource(R.string.place_open)
    // A meal pick names its meal while it's still in that part of the day (D58); every other stop its time of day.
    val time = stop.shownMeal?.let { mealLabel(it) } ?: timeLabel(stop.timeOfDay)
    val label = stringResource(R.string.plan_stop_label, stop.title, time.lowercase(locale))
    val interactive =
        when {
            onOpen == null -> Modifier
            place != null -> Modifier.clip(shape).spatialHoverEffect().clickable(onClickLabel = openLabel, role = Role.Button) { onOpen(stop) }
            else -> Modifier.clip(shape).spatialHoverEffect()
        }
    val photoUrl = place?.photoUrl
    val supporting: (@Composable () -> Unit)? = if (detail.isNotEmpty()) ({ StopDetail(detail) }) else null
    val trailing: (@Composable BoxScope.() -> Unit)? =
        photoUrl?.let { url ->
            {
                Photo(url, photos, Modifier.size(UiConfig.PLAN_STOP_PHOTO).clip(RoundedCornerShape(UiConfig.PLAN_STOP_PHOTO_CORNER)))
            }
        }
    ListItem(
        headlineContent = { StopHeadline(time, stop.title) },
        modifier = modifier.fillMaxWidth().then(interactive).semantics { contentDescription = label },
        supportingContent = supporting,
        leadingContent = {
            Icon(
                painter = painterResource(R.drawable.ic_gh_grip),
                contentDescription = null,
                tint = GlobeHopColors.planGrip,
                modifier = Modifier.size(UiConfig.PLAN_GRIP),
            )
        },
        trailingContent = trailing,
        colors = ListItemDefaults.listItemColors(backgroundColor = background),
        padding =
            PaddingValues(
                start = UiConfig.PLAN_STOP_PADDING_START,
                top = UiConfig.PLAN_STOP_PADDING,
                end = UiConfig.PLAN_STOP_PADDING,
                bottom = UiConfig.PLAN_STOP_PADDING,
            ),
        shape = shape,
    )
}

/**
 * A flight, pinned (board 4b): the landing on Day 1, "9:50 AM · Your flight / Land at SJD / Volaris from Tijuana · stays
 * put", or the trip home on the return date's day, with the plane and the lock. It can't be lifted.
 */
@Composable
private fun PinnedStopCard(stop: ItineraryStop, locale: Locale, modifier: Modifier, homeCity: String? = null) {
    val flight = stop.flight
    val clock = remember(locale) { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale) }
    val airportCode = flight?.airport.orEmpty()
    // Both flights' other end is the trip's home: its Chinese name when the UI is Chinese (D59).
    val otherCity = flight?.otherCity?.let { homeCity ?: it }
    val airlines = flight?.airlines.orEmpty().joinToString(listSeparator())
    val time: String
    val title: String
    val detail: String
    if (stop.kind == StopKind.ARRIVAL) {
        time = stringResource(R.string.plan_arrival_time, flight?.time?.format(clock).orEmpty())
        title = stringResource(R.string.plan_arrival_title, airportCode)
        detail =
            when {
                airlines.isNotEmpty() && otherCity != null -> stringResource(R.string.plan_arrival_detail, airlines, otherCity)
                otherCity != null -> stringResource(R.string.plan_arrival_detail_plain, otherCity)
                else -> stringResource(R.string.plan_departure_detail_plain)
            }
    } else {
        time = stringResource(R.string.plan_departure_time)
        title = stringResource(R.string.plan_departure_title, airportCode)
        detail = otherCity?.let { stringResource(R.string.plan_departure_detail, it) } ?: stringResource(R.string.plan_departure_detail_plain)
    }
    ListItem(
        headlineContent = { StopHeadline(time, title) },
        modifier = modifier.fillMaxWidth(),
        supportingContent = { StopDetail(detail) },
        leadingContent = { IconCircle(R.drawable.ic_gh_plane, UiConfig.PLAN_ICON_CIRCLE, UiConfig.PLAN_ICON, GlobeHopColors.pinnedStopIconFill) },
        trailingContent = {
            Icon(
                painter = painterResource(R.drawable.ic_gh_lock),
                contentDescription = stringResource(R.string.plan_stays_put),
                tint = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.size(UiConfig.PLAN_LOCK_ICON),
            )
        },
        colors = ListItemDefaults.listItemColors(backgroundColor = GlobeHopColors.pinnedStop),
        padding = PaddingValues(UiConfig.PLAN_STOP_PADDING),
        shape = RoundedCornerShape(UiConfig.PLAN_STOP_CORNER),
    )
}
