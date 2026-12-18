package com.uaybalam.worldhop.domain

import android.content.Context
import com.uaybalam.worldhop.core.config.ApiKeyConfig
import com.uaybalam.worldhop.core.config.SavedTripsConfig
import com.uaybalam.worldhop.core.destination.Place
import com.uaybalam.worldhop.core.fares.FareQuery
import com.uaybalam.worldhop.core.keys.ApiKind
import com.uaybalam.worldhop.core.links.FlightLinkBuilder
import com.uaybalam.worldhop.core.links.FlightProvider
import com.uaybalam.worldhop.core.links.GoogleFlightsItinerary
import com.uaybalam.worldhop.core.links.GoogleMapsPlace
import com.uaybalam.worldhop.core.links.LinkQuery
import com.uaybalam.worldhop.core.saved.PriceCheck
import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.core.saved.SavedTrips
import com.uaybalam.worldhop.core.settings.AppSettings
import com.uaybalam.worldhop.core.trip.SearchDecision
import com.uaybalam.worldhop.core.trip.SearchThrottle
import com.uaybalam.worldhop.core.trip.TripCheck
import com.uaybalam.worldhop.core.trip.TripDraft
import com.uaybalam.worldhop.core.trip.TripRules
import com.uaybalam.worldhop.data.fares.FareResponse
import com.uaybalam.worldhop.data.links.LinkOpener
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.Clock
import com.uaybalam.worldhop.platform.ContainerController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Search flights (FR-04 → FR-06 → FR-07): checks the trip rules, ignores a repeat within SEARCH_REPEAT_MS and records
 * the search in the recents (FR-19). With fares on (D28) it searches them and opens the fares window, whose flights
 * open on Google Flights ([openFare]). Without a key it builds the Settings provider's link (Google Flights when that
 * one is turned off) and hands it to the browser, as the fares window's fallback does ([openInBrowser]). A fare row
 * can be saved as a trip, which the Trips window then shows in the fares window's place (D30); a saved trip's price
 * can be checked again and its flight booked. When no app takes a link, [failedUrl] holds it for the UI-06 dialog.
 * [opener] is read at each use, so debug builds can swap in the fake. Main thread.
 */
class SearchCoordinator(
    private val trip: TripRepository,
    private val recents: RecentsRepository,
    private val settings: StateFlow<AppSettings>,
    private val clock: Clock,
    private val fares: FareRepository,
    private val containers: ContainerController,
    private val savedTrips: SavedTripsRepository,
    private val tripsSession: TripsSession,
    private val scope: CoroutineScope,
    private val opener: () -> LinkOpener,
    /** Live services (D57): off, Search is Save plan and nothing asks for fares. */
    private val live: () -> Boolean = { true },
    private val locale: () -> Locale = Locale::getDefault,
) {
    private val throttle = SearchThrottle()

    private val _failedUrl = MutableStateFlow<String?>(null)
    val failedUrl: StateFlow<String?> = _failedUrl.asStateFlow()

    private val _saveRefused = MutableSharedFlow<Int>(extraBufferCapacity = 1)

    /** Save was refused because this many trips are saved (FR-32); the fares window says so. */
    val saveRefused: SharedFlow<Int> = _saveRefused

    private val _started = MutableSharedFlow<String>(extraBufferCapacity = 1)

    /**
     * Each started search's mode, `fares` or `browser`, once its fares are asked for or its link is opened: the
     * first-flight tour's last card follows it (D44).
     */
    val started: SharedFlow<String> = _started

    private val _saved = MutableSharedFlow<String>(extraBufferCapacity = 1)

    /**
     * The trip a fare's Save added, or the saved trip it already was, just before Trips opens on it: the walk-through's
     * last card follows it (D51).
     */
    val saved: SharedFlow<String> = _saved

    fun check(): TripCheck = TripRules.check(trip.state.value, clock.today())

    /** The dock's Search, or offline (D57) its Save plan; [planSource] is who asked (`dock` or `chupi`). */
    fun search(context: Context, planSource: String = PLAN_DOCK) {
        val draft = trip.state.value
        val check = TripRules.check(draft, clock.today())
        when (throttle.decide(clock.elapsedRealtimeMs(), ready = check == TripCheck.Ready)) {
            SearchDecision.BLOCKED -> GhLog.evt("search_blocked", "reason" to (check as TripCheck.Blocked).reason)
            SearchDecision.IGNORE -> GhLog.evt("search_ignored", "reason" to "repeat")
            SearchDecision.START -> if (!live()) savePlan(context, draft, planSource) else {
                val query = LinkQuery.of(draft)
                val provider = settings.value.effectiveProvider()
                val faresOn = fares.source != null
                GhLog.evt(
                    "search_started",
                    "mode" to if (faresOn) MODE_FARES else MODE_BROWSER,
                    "provider" to provider,
                    "from" to query.from,
                    "to" to query.to,
                    "type" to query.tripType,
                    "pax" to query.passengers,
                    "dep" to query.departure,
                    "ret" to query.returnDate,
                )
                recents.record(query, provider)
                if (faresOn) {
                    fares.search(draft)
                    containers.openFares(reason = REASON_SEARCH, context = context)
                } else {
                    browse(context, query, provider)
                }
                _started.tryEmit(if (faresOn) MODE_FARES else MODE_BROWSER)
            }
        }
    }

    /**
     * Offline mode's Save plan (D57; boards 52 and 53): [draft]'s trip saved as a plan, with no fare search. It goes in
     * the recent searches, Trips opens on it marked New, and "Plan saved to your trips" offers Undo. The same trip's plan
     * again is selected with "Already in your trips"; a full list says so in Trips.
     */
    private fun savePlan(context: Context, draft: TripDraft, source: String) {
        val query = FareQuery.of(draft, locale())
        recents.record(query.link, settings.value.effectiveProvider())
        scope.launch {
            when (val result = savedTrips.savePlan(query)) {
                is SavedTrips.AddResult.Added -> {
                    val saved = result.items.first()
                    val link = saved.query.link
                    GhLog.evt(
                        "saved_plan_added",
                        "id" to saved.id,
                        "from" to link.from,
                        "to" to link.to,
                        "dep" to link.departure,
                        "ret" to link.returnDate,
                        "pax" to link.passengers,
                        "source" to source,
                    )
                    tripsSession.select(saved.id, SOURCE_SAVE, isNew = true)
                    tripsSession.post(TripsMessage.PlanSaved(saved.id))
                    _saved.tryEmit(saved.id)
                    showTrips(context, REASON_SAVE)
                }
                is SavedTrips.AddResult.Duplicate -> {
                    GhLog.evt("saved_plan_duplicate", "id" to result.existingId, "source" to source)
                    tripsSession.select(result.existingId, SOURCE_SAVED)
                    tripsSession.post(TripsMessage.AlreadySaved)
                    _saved.tryEmit(result.existingId)
                    showTrips(context, REASON_SAVED)
                }
                SavedTrips.AddResult.Full -> {
                    GhLog.evt("saved_trip_refused", "reason" to "max")
                    tripsSession.post(TripsMessage.Full(SavedTripsConfig.MAX_SAVED_TRIPS))
                    showTrips(context, REASON_FULL)
                }
            }
        }
    }

    /** The fares window's way out (D28): the trip on the Settings provider's site, as Search does without fares. */
    fun openInBrowser(context: Context) {
        val draft = trip.state.value
        if (TripRules.check(draft, clock.today()) != TripCheck.Ready) return
        browse(context, LinkQuery.of(draft), settings.value.effectiveProvider())
    }

    /**
     * Fare row [index], 0-based (D28): that itinerary on Google Flights, which shows a round trip's outbound with its
     * return flights and a one-way trip's booking page; else the trip's Google Flights search.
     */
    fun openFare(context: Context, index: Int) {
        val ready = fares.state.value as? FareState.Ready ?: return
        val option = ready.result.options.getOrNull(index) ?: return
        val itinerary = GoogleFlightsItinerary.itinerary(ready.query, option)
        val url = itinerary ?: FlightLinkBuilder.build(FlightProvider.GOOGLE_FLIGHTS, ready.query.link)
        val result = opener().open(context, url)
        GhLog.evt(
            "fare_opened",
            "index" to index + 1,
            "link" to if (itinerary != null) LINK_FLIGHT else LINK_SEARCH,
            "ok" to result.ok,
            "handler" to result.handler,
            "reason" to result.reason,
        )
        if (!result.ok) _failedUrl.value = url
    }

    /**
     * Save on fare row [index], 0-based (FR-32, D30): the row becomes a saved trip, and the Trips window takes the fares
     * window's place with it selected and marked New. A flight saved already is selected instead, with "Already in your
     * trips"; when the list is full the fares window stays and says so ([saveRefused]).
     */
    fun saveFare(context: Context, index: Int) {
        val ready = fares.state.value as? FareState.Ready ?: return
        val option = ready.result.options.getOrNull(index) ?: return
        scope.launch {
            when (val result = savedTrips.save(ready.query, option, ready.result.destination)) {
                is SavedTrips.AddResult.Added -> {
                    val saved = result.items.first()
                    val link = saved.query.link
                    GhLog.evt(
                        "saved_trip_added",
                        "id" to saved.id,
                        "from" to link.from,
                        "to" to link.to,
                        "dep" to link.departure,
                        "ret" to link.returnDate,
                        "pax" to link.passengers,
                        "price" to option.price,
                        "currency" to saved.query.currency,
                        "flights" to option.flightNumbers.joinToString(","),
                    )
                    tripsSession.select(saved.id, SOURCE_SAVE, isNew = true)
                    _saved.tryEmit(saved.id)
                    showTrips(context, REASON_SAVE)
                }
                is SavedTrips.AddResult.Duplicate -> {
                    GhLog.evt("saved_trip_duplicate", "id" to result.existingId)
                    tripsSession.select(result.existingId, SOURCE_SAVED)
                    tripsSession.post(TripsMessage.AlreadySaved)
                    _saved.tryEmit(result.existingId)
                    showTrips(context, REASON_SAVED)
                }
                SavedTrips.AddResult.Full -> {
                    GhLog.evt("saved_trip_refused", "reason" to "max")
                    _saveRefused.tryEmit(SavedTripsConfig.MAX_SAVED_TRIPS)
                }
            }
        }
    }

    /** A saved row's filled bookmark (UI-31): its trip in the Trips window, in the fares window's place. */
    fun openSaved(context: Context, id: String) {
        tripsSession.select(id, SOURCE_SAVED)
        showTrips(context, REASON_ROW)
    }

    /** Refresh price needs the fares on, Live services (D57), a saved flight (not a plan) and dates that haven't passed (FR-38). */
    fun canCheck(saved: SavedTrip): Boolean = fares.source != null && live() && !saved.isPlan && !datesPassed(saved)

    fun datesPassed(saved: SavedTrip): Boolean = saved.query.link.departure < clock.today()

    /**
     * Refresh price on saved trip [id] (FR-38): its search again through FareRepository's cache and source, unless
     * [force] skips the cache, so a check within CACHE_TTL_MS costs nothing. The flight is the option FR-31 calls the
     * same flight. The check goes on the trip, and the Trips window says what it found.
     */
    fun checkSaved(id: String, force: Boolean = false) {
        val saved = savedTrips.find(id) ?: return
        if (!canCheck(saved)) return
        val fare = saved.fare ?: return
        scope.launch {
            val startMs = clock.uptimeMs()
            val lookup = fares.lookup(saved.query, force) ?: return@launch
            val ms = clock.uptimeMs() - startMs
            val currency = saved.query.currency
            when (val response = lookup.response) {
                is FareResponse.Ok -> {
                    val price = response.result.options.firstOrNull { SavedTrips.sameFare(it, fare) }?.price
                    val cheapest = response.result.cheapest
                    savedTrips.recordCheck(id, PriceCheck(clock.nowEpochMs(), listed = price != null, cheapest = cheapest), price)
                    GhLog.evt(
                        "saved_trip_checked",
                        "id" to id,
                        "ms" to ms,
                        "listed" to (price != null),
                        "price" to price,
                        "cheapest" to cheapest,
                        "cached" to lookup.cached,
                    )
                    val message = if (price != null) TripsMessage.PriceChecked(price, currency) else TripsMessage.NotListed(cheapest, currency)
                    tellTrips(message)
                }
                is FareResponse.Failed -> {
                    GhLog.evt("saved_trip_check_failed", "id" to id, "reason" to response.failure.code)
                    tellTrips(TripsMessage.CheckFailed)
                }
            }
        }
    }

    /**
     * Book (FR-39): the saved flight on Google Flights, as its fare row opens it (a round trip's return flights, a
     * one-way trip's booking page), else the trip's Google Flights search, which is what a plan (D57) opens. Disabled
     * once the dates have passed.
     */
    fun bookSaved(context: Context, saved: SavedTrip) {
        if (datesPassed(saved)) return
        val itinerary = saved.fare?.let { GoogleFlightsItinerary.itinerary(saved.query, it) }
        val url = itinerary ?: FlightLinkBuilder.build(FlightProvider.GOOGLE_FLIGHTS, saved.query.link)
        val result = opener().open(context, url)
        GhLog.evt(
            "saved_trip_booked",
            "id" to saved.id,
            "link" to if (itinerary != null) LINK_FLIGHT else LINK_SEARCH,
            "ok" to result.ok,
            "handler" to result.handler,
            "reason" to result.reason,
        )
        if (!result.ok) _failedUrl.value = url
    }

    /**
     * Settings' Get a key (D60): [kind]'s key page in the browser, a link out that works offline too. When no app takes
     * it, the bar's dialog offers to copy it, as for Book.
     */
    fun openKeyPage(context: Context, kind: ApiKind) {
        val url =
            when (kind) {
                ApiKind.SERPAPI -> ApiKeyConfig.SERPAPI_KEY_PAGE
                ApiKind.ANTHROPIC -> ApiKeyConfig.ANTHROPIC_KEY_PAGE
            }
        val result = opener().open(context, url)
        GhLog.evt("key_page_opened", "kind" to kind.code, "ok" to result.ok, "handler" to result.handler, "reason" to result.reason)
        if (!result.ok) _failedUrl.value = url
    }

    /**
     * A Things to do card (D36): the place on Google Maps in the browser, by its place id when it has one. [index] is
     * its 1-based place in [iata]'s list. When no app takes the link, the bar's dialog offers to copy it, as for Book.
     */
    fun openPlace(context: Context, iata: String, place: Place, index: Int) {
        val url = GoogleMapsPlace.url(place)
        val result = opener().open(context, url)
        GhLog.evt(
            "place_opened",
            "iata" to iata,
            "index" to index,
            "link" to GoogleMapsPlace.kind(place).code,
            "ok" to result.ok,
            "handler" to result.handler,
            "reason" to result.reason,
        )
        if (!result.ok) _failedUrl.value = url
    }

    fun dismissFailure() {
        _failedUrl.value = null
    }

    /** The Trips window replaces the fares window (D30); the fares window closes first, with [reason]. */
    private fun showTrips(context: Context, reason: String) {
        containers.closeFares(reason)
        containers.openTrips(reason, context)
    }

    /** A check's result shows only if the Trips window still does. */
    private fun tellTrips(message: TripsMessage) {
        if (containers.tripsOpen.value) tripsSession.post(message)
    }

    private fun browse(context: Context, query: LinkQuery, provider: FlightProvider) {
        val url = FlightLinkBuilder.build(provider, query)
        GhLog.evt("link_built", "provider" to provider, "host" to FlightLinkBuilder.host(url), "chars" to url.length)
        val result = opener().open(context, url)
        GhLog.evt("link_opened", "provider" to provider, "ok" to result.ok, "handler" to result.handler, "reason" to result.reason)
        if (!result.ok) _failedUrl.value = url
    }

    companion object {
        /** `saved_plan_added source`: the dock's Save plan, or Chupi's Ready card. */
        const val PLAN_DOCK = "dock"
        const val PLAN_CHUPI = "chupi"
        private const val REASON_FULL = "full"
        private const val MODE_FARES = "fares"
        private const val MODE_BROWSER = "browser"
        private const val REASON_SEARCH = "search"
        private const val REASON_SAVE = "save"
        private const val REASON_SAVED = "saved"
        private const val REASON_ROW = "row"
        private const val SOURCE_SAVE = "save"
        private const val SOURCE_SAVED = "saved"
        private const val LINK_FLIGHT = "flight"
        private const val LINK_SEARCH = "search"
    }
}
