package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.config.FareConfig
import com.uaybalam.globehop.core.fares.FareCache
import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.FareResult
import com.uaybalam.globehop.core.trip.TripCheck
import com.uaybalam.globehop.core.trip.TripRules
import com.uaybalam.globehop.data.fares.FareFailure
import com.uaybalam.globehop.data.fares.FareResponse
import com.uaybalam.globehop.data.fares.FareSource
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/** What SearchWindow and the globe show of the fares (D27). */
sealed interface FareState {
    /** No source (no key): nothing about fares shows. */
    data object Off : FareState

    /** The trip isn't ready, so there's nothing to price. */
    data object Idle : FareState

    data class Loading(val query: FareQuery) : FareState

    data class Ready(val query: FareQuery, val result: FareResult, val cached: Boolean) : FareState

    data class Failed(val query: FareQuery, val failure: FareFailure) : FareState
}

/**
 * Fares for the trip (D27). Once the trip passes TripRules and stays the same for FETCH_DEBOUNCE_MS, its query is
 * served from the cache (CACHE_TTL_MS) or searched in [source] off the main thread; a trip change drops the search in
 * flight. Without a source (no key) the fares stay [FareState.Off]. Logs `fares_requested`, `fares_ready`,
 * `fares_failed` and `fares_skipped`. Debug builds swap the source ([use]) and skip the cache ([refresh]). Main thread.
 */
class FareRepository(
    private val trip: TripRepository,
    private val clock: Clock,
    private val scope: CoroutineScope,
    source: FareSource?,
    private val locale: () -> Locale = Locale::getDefault,
) {
    private val sources = MutableStateFlow(source)
    private val refreshes = MutableStateFlow(0)
    private val cache = FareCache()
    private var servedRefresh = 0

    private val _state = MutableStateFlow<FareState>(if (source == null) FareState.Off else FareState.Idle)
    val state: StateFlow<FareState> = _state.asStateFlow()

    /** The source searches go to; null when the fares are off. */
    val source: FareSource? get() = sources.value

    fun start() {
        if (sources.value == null) GhLog.evt("fares_skipped", "reason" to "no_key")
        val queries =
            trip.state
                .map { draft -> draft.takeIf { TripRules.check(it, clock.today()) == TripCheck.Ready } }
                .map { ready -> ready?.let { FareQuery.of(it, locale()) } }
                .distinctUntilChanged()
        scope.launch {
            combine(queries, sources, refreshes, ::Triple).collectLatest { (query, source, refresh) ->
                serve(query, source, refresh)
            }
        }
    }

    /** Debug builds: searches go to [source] from now on (null turns the fares off), with an empty cache. */
    fun use(source: FareSource?) {
        cache.clear()
        sources.value = source
    }

    /** Debug builds: searches the current trip again, past the cache. */
    fun refresh() {
        refreshes.value += 1
    }

    private suspend fun serve(query: FareQuery?, source: FareSource?, refresh: Int) {
        if (source == null) {
            _state.value = FareState.Off
            return
        }
        if (query == null) {
            _state.value = FareState.Idle
            return
        }
        val forced = refresh != servedRefresh
        servedRefresh = refresh
        val cached = if (forced) null else cache.get(query.cacheKey, clock.uptimeMs())
        if (cached != null) {
            ready(query, cached, ms = 0, cached = true)
            return
        }
        _state.value = FareState.Loading(query)
        delay(FareConfig.FETCH_DEBOUNCE_MS)
        val trip = query.link
        GhLog.evt(
            "fares_requested",
            "from" to trip.from,
            "to" to trip.to,
            "dep" to trip.departure,
            "ret" to trip.returnDate,
            "pax" to trip.passengers,
            "type" to trip.tripType,
            "currency" to query.currency,
        )
        val startMs = clock.uptimeMs()
        val response = withContext(Dispatchers.IO) { source.fetch(query) }
        val ms = clock.uptimeMs() - startMs
        when (response) {
            is FareResponse.Ok -> {
                cache.put(query.cacheKey, response.result, clock.uptimeMs())
                ready(query, response.result, ms, cached = false)
            }
            is FareResponse.Failed -> {
                _state.value = FareState.Failed(query, response.failure)
                GhLog.evt("fares_failed", "reason" to response.failure.code, "detail" to response.detail, "ms" to ms)
            }
        }
    }

    private fun ready(query: FareQuery, result: FareResult, ms: Long, cached: Boolean) {
        _state.value = FareState.Ready(query, result, cached)
        GhLog.evt(
            "fares_ready",
            "ms" to ms,
            "count" to result.options.size,
            "lowest" to result.cheapest,
            "level" to result.priceLevel?.name?.lowercase(Locale.ROOT),
            "currency" to query.currency,
            "cached" to cached,
        )
    }
}
