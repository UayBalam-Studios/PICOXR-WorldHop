package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.ShelfConfig
import com.uaybalam.globehop.core.globe.FocusReason
import com.uaybalam.globehop.core.globe.GlobeAction
import com.uaybalam.globehop.core.landmarks.LandmarkShelf
import com.uaybalam.globehop.core.landmarks.PreviewSelection
import com.uaybalam.globehop.core.landmarks.ShelfCard
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.landmarks.ShelfRegion
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.core.trip.SelectSource
import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import com.uaybalam.globehop.platform.ContainerController
import com.uaybalam.globehop.platform.DebugCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The landmark shelf's state (D43), app-scoped so it outlives its windows: the region and the search the grid shows and
 * its scroll position, which Back restores, and what the preview shows ([preview]). A card's pinch opens the preview in
 * the shelf's place and turns the globe to its airport (`globe_focus reason=landmark`), as "Fly into" does; Back opens
 * the shelf again as it was. Set as destination makes that airport the trip's To (board 24). Logs `shelf_region value
 * count`, `shelf_search chars count` (never the text), `landmark_previewed city id airport source`, `preview_airport
 * city iata` and `landmark_destination city iata`. Main thread.
 */
class ShelfSession(
    private val shelf: StateFlow<ShelfCatalog?>,
    private val loaded: StateFlow<Boolean>,
    private val containers: ContainerController,
    private val globe: GlobeSession,
    private val airports: StateFlow<AirportsState>,
    private val trips: TripRepository,
    private val clock: Clock,
    private val debugCommands: SharedFlow<DebugCommand>,
    private val scope: CoroutineScope,
) {
    private val _region = MutableStateFlow<ShelfRegion?>(null)

    /** The filter's region; null is All. */
    val region: StateFlow<ShelfRegion?> = _region.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _searching = MutableStateFlow(false)

    /** The header's search field is open. */
    val searching: StateFlow<Boolean> = _searching.asStateFlow()

    private val _preview = MutableStateFlow<PreviewSelection?>(null)

    /** The preview's landmark and airport; null while nothing is previewed. */
    val preview: StateFlow<PreviewSelection?> = _preview.asStateFlow()

    private val _fromPicks = MutableStateFlow(false)

    /**
     * The preview was opened from Chupi's picks (D56): its card shows Chupi's dates and Set up this trip, and its Back
     * returns to the picks ([backToPicks]) rather than the shelf.
     */
    val fromPicks: StateFlow<Boolean> = _fromPicks.asStateFlow()

    /** What the preview's Back does after Chupi's picks opened it: the finder reopens them (D56). */
    var backToPicks: (() -> Unit)? = null

    private val _scrollRequests = MutableSharedFlow<Int>(extraBufferCapacity = 1)

    /** DBG `shelf_scroll <n>`: the grid scrolls to that card (0-based here). */
    val scrollRequests: SharedFlow<Int> = _scrollRequests.asSharedFlow()

    /** The grid's position while its window is away, so Back finds it. */
    var scrollIndex = 0
    var scrollOffset = 0

    private var restoreNext = false
    private var searchLog: Job? = null

    fun start() {
        scope.launch { debugCommands.collect(::onDebugCommand) }
    }

    /**
     * The start screen (board 21): once the landmark files are read, and if the shelf has cities, it opens beside the
     * globe, unless something holds the right side already (ContainerController). The globe calls it once per window,
     * unless the first-flight tour's welcome shows instead (D44), whose Skip calls it with [reason] tour.
     */
    suspend fun openAtLaunch(reason: String = REASON_LAUNCH) {
        loaded.first { it }
        if (shelf.value?.cities.isNullOrEmpty()) return
        delay(ShelfConfig.LAUNCH_DELAY_MS)
        containers.openShelfAtLaunch(reason)
    }

    /**
     * The shelf's window is composing: after Back it shows the region, the search and the place it had; else All, from
     * the top. Returns where its grid starts.
     */
    fun beginShow(): ShelfStart {
        if (!restoreNext) {
            _region.value = null
            _query.value = ""
            _searching.value = false
            scrollIndex = 0
            scrollOffset = 0
        }
        restoreNext = false
        return ShelfStart(scrollIndex, scrollOffset)
    }

    /** The region filter (null is All). */
    fun setRegion(region: ShelfRegion?) {
        _region.value = region
        val catalog = shelf.value ?: return
        GhLog.evt("shelf_region", "value" to (region?.code ?: ALL), "count" to LandmarkShelf.cards(catalog, region, "").size)
    }

    /** The header's search button, or its close: closing clears the search. */
    fun setSearching(on: Boolean) {
        _searching.value = on
        if (!on) setQuery("")
    }

    fun setQuery(text: String) {
        if (_query.value == text) return
        _query.value = text
        searchLog?.cancel()
        searchLog =
            scope.launch {
                delay(ShelfConfig.SEARCH_LOG_DELAY_MS)
                val catalog = shelf.value ?: return@launch
                GhLog.evt("shelf_search", "chars" to text.length, "count" to LandmarkShelf.cards(catalog, _region.value, text).size)
            }
    }

    /** The grid's cards for the region and the search. */
    fun cards(catalog: ShelfCatalog): List<ShelfCard> = LandmarkShelf.cards(catalog, _region.value, _query.value)

    /** A card's pinch (board 22): its landmark opens in the preview, flying into its city's first airport. */
    fun onCard(card: ShelfCard, source: String = SOURCE_CARD) {
        _fromPicks.value = false
        show(PreviewSelection.of(card), source)
        containers.openPreview(REASON_CARD)
    }

    /**
     * Chupi's "Tell me about" a landmark city (D56): its first landmark in the preview, flying into [iata] (the guide's
     * airport, one of the city's), in the picks window's place.
     */
    fun previewFromPicks(cityId: String, iata: String) {
        val city = shelf.value?.city(cityId) ?: return
        _fromPicks.value = true
        show(PreviewSelection(city.id, city.lead.id, iata), SOURCE_CHUPI)
        containers.openPreview(REASON_PICKS)
    }

    /** "More in Los Angeles" (board 23): another of the city's landmarks in the preview. */
    fun selectLandmark(id: String, source: String = SOURCE_MORE) {
        val catalog = shelf.value ?: return
        val next = _preview.value?.withLandmark(id, catalog) ?: return
        if (next != _preview.value) show(next, source)
    }

    /** "Fly into" (board 23): another of the city's airports. */
    fun selectAirport(iata: String) {
        val catalog = shelf.value ?: return
        val current = _preview.value ?: return
        val next = current.withAirport(iata, catalog) ?: return
        if (next == current) return
        _preview.value = next
        GhLog.evt("preview_airport", "city" to next.cityId, "iata" to iata)
        flyTo(iata)
    }

    /**
     * Set as destination (board 24): the preview's airport becomes the trip's To. With From empty, From becomes the
     * active field by itself, so the next pinch on the globe fills it; with From set, the new route's own fly-to runs.
     */
    fun setDestination() {
        val selection = _preview.value ?: return
        trips.dispatch(TripAction.SelectAirport(selection.airport, Field.TO, SelectSource.LANDMARK))
        GhLog.evt("landmark_destination", "city" to selection.cityId, "iata" to selection.airport)
    }

    /**
     * Back (board 22): the preview closes and the shelf opens again where it was; opened from Chupi's picks, the picks
     * open again instead (D56).
     */
    fun back() {
        if (_fromPicks.value) {
            _fromPicks.value = false
            containers.closePreview(REASON_BACK)
            backToPicks?.invoke()
            return
        }
        restoreNext = true
        containers.closePreview(REASON_BACK)
        containers.openShelf(REASON_BACK)
    }

    /** The preview's window went: nothing is previewed, unless it's about to open again (a pinch while it closed). */
    fun onPreviewGone() {
        if (!containers.previewWanted()) {
            _preview.value = null
            _fromPicks.value = false
        }
    }

    private fun show(selection: PreviewSelection, source: String) {
        val airportChanged = _preview.value?.airport != selection.airport
        _preview.value = selection
        GhLog.evt(
            "landmark_previewed",
            "city" to selection.cityId,
            "id" to selection.landmarkId,
            "airport" to selection.airport,
            "source" to source,
        )
        if (airportChanged) flyTo(selection.airport)
    }

    /** The globe turns to [iata] (`globe_focus reason=landmark`), where the ring shows it. */
    private fun flyTo(iata: String) {
        val airport = (airports.value as? AirportsState.Ready)?.index?.get(iata) ?: return
        globe.dispatch(GlobeAction.FlyTo(airport.latLon, FocusReason.LANDMARK, clock.uptimeMs()))
    }

    /** DBG `shelf open|close|toggle`, `shelf_region`, `shelf_search`, `shelf_scroll`, `shelf_card` and the preview's `preview_landmark`, `preview_airport` and `preview_back`. */
    private fun onDebugCommand(command: DebugCommand) {
        val arg = command.arg?.trim().orEmpty()
        when (command.cmd) {
            "shelf" ->
                when (arg) {
                    "open" -> containers.openShelf(REASON_DEBUG)
                    "close" -> containers.closeShelf(REASON_DEBUG)
                    "toggle" -> containers.toggleShelf()
                    else -> ignored(command)
                }
            "shelf_region" ->
                when {
                    arg == ALL -> setRegion(null)
                    ShelfRegion.of(arg) != null -> setRegion(ShelfRegion.of(arg))
                    else -> ignored(command)
                }
            "shelf_search" ->
                if (arg.isEmpty() || arg == OFF) {
                    setSearching(false)
                } else {
                    _searching.value = true
                    setQuery(arg)
                }
            "shelf_scroll" -> arg.toIntOrNull()?.takeIf { it >= 1 }?.let { _scrollRequests.tryEmit(it - 1) } ?: ignored(command)
            "shelf_card" -> {
                val catalog = shelf.value
                val card = arg.toIntOrNull()?.let { n -> catalog?.let(::cards)?.getOrNull(n - 1) }
                if (card != null) onCard(card, SOURCE_DEBUG) else ignored(command)
            }
            "preview_landmark" -> selectLandmark(arg, SOURCE_DEBUG)
            "preview_airport" -> selectAirport(arg.uppercase())
            "preview_back" -> back()
            "preview_destination" -> setDestination()
        }
    }

    private fun ignored(command: DebugCommand) = GhLog.evt("debug_cmd_ignored", "cmd" to command.cmd, "arg" to command.arg)

    private companion object {
        const val REASON_LAUNCH = "launch"
        const val ALL = "all"
        const val OFF = "off"
        const val SOURCE_CARD = "card"
        const val SOURCE_MORE = "more"
        const val SOURCE_DEBUG = "debug"
        const val SOURCE_CHUPI = "chupi"
        const val REASON_CARD = "card"
        const val REASON_PICKS = "picks"
        const val REASON_BACK = "back"
        const val REASON_DEBUG = "debug"
    }
}

/** Where the shelf's grid starts: the card at [index], scrolled [offset] px past its top. */
data class ShelfStart(val index: Int, val offset: Int)
