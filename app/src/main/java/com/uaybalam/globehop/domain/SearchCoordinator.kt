package com.uaybalam.globehop.domain

import android.content.Context
import com.uaybalam.globehop.core.links.FlightLinkBuilder
import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.core.trip.SearchDecision
import com.uaybalam.globehop.core.trip.SearchThrottle
import com.uaybalam.globehop.core.trip.TripCheck
import com.uaybalam.globehop.core.trip.TripRules
import com.uaybalam.globehop.data.links.LinkOpener
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Search flights (FR-04 → FR-06 → FR-07): checks the trip rules, ignores a repeat within SEARCH_REPEAT_MS, builds
 * the Settings provider's link (Google Flights when that one is turned off) and hands it to the browser, then
 * records the search in the recents (FR-19). When no app takes the link, [failedUrl] holds it for the UI-06 dialog.
 * [opener] is read at each search, so debug builds can swap in the fake. Main thread.
 */
class SearchCoordinator(
    private val trip: TripRepository,
    private val recents: RecentsRepository,
    private val settings: StateFlow<AppSettings>,
    private val clock: Clock,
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
                GhLog.evt(
                    "search_started",
                    "provider" to provider,
                    "from" to query.from,
                    "to" to query.to,
                    "type" to query.tripType,
                    "pax" to query.passengers,
                    "dep" to query.departure,
                    "ret" to query.returnDate,
                )
                val url = FlightLinkBuilder.build(provider, query)
                GhLog.evt("link_built", "provider" to provider, "host" to FlightLinkBuilder.host(url), "chars" to url.length)
                recents.record(query, provider)
                val result = opener().open(context, url)
                GhLog.evt("link_opened", "provider" to provider, "ok" to result.ok, "handler" to result.handler, "reason" to result.reason)
                if (!result.ok) _failedUrl.value = url
            }
        }
    }

    fun dismissFailure() {
        _failedUrl.value = null
    }
}
