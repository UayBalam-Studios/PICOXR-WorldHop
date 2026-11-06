package com.uaybalam.globehop.ui.windows.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.CircularProgressIndicator
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.ListItemDefaults
import com.pico.spatial.ui.design.NumberField
import com.pico.spatial.ui.design.NumberFieldDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.ScrollIndicator
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.customscoll.rememberSpatialScrollBehavior
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.itinerary.Itinerary
import com.uaybalam.globehop.core.itinerary.ItineraryDay
import com.uaybalam.globehop.core.itinerary.ItineraryStop
import com.uaybalam.globehop.core.itinerary.PlanDays
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.core.itinerary.StopKind
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.domain.PlanState
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.windows.search.ToolIcon
import kotlinx.coroutines.launch
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Plan my trip (D38, docs/ui/15_trips_plan, board 4b): "How many days are you staying?" until the trip has a plan, then
 * the plan as day columns of stop cards, with the flights pinned. While Claude plans, a card says so and offers Cancel;
 * a first plan that fails says why and offers Try again, and a Plan again that fails keeps the plan with a notice.
 * Without the planner (no keys) the tab says it's off. Board 4b's moving of stops comes in step 2.
 */
@Composable
internal fun PlanTab(
    trip: SavedTrip,
    index: AirportIndex?,
    viewModel: TripsViewModel,
    units: DistanceUnit,
    locale: Locale,
    modifier: Modifier,
) {
    val off by viewModel.planOff.collectAsStateWithLifecycle()
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val chosenDays by viewModel.planDays.collectAsStateWithLifecycle()
    val state = plans[trip.id] ?: PlanState.Loading
    val days = chosenDays[trip.id] ?: state.days() ?: PlanDays.default(trip)
    val withPlaces = !viewModel.placesOff()
    Box(modifier = modifier) {
        when {
            off -> Centered { Notice(stringResource(R.string.plan_off)) }
            state == PlanState.Loading -> Centered { CircularProgressIndicator() }
            state == PlanState.Empty ->
                PlanAsk(trip, days, failure = null, withPlaces, locale, { viewModel.onPlanDays(trip, it) }) { viewModel.onPlan(trip, days) }
            state is PlanState.Failed ->
                PlanAsk(trip, days, state.failure to state.stage, withPlaces, locale, { viewModel.onPlanDays(trip, it) }) {
                    viewModel.onPlan(trip, days)
                }
            state is PlanState.Planning -> PlanProgress(state.days) { viewModel.onCancelPlan(trip) }
            state is PlanState.Ready ->
                PlanBoard(trip, state, days, index?.get(trip.query.link.to), units, locale, viewModel)
        }
    }
}

/** The days a state stands for: those being planned, those that failed, or the plan's. */
private fun PlanState.days(): Int? =
    when (this) {
        is PlanState.Planning -> days
        is PlanState.Failed -> days
        is PlanState.Ready -> itinerary.days.size
        else -> null
    }

/** The planner's message, centered in the tab. */
@Composable
private fun Centered(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().padding(UiConfig.TRIPS_DETAIL_PADDING), contentAlignment = Alignment.Center) { content() }
}

/** Board 4b's centered card: a PLAN_ASK_WIDTH column on the card surface, filling the tab below its padding. */
@Composable
private fun PlanCard(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier =
            Modifier.fillMaxSize()
                .padding(
                    start = UiConfig.TRIPS_DETAIL_PADDING,
                    end = UiConfig.TRIPS_DETAIL_PADDING,
                    top = UiConfig.TRIPS_BODY_TOP,
                    bottom = UiConfig.TRIPS_BODY_BOTTOM,
                )
                .clip(RoundedCornerShape(UiConfig.PLAN_ASK_CORNER))
                .background(PicoTheme.colorScheme.fillTertiary),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.width(UiConfig.PLAN_ASK_WIDTH),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_ASK_GAP),
            content = content,
        )
    }
}

/**
 * "How many days are you staying?" (board 4b): the stepper, from Day 1 (the landing) through the return date, and Plan
 * my trip. After a first plan failed, [failure] replaces the explanation, and the button says Try again. Without places
 * (no fares key), the copy says the plan comes from the flights.
 */
@Composable
private fun PlanAsk(
    trip: SavedTrip,
    days: Int,
    failure: Pair<PlanFailure, PlanStage>?,
    withPlaces: Boolean,
    locale: Locale,
    onDays: (Int) -> Unit,
    onPlan: () -> Unit,
) {
    PlanCard {
        IconCircle(R.drawable.ic_gh_calendar, UiConfig.PLAN_ASK_ICON_CIRCLE, UiConfig.PLAN_ASK_ICON, GlobeHopColors.planIconFill)
        Text(text = stringResource(R.string.plan_ask_title), style = PicoTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            text = failure?.let { failureText(it.first, it.second) }
                ?: stringResource(if (withPlaces) R.string.plan_ask_body else R.string.plan_ask_body_flights),
            style = PicoTheme.typography.bodyLargeMultiline,
            color = PicoTheme.colorScheme.labelSecondary,
            textAlign = TextAlign.Center,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_ASK_STEPPER_GAP)) {
            DaysStepper(days, onDays)
            Text(text = stringResource(R.string.plan_days_label), style = PicoTheme.typography.labelLarge)
            Text(text = flightsLine(trip, locale), style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
        }
        Button(
            onClick = onPlan,
            size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
            shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = GlobeHopColors.action,
                    contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                ),
            leadingIcon = {
                Icon(painter = painterResource(R.drawable.ic_gh_map), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
            },
            contentPadding = PaddingValues(start = UiConfig.PLAN_ASK_BUTTON_START, end = UiConfig.PLAN_ASK_BUTTON_END),
        ) {
            Text(text = stringResource(if (failure != null) R.string.plan_try_again else R.string.plan_button))
        }
        Text(
            text = stringResource(if (withPlaces) R.string.plan_ai_note else R.string.plan_ai_note_flights),
            style = PicoTheme.typography.bodySmall,
            color = PicoTheme.colorScheme.labelSecondary,
        )
    }
}

/** While Claude plans: "Planning 8 days. This can take a minute." and Cancel. */
@Composable
private fun PlanProgress(days: Int, onCancel: () -> Unit) {
    PlanCard {
        CircularProgressIndicator()
        Text(
            text = stringResource(R.string.plan_planning, pluralStringResource(R.plurals.plan_days_n, days, days)),
            style = PicoTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        NeutralButton(text = stringResource(R.string.cancel), icon = null, onClick = onCancel)
    }
}

/**
 * The plan (board 4b): the Number of days stepper with the flights' dates and Plan again; "Your plan · 8 days · 20
 * stops" with ‹ ›, which page PLAN_PAGE_SIZE days at a time (DBG `plan_page` too); the day columns; and the footnote.
 * Paging starts over for each trip.
 */
@Composable
private fun PlanBoard(
    trip: SavedTrip,
    ready: PlanState.Ready,
    days: Int,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    viewModel: TripsViewModel,
) {
    val context = LocalContext.current
    val itinerary = ready.itinerary
    val total = itinerary.days.size
    val list = remember(trip.id) { LazyListState() }
    val scope = rememberCoroutineScope()
    val scrollBehavior = rememberSpatialScrollBehavior()
    val page: (Int) -> Unit = { delta ->
        scope.launch { list.animateScrollToItem((list.firstVisibleItemIndex + delta).coerceIn(0, (total - 1).coerceAtLeast(0))) }
    }
    LaunchedEffect(list, viewModel) { viewModel.planPages.collect(page) }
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
            NeutralButton(text = stringResource(R.string.plan_again), icon = R.drawable.ic_gh_refresh) { viewModel.onPlan(trip, days) }
        }
        ready.failure?.let { failure ->
            Notice(
                text = stringResource(R.string.plan_failed_again, failureText(failure, ready.stage)),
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
            Pager(list, total, page)
        }
        LazyRow(
            state = list,
            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = UiConfig.PLAN_ROW_TOP).overscroll(scrollBehavior),
            contentPadding = side,
            horizontalArrangement = Arrangement.spacedBy(UiConfig.PLAN_COLUMN_GAP),
            verticalAlignment = Alignment.Top,
            flingBehavior = scrollBehavior,
        ) {
            items(itinerary.days, key = { it.number }) { day ->
                DayColumn(day, airport, units, locale, viewModel.photos) { stop -> viewModel.onOpenStop(context, trip, stop) }
            }
        }
        Text(
            text = stringResource(if (itinerary.usesPlaces()) R.string.plan_footer else R.string.plan_footer_flights),
            style = PicoTheme.typography.bodySmall,
            color = PicoTheme.colorScheme.labelSecondary,
            modifier = Modifier.padding(side).padding(top = UiConfig.PLAN_FOOTER_TOP, bottom = UiConfig.PLAN_FOOTER_BOTTOM),
        )
    }
}

/** Whether any stop is one of Things to do's places, for the footnote's wording. */
private fun Itinerary.usesPlaces(): Boolean = days.any { day -> day.stops.any { it.place != null } }

/** "Days 1–3 of 8" with ‹ › (board 4b); ‹ is off at the first day and › once the last column shows. */
@Composable
private fun Pager(list: LazyListState, total: Int, page: (Int) -> Unit) {
    val first by remember(list) { derivedStateOf { list.firstVisibleItemIndex } }
    val more by remember(list) { derivedStateOf { list.canScrollForward } }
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
 * row; an empty day says it's free.
 */
@Composable
private fun DayColumn(
    day: ItineraryDay,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    photos: PhotoLoader,
    onOpen: (ItineraryStop) -> Unit,
) {
    val date = rememberDatePattern(locale, PATTERN_DAY)
    Column(
        modifier =
            Modifier.width(UiConfig.PLAN_DAY_WIDTH)
                .clip(RoundedCornerShape(UiConfig.PLAN_DAY_CORNER))
                .background(PicoTheme.colorScheme.fillTertiary)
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
                text = pluralStringResource(R.plurals.plan_stops_n, day.stops.size, day.stops.size),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
        if (day.stops.isEmpty()) {
            Text(
                text = stringResource(R.string.plan_free_day),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.padding(horizontal = UiConfig.PLAN_DAY_HEADER_SIDE),
            )
        } else {
            val scroll = rememberScrollState()
            Box(modifier = Modifier.weight(1f, fill = false)) {
                Column(modifier = Modifier.verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_STOP_GAP)) {
                    for (stop in day.stops) {
                        if (stop.pinned) PinnedStopCard(stop, locale) else StopCard(stop, airport, units, locale, photos, onOpen)
                    }
                }
                ScrollIndicator(state = scroll, orientation = Orientation.Vertical)
            }
        }
    }
}

/**
 * One of the AI's stops: the time of day over the title, and the detail line, which is the note, else the place's kind,
 * with the place's distance from the airport. A Things to do place shows its photo and opens on Google Maps (D36).
 */
@Composable
private fun StopCard(
    stop: ItineraryStop,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    photos: PhotoLoader,
    onOpen: (ItineraryStop) -> Unit,
) {
    val place = stop.place
    val detail = joinMeta(stop.note ?: place?.type, place?.let { placeDistance(it.toPlace(), airport, units, locale) })
    val shape = RoundedCornerShape(UiConfig.PLAN_STOP_CORNER)
    val openLabel = stringResource(R.string.place_open)
    val open =
        if (place != null) {
            Modifier.clip(shape).spatialHoverEffect().clickable(onClickLabel = openLabel, role = Role.Button) { onOpen(stop) }
        } else {
            Modifier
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
        headlineContent = { StopHeadline(timeLabel(stop.timeOfDay), stop.title) },
        modifier = Modifier.fillMaxWidth().then(open),
        supportingContent = supporting,
        trailingContent = trailing,
        colors = ListItemDefaults.listItemColors(backgroundColor = PicoTheme.colorScheme.fillSecondary),
        padding = PaddingValues(UiConfig.PLAN_STOP_PADDING),
        shape = shape,
    )
}

/**
 * A flight, pinned (board 4b): the landing on Day 1, "9:50 AM · Your flight / Land at SJD / Volaris from Tijuana · stays
 * put", or the trip home on the return date's day, with the plane and the lock.
 */
@Composable
private fun PinnedStopCard(stop: ItineraryStop, locale: Locale) {
    val flight = stop.flight
    val clock = remember(locale) { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale) }
    val airportCode = flight?.airport.orEmpty()
    val otherCity = flight?.otherCity
    val airlines = flight?.airlines.orEmpty().joinToString(", ")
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
        modifier = Modifier.fillMaxWidth(),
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

/** A stop's time of day over its title; 6.1's ListItem has no overline slot, so the headline holds both. */
@Composable
private fun StopHeadline(time: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_STOP_LINE_GAP)) {
        Text(text = time, style = PicoTheme.typography.labelSmall, color = PicoTheme.colorScheme.labelSecondary, maxLines = 1)
        Text(text = title, style = PicoTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StopDetail(text: String) {
    Text(
        text = text,
        style = PicoTheme.typography.bodySmall,
        color = PicoTheme.colorScheme.labelSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** An icon in its accent circle: the pinned stops' plane, the ask card's calendar. */
@Composable
private fun IconCircle(icon: Int, circle: Dp, size: Dp, fill: Color) {
    Box(modifier = Modifier.size(circle).clip(CircleShape).background(fill), contentAlignment = Alignment.Center) {
        Icon(painter = painterResource(icon), contentDescription = null, tint = GlobeHopColors.planAccent, modifier = Modifier.size(size))
    }
}

/**
 * The Number of days stepper: PICO's NumberField, MIN_TARGET tall, 1–MAX_PLAN_DAYS, stepped only by its buttons. The ask
 * card's is the same size, not board 4b's 72 dp: at 72 dp, 6.1.9's NumberField drew no value between its buttons on the
 * emulator (docs/evidence/plan-my-trip).
 */
@Composable
private fun DaysStepper(days: Int, onDays: (Int) -> Unit) {
    NumberField(
        value = days,
        onValueChange = onDays,
        valueRange = ItineraryConfig.MIN_PLAN_DAYS..ItineraryConfig.MAX_PLAN_DAYS,
        size = NumberFieldDefaults.size(UiConfig.MIN_TARGET),
        editable = false,
    )
}

/** Plan again and Cancel: the window's neutral 56 dp pill, as Book. */
@Composable
private fun NeutralButton(text: String, icon: Int?, onClick: () -> Unit) {
    val leading: (@Composable () -> Unit)? =
        icon?.let { id -> { Icon(painter = painterResource(id), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON)) } }
    Button(
        onClick = onClick,
        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
        leadingIcon = leading,
        contentPadding = PaddingValues(start = UiConfig.PLAN_BUTTON_START, end = UiConfig.PLAN_BUTTON_END),
    ) {
        Text(text = text)
    }
}

/** "Your flights: Wed, Dec 9 – Wed, Dec 16", or a one-way trip's "Your flight: Wed, Dec 9". */
@Composable
private fun flightsLine(trip: SavedTrip, locale: Locale): String {
    val link = trip.query.link
    val day = rememberDatePattern(locale, PATTERN_DAY)
    val returnDate = link.returnDate
    return if (link.tripType == TripType.ROUND_TRIP && returnDate != null) {
        stringResource(R.string.plan_flights_round, link.departure.format(day), returnDate.format(day))
    } else {
        stringResource(R.string.plan_flights_oneway, link.departure.format(day))
    }
}

/** The plan header's "Wed, Dec 9 – Wed, Dec 16 · from your flights". */
@Composable
private fun rangeLine(trip: SavedTrip, locale: Locale): String {
    val link = trip.query.link
    val day = rememberDatePattern(locale, PATTERN_DAY)
    val returnDate = link.returnDate
    return if (link.tripType == TripType.ROUND_TRIP && returnDate != null) {
        stringResource(R.string.plan_range_round, link.departure.format(day), returnDate.format(day))
    } else {
        stringResource(R.string.plan_range_oneway, link.departure.format(day))
    }
}

/** The schema's time of day, as the card's first line. */
@Composable
private fun timeLabel(time: TimeOfDay?): String =
    stringResource(
        when (time) {
            TimeOfDay.EARLY_MORNING -> R.string.plan_time_early_morning
            TimeOfDay.MORNING -> R.string.plan_time_morning
            TimeOfDay.LATE_MORNING -> R.string.plan_time_late_morning
            TimeOfDay.MIDDAY -> R.string.plan_time_midday
            TimeOfDay.AFTERNOON -> R.string.plan_time_afternoon
            TimeOfDay.EVENING -> R.string.plan_time_evening
            TimeOfDay.NIGHT -> R.string.plan_time_night
            null -> R.string.plan_departure_time
        },
    )

/** One line per reason a plan failed; a refused key names the service that refused it. */
@Composable
private fun failureText(failure: PlanFailure, stage: PlanStage?): String =
    stringResource(
        when (failure) {
            PlanFailure.HTTP_401 -> if (stage == PlanStage.PROMPT) R.string.plan_failed_http_401_prompt else R.string.plan_failed_http_401
            PlanFailure.HTTP_429 -> R.string.plan_failed_http_429
            PlanFailure.OVERLOADED -> R.string.plan_failed_overloaded
            PlanFailure.HTTP -> R.string.plan_failed_http
            PlanFailure.TIMEOUT -> R.string.plan_failed_timeout
            PlanFailure.OFFLINE -> R.string.plan_failed_offline
            PlanFailure.PROMPT -> R.string.plan_failed_prompt
            PlanFailure.DECLINED -> R.string.plan_failed_declined
            PlanFailure.TOO_LONG -> R.string.plan_failed_too_long
            PlanFailure.PARSE -> R.string.plan_failed_parse
        },
    )
