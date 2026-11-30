package com.uaybalam.globehop.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.finder.Company
import com.uaybalam.globehop.core.finder.FinderAction
import com.uaybalam.globehop.core.finder.FinderReducer
import com.uaybalam.globehop.core.finder.FinderStage
import com.uaybalam.globehop.core.finder.FinderState
import com.uaybalam.globehop.core.finder.MonthPart
import com.uaybalam.globehop.core.finder.Reach
import com.uaybalam.globehop.core.finder.TripLength
import com.uaybalam.globehop.core.finder.TripStyle
import com.uaybalam.globehop.core.finder.WeatherWish
import com.uaybalam.globehop.domain.FinderSession
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.platform.LocalAppLocale
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.windows.trips.PATTERN_DAY
import com.uaybalam.globehop.ui.windows.trips.PATTERN_SHORT_DAY
import com.uaybalam.globehop.ui.windows.trips.dotSeparator
import com.uaybalam.globehop.ui.windows.trips.rememberDatePattern
import java.time.Month
import java.time.format.TextStyle

/**
 * Chupi's offline trip finder in its box (D56, the canvas's "Chupi — offline trip finder" row): the offer, the four
 * question steps, the picks' lines, a pick's dates, and the trip set up. In the walk-through ([inTour]) it sits under
 * the stage bar as the place step; outside, under the box's header. Chupi chirps each new line. Nothing here touches
 * the network.
 */
@Composable
fun ColumnScope.FinderContent(inTour: Boolean) {
    val app = LocalAppContainer.current
    val finder = app.finder
    val state by finder.state.collectAsStateWithLifecycle()
    val title =
        when (state.stage) {
            FinderStage.OFFER -> if (state.hasPicks) stringResource(R.string.finder_resume_title) else stringResource(R.string.tour_to_title)
            FinderStage.ASK -> stringResource(question(state.step))
            FinderStage.PICKS -> stringResource(R.string.finder_picks_title)
            FinderStage.DETAIL -> detailTitle(state)
            FinderStage.READY -> stringResource(R.string.finder_ready_title)
            FinderStage.HINT -> stringResource(R.string.tour_to_title)
        }
    // Chupi chirps each new line, a phrase a sentence (TalkPhrases), only while the box shows it.
    LaunchedEffect(title) { app.chupiChat.say(title) }
    when (state.stage) {
        FinderStage.OFFER -> Offer(state, finder, title)
        FinderStage.ASK -> Ask(state, finder, title)
        FinderStage.PICKS -> Picks(state, finder, title)
        FinderStage.DETAIL -> Detail(state, finder, title)
        FinderStage.READY -> Ready(state, finder, title)
        FinderStage.HINT -> {
            TourTitle(title)
            TourBody(stringResource(R.string.tour_to_body))
            TourButton(stringResource(R.string.finder_help_me), primary = false, modifier = Modifier.fillMaxWidth()) {
                finder.dispatch(FinderAction.HelpMe)
            }
        }
    }
    if (!inTour && state.stage == FinderStage.OFFER) TourNote(stringResource(R.string.finder_offline_note))
}

@Composable
private fun Offer(state: FinderState, finder: FinderSession, title: String) {
    TourTitle(title)
    if (state.hasPicks) {
        TourBody(state.shown.joinToString(dotSeparator()) { it.place.name })
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
            TourButton(stringResource(R.string.finder_pick_again), primary = false, modifier = Modifier.weight(1f)) { finder.dispatch(FinderAction.Again) }
            TourButton(stringResource(R.string.finder_see_picks), primary = true, modifier = Modifier.weight(1f)) { finder.dispatch(FinderAction.SeeMyPicks) }
        }
        return
    }
    TourBody(stringResource(R.string.finder_offer_body))
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        TourButton(stringResource(R.string.finder_help_me), primary = true, modifier = Modifier.fillMaxWidth()) { finder.dispatch(FinderAction.HelpMe) }
        TourButton(stringResource(R.string.finder_know_where), primary = false, modifier = Modifier.fillMaxWidth()) { finder.dispatch(FinderAction.KnowWhere) }
        TourButton(stringResource(R.string.finder_look_around), primary = false, modifier = Modifier.fillMaxWidth()) { finder.dispatch(FinderAction.LookAround) }
    }
}

@Composable
private fun ColumnScope.Ask(state: FinderState, finder: FinderSession, title: String) {
    val answers = state.answers
    Text(
        text = stringResource(R.string.finder_question, state.step, FinderReducer.STEPS),
        style = PicoTheme.typography.labelMedium,
        color = PicoTheme.colorScheme.labelSecondary,
    )
    TourTitle(title)
    // The chips scroll if a step runs taller than the box, so Back and Next always keep their place.
    Column(
        modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(UiConfig.TOUR_CARD_GAP),
    ) {
        when (state.step) {
            1 -> FromStep(state, finder)
            2 -> {
                Group(stringResource(R.string.finder_who)) {
                    ChipRows(Company.entries, columns = Company.entries.size, label = { stringResource(it.label()) }, on = { it == answers.company }) {
                        finder.dispatch(FinderAction.SetCompany(it))
                    }
                }
                Group(stringResource(R.string.finder_reach)) {
                    ChipRows(Reach.entries, columns = Reach.entries.size, label = { stringResource(it.label()) }, on = { it == answers.reach }) {
                        finder.dispatch(FinderAction.SetReach(it))
                    }
                }
                TourNote(stringResource(R.string.finder_reach_note))
            }
            3 -> {
                Group(stringResource(R.string.finder_styles)) {
                    ChipRows(TripStyle.entries, columns = UiConfig.FINDER_STYLE_COLUMNS, label = { stringResource(it.label()) }, on = { it in answers.styles }) {
                        finder.dispatch(FinderAction.ToggleStyle(it))
                    }
                }
                Group(stringResource(R.string.finder_weather)) {
                    ChipRows(WeatherWish.entries, columns = WeatherWish.entries.size, label = { stringResource(it.label()) }, on = { it == answers.weather }) {
                        finder.dispatch(FinderAction.SetWeather(it))
                    }
                }
            }
            else -> {
                val locale = LocalAppLocale.current.locale
                Column(verticalArrangement = Arrangement.spacedBy(UiConfig.FINDER_GROUP_GAP)) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        GroupTitle(stringResource(R.string.finder_months), Modifier.weight(1f))
                        FinderChip(stringResource(R.string.finder_any_time), on = answers.anyTime) { finder.dispatch(FinderAction.AnyTime) }
                    }
                    ChipRows(Month.entries, columns = UiConfig.FINDER_MONTH_COLUMNS, label = { it.getDisplayName(TextStyle.SHORT, locale) }, on = { it in answers.months }) {
                        finder.dispatch(FinderAction.ToggleMonth(it))
                    }
                }
                Group(stringResource(R.string.finder_length)) {
                    ChipRows(TripLength.entries, columns = TripLength.entries.size, label = { stringResource(it.label()) }, on = { it == answers.length }) {
                        finder.dispatch(FinderAction.SetLength(it))
                    }
                }
            }
        }
    }
    val next =
        when {
            state.step == FinderReducer.STEPS -> stringResource(R.string.finder_see_picks)
            state.step == STYLE_STEP && answers.styles.isNotEmpty() -> pluralStringResource(R.plurals.finder_next_picked, answers.styles.size, answers.styles.size)
            else -> stringResource(R.string.finder_next)
        }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        if (state.step > 1) {
            TourButton(stringResource(R.string.finder_back), primary = false, modifier = Modifier.weight(1f)) { finder.dispatch(FinderAction.Back) }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        TourButton(next, primary = true, modifier = Modifier.weight(1f), enabled = state.canNext) { finder.dispatch(FinderAction.Next) }
    }
}

/**
 * Step 1 (board 2): the airports suggested from your time zone, then Somewhere else, which opens a field to type an
 * airport (the human, 2026-11-28) with up to FinderConfig.FROM_MATCHES matches under it, and the line saying no
 * location's used. A From that isn't a home chip (typed, or pinched on the globe) shows in Somewhere else's place.
 */
@Composable
private fun FromStep(state: FinderState, finder: FinderSession) {
    val from = state.answers.from
    val homes by finder.homes.collectAsStateWithLifecycle()
    val typing by finder.fromTyping.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val field = remember { FocusRequester() }
    var wasTyping by remember { mutableStateOf(false) }
    val closeKeyboard: (String) -> Unit = { reason ->
        keyboard?.hide()
        focusManager.clearFocus(force = true)
        GhLog.evt("keyboard_closed", "reason" to reason)
    }
    // The field takes the keyboard as it opens, and the keyboard goes as it closes, whatever closed it: a pick (a match, a
    // home chip, a pinch on the globe), its close icon or the search key's pick.
    LaunchedEffect(state.typingFrom) {
        if (state.typingFrom) {
            wasTyping = true
            runCatching { field.requestFocus() }
        } else if (wasTyping) {
            wasTyping = false
            closeKeyboard(KEYBOARD_FIELD)
        }
    }
    LaunchedEffect(finder) { finder.fieldFocus.collect { runCatching { field.requestFocus() } } }
    TourBody(stringResource(R.string.finder_q1_body))
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.FINDER_CHIP_GAP)) {
        for (home in homes) {
            HomeChip(home, on = home.iata == from) { finder.dispatch(FinderAction.SetFrom(home.iata)) }
        }
        if (state.typingFrom) {
            FromField(
                query = typing.query,
                onQuery = finder::onFromQuery,
                // The search key without a pick leaves the field and its matches, but the keyboard goes either way.
                onKey = { if (!finder.onFromKey()) closeKeyboard(KEYBOARD_KEY) },
                onClose = { finder.dispatch(FinderAction.CloseFromField) },
                focus = field,
            )
            val matches = typing.matches
            when {
                // Nothing typed yet, or the search is still on its way.
                matches == null -> Unit
                matches.isEmpty() -> TourNote(stringResource(R.string.finder_from_none))
                else ->
                    matches.forEachIndexed { i, match ->
                        HomeChip(match.airport, on = false) { finder.pickFromMatch(i) }
                    }
            }
        } else {
            val other = from?.takeIf { code -> homes.none { it.iata == code } }
            val airport = finder.airport(other)
            FinderChip(
                label =
                    when {
                        airport != null -> stringResource(R.string.finder_home, airport.cityIn(LocalAppLocale.current.ui), airport.iata)
                        other != null -> other
                        else -> stringResource(R.string.finder_somewhere_else)
                    },
                on = other != null,
                modifier = Modifier.fillMaxWidth(),
            ) { finder.dispatch(FinderAction.SomewhereElse) }
        }
    }
    TourNote(stringResource(R.string.finder_q1_note))
}

/** Somewhere else's field (the human, 2026-11-28), in the shelf's search pattern: the field and its close icon. */
@Composable
private fun FromField(query: String, onQuery: (String) -> Unit, onKey: () -> Unit, onClose: () -> Unit, focus: FocusRequester) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
    ) {
        SearchField(
            value = query,
            onValueChange = onQuery,
            onSearch = { onKey() },
            // The field's default placeholder was barely readable on the dark box (the emulator, 2026-11-28), as the chat's was:
            // board 30's light grey.
            placeholder = {
                Text(text = stringResource(R.string.finder_from_hint), color = GlobeHopColors.onPanelSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            modifier = Modifier.weight(1f).focusRequester(focus),
        )
        ToolIcon(icon = R.drawable.ic_gh_clear, label = R.string.finder_from_close, enabled = true, onClick = onClose)
    }
}

@Composable
private fun HomeChip(home: Airport, on: Boolean, onClick: () -> Unit) {
    FinderChip(stringResource(R.string.finder_home, home.cityIn(LocalAppLocale.current.ui), home.iata), on = on, modifier = Modifier.fillMaxWidth(), onClick = onClick)
}

@Composable
private fun Picks(state: FinderState, finder: FinderSession, title: String) {
    val best = state.shown.firstOrNull() ?: return
    val locale = LocalAppLocale.current.locale
    TourTitle(title)
    val peak =
        best.place.peaks.firstOrNull { p -> p.from.month in state.answers.chosenMonths && !state.answers.anyTime }
    val line =
        if (peak != null) {
            stringResource(
                R.string.finder_picks_peak,
                best.place.name,
                peak.what,
                stringResource(MonthPart.of(peak.from).label()),
                monthName(peak.from.month, locale),
            )
        } else {
            stringResource(R.string.finder_picks_best, best.place.name, monthName(best.bestMonth, locale))
        }
    TourBody(line)
    if (state.ranking.relaxed) TourNote(stringResource(R.string.finder_picks_relaxed))
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        TourButton(stringResource(R.string.finder_tell, best.place.name), primary = true, modifier = Modifier.fillMaxWidth()) {
            finder.dispatch(FinderAction.Tell(0))
        }
        if (state.canOthers) {
            TourButton(stringResource(R.string.finder_others), primary = false, modifier = Modifier.fillMaxWidth()) { finder.dispatch(FinderAction.Others) }
        }
        if (state.canCloser) {
            TourButton(stringResource(R.string.finder_closer), primary = false, modifier = Modifier.fillMaxWidth()) { finder.dispatch(FinderAction.Closer) }
        }
    }
}

@Composable
private fun Detail(state: FinderState, finder: FinderSession, title: String) {
    val option = state.chosenOption
    val days = rememberDatePattern(LocalAppLocale.current.locale, PATTERN_DAY)
    TourTitle(title)
    if (option != null) {
        val dates = datesText(option, days)
        TourBody(stringResource(R.string.finder_detail_body, dates))
        if (option.outsideMonths) TourNote(stringResource(R.string.finder_detail_outside))
    }
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        if (option != null) {
            val short = rememberDatePattern(LocalAppLocale.current.locale, PATTERN_SHORT_DAY)
            TourButton(stringResource(R.string.finder_set_up, datesText(option, short)), primary = true, modifier = Modifier.fillMaxWidth()) {
                finder.dispatch(FinderAction.SetUp)
            }
        }
        TourButton(stringResource(R.string.finder_back_to_picks), primary = false, modifier = Modifier.fillMaxWidth()) { finder.dispatch(FinderAction.Back) }
    }
}

@Composable
private fun Ready(state: FinderState, finder: FinderSession, title: String) {
    val app = LocalAppContainer.current
    val trip = state.trip ?: return
    val copy = rememberTourCopy(app)
    val shelf by app.landmarks.shelf.collectAsStateWithLifecycle()
    val airports by app.airports.state.collectAsStateWithLifecycle()
    val days = rememberDatePattern(LocalAppLocale.current.locale, PATTERN_SHORT_DAY)
    val language = LocalAppLocale.current.ui
    val from = cityName(trip.from, shelf, airports, language)
    val to = state.detail?.place?.name ?: cityName(trip.to, shelf, airports, language)
    val dates = stringResource(R.string.finder_dates_range, days.format(trip.departure), days.format(trip.returnDate))
    TourTitle(title)
    TourBody(
        when {
            copy.offline -> stringResource(R.string.finder_ready_body_offline, from, to, dates)
            copy.faresOff -> stringResource(R.string.finder_ready_body_browser, from, to, dates, copy.provider)
            else -> stringResource(R.string.finder_ready_body, from, to, dates)
        },
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        TourButton(stringResource(R.string.finder_not_now), primary = false, modifier = Modifier.weight(1f), onClick = finder::notNow)
        TourButton(
            stringResource(if (copy.offline) R.string.finder_save_plan else R.string.finder_search),
            primary = true,
            modifier = Modifier.weight(1f),
            onClick = finder::searchFares,
        )
    }
    // Offline (D57, board 52): Save plan keeps the trip in Trips, with no search.
    TourNote(stringResource(if (copy.offline) R.string.finder_ready_note_offline else R.string.finder_ready_note))
}

/** "Catch the cherry blossoms at their peak" for a stay with a peak, else "Mexico City in March". */
@Composable
private fun detailTitle(state: FinderState): String {
    val place = state.detail?.place ?: return ""
    val option = state.chosenOption
    val peak = option?.peak
    return when {
        peak != null -> stringResource(R.string.finder_detail_peak, peak.what)
        option != null -> stringResource(R.string.finder_detail_title, place.name, monthName(option.departure.month, LocalAppLocale.current.locale))
        else -> place.name
    }
}

private fun question(step: Int): Int =
    when (step) {
        1 -> R.string.finder_q1
        2 -> R.string.finder_q2
        STYLE_STEP -> R.string.finder_q3
        else -> R.string.finder_q4
    }

@Composable
private fun Group(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.FINDER_GROUP_GAP)) {
        GroupTitle(title)
        content()
    }
}

@Composable
private fun GroupTitle(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary, modifier = modifier)
}

/** [items] as chips, [columns] to a row, each as wide as the others. */
@Composable
private fun <T> ChipRows(items: List<T>, columns: Int, label: @Composable (T) -> String, on: (T) -> Boolean, onClick: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.FINDER_CHIP_GAP)) {
        for (row in items.chunked(columns)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(UiConfig.FINDER_CHIP_GAP)) {
                for (item in row) FinderChip(label(item), on = on(item), modifier = Modifier.weight(1f)) { onClick(item) }
                repeat(columns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

private const val STYLE_STEP = 3
private const val KEYBOARD_FIELD = "finder_field"
private const val KEYBOARD_KEY = "finder_key"
