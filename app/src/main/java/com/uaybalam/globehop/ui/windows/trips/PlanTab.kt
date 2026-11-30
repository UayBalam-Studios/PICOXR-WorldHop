package com.uaybalam.globehop.ui.windows.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.CircularProgressIndicator
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.NumberField
import com.pico.spatial.ui.design.NumberFieldDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.itinerary.Meal
import com.uaybalam.globehop.core.itinerary.PlanDays
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.domain.PlanState
import com.uaybalam.globehop.platform.LocalAppLocale
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import java.util.Locale

/**
 * Plan my trip (D38, docs/ui/15_trips_plan, board 4b): "How many days are you staying?" until the trip has a plan, then
 * the plan as day columns of stop cards, with the flights pinned. While Claude plans, a card says so and offers Cancel;
 * a first plan that fails says why and offers Try again, and a Plan again that fails keeps the plan with a notice.
 * Without the planner (no keys) the tab says it's off. The plan itself, with its edits (D39), is PlanBoard.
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
    val guide by viewModel.planGuide.collectAsStateWithLifecycle()
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val chosenDays by viewModel.planDays.collectAsStateWithLifecycle()
    val state = plans[trip.id] ?: PlanState.Loading
    val days = chosenDays[trip.id] ?: state.days() ?: PlanDays.default(trip)
    val placesOff by viewModel.placesOff.collectAsStateWithLifecycle()
    val withPlaces = !placesOff
    val live by viewModel.live.collectAsStateWithLifecycle()
    // D60: Chupi's guide while Live services is on means there's no Anthropic key, so the copy says where to add one.
    val noKey = live && guide
    Box(modifier = modifier) {
        when {
            off -> Centered { Notice(stringResource(R.string.plan_off)) }
            state == PlanState.Loading -> Centered { CircularProgressIndicator() }
            state == PlanState.Empty ->
                PlanAsk(trip, days, failure = null, withPlaces, guide, noKey, locale, { viewModel.onPlanDays(trip, it) }) { viewModel.onPlan(trip, days) }
            state is PlanState.Failed ->
                PlanAsk(trip, days, state.failure to state.stage, withPlaces, guide, noKey, locale, { viewModel.onPlanDays(trip, it) }) {
                    viewModel.onPlan(trip, days)
                }
            state is PlanState.Planning -> PlanProgress(state.days) { viewModel.onCancelPlan(trip) }
            state is PlanState.Ready -> {
                // Keyed by trip: its scrolling and drag state start over for each one.
                val language = LocalAppLocale.current.ui
                val homeCity = index?.get(trip.query.link.from)?.local?.displayCity?.takeIf { language.cjk }
                key(trip.id) { PlanBoard(trip, state, days, index?.get(trip.query.link.to), units, locale, viewModel, homeCity) }
            }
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
 * (no SerpApi key), the copy says the plan comes from the flights; a plan saved without flights (D57) says its dates,
 * and one from Chupi's guide ([guide]) says so, and where to add an Anthropic key while Live services is on ([noKey], D60).
 */
@Composable
private fun PlanAsk(
    trip: SavedTrip,
    days: Int,
    failure: Pair<PlanFailure, PlanStage>?,
    withPlaces: Boolean,
    guide: Boolean,
    noKey: Boolean,
    locale: Locale,
    onDays: (Int) -> Unit,
    onPlan: () -> Unit,
) {
    PlanCard {
        IconCircle(R.drawable.ic_gh_calendar, UiConfig.PLAN_ASK_ICON_CIRCLE, UiConfig.PLAN_ASK_ICON, GlobeHopColors.planIconFill)
        Text(text = stringResource(R.string.plan_ask_title), style = PicoTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            text = failure?.let { failureText(it.first, noKey) }
                ?: stringResource(
                    when {
                        noKey -> R.string.plan_ask_body_guide_key
                        guide -> R.string.plan_ask_body_guide
                        withPlaces -> if (trip.isPlan) R.string.plan_ask_body_dates else R.string.plan_ask_body
                        else -> if (trip.isPlan) R.string.plan_ask_body_dates_only else R.string.plan_ask_body_flights
                    },
                ),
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
            text =
                stringResource(
                    when {
                        noKey -> R.string.plan_guide_note_key
                        guide -> R.string.plan_guide_note
                        withPlaces -> R.string.plan_ai_note
                        else -> R.string.plan_ai_note_flights
                    },
                ),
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

/** A stop's time of day over its title; 6.1's ListItem has no overline slot, so the headline holds both. */
@Composable
internal fun StopHeadline(time: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_STOP_LINE_GAP)) {
        Text(text = time, style = PicoTheme.typography.labelSmall, color = PicoTheme.colorScheme.labelSecondary, maxLines = 1)
        Text(text = title, style = PicoTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun StopDetail(text: String) {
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
internal fun IconCircle(icon: Int, circle: Dp, size: Dp, fill: Color) {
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
internal fun DaysStepper(days: Int, onDays: (Int) -> Unit) {
    NumberField(
        value = days,
        onValueChange = onDays,
        valueRange = ItineraryConfig.MIN_PLAN_DAYS..ItineraryConfig.MAX_PLAN_DAYS,
        size = NumberFieldDefaults.size(UiConfig.MIN_TARGET),
        editable = false,
    )
}

/** Plan again and Cancel: the window's neutral 56 dp pill, as Book; [iconTint] marks Plan again's arm (D39). */
@Composable
internal fun NeutralButton(text: String, icon: Int?, iconTint: Color? = null, onClick: () -> Unit) {
    val leading: (@Composable () -> Unit)? =
        icon?.let { id ->
            {
                val painter = painterResource(id)
                val size = Modifier.size(UiConfig.SMALL_ICON)
                if (iconTint == null) {
                    Icon(painter = painter, contentDescription = null, modifier = size)
                } else {
                    Icon(painter = painter, contentDescription = null, tint = iconTint, modifier = size)
                }
            }
        }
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

/**
 * "Your flights: Wed, Dec 9 – Wed, Dec 16", or a one-way trip's "Your flight: Wed, Dec 9"; a plan saved without flights
 * (D57) gives its dates ("Your dates: …", "Leaving …").
 */
@Composable
private fun flightsLine(trip: SavedTrip, locale: Locale): String {
    val link = trip.query.link
    val day = rememberDatePattern(locale, PATTERN_DAY)
    val returnDate = link.returnDate
    return if (link.tripType == TripType.ROUND_TRIP && returnDate != null) {
        stringResource(if (trip.isPlan) R.string.plan_dates_round else R.string.plan_flights_round, link.departure.format(day), returnDate.format(day))
    } else {
        stringResource(if (trip.isPlan) R.string.plan_dates_oneway else R.string.plan_flights_oneway, link.departure.format(day))
    }
}

/** The plan header's "Wed, Dec 9 – Wed, Dec 16 · from your flights", or "· from your dates" for a plan (D57). */
@Composable
internal fun rangeLine(trip: SavedTrip, locale: Locale): String {
    val link = trip.query.link
    val day = rememberDatePattern(locale, PATTERN_DAY)
    val returnDate = link.returnDate
    return if (link.tripType == TripType.ROUND_TRIP && returnDate != null) {
        stringResource(if (trip.isPlan) R.string.plan_range_round_dates else R.string.plan_range_round, link.departure.format(day), returnDate.format(day))
    } else {
        stringResource(if (trip.isPlan) R.string.plan_range_oneway_dates else R.string.plan_range_oneway, link.departure.format(day))
    }
}

/** The schema's time of day, as the card's first line. */
@Composable
internal fun timeLabel(time: TimeOfDay?): String =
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

/** A meal pick's name on its card and in Add a stop, in place of the time of day (D58). */
@Composable
internal fun mealLabel(meal: Meal): String =
    stringResource(
        when (meal) {
            Meal.BREAKFAST -> R.string.plan_meal_breakfast
            Meal.LUNCH -> R.string.plan_meal_lunch
            Meal.DINNER -> R.string.plan_meal_dinner
        },
    )

/** One line per reason a plan failed; Chupi's guide without an Anthropic key while Live services is on says where to add one ([noKey], D60). */
@Composable
internal fun failureText(failure: PlanFailure, noKey: Boolean = false): String =
    stringResource(
        when (failure) {
            PlanFailure.HTTP_401 -> R.string.plan_failed_http_401
            PlanFailure.HTTP_429 -> R.string.plan_failed_http_429
            PlanFailure.OVERLOADED -> R.string.plan_failed_overloaded
            PlanFailure.HTTP -> R.string.plan_failed_http
            PlanFailure.TIMEOUT -> R.string.plan_failed_timeout
            PlanFailure.OFFLINE -> R.string.plan_failed_offline
            PlanFailure.PROMPT -> R.string.plan_failed_prompt
            PlanFailure.DECLINED -> R.string.plan_failed_declined
            PlanFailure.TOO_LONG -> R.string.plan_failed_too_long
            PlanFailure.PARSE -> R.string.plan_failed_parse
            PlanFailure.NO_GUIDE -> if (noKey) R.string.plan_no_guide_key else R.string.plan_no_guide
        },
    )
