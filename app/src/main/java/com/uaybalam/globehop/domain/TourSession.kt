package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.TourConfig
import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.core.tour.TourAction
import com.uaybalam.globehop.core.tour.TourCard
import com.uaybalam.globehop.core.tour.TourMode
import com.uaybalam.globehop.core.tour.TourPhase
import com.uaybalam.globehop.core.tour.TourRecord
import com.uaybalam.globehop.core.tour.TourReducer
import com.uaybalam.globehop.core.tour.TourResult
import com.uaybalam.globehop.core.tour.TourSource
import com.uaybalam.globehop.core.tour.TourState
import com.uaybalam.globehop.core.tour.TourStep
import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.core.trip.TripCheck
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripRules
import com.uaybalam.globehop.data.store.PrefsTourStore
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import com.uaybalam.globehop.platform.ContainerController
import com.uaybalam.globehop.platform.DebugCommand
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The first-launch walk-through (D44's tour, made Chupi's in D51), app-scoped: `:core`'s TourReducer and the stored
 * record, and what drives them. A fresh install's first launch shows the welcome in the landmark shelf's place (the
 * human's choice, 2026-11-18); Let's plan a trip leads through where you'd like to go (the shelf opens for it), where
 * you fly from, the dates and Search, each card following the trip; the search's results bring the next card, and a
 * fare saved from them the last, with the trip open in Trips on Plan my trip. Chupi shows the cards in its box over its
 * perch (CompanionSession), or they show beside the globe. Skip opens the shelf. Settings' Plan a trip with Chupi shows
 * the welcome again, and its Let's plan a trip starts a fresh search, keeping a complete one in the recent searches
 * first. While a card shows, the globe's idle spin holds still. Logs `tour_shown card result source` on every change of
 * card, and what the reducer emits. Main thread.
 */
class TourSession(
    private val store: PrefsTourStore,
    private val trip: TripRepository,
    private val recents: RecentsRepository,
    private val savedTrips: SavedTripsRepository,
    private val airports: StateFlow<AirportsState>,
    private val globe: GlobeSession,
    private val search: SearchCoordinator,
    private val fares: FareRepository,
    private val containers: ContainerController,
    private val shelf: ShelfSession,
    private val trips: TripsSession,
    private val settings: StateFlow<AppSettings>,
    private val clock: Clock,
    private val debugCommands: SharedFlow<DebugCommand>,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(TourState())
    val state: StateFlow<TourState> = _state.asStateFlow()

    /** The card on show, or null: in the steps it follows the trip, its To first (D51), then its search check. */
    val card: StateFlow<TourCard?> =
        combine(_state, trip.state) { state, draft -> state.card(check(draft), draft.to != null) }
            .distinctUntilChanged()
            .stateIn(scope, SharingStarted.Eagerly, null)

    /** A launch decides whether the walk-through comes, and it's on its way to its welcome. */
    private val _starting = MutableStateFlow(false)

    /**
     * The first-time experience runs: a card shows, or a launch is on its way to the welcome (2026-11-29). Talk to Chupi
     * waits for it to end, unless Chupi is missing.
     */
    val running: StateFlow<Boolean> =
        combine(card, _starting) { card, starting -> card != null || starting }
            .distinctUntilChanged()
            .stateIn(scope, SharingStarted.Eagerly, false)

    /** The last tour ended with its Done (not Skip, the results going or the globe): Chupi's box then becomes its chat. */
    var endedByDone = false
        private set

    private val decided = CompletableDeferred<TourRecord>()
    private val writes = Mutex()
    private var stored: TourRecord? = null
    private var datesOffered = false

    fun start() {
        scope.launch { decide() }
        scope.launch { debugCommands.collect(::onDebugCommand) }
        scope.launch { followCards() }
        scope.launch {
            search.started.collect { mode ->
                dispatch(TourAction.SearchStarted(if (mode == TourMode.BROWSER.code) TourMode.BROWSER else TourMode.FARES, clock.uptimeMs()))
                // The fares may already be in (SerpApi's hour of cache): the last card starts from what they are.
                result(fares.state.value)?.let { dispatch(TourAction.Fares(it)) }
            }
        }
        scope.launch { fares.state.collect { state -> result(state)?.let { dispatch(TourAction.Fares(it)) } } }
        scope.launch {
            // A fare saved (or found among the saved trips) from the results, or offline a plan saved in the steps (D57):
            // the last card, and Trips opens on Plan my trip.
            search.saved.collect { id ->
                val plan = savedTrips.find(id)?.isPlan == true
                dispatch(if (plan) TourAction.PlanSaved(clock.uptimeMs()) else TourAction.TripSaved)
                if (_state.value.phase == TourPhase.SAVED) trips.selectTab(TripsTab.PLAN)
            }
        }
        scope.launch { followResults() }
        scope.launch { globe.open.collect { open -> if (!open) dispatch(TourAction.GlobeGone) } }
    }

    /**
     * The globe's launch effect, once per globe window: a pending tour shows its welcome once the airports and the globe
     * are in; otherwise the shelf opens as the start screen (D43).
     */
    suspend fun atLaunch() {
        _starting.value = true
        try {
            startScreen()
        } finally {
            _starting.value = false
        }
    }

    private suspend fun startScreen() {
        val record = decided.await()
        if (record != TourRecord.PENDING || _state.value.record != TourRecord.PENDING) return openShelf()
        if (airports.first { it !is AirportsState.Loading } !is AirportsState.Ready) return openShelf()
        globe.ready.first { it }
        delay(TourConfig.LAUNCH_DELAY_MS)
        if (_state.value.phase == TourPhase.OFF && _state.value.record == TourRecord.PENDING) {
            dispatch(TourAction.ShowWelcome(TourSource.LAUNCH, replay = false))
        }
    }

    /** No walk-through at this launch: the shelf, the start screen, whose own delay doesn't count as starting. */
    private suspend fun openShelf() {
        _starting.value = false
        shelf.openAtLaunch()
    }

    /** Settings' Replay the tour: Settings and the windows on the right close, and the welcome shows. */
    fun replay(source: TourSource = TourSource.SETTINGS) {
        if (containers.settingsOpen.value) containers.closeSettings()
        containers.closeRight(REASON_TOUR)
        dispatch(TourAction.ShowWelcome(source, replay = true))
    }

    /** The welcome's Show me how. A replay starts a fresh search, keeping a complete one in the recent searches first. */
    fun showMe() {
        val state = _state.value
        if (state.phase != TourPhase.WELCOME) return
        var cleared = false
        var recent = false
        if (state.replay) {
            val draft = trip.state.value
            if (check(draft) == TripCheck.Ready) {
                recents.record(LinkQuery.of(draft), settings.value.effectiveProvider())
                recent = true
            }
            if (draft.from != null || draft.to != null || draft.departure != null) {
                trip.dispatch(TripAction.StartOver(REASON_TOUR))
                cleared = true
            }
        }
        dispatch(TourAction.ShowMe(clock.uptimeMs(), cleared, recent))
    }

    /** Skip for now or Skip tour: the tour ends, and the shelf opens as the start screen would have (the human's choice). */
    fun skip() {
        val running = _state.value.phase
        dispatch(TourAction.Skip)
        if (running != TourPhase.OFF && _state.value.phase == TourPhase.OFF) scope.launch { shelf.openAtLaunch(REASON_TOUR) }
    }

    /** The last card's Done. */
    fun finish() = dispatch(TourAction.Finish)

    /** Step 3 opens the date panel by itself once per time it starts; true the first time the globe asks. */
    fun takeDatesOffer(): Boolean {
        if (card.value != TourCard.Step(TourStep.DATES) || datesOffered) return false
        datesOffered = true
        return true
    }

    private fun check(draft: TripDraft): TripCheck = TripRules.check(draft, clock.today())

    private fun dispatch(action: TourAction) {
        val draft = trip.state.value
        val before = _state.value.phase
        val update = TourReducer.reduce(_state.value, action, check(draft), draft.to != null)
        if (before != TourPhase.OFF && update.state.phase == TourPhase.OFF) endedByDone = action == TourAction.Finish
        _state.value = update.state
        update.events.forEach(GhLog::evt)
        val record = update.state.record
        if (record != stored) persist(record)
    }

    /** The record is read once; on first sight (none stored) it's decided from the trip, the recents and the saved trips. */
    private suspend fun decide() {
        val read = withContext(Dispatchers.IO) { store.load() }
        val record =
            if (read != null) {
                stored = read
                dispatch(TourAction.Record(read, TourReducer.REASON_STORED))
                read
            } else {
                val tripFile = trip.hadFile()
                recents.awaitLoaded()
                savedTrips.loaded.first { it }
                val first = TourRecord.firstSight(tripFile, recents.items.value.size, savedTrips.items.value.size)
                dispatch(TourAction.Record(first, if (first == TourRecord.PENDING) TourReducer.REASON_FRESH else TourReducer.REASON_EXISTING))
                first
            }
        decided.complete(record)
    }

    private fun persist(record: TourRecord?) {
        stored = record
        scope.launch { withContext(NonCancellable) { writes.withLock { withContext(Dispatchers.IO) { store.save(record) } } } }
    }

    /**
     * Each new card is logged; the spin holds while one shows; the dates step's own opening is offered again each time
     * it starts; where you'd like to go opens the landmark shelf, unless something holds the right side (D51).
     */
    private suspend fun followCards() {
        var shown: TourCard? = null
        card.collect { card ->
            if (card != TourCard.Step(TourStep.DATES)) datesOffered = false
            if ((card == null) != (shown == null)) globe.holdSpin(card != null)
            if (card == TourCard.Step(TourStep.TO) && shown != card) scope.launch { shelf.openAtLaunch(REASON_TOUR) }
            if (card != null && card != shown) {
                GhLog.evt(
                    "tour_shown",
                    "card" to card.code,
                    "result" to (card as? TourCard.Done)?.result?.code,
                    "source" to _state.value.source.code,
                )
            }
            shown = card
        }
    }

    /** The last card ends when the results window it points at goes, once it has shown. */
    private suspend fun followResults() {
        var seen = false
        combine(_state.map { it.phase }.distinctUntilChanged(), containers.faresOpen) { phase, open -> phase to open }.collect { (phase, open) ->
            when {
                phase != TourPhase.DONE -> seen = false
                open -> seen = true
                seen -> {
                    seen = false
                    dispatch(TourAction.ResultsClosed)
                }
            }
        }
    }

    private fun result(state: FareState): TourResult? =
        when (state) {
            is FareState.Loading -> TourResult.LOADING
            is FareState.Ready -> TourResult.READY
            is FareState.Failed -> TourResult.FAILED
            FareState.Idle, FareState.Off -> null
        }

    /** DBG `tour welcome|replay|show_me|skip|done|reset` and `tour_record pending|skipped|done|existing`. */
    private fun onDebugCommand(command: DebugCommand) {
        val arg = command.arg?.trim().orEmpty()
        when (command.cmd) {
            "tour" ->
                when (arg) {
                    "welcome" -> {
                        containers.closeRight(REASON_TOUR)
                        dispatch(TourAction.ShowWelcome(TourSource.DEBUG, replay = false))
                    }
                    "replay" -> replay(TourSource.DEBUG)
                    "show_me" -> showMe()
                    "skip" -> skip()
                    "done" -> finish()
                    "reset" -> {
                        _state.value = _state.value.copy(record = null)
                        persist(null)
                        GhLog.evt("tour_record", "value" to null, "reason" to TourReducer.REASON_DEBUG)
                    }
                    else -> ignored(command)
                }
            "tour_record" -> TourRecord.of(arg)?.let { dispatch(TourAction.Record(it, TourReducer.REASON_DEBUG)) } ?: ignored(command)
        }
    }

    private fun ignored(command: DebugCommand) = GhLog.evt("debug_cmd_ignored", "cmd" to command.cmd, "arg" to command.arg)

    companion object {
        /** `reason=tour` on the windows the tour closes or opens, the date panel's own opening and `trip_cleared`. */
        const val REASON_TOUR = "tour"
    }
}
