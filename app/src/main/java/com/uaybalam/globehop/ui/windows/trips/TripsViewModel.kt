package com.uaybalam.globehop.ui.windows.trips

import android.content.Context
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.SavedTripsConfig
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.destination.PlaceCategory
import com.uaybalam.globehop.core.destination.PlaceFilter
import com.uaybalam.globehop.core.destination.RankedCategory
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.data.fares.LogoCache
import com.uaybalam.globehop.domain.DestinationKey
import com.uaybalam.globehop.domain.DestinationState
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.TripsMessage
import com.uaybalam.globehop.domain.TripsTab
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.Clock
import com.uaybalam.globehop.platform.DebugCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The Trips window's state holder (D30): the saved trips and the selection from the app-scoped repository and session,
 * and the window's own state, which is More's menu, Delete's two-tap arm (CONFIRM_ARM_MS) and the note being typed.
 * The note is saved NOTE_SAVE_DELAY_MS after the last keystroke, and at once when another trip is selected or the
 * window goes (FR-36). The selected trip's destination loads as it shows (D31): About at once, the places on Things
 * to do, whose filter starts at All each time the window opens. DBG `trip_select`, `trip_note`, `trip_refresh`,
 * `trip_delete`, `trip_undo`, `trip_book`, `trip_tab`, `places_filter` and `place_open` arrive here like UI intents
 * (TECH-03). Main thread.
 */
class TripsViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val trips: StateFlow<List<SavedTrip>> = app.savedTrips.items
    val selectedId: StateFlow<String?> = app.tripsSession.selectedId
    val newId: StateFlow<String?> = app.tripsSession.newId
    val settings: StateFlow<AppSettings> = app.settings.state
    val airports: StateFlow<AirportsState> = app.airports.state
    val fares: StateFlow<FareState> = app.fares.state
    val messages: Flow<TripsMessage> = app.tripsSession.messages
    val logos: LogoCache = app.logos
    val clock: Clock = app.clock
    val tab: StateFlow<TripsTab> = app.tripsSession.tab
    val destinations: StateFlow<Map<DestinationKey, DestinationState>> = app.destinations.states

    /** Read at each use: DBG `destination` swaps it. */
    val photos: PhotoLoader get() = app.photos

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
        scope.launch { app.debugCommands.collect(::onDebugCommand) }
        // The destination loads for the trip that shows, again once its airport is known, and with the places on Things
        // to do. A new source (debug builds) loads it again.
        scope.launch {
            combine(trips, selectedId, tab, airports, app.destinations.revision) { items, _, tab, airports, revision ->
                val trip = app.tripsSession.selected(items)
                val airport = trip?.let { (airports as? AirportsState.Ready)?.index?.get(it.query.link.to) }
                DestinationLoad(trip, airport, withPlaces = tab == TripsTab.THINGS, revision)
            }
                .distinctUntilChanged { old, new -> old.same(new) }
                .collect { load -> load.trip?.let { app.destinations.load(it, load.airport, load.withPlaces) } }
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

    /** The window went: a pending note is saved, and the New badge and unshown messages go. */
    fun onWindowGone() {
        flushNote()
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

    /** Things to do without the fares' key (UI-40). */
    fun placesOff(): Boolean = app.destinations.placesOff()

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
        when (command.cmd) {
            "trip_select" -> trip(arg)?.let { select(it.id, SOURCE_DEBUG) }
            "trip_note" -> arg?.let { onNoteChange(it.removeSurrounding("\"")) }
            "trip_refresh" -> onRefresh(force = arg == FORCE)
            "trip_delete" -> trip(arg)?.let { delete(it.id) }
            "trip_undo" -> onUndo()
            "trip_book" -> onBook(app.containers.context())
            "trip_tab" -> TripsTab.entries.firstOrNull { it.code == arg }?.let(::onTab)
            "places_filter" -> PlaceFilter.of(arg)?.let(::onFilter)
            // `place_open N` opens the trip's Nth place, in the API's order as All shows them.
            "place_open" -> arg?.toIntOrNull()?.let(::placeAt)?.let { onOpenPlace(app.containers.context(), it) }
        }
    }

    /** The selected trip's place [n], 1-based, or null. */
    private fun placeAt(n: Int): Place? = selected()?.let { destinations.value[destinationKey(it)]?.places?.getOrNull(n - 1) }

    private companion object {
        const val SOURCE_TAP = "tap"
        const val SOURCE_DEBUG = "debug"
        const val FORCE = "force"
    }
}

/** A destination load: the trip that shows, its To airport once the airports load, the places or not, the source. */
private data class DestinationLoad(val trip: SavedTrip?, val airport: Airport?, val withPlaces: Boolean, val revision: Int) {
    /** The same trip, airport known or not, places or not, and source: nothing new to load. */
    fun same(other: DestinationLoad): Boolean =
        trip?.id == other.trip?.id && (airport == null) == (other.airport == null) && withPlaces == other.withPlaces &&
            revision == other.revision
}
