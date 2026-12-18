package com.uaybalam.worldhop.domain

import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.airports.AirportSearch
import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.airports.Suggestion
import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.config.SearchConfig
import com.uaybalam.worldhop.core.finder.Company
import com.uaybalam.worldhop.core.finder.FinderAction
import com.uaybalam.worldhop.core.finder.FinderContext
import com.uaybalam.worldhop.core.finder.FinderEffect
import com.uaybalam.worldhop.core.finder.FinderReducer
import com.uaybalam.worldhop.core.finder.FinderStage
import com.uaybalam.worldhop.core.finder.FinderState
import com.uaybalam.worldhop.core.finder.Guide
import com.uaybalam.worldhop.core.finder.HomeAirports
import com.uaybalam.worldhop.core.finder.HomeHints
import com.uaybalam.worldhop.core.finder.Reach
import com.uaybalam.worldhop.core.finder.TripLength
import com.uaybalam.worldhop.core.finder.TripStyle
import com.uaybalam.worldhop.core.finder.WeatherWish
import com.uaybalam.worldhop.core.globe.FocusReason
import com.uaybalam.worldhop.core.globe.GlobeAction
import com.uaybalam.worldhop.core.l10n.UiLanguage
import com.uaybalam.worldhop.core.landmarks.GlobeRing
import com.uaybalam.worldhop.core.landmarks.ShelfCatalog
import com.uaybalam.worldhop.core.tour.TourCard
import com.uaybalam.worldhop.core.tour.TourStep
import com.uaybalam.worldhop.core.trip.Field
import com.uaybalam.worldhop.core.trip.SelectSource
import com.uaybalam.worldhop.core.trip.TripAction
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.AppLocale
import com.uaybalam.worldhop.platform.Clock
import com.uaybalam.worldhop.platform.ContainerController
import com.uaybalam.worldhop.platform.DebugCommand
import java.time.Month
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Somewhere else's field (the human, 2026-11-28): what's typed, and its matching airports once the search has run. */
data class FromTyping(val query: String = "", val matches: List<Suggestion>? = null)

/**
 * Chupi's offline trip finder (D56), app-scoped: the questionnaire's state lasts while the app runs and never goes to
 * disk. It feeds `:core`'s FinderReducer what happens around it (the box opening, the walk-through's place step, the
 * trip, a search, the picks window and the preview going) and carries out what the reducer asks for: the trip's From,
 * the dock's fields, the shelf, the picks window, a pick's preview or its ring on the globe, and Set up this trip.
 * Nothing here touches the network.
 */
class FinderSession(
    private val guide: StateFlow<Guide?>,
    private val airports: StateFlow<AirportsState>,
    /** The dock's airport search (FR-02), null until the airports load. */
    private val airportSearch: () -> AirportSearch?,
    private val landmarks: StateFlow<ShelfCatalog?>,
    private val shelf: ShelfSession,
    private val trip: TripRepository,
    private val recents: RecentsRepository,
    private val containers: ContainerController,
    private val globeSession: GlobeSession,
    private val search: SearchCoordinator,
    private val chat: ChupiChat,
    private val tourCard: StateFlow<TourCard?>,
    private val walkthrough: StateFlow<Boolean>,
    private val dates: DatesSession,
    private val clock: Clock,
    private val debugCommands: SharedFlow<DebugCommand>,
    private val scope: CoroutineScope,
    /** The headset's region (D59), when the time zone has none. */
    private val region: () -> String? = { null },
    /** The UI's language (D59), for an airport's name on the globe's ring. */
    private val ui: () -> UiLanguage = { UiLanguage.EN },
) {
    private val _state = MutableStateFlow(FinderState())
    val state: StateFlow<FinderState> = _state.asStateFlow()

    /** The ring for a pick without a landmark (D56); GlobeViewModel shows it when the preview shows none. */
    private val _ring = MutableStateFlow<GlobeRing?>(null)
    val ring: StateFlow<GlobeRing?> = _ring.asStateFlow()

    private val _focusRequests = MutableSharedFlow<Field>(extraBufferCapacity = 1)

    /** The dock's field to focus ("I know where I'm going"); SearchViewModel forwards it. */
    val focusRequests: SharedFlow<Field> = _focusRequests.asSharedFlow()

    private val _fromTyping = MutableStateFlow(FromTyping())

    /** Somewhere else's field: the query and its matches (FinderConfig.FROM_MATCHES), cleared as the field closes. */
    val fromTyping: StateFlow<FromTyping> = _fromTyping.asStateFlow()
    private var fromSearch: Job? = null

    private val _fieldFocus = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** DBG `finder_field_focus`: Somewhere else's field takes the keys, for `input text`. */
    val fieldFocus: SharedFlow<Unit> = _fieldFocus.asSharedFlow()

    /** The guide loaded, so Chupi can offer the questionnaire. */
    val available: StateFlow<Boolean> = guide.map { it != null }.stateIn(scope, SharingStarted.Eagerly, false)

    /** A debug build's stand-in for the device's time zone (DBG `finder_home <zone>`); null uses the device's. */
    private var zoneOverride: String? = null
    private val zoneChanged = MutableStateFlow(0)

    /** Step 1's airports, suggested from the trip, your recent searches and your time zone: no location needed. */
    val homes: StateFlow<List<Airport>> =
        combine(airports, trip.state.map { it.from }.distinctUntilChanged(), recents.items, landmarks, zoneChanged) { state, from, recent, catalog, _ ->
            val index = (state as? AirportsState.Ready)?.index ?: return@combine emptyList()
            HomeAirports.suggest(index, hints(from, recent.map { it.from }), catalog)
        }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    /** Opens Chupi's box (the call a pinch makes) to show the Ready card after Set up; set by AppContainer. */
    var openBox: () -> Unit = {}

    /** Runs the dock's search (Ready's Search, DBG); set by AppContainer, which has a Context for the browser. */
    var searchNow: () -> Unit = {}

    fun start() {
        shelf.backToPicks = { dispatch(FinderAction.PreviewBack) }
        // The box opens outside the walk-through: the offer, or the questions where they were.
        scope.launch {
            chat.ui.map { it.open && !it.guide }.distinctUntilChanged().filter { it }.collect {
                dispatch(FinderAction.Open(inTour = false, tripFrom = trip.state.value.from, reason = REASON_BOX))
            }
        }
        // The walk-through's place step (D51) holds the questionnaire in Chupi's box.
        scope.launch {
            tourCard.map { it == TourCard.Step(TourStep.TO) }.distinctUntilChanged().filter { it }.collect {
                dispatch(FinderAction.Open(inTour = true, tripFrom = trip.state.value.from, reason = REASON_WALKTHROUGH))
            }
        }
        // From typed in the dock or pinched on the globe answers step 1; any other trip ends the Ready card.
        scope.launch {
            trip.state.collect { t ->
                val s = _state.value
                if (s.stage == FinderStage.ASK && s.step == 1 && t.from != null && t.from != s.answers.from) {
                    dispatch(FinderAction.SetFrom(t.from!!, fromTrip = true))
                }
                if (s.stage == FinderStage.READY) dispatch(FinderAction.TripChanged(t.from, t.to, t.departure, t.returnDate))
            }
        }
        // Somewhere else's field closed (a pick, its close icon, another step): its query goes with it.
        scope.launch {
            state.map { it.typingFrom }.distinctUntilChanged().filter { !it }.collect {
                fromSearch?.cancel()
                _fromTyping.value = FromTyping()
            }
        }
        scope.launch { search.started.collect { dispatch(FinderAction.Searched) } }
        // Offline (D57), Save plan is the trip going on: READY goes back to the offer as for a started search.
        scope.launch { search.saved.collect { dispatch(FinderAction.Searched) } }
        scope.launch { containers.picksOpen.drop(1).filter { !it }.collect { dispatch(FinderAction.PicksClosed) } }
        scope.launch { containers.previewOpen.drop(1).filter { !it }.collect { dispatch(FinderAction.PreviewGone) } }
        scope.launch { debugCommands.collect(::onDebugCommand) }
    }

    fun dispatch(action: FinderAction) {
        val index = (airports.value as? AirportsState.Ready)?.index
        val step = FinderReducer.reduce(_state.value, action, FinderContext(guide.value ?: Guide.EMPTY, index, clock.today()))
        _state.value = step.state
        step.events.forEach(GhLog::evt)
        step.effects.forEach(::run)
    }

    /**
     * Somewhere else's field: debounced as the dock's fields are (SearchConfig.DEBOUNCE_MS), then the dock's airport search
     * off the main thread. Logs `finder_from_search chars count ms`, never the text.
     */
    fun onFromQuery(text: String) {
        if (!_state.value.typingFrom) return
        fromSearch?.cancel()
        _fromTyping.value = FromTyping(text)
        if (text.isBlank()) return
        val airportSearch = airportSearch() ?: return
        fromSearch =
            scope.launch {
                delay(SearchConfig.DEBOUNCE_MS)
                val start = clock.uptimeMs()
                val found = withContext(Dispatchers.Default) { airportSearch.search(text, FinderConfig.FROM_MATCHES) }
                _fromTyping.value = FromTyping(text, found)
                GhLog.evt("finder_from_search", "chars" to text.trim().length, "count" to found.size, "ms" to clock.uptimeMs() - start)
            }
    }

    /** A match's chip ([index] 0-based) answers step 1. */
    fun pickFromMatch(index: Int): Boolean {
        val airport = _fromTyping.value.matches?.getOrNull(index)?.airport ?: return false
        dispatch(FinderAction.SetFrom(airport.iata))
        return true
    }

    /** The keyboard's search key: the dock's rule (AirportSearch.keyPick), on the matches or, before they come, a search now. */
    fun onFromKey(): Boolean {
        val typing = _fromTyping.value
        val found = typing.matches ?: airportSearch()?.search(typing.query, FinderConfig.FROM_MATCHES) ?: return false
        val airport = AirportSearch.keyPick(found) ?: return false
        dispatch(FinderAction.SetFrom(airport.iata))
        return true
    }

    /** An airport by its code: the chip for a From that isn't one of the home chips. */
    fun airport(iata: String?): Airport? = iata?.let { (airports.value as? AirportsState.Ready)?.index?.get(it) }

    /** The Ready card's Not now and Search (D56). */
    fun notNow() = chat.close(REASON_NOT_NOW)

    fun searchFares() {
        searchNow()
        chat.close(REASON_SEARCH)
    }

    private fun run(effect: FinderEffect) {
        when (effect) {
            is FinderEffect.SetFrom -> trip.dispatch(TripAction.SelectAirport(effect.iata, Field.FROM, SelectSource.CHUPI))
            FinderEffect.FocusTo -> _focusRequests.tryEmit(Field.TO)
            FinderEffect.OpenShelf -> containers.openShelf(REASON_FINDER)
            is FinderEffect.CloseBox -> chat.close(effect.reason)
            FinderEffect.OpenPicks -> containers.openPicks(REASON_FINDER)
            FinderEffect.ClosePicks -> containers.closePicks(REASON_FINDER)
            is FinderEffect.Preview -> shelf.previewFromPicks(effect.city, effect.iata)
            is FinderEffect.Show -> show(effect.iata)
            FinderEffect.ClearRing -> _ring.value = null
            is FinderEffect.SetUp -> {
                dates.close(REASON_FINDER)
                val t = effect.trip
                trip.dispatch(TripAction.SetUp(t.from, t.to, t.departure, t.returnDate, SelectSource.CHUPI))
                if (!chat.ui.value.open && !walkthrough.value) openBox()
            }
        }
    }

    /** A pick without a landmark: the globe turns to its airport and rings it, named as the guide names it. */
    private fun show(iata: String) {
        val airport = (airports.value as? AirportsState.Ready)?.index?.get(iata) ?: return
        val name = _state.value.detail?.place?.name ?: airport.cityIn(ui())
        _ring.value = GlobeRing(iata, name, 1)
        globeSession.dispatch(GlobeAction.FlyTo(airport.latLon, FocusReason.CHUPI, clock.uptimeMs()))
    }

    /** The trip's From, your recent searches' Froms, and your time zone's city and country (none of them a location). */
    private fun hints(from: String?, recentFroms: List<String>): HomeHints {
        val zone = zoneOverride ?: ZoneId.systemDefault().id
        return HomeHints(tripFrom = from, recentFroms = recentFroms, zoneCity = HomeAirports.zoneCity(zone), country = zoneCountry(zone))
    }

    /** The zone's country (android.icu), else the headset's region: "001" (the world) and unknown zones fall back. */
    private fun zoneCountry(zone: String): String? = AppLocale.zoneRegion(zone) ?: region()

    /**
     * DBG `finder start|next|back|others|closer|setup|see|edit|again|know|look|close|reset|somewhere|close_from`,
     * `finder_answers "<from> <who> <how far> <styles,…> <weather> <months,…|any> <length>"` (all four steps, then the
     * picks), `finder_tell <n>`, `finder_date <n>`, `finder_ready search|not_now`, `finder_home <zone>`, and Somewhere
     * else's field: `finder_from "<text>"` (typed), `finder_from_pick <n>`, `finder_from_key` (the keyboard's search key)
     * and `finder_field_focus` (for `input text`).
     */
    private fun onDebugCommand(command: DebugCommand) {
        val arg = command.arg?.trim().orEmpty()
        when (command.cmd) {
            "finder" ->
                when (arg) {
                    "start" -> dispatch(FinderAction.HelpMe)
                    "next" -> dispatch(FinderAction.Next)
                    "back" -> dispatch(FinderAction.Back)
                    "others" -> dispatch(FinderAction.Others)
                    "closer" -> dispatch(FinderAction.Closer)
                    "setup" -> dispatch(FinderAction.SetUp)
                    "see" -> dispatch(FinderAction.SeeMyPicks)
                    "edit" -> dispatch(FinderAction.Edit)
                    "again" -> dispatch(FinderAction.Again)
                    "know" -> dispatch(FinderAction.KnowWhere)
                    "look" -> dispatch(FinderAction.LookAround)
                    "somewhere" -> dispatch(FinderAction.SomewhereElse)
                    "close_from" -> dispatch(FinderAction.CloseFromField)
                    "close" -> chat.close(REASON_DEBUG)
                    "reset" -> {
                        _state.value = FinderState()
                        _ring.value = null
                        GhLog.evt("finder_state", "state" to FinderStage.OFFER.code, "reason" to REASON_DEBUG)
                    }
                    else -> ignored(command)
                }
            "finder_answers" -> if (!answerAll(arg)) ignored(command)
            "finder_tell" -> arg.toIntOrNull()?.let { dispatch(FinderAction.Tell(it - 1)) } ?: ignored(command)
            "finder_date" -> arg.toIntOrNull()?.let { dispatch(FinderAction.PickOption(it - 1)) } ?: ignored(command)
            "finder_ready" ->
                when (arg) {
                    "search" -> searchFares()
                    "not_now" -> notNow()
                    else -> ignored(command)
                }
            "finder_from" -> onFromQuery(arg)
            "finder_from_pick" -> arg.toIntOrNull()?.let { if (!pickFromMatch(it - 1)) ignored(command) } ?: ignored(command)
            "finder_from_key" -> if (!onFromKey()) ignored(command)
            "finder_field_focus" -> _fieldFocus.tryEmit(Unit)
            "finder_home" -> {
                zoneOverride = arg.ifEmpty { null }
                zoneChanged.value++
                GhLog.evt("finder_home", "zone" to (zoneOverride ?: "device"), "suggested" to homes.value.joinToString(",") { it.iata })
            }
        }
    }

    /** "TIJ couple anywhere cities,food,history mild mar,apr week": every answer, step by step, then the picks. */
    private fun answerAll(arg: String): Boolean {
        val parts = arg.split(' ').filter { it.isNotBlank() }
        if (parts.size != ANSWER_PARTS) return false
        val company = Company.of(parts[1]) ?: return false
        val reach = Reach.of(parts[2]) ?: return false
        val styles = parts[3].split(',').map { TripStyle.of(it) ?: return false }
        val weather = WeatherWish.of(parts[4]) ?: return false
        val months = if (parts[5] == ANY) null else parts[5].split(',').map { month(it) ?: return false }
        val length = TripLength.of(parts[6]) ?: return false
        dispatch(FinderAction.HelpMe)
        dispatch(FinderAction.SetFrom(parts[0].uppercase()))
        dispatch(FinderAction.Next)
        dispatch(FinderAction.SetCompany(company))
        dispatch(FinderAction.SetReach(reach))
        dispatch(FinderAction.Next)
        val chosen = _state.value.answers.styles
        styles.filter { it !in chosen }.forEach { dispatch(FinderAction.ToggleStyle(it)) }
        dispatch(FinderAction.SetWeather(weather))
        dispatch(FinderAction.Next)
        if (months == null) {
            if (!_state.value.answers.anyTime) dispatch(FinderAction.AnyTime)
        } else {
            val picked = _state.value.answers.months
            months.filter { it !in picked }.forEach { dispatch(FinderAction.ToggleMonth(it)) }
        }
        dispatch(FinderAction.SetLength(length))
        dispatch(FinderAction.Next)
        return true
    }

    private fun month(code: String): Month? = Month.entries.firstOrNull { it.name.take(MONTH_CODE).equals(code, ignoreCase = true) }

    private fun ignored(command: DebugCommand) = GhLog.evt("debug_cmd_ignored", "cmd" to command.cmd, "arg" to command.arg)

    companion object {
        /** The DBG commands FinderSession takes (DebugHooksImpl lists them, so they aren't logged as ignored). */
        val COMMANDS =
            setOf(
                "finder",
                "finder_answers",
                "finder_tell",
                "finder_date",
                "finder_ready",
                "finder_home",
                "finder_from",
                "finder_from_pick",
                "finder_from_key",
                "finder_field_focus",
            )

        const val REASON_BOX = "box"
        const val REASON_WALKTHROUGH = "walkthrough"
        const val REASON_FINDER = "finder"
        const val REASON_NOT_NOW = "not_now"
        const val REASON_SEARCH = "search"
        const val REASON_DEBUG = "debug"

        private const val ANSWER_PARTS = 7
        private const val ANY = "any"
        private const val MONTH_CODE = 3
    }
}
