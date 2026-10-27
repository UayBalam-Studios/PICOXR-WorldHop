package com.uaybalam.globehop.domain

import android.content.Context
import com.uaybalam.globehop.core.links.FlightLinkBuilder
import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.links.GoogleFlightsItinerary
import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.core.trip.SearchDecision
import com.uaybalam.globehop.core.trip.SearchThrottle
import com.uaybalam.globehop.core.trip.TripCheck
import com.uaybalam.globehop.core.trip.TripRules
import com.uaybalam.globehop.data.links.LinkOpener
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import com.uaybalam.globehop.platform.ContainerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Search flights (FR-04 → FR-06 → FR-07): checks the trip rules, ignores a repeat within SEARCH_REPEAT_MS and records
 * the search in the recents (FR-19). With fares on (D28) it searches them and opens the fares window, whose flights
 * open on Google Flights ([openFare]). Without a key it builds the Settings provider's link (Google Flights when that
 * one is turned off) and hands it to the browser, as the fares window's fallback does ([openInBrowser]). When no app
 * takes a link, [failedUrl] holds it for the UI-06 dialog. [opener] is read at each search, so debug builds can swap
 * in the fake. Main thread.
 */
class SearchCoordinator(
    private val trip: TripRepository,
    private val recents: RecentsRepository,
    private val settings: StateFlow<AppSettings>,
    private val clock: Clock,
    private val fares: FareRepository,
    private val containers: ContainerController,
    private val opener: () -> LinkOpener,
) {
    private val throttle = SearchThrottle()

    private val _failedUrl = MutableStateFlow<String?>(null)
    val failedUrl: StateFlow<String?> = _failedUrl.asStateFlow()

    fun check(): TripCheck = TripRules.check(trip.state.value, clock.today())

    fun search(context: Context) {
        val draft = trip.state.value
        val check = TripRules.check(draft, clock.today())
        when (throttle.decide(clock.elapsedRealtimeMs(), ready = check == TripCheck.Ready)) {
            SearchDecision.BLOCKED -> GhLog.evt("search_blocked", "reason" to (check as TripCheck.Blocked).reason)
            SearchDecision.IGNORE -> GhLog.evt("search_ignored", "reason" to "repeat")
            SearchDecision.START -> {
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

    fun dismissFailure() {
        _failedUrl.value = null
    }

    private fun browse(context: Context, query: LinkQuery, provider: FlightProvider) {
        val url = FlightLinkBuilder.build(provider, query)
        GhLog.evt("link_built", "provider" to provider, "host" to FlightLinkBuilder.host(url), "chars" to url.length)
        val result = opener().open(context, url)
        GhLog.evt("link_opened", "provider" to provider, "ok" to result.ok, "handler" to result.handler, "reason" to result.reason)
        if (!result.ok) _failedUrl.value = url
    }

    private companion object {
        const val MODE_FARES = "fares"
        const val MODE_BROWSER = "browser"
        const val REASON_SEARCH = "search"
        const val LINK_FLIGHT = "flight"
        const val LINK_SEARCH = "search"
    }
}
