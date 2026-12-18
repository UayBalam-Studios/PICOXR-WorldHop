package com.uaybalam.worldhop.ui.windows.trips

import android.content.Context
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.config.SavedTripsConfig
import com.uaybalam.worldhop.core.destination.Place
import com.uaybalam.worldhop.core.destination.PlaceCategory
import com.uaybalam.worldhop.core.destination.PlaceFilter
import com.uaybalam.worldhop.core.destination.RankedCategory
import com.uaybalam.worldhop.core.finder.Guide
import com.uaybalam.worldhop.core.itinerary.ItineraryStop
import com.uaybalam.worldhop.core.itinerary.PlanDays
import com.uaybalam.worldhop.core.landmarks.ShelfCatalog
import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.core.settings.AppSettings
import com.uaybalam.worldhop.data.destination.PhotoLoader
import com.uaybalam.worldhop.data.fares.LogoCache
import com.uaybalam.worldhop.domain.DestinationKey
import com.uaybalam.worldhop.domain.DestinationState
import com.uaybalam.worldhop.domain.FareState
import com.uaybalam.worldhop.domain.PlanState
import com.uaybalam.worldhop.domain.TripsMessage
import com.uaybalam.worldhop.domain.TripsTab
import com.uaybalam.worldhop.domain.itinerary
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.AppContainer
import com.uaybalam.worldhop.platform.Clock
import com.uaybalam.worldhop.platform.DebugCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The Trips window's state holder (D30): the saved trips and the selection from the app-scoped repository and session,
 * and the window's own state, which is More's menu, Delete's two-tap arm (CONFIRM_ARM_MS) and the note being typed.
 * The note is saved NOTE_SAVE_DELAY_MS after the last keystroke, and at once when another trip is selected or the
 * window goes (FR-36). The selected trip's destination loads as it shows (D31): About at once, the places on Things
 * to do, whose filter starts at All each time the window opens. Plan my trip (D38) reads the trip's plan when its tab
 * shows; a changed Number of days is kept per trip until the window goes. The plan's edits (D39) are [planEditor]'s.
 * DBG `trip_select`, `trip_note`, `trip_refresh`, `trip_delete`, `trip_undo`, `trip_book`, `trip_tab`, `places_filter`,
 * `place_open`, `plan_run`, `plan_cancel`, `plan_days`, `plan_page`, `plan_open`, `plan_clear` and `plan_again`, and
 * PlanEditor's, arrive here like UI intents (TECH-03). Main thread.
 */
class TripsViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val trips: StateFlow<List<SavedTrip>> = app.savedTrips.items
    val selectedId: StateFlow<String?> = app.tripsSession.selectedId
    val newId: StateFlow<String?> = app.tripsSession.newId
    val settings: StateFlow<AppSettings> = app.settings.state
    val airports: StateFlow<AirportsState> = app.airports.state
    val fares: StateFlow<FareState> = app.fares.state

    /** Live services (D57): offline, no Things to do, Chupi's guide in About's place, and no Refresh price. */
    val live: StateFlow<Boolean> = app.live

    /** Chupi's built-in guide (D56, D57): the guide card offline, and the ideas Plan my trip uses offline. */
    val guide: StateFlow<Guide?> = app.finderGuide.guide
    val shelf: StateFlow<ShelfCatalog?> = app.landmarks.shelf
    val thumbnails: PhotoLoader = app.thumbnails
    val messages: Flow<TripsMessage> = app.tripsSession.messages
    val logos: LogoCache = app.logos
    val clock: Clock = app.clock
    val tab: StateFlow<TripsTab> = app.tripsSession.tab
    val destinations: StateFlow<Map<DestinationKey, DestinationState>> = app.destinations.states

    /** Read at each use: DBG `destination` swaps it. */
    val photos: PhotoLoader get() = app.photos

    /** Plan my trip (D38): each trip's plan, and whether the planner is off. */
    val plans: StateFlow<Map<String, PlanState>> = app.itineraries.states
    val planOff: StateFlow<Boolean> = app.itineraries.off
    val planGuide: StateFlow<Boolean> = app.itineraries.guide

    private val _planDays = MutableStateFlow<Map<String, Int>>(emptyMap())

    /** The Number of days stepper's value per trip, once it's been changed. */
    val planDays: StateFlow<Map<String, Int>> = _planDays.asStateFlow()

    private val _planPages = Channel<Int>(Channel.CONFLATED)

    /** DBG `plan_page`: days to page by, for the plan board. */
    val planPages: Flow<Int> = _planPages.receiveAsFlow()

    /** D39: the plan's edits (the drag, Add a stop's sheet, Plan again's arm and the edit toasts). */
    val planEditor = PlanEditor(app, scope) { placesOff.value }

    private val _filter = MutableStateFlow(PlaceFilter.ALL)
    val filter: StateFlow<PlaceFilter> = _filter.asStateFlow()

    /** The last `places_categories`, so each change logs once. */
    private var categoriesLogged: Triple<String, List<RankedCategory>, List<PlaceCategory>>? = null

    private val _menuOpen = MutableStateFlow(false)
    val menuOpen: StateFlow<Boolean> = _menuOpen.asStateFlow()

    private val _deleteArmed = MutableStateFlow(false)
    val deleteArmed: StateFlow<Boolean> = _deleteArmed.asStateFlow()
    private var disarm: Job? = null

    private val _note = MutableStateFlow("")

    /** The selected trip's note as it's typed. */
    val note: StateFlow<String> = _note.asStateFlow()
    private var noteTripId: String? = null

    /** Typed text not saved yet, with the trip it belongs to. */
    private var pendingNote: Pair<String, String>? = null
    private var noteSave: Job? = null

    fun start() {
        app.tripsSession.ensureSelection()
        app.destinations.onWindowOpened()
        planEditor.start()
        scope.launch { app.debugCommands.collect(::onDebugCommand) }
        // The destination loads for the trip that shows, again once its airport is known, and with the places on Things
        // to do. A new source (debug builds), or Live services coming on (D57), loads it again.
        scope.launch {
            val source = combine(app.destinations.revision, app.live) { revision, live -> SourceState(revision, live) }
            combine(trips, selectedId, tab, airports, source) { items, _, tab, airports, source ->
                val trip = app.tripsSession.selected(items)
                val airport = trip?.let { (airports as? AirportsState.Ready)?.index?.get(it.query.link.to) }
                DestinationLoad(trip, airport, withPlaces = tab == TripsTab.THINGS, source)
            }
                .distinctUntilChanged { old, new -> old.same(new) }
                .collect { load -> load.trip?.let { app.destinations.load(it, load.airport, load.withPlaces) } }
        }
        // The plan file is read for the trip that shows once its tab does, and again after the planner changes.
        scope.launch {
            combine(trips, selectedId, tab, app.itineraries.off, app.itineraries.revision) { items, _, tab, off, revision ->
                app.tripsSession.selected(items)?.takeIf { tab == TripsTab.PLAN && !off }?.let { it to revision }
            }
                .distinctUntilChanged { old, new -> old?.first?.id == new?.first?.id && old?.second == new?.second }
                .collect { shown -> shown?.first?.let(app.itineraries::load) }
        }
        // The note field follows the selected trip; the trip's own saves don't reset what's being typed. A note still
        // waiting for its delay is saved, to its own trip, before the field switches.
        scope.launch {
            combine(trips, selectedId) { items, _ -> app.tripsSession.selected(items) }
                .map { it?.id to it?.note }
                .distinctUntilChanged { old, new -> old.first == new.first }
                .collect { (id, note) ->
                    flushNote()
                    noteTripId = id
                    _note.value = note.orEmpty()
                }
        }
    }

    /** The window went: a pending note is saved, and the New badge and unshown messages go, and so does a drag (D39). */
    fun onWindowGone() {
        flushNote()
        planEditor.onWindowGone()
        app.tripsSession.onWindowGone()
    }

    fun dispose() = scope.cancel()

    fun selected(): SavedTrip? = app.tripsSession.selected(trips.value)

    /** A sidebar card (UI-33). */
    fun onSelect(id: String) = select(id, SOURCE_TAP)

    fun onNoteChange(text: String) {
        val id = noteTripId ?: return
        val capped = text.take(SavedTripsConfig.NOTE_MAX_CHARS)
        _note.value = capped
        pendingNote = id to capped
        noteSave?.cancel()
        noteSave =
            scope.launch {
                delay(SavedTripsConfig.NOTE_SAVE_DELAY_MS)
                savePendingNote()
            }
    }

    /** Book (FR-39): the saved flight on Google Flights. */
    fun onBook(context: Context) {
        selected()?.let { app.searchCoordinator.bookSaved(context, it) }
    }

    /** A Things to do card (D36): the place on Google Maps in the browser. */
    fun onOpenPlace(context: Context, place: Place) {
        val trip = selected() ?: return
        val places = destinations.value[destinationKey(trip)]?.places.orEmpty()
        app.searchCoordinator.openPlace(context, trip.query.link.to, place, places.indexOf(place) + 1)
    }

    fun canBook(trip: SavedTrip): Boolean = !app.searchCoordinator.datesPassed(trip)

    fun canRefresh(trip: SavedTrip): Boolean = app.searchCoordinator.canCheck(trip)

    fun onMore() {
        _menuOpen.value = true
    }

    fun onMenuDismiss() = closeMenu()

    /** More → Refresh price (FR-38). */
    fun onRefresh(force: Boolean = false) {
        closeMenu()
        selected()?.let { app.searchCoordinator.checkSaved(it.id, force) }
    }

    /** More → Delete trip (FR-37): the first tap arms it ("Tap again to delete"), the second deletes. */
    fun onDelete() {
        val trip = selected() ?: return
        if (!_deleteArmed.value) {
            _deleteArmed.value = true
            disarm?.cancel()
            disarm =
                scope.launch {
                    delay(UiConfig.CONFIRM_ARM_MS)
                    _deleteArmed.value = false
                }
            return
        }
        closeMenu()
        delete(trip.id)
    }

    /** "Trip deleted"'s Undo (FR-37). */
    fun onUndo() = app.tripsSession.undoDelete()

    /** "Plan saved to your trips"'s Undo (D57): plan [id] goes again. */
    fun onUndoPlan(id: String) = app.tripsSession.undoPlan(id)

    /** UI-37's tabs. */
    fun onTab(tab: TripsTab) = app.tripsSession.selectTab(tab)

    /**
     * UI-40's filters: `places_filter value count`, the count being the selected trip's places the filter shows. A
     * category the trip's filter doesn't offer (DBG `places_filter`) shows as All.
     */
    fun onFilter(filter: PlaceFilter) {
        _filter.value = filter
        val places = selected()?.let { destinations.value[destinationKey(it)]?.places }.orEmpty()
        GhLog.evt("places_filter", "value" to filter.code, "count" to filter.apply(places).size)
    }

    /**
     * Things to do's filter for the trip that shows (UI-40): `places_categories iata ranked shown`, once per change.
     * [ranked] has every category the trip's places are in, with how many; [shown], the ones that fit beside the tabs.
     */
    fun onCategoriesShown(iata: String, ranked: List<RankedCategory>, shown: List<PlaceCategory>) {
        val logged = Triple(iata, ranked, shown)
        if (logged == categoriesLogged) return
        categoriesLogged = logged
        GhLog.evt(
            "places_categories",
            "iata" to iata,
            "ranked" to ranked.joinToString(",") { "${it.category.code}:${it.count}" }.ifEmpty { null },
            "shown" to shown.joinToString(",") { it.code }.ifEmpty { null },
        )
    }

    fun destinationKey(trip: SavedTrip): DestinationKey = app.destinations.key(trip)

    /**
     * The Number of days stepper (D38): `plan_days trip value`. NumberField also reports the value it already shows (seen
     * on the emulator when a plan arrives or the trip changes), which changes nothing and isn't logged.
     */
    fun onPlanDays(trip: SavedTrip, days: Int) {
        val value = PlanDays.clamp(days)
        if (value == planDaysFor(trip)) return
        _planDays.value = _planDays.value + (trip.id to value)
        GhLog.evt("plan_days", "trip" to trip.id, "value" to value)
    }

    /** Plan my trip, Plan again and Try again (D38): [days] days of [trip], with its airports once they've loaded. */
    fun onPlan(trip: SavedTrip, days: Int) {
        val index = (airports.value as? AirportsState.Ready)?.index
        app.itineraries.plan(trip, index?.get(trip.query.link.from), index?.get(trip.query.link.to), days)
    }

    /** The board's Plan again (D39): on an edited plan, the first tap only arms it. */
    fun onPlanAgain(trip: SavedTrip, days: Int) {
        if (planEditor.onPlanAgain(trip)) onPlan(trip, days)
    }

    /** "Add a stop" under day [day] (0-based), with the trip's To airport for Things to do's places. */
    fun onAddStop(trip: SavedTrip, day: Int) = planEditor.onAddStop(trip, day, toAirport(trip))

    private fun toAirport(trip: SavedTrip): Airport? = (airports.value as? AirportsState.Ready)?.index?.get(trip.query.link.to)

    fun onCancelPlan(trip: SavedTrip) = app.itineraries.cancel(trip.id)

    /** A stop at one of Things to do's places (D38): the place on Google Maps, as its card would open it (D36). */
    fun onOpenStop(context: Context, trip: SavedTrip, stop: ItineraryStop) {
        val place = stop.place?.toPlace() ?: return
        val places = destinations.value[destinationKey(trip)]?.places.orEmpty()
        val index = places.indexOfFirst { it.title == place.title && it.placeId == place.placeId }
        app.searchCoordinator.openPlace(context, trip.query.link.to, place, index + 1)
    }

    /** The days a Plan again would plan for [trip]: the stepper's, else the plan's, else the trip's (PlanDays). */
    private fun planDaysFor(trip: SavedTrip): Int {
        val state = plans.value[trip.id]
        return _planDays.value[trip.id]
            ?: (state as? PlanState.Planning)?.days
            ?: (state as? PlanState.Failed)?.days
            ?: state?.itinerary?.days?.size
            ?: PlanDays.default(trip)
    }

    /**
     * Things to do without the user's SerpApi key (D60) or offline (D57): follows the key, Live services and the
     * destination source, which a new key replaces.
     */
    val placesOff: StateFlow<Boolean> =
        combine(app.live, app.apiKeys.state, app.destinations.revision) { _, _, _ -> app.destinations.placesOff() }
            .stateIn(scope, SharingStarted.Eagerly, app.destinations.placesOff())

    private fun select(id: String, source: String) {
        flushNote()
        closeMenu()
        app.tripsSession.select(id, source)
    }

    private fun delete(id: String) {
        if (pendingNote?.first == id) {
            noteSave?.cancel()
            pendingNote = null
        }
        app.tripsSession.delete(id)
    }

    /** A note still waiting for its delay is saved now. */
    private fun flushNote() {
        noteSave?.cancel()
        savePendingNote()
    }

    private fun savePendingNote() {
        val (id, text) = pendingNote ?: return
        pendingNote = null
        app.savedTrips.setNote(id, text)
    }

    private fun closeMenu() {
        _menuOpen.value = false
        _deleteArmed.value = false
        disarm?.cancel()
    }

    private fun onDebugCommand(command: DebugCommand) {
        val arg = command.arg?.trim()
        val trip = { n: String? -> n?.toIntOrNull()?.let { trips.value.getOrNull(it - 1) } }
        val shown = selected()
        if (planEditor.onDebugCommand(command.cmd, arg, shown, shown?.let(::toAirport))) return
        when (command.cmd) {
            "trip_select" -> trip(arg)?.let { select(it.id, SOURCE_DEBUG) }
            "trip_note" -> arg?.let { onNoteChange(it.removeSurrounding("\"")) }
            "trip_refresh" -> onRefresh(force = arg == FORCE)
            "trip_delete" -> trip(arg)?.let { delete(it.id) }
            "trip_undo" -> onUndo()
            // "Plan saved to your trips"' Undo (D57), for the selected plan.
            "plan_saved_undo" -> selected()?.takeIf { it.isPlan }?.let { onUndoPlan(it.id) }
            "trip_book" -> onBook(app.containers.context())
            "trip_tab" -> TripsTab.entries.firstOrNull { it.code == arg }?.let(::onTab)
            "places_filter" -> PlaceFilter.of(arg)?.let(::onFilter)
            // `place_open N` opens the trip's Nth place, in the API's order as All shows them.
            "place_open" -> arg?.toIntOrNull()?.let(::placeAt)?.let { onOpenPlace(app.containers.context(), it) }
            "plan_run" -> selected()?.let { onPlan(it, arg?.toIntOrNull()?.let(PlanDays::clamp) ?: planDaysFor(it)) }
            "plan_cancel" -> selected()?.let(::onCancelPlan)
            "plan_days" -> selected()?.let { trip -> arg?.toIntOrNull()?.let { onPlanDays(trip, it) } }
            "plan_page" ->
                when (arg) {
                    NEXT -> _planPages.trySend(UiConfig.PLAN_PAGE_SIZE)
                    PREV -> _planPages.trySend(-UiConfig.PLAN_PAGE_SIZE)
                }
            // `plan_open D:N` opens Day D's Nth stop, 1-based, when it's a place.
            "plan_open" -> stopAt(arg)?.let { (trip, stop) -> onOpenStop(app.containers.context(), trip, stop) }
            "plan_clear" -> selected()?.let { app.itineraries.clear(it.id) }
            // The board's Plan again, through its arm (D39); `plan_run` plans at once.
            "plan_again" -> selected()?.let { onPlanAgain(it, planDaysFor(it)) }
        }
    }

    /** The selected trip's stop "D:N" (Day D's Nth stop), or null. */
    private fun stopAt(arg: String?): Pair<SavedTrip, ItineraryStop>? {
        val (day, n) = arg?.split(':')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 2 } ?: return null
        val trip = selected() ?: return null
        val stop = plans.value[trip.id]?.itinerary?.days?.getOrNull(day - 1)?.stops?.getOrNull(n - 1) ?: return null
        return trip to stop
    }

    /** The selected trip's place [n], 1-based, or null. */
    private fun placeAt(n: Int): Place? = selected()?.let { destinations.value[destinationKey(it)]?.places?.getOrNull(n - 1) }

    private companion object {
        const val SOURCE_TAP = "tap"
        const val SOURCE_DEBUG = "debug"
        const val FORCE = "force"
        const val NEXT = "next"
        const val PREV = "prev"
    }
}

/** A destination load: the trip that shows, its To airport once the airports load, the places or not, the source. */
/** The destination's source as of a load: its [revision] (debug builds swap it) and Live services (D57). */
private data class SourceState(val revision: Int, val live: Boolean)

private data class DestinationLoad(val trip: SavedTrip?, val airport: Airport?, val withPlaces: Boolean, val revision: SourceState) {
    /** The same trip, airport known or not, places or not, and source: nothing new to load. */
    fun same(other: DestinationLoad): Boolean =
        trip?.id == other.trip?.id && (airport == null) == (other.airport == null) && withPlaces == other.withPlaces &&
            revision == other.revision
}
