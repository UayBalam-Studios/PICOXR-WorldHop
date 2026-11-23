package com.uaybalam.globehop.ui.windows.search

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Process
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportSearch
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.airports.Suggestion
import com.uaybalam.globehop.core.config.SearchConfig
import com.uaybalam.globehop.core.globe.FocusReason
import com.uaybalam.globehop.core.globe.GlobeAction
import com.uaybalam.globehop.core.globe.GlobeMessage
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.core.trip.RecentSearch
import com.uaybalam.globehop.core.trip.SelectSource
import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripRules
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.SearchStatus
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.DebugCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeParseException

/** The field being typed in and its text. [suggestions] is null until the debounced search has run. */
data class Typing(val field: Field, val query: String, val suggestions: List<Suggestion>?)

/** A one-line message in the dock's hint pill (D41), where SearchWindow showed snacks. */
enum class DockMessage { NO_AIRPORTS_HERE, LINK_COPIED }

/**
 * The search dock's state holder (UI-01–UI-06, UI-10, D41), shared with the controls column at the globe's root. The
 * trip lives in the app-scoped TripRepository, so a globe pick shows in the fields; this holds what only the dock
 * needs: the field being typed in, its suggestions, whether the date panel is open, and the hint pill's message. A
 * focused, empty field shows the recent searches. Choosing an airport by text flies the globe to it, and choosing a
 * recent search flies it to that search's From. DBG `field`, `field_focus`, `type`, `suggest`, `clear`, `swap`,
 * `trip`, `pax`, `dates`, `dates_panel`, `search`, `trips`, `recent` and `recents` arrive here like UI intents
 * (TECH-03). Main thread.
 */
class SearchViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val trip: StateFlow<TripDraft> = app.tripRepository.state
    val datesPassed: StateFlow<Boolean> = app.tripRepository.datesPassed
    val airports: StateFlow<AirportsState> = app.airports.state
    val recents: StateFlow<List<RecentSearch>> = app.recents.items
    val savedTrips: StateFlow<List<SavedTrip>> = app.savedTrips.items
    val savedTripsLoaded: StateFlow<Boolean> = app.savedTrips.loaded
    val settings: StateFlow<AppSettings> = app.settings.state
    val failedUrl: StateFlow<String?> = app.searchCoordinator.failedUrl

    /** The hint pill's one-line message (D41): the globe's "No airports here" (FR-10) or "Link copied", for a while. */
    private val _message = MutableStateFlow<DockMessage?>(null)
    val message: StateFlow<DockMessage?> = _message.asStateFlow()
    private var messageJob: Job? = null

    /** The trip's fares (D27), for the status line and the fares panel. */
    val fares: StateFlow<FareState> = app.fares.state

    private val _typing = MutableStateFlow<Typing?>(null)
    val typing: StateFlow<Typing?> = _typing.asStateFlow()
    private var searchJob: Job? = null

    /** The airport field that has the keyboard focus, if any. */
    private var focusedField: Field? = null

    /** The date panel (UI-04): while it's open, the rest of the dock and the controls column are disabled. */
    private val _datesOpen = MutableStateFlow(false)
    val datesOpen: StateFlow<Boolean> = _datesOpen.asStateFlow()

    /** DBG `dates_panel pick|ok` for the open panel, which holds the picker's state (TECH-03). */
    private val _datesPanelCommands = MutableSharedFlow<DatesPanelCommand>(extraBufferCapacity = DATES_COMMAND_BUFFER)
    val datesPanelCommands: SharedFlow<DatesPanelCommand> = _datesPanelCommands

    /** DBG `field_focus from|to`: focuses the field as a pinch would, so key events reach it (debug builds). */
    private val _focusRequests = MutableSharedFlow<Field>(extraBufferCapacity = 1)
    val focusRequests: SharedFlow<Field> = _focusRequests

    /**
     * The keyboard closes, the field letting go of the focus (the human's request, 2026-11-23: you shouldn't have to
     * close it yourself): after a pick from the suggestions, a recent search or a globe pick while typing, and on the
     * keyboard's own search key, which leaves the suggestions showing when it picks nothing.
     */
    private val _closeKeyboard = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val closeKeyboard: SharedFlow<String> = _closeKeyboard

    private fun closeKeyboard(reason: String) {
        if (focusedField == null) return
        _closeKeyboard.tryEmit(reason)
    }

    /** The keyboard was closed for [reason] (`keyboard_closed reason=pick|recent|search_key|selection`). */
    fun onKeyboardClosed(reason: String) = GhLog.evt("keyboard_closed", "reason" to reason)

    fun start() {
        scope.launch { app.debugCommands.collect(::onDebugCommand) }
        scope.launch {
            app.globeSession.messages.collect { message ->
                when (message) {
                    GlobeMessage.NO_AIRPORTS_HERE -> show(DockMessage.NO_AIRPORTS_HERE)
                }
            }
        }
        // A selection from anywhere else (a globe pick, Swap, Clear) ends the query in that field.
        scope.launch {
            var previous = trip.value
            trip.collect { draft ->
                val typing = _typing.value
                if (typing != null && draft.airport(typing.field) != previous.airport(typing.field)) {
                    onDismissSuggestions()
                    closeKeyboard(KEYBOARD_SELECTION)
                }
                previous = draft
            }
        }
    }

    fun dispose() = scope.cancel()

    /** Once per process start: `launch_window_shown` (PERF-01). The globe is the launch window since D41. */
    fun onFirstComposition() {
        if (app.launchHandled) return
        app.launchHandled = true
        GhLog.evt(
            "launch_window_shown",
            "elapsed_ms" to app.clock.elapsedRealtimeMs() - Process.getStartElapsedRealtime(),
        )
    }

    /** The hint pill shows [message] for HINT_MESSAGE_MS (D41); a newer one replaces it. */
    private fun show(message: DockMessage) {
        messageJob?.cancel()
        _message.value = message
        messageJob =
            scope.launch {
                delay(HINT_MESSAGE_MS)
                _message.value = null
            }
    }

    /** The recent searches showed above a focused, empty field (`recents_shown`, D41). */
    fun onRecentsShown(field: Field, count: Int) = GhLog.evt("recents_shown", "field" to field, "count" to count)

    /** The hint pill's content changed (`hint kind`, D41): a status, a message, or nothing. */
    fun onHintShown(kind: String) = GhLog.evt("hint", "kind" to kind)

    /** The status line (UI-05, FR-19), checked against today's date (debug builds may fix it). */
    fun status(trip: TripDraft, airports: AirportsState, datesPassed: Boolean, shelfShowing: Boolean = false): SearchStatus =
        SearchStatus.of(airports, TripRules.check(trip, app.clock.today()), datesPassed, trip.to, shelfShowing)

    fun airport(iata: String?): Airport? = iata?.let { (airports.value as? AirportsState.Ready)?.index?.get(it) }

    /** Tapping a field makes it active (FR-03), which logs `field_active reason=user` even when it already was. */
    fun onFieldTapped(field: Field) = app.tripRepository.dispatch(TripAction.SetActive(field))

    /**
     * The field got or lost focus. Getting it makes the field active and starts a fresh query; losing it with nothing
     * typed, or with no list showing, shows the airport again. A showing list stays, so a pinch on one of its rows
     * still chooses it.
     */
    fun onFieldFocus(field: Field, focused: Boolean) {
        val typing = _typing.value
        focusedField = if (focused) field else focusedField.takeIf { it != field }
        if (focused) {
            onFieldTapped(field)
            if (typing?.field != field) {
                searchJob?.cancel()
                _typing.value = Typing(field, query = "", suggestions = null)
            }
        } else if (typing?.field == field && (typing.query.isBlank() || typing.suggestions == null)) {
            onDismissSuggestions()
        }
    }

    /** Typing debounces DEBOUNCE_MS, then searches off the main thread and logs `suggestions` (UI-02, PERF-04). */
    fun onQueryChange(field: Field, text: String) {
        searchJob?.cancel()
        _typing.value = Typing(field, text, suggestions = null)
        if (text.isBlank()) return
        val search = app.airports.search ?: return
        searchJob =
            scope.launch {
                delay(SearchConfig.DEBOUNCE_MS)
                val (found, ms) = withContext(Dispatchers.Default) { timed(search, text) }
                _typing.value = Typing(field, text, found)
                GhLog.evt(
                    "suggestions",
                    "field" to field,
                    "query" to text,
                    "count" to found.size,
                    "first" to found.firstOrNull()?.airport?.iata,
                    "ms" to ms,
                )
            }
    }

    /** A suggestion row; [index] is 0-based. */
    fun onSuggestionChosen(index: Int) {
        val typing = _typing.value ?: return
        val suggestion = typing.suggestions?.getOrNull(index) ?: return
        choose(typing.field, suggestion.airport)
    }

    /** The keyboard's search action picks the top suggestion when it scored 0 or is the only one (UI-02). */
    fun onImeSearch(field: Field) {
        val typing = _typing.value?.takeIf { it.field == field }
        val suggestions = typing?.let { it.suggestions ?: app.airports.search?.search(it.query) }
        val top = suggestions?.firstOrNull()
        if (top != null && (top.score == AirportSearch.SCORE_IATA || suggestions.size == 1)) choose(field, top.airport)
        // Done typing: the keyboard goes either way, and an unpicked query keeps its suggestions to pinch.
        closeKeyboard(KEYBOARD_SEARCH_KEY)
    }

    /**
     * The popup's own dismissal, a tap outside it. While its field keeps the focus, as when the keyboard is outside
     * the popup, only the list hides: the typed text stays and the next key searches again.
     */
    fun onSuggestionsDismissed() {
        val typing = _typing.value ?: return
        if (typing.field == focusedField) {
            searchJob?.cancel()
            _typing.value = typing.copy(suggestions = null)
        } else {
            onDismissSuggestions()
        }
    }

    /** The popup closed without a choice: the field shows its airport again. */
    fun onDismissSuggestions() {
        searchJob?.cancel()
        _typing.value = null
    }

    fun onClear(field: Field) {
        if (_typing.value?.field == field) onDismissSuggestions()
        app.tripRepository.dispatch(TripAction.Clear(field))
    }

    fun onSwap() = app.tripRepository.dispatch(TripAction.Swap)

    fun onTripType(tripType: TripType) = app.tripRepository.dispatch(TripAction.SetTripType(tripType))

    fun onPassengers(count: Int) = app.tripRepository.dispatch(TripAction.SetPassengers(count))

    fun onDates(departure: LocalDate, returnDate: LocalDate?) =
        app.tripRepository.dispatch(TripAction.SetDates(departure, returnDate))

    /**
     * The dates button opens the date panel (`dates_panel state=open reason=user`), as the first-flight tour's step 3
     * does by itself (reason=tour, D44); a typed query closes first.
     */
    fun onOpenDates(reason: String = REASON_USER) {
        if (_datesOpen.value) return
        onDismissSuggestions()
        _datesOpen.value = true
        GhLog.evt("dates_panel", "state" to "open", "reason" to reason)
    }

    /** The panel's Cancel, or OK with no departure picked (`dates_panel state=closed reason`). */
    fun onCloseDates(reason: String) {
        if (!_datesOpen.value) return
        _datesOpen.value = false
        GhLog.evt("dates_panel", "state" to "closed", "reason" to reason)
    }

    /** The panel's OK: the dates go to the trip (`dates_set`, FR-05), then the panel closes. */
    fun onConfirmDates(departure: LocalDate, returnDate: LocalDate?) {
        onDates(departure, returnDate)
        onCloseDates(reason = "ok")
    }

    fun onSearch(context: Context) = app.searchCoordinator.search(context)

    /** UI-06's Copy link: the URL goes on the clipboard as plain text (`link_copied`), and the hint says so. */
    fun onCopyLink(context: Context) {
        val url = failedUrl.value ?: return
        context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText(CLIP_LABEL, url))
        GhLog.evt("link_copied")
        app.searchCoordinator.dismissFailure()
        show(DockMessage.LINK_COPIED)
    }

    fun onDismissFailure() = app.searchCoordinator.dismissFailure()

    /** The controls column's Settings (D41): SettingsWindow opens left of the globe, or closes while it shows. */
    fun onSettings(context: Context) = app.containers.toggleSettings(context)

    /** The column's Trips (UI-30): the Trips window opens, or closes while it shows (`trips_window … reason=button`). */
    fun onTrips(context: Context) = app.containers.toggleTrips(context)

    /** The column's Landmarks (D43): the shelf opens, or the shelf or the preview closes (`shelf_window … reason=button`). */
    fun onLandmarks(context: Context) = app.containers.toggleShelf(context)

    /**
     * A recent search (UI-10); [index] is 0-based. It's restored like the saved trip (FR-19: `recent_applied`), and
     * the globe flies to its From, unless it has both airports: the route's fly-to runs instead (FR-11, FR-17).
     */
    fun onRecentChosen(index: Int) {
        val recent = recents.value.getOrNull(index) ?: return
        val loaded = (airports.value as? AirportsState.Ready)?.index ?: return
        onDismissSuggestions()
        closeKeyboard(KEYBOARD_RECENT)
        app.tripRepository.applyRecent(recent, loaded, position = index + 1)
        if (routeComplete()) return
        airport(trip.value.from)?.let { app.globeSession.dispatch(GlobeAction.FlyTo(it.latLon, FocusReason.FLY, app.clock.uptimeMs())) }
    }

    /** Selects [airport] into [field] and flies the globe to it, unless that completes a route (FR-11). */
    private fun choose(field: Field, airport: Airport) {
        onDismissSuggestions()
        closeKeyboard(KEYBOARD_PICK)
        app.tripRepository.dispatch(TripAction.SelectAirport(airport.iata, field, SelectSource.SEARCH))
        if (routeComplete()) return
        app.globeSession.dispatch(GlobeAction.FlyTo(airport.latLon, FocusReason.SEARCH, app.clock.uptimeMs()))
    }

    /** True when From and To are both set and differ: the globe shows the route and flies to its midpoint. */
    private fun routeComplete(): Boolean = trip.value.let { it.from != null && it.to != null && it.from != it.to }

    private fun timed(search: AirportSearch, text: String): Pair<List<Suggestion>, Double> {
        val start = System.nanoTime()
        val found = search.search(text)
        return found to (System.nanoTime() - start) / NANOS_PER_MS
    }

    private fun onDebugCommand(command: DebugCommand) {
        val arg = command.arg?.trim()
        when (command.cmd) {
            "field" -> field(arg)?.let(::onFieldTapped)
            "field_focus" -> field(arg)?.let(_focusRequests::tryEmit)
            "type" -> if (arg != null) onQueryChange(trip.value.active, arg)
            "suggest" -> arg?.toIntOrNull()?.let { onSuggestionChosen(it - 1) }
            "clear" -> field(arg)?.let(::onClear)
            "swap" -> onSwap()
            "trip" ->
                when (arg) {
                    "round" -> onTripType(TripType.ROUND_TRIP)
                    "oneway" -> onTripType(TripType.ONE_WAY)
                }
            "pax" -> arg?.toIntOrNull()?.let(::onPassengers)
            "dates" -> dates(arg)?.let { (departure, returnDate) -> onDates(departure, returnDate) }
            "dates_panel" -> datesPanel(arg)
            "search" -> onSearch(app.containers.context())
            "trips" -> onTrips(app.containers.context())
            "recent" -> arg?.toIntOrNull()?.let { onRecentChosen(it - 1) }
            // `recents from|to` (D41): focuses the field with nothing typed, which shows the recent searches.
            "recents" -> field(arg)?.let(_focusRequests::tryEmit)
        }
    }

    /** `dates_panel open`, `cancel`, `ok` or `pick "YYYY-MM-DD[ YYYY-MM-DD]"`, as the panel's own controls would. */
    private fun datesPanel(arg: String?) {
        val words = arg?.split(' ')?.filter { it.isNotBlank() } ?: return
        when (words.firstOrNull()) {
            "open" -> onOpenDates()
            "cancel" -> onCloseDates(reason = "cancel")
            "ok" -> _datesPanelCommands.tryEmit(DatesPanelCommand.Confirm)
            "pick" ->
                dates(words.drop(1).joinToString(" "))?.let { (departure, returnDate) ->
                    _datesPanelCommands.tryEmit(DatesPanelCommand.Pick(departure, returnDate))
                }
        }
    }

    private fun field(arg: String?): Field? =
        when (arg) {
            "from" -> Field.FROM
            "to" -> Field.TO
            else -> null
        }

    /** `dates "YYYY-MM-DD[ YYYY-MM-DD]"`. */
    private fun dates(arg: String?): Pair<LocalDate, LocalDate?>? {
        val parts = arg?.split(' ')?.filter { it.isNotBlank() } ?: return null
        return try {
            LocalDate.parse(parts[0]) to parts.getOrNull(1)?.let(LocalDate::parse)
        } catch (e: DateTimeParseException) {
            null
        } catch (e: IndexOutOfBoundsException) {
            null
        }
    }

    private companion object {
        const val CLIP_LABEL = "World Hop"
        const val NANOS_PER_MS = 1_000_000.0
        const val DATES_COMMAND_BUFFER = 4
        const val HINT_MESSAGE_MS = UiConfig.NO_AIRPORTS_SNACK_MS
        const val REASON_USER = "user"
        const val KEYBOARD_PICK = "pick"
        const val KEYBOARD_RECENT = "recent"
        const val KEYBOARD_SEARCH_KEY = "search_key"
        const val KEYBOARD_SELECTION = "selection"
    }
}
