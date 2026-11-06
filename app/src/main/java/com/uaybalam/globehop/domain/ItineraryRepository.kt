package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.itinerary.Itinerary
import com.uaybalam.globehop.core.itinerary.ItineraryCodec
import com.uaybalam.globehop.core.itinerary.ItineraryParser
import com.uaybalam.globehop.core.itinerary.PlanFacts
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.data.itinerary.ItineraryResponse
import com.uaybalam.globehop.data.itinerary.ItinerarySource
import com.uaybalam.globehop.data.store.FileItineraryStore
import com.uaybalam.globehop.data.store.StoreRead
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException

/** Plan my trip for one trip (D38). */
sealed interface PlanState {
    /** Reading the trip's plan file. */
    data object Loading : PlanState

    /** No plan yet: board 4b's "How many days are you staying?". */
    data object Empty : PlanState

    /** Planning [days] days; [previous] is the plan Plan again replaces, shown again if this one fails or is cancelled. */
    data class Planning(val days: Int, val previous: Itinerary?) : PlanState

    /** The plan; [failure] is a Plan again that failed, at [stage], leaving this one. */
    data class Ready(val itinerary: Itinerary, val failure: PlanFailure? = null, val stage: PlanStage? = null) : PlanState

    /** The first plan for [days] days failed, at [stage]. */
    data class Failed(val days: Int, val failure: PlanFailure, val stage: PlanStage) : PlanState
}

/** The plan this state shows or keeps. */
val PlanState.itinerary: Itinerary?
    get() =
        when (this) {
            is PlanState.Ready -> itinerary
            is PlanState.Planning -> previous
            else -> null
        }

/**
 * Plan my trip (D38), app-scoped. A trip's plan is kept in `filesDir/itineraries/<tripId>.json`. [plan] waits for
 * Things to do's places (cached, fetched or failed; at most PLACES_WAIT_MS), then asks the source, reads the answer
 * with ItineraryParser and keeps it. It runs on the app's scope, so closing the Trips window or choosing another trip
 * doesn't stop it; [cancel] does. A trip's file read and its plans run one after another. The fake source's plans stay
 * in memory. Logs `plan_requested`, `plan_places`, `plan_ready`, `plan_failed`, `plan_cancelled`, `plan_loaded` and
 * `plan_pruned`. Main thread; files and requests run on Dispatchers.IO.
 */
class ItineraryRepository(
    private val store: FileItineraryStore,
    private val destinations: DestinationRepository,
    private val scope: CoroutineScope,
    private val clock: Clock,
    source: ItinerarySource?,
    private val language: () -> String,
) {
    /** Where plans come from; null turns Plan my trip off (no keys, or DBG `plan off`). */
    var source: ItinerarySource? = source
        private set

    private val _off = MutableStateFlow(source == null)
    val off: StateFlow<Boolean> = _off.asStateFlow()

    private val _states = MutableStateFlow<Map<String, PlanState>>(emptyMap())
    val states: StateFlow<Map<String, PlanState>> = _states.asStateFlow()

    private val _revision = MutableStateFlow(0)

    /** Bumped when the source changes (debug builds), so an open Plan tab reads its plan again. */
    val revision: StateFlow<Int> = _revision.asStateFlow()

    private val jobs = HashMap<String, Job>()

    /** Reads [trip]'s plan file once; a plan in memory wins. */
    fun load(trip: SavedTrip) {
        val source = source ?: return
        val id = trip.id
        if (id in _states.value) return
        // The fake's plans are never mixed with stored ones.
        if (!source.saved) return publish(id, PlanState.Empty)
        publish(id, PlanState.Loading)
        val before = jobs[id]
        jobs[id] =
            scope.launch {
                before?.join()
                val state =
                    when (val read = withContext(Dispatchers.IO) { store.load(id, clock.nowEpochMs()) }) {
                        is StoreRead.Ok -> {
                            GhLog.evt("plan_loaded", "trip" to id, "days" to read.value.days.size, "stops" to read.value.stopCount)
                            PlanState.Ready(read.value)
                        }
                        is StoreRead.Corrupt -> {
                            GhLog.evt("store_corrupt", "file" to fileName(id), "renamed" to read.renamedTo, "reason" to read.reason)
                            PlanState.Empty
                        }
                        StoreRead.Absent -> PlanState.Empty
                    }
                if (_states.value[id] == PlanState.Loading) publish(id, state)
            }
    }

    /**
     * Plans [days] days of [trip] (Plan my trip, Plan again, Try again). [from] and [to] are its airports, or null when
     * the data lacks them; without [to] there are no places. A trip already planning is left alone.
     */
    fun plan(trip: SavedTrip, from: Airport?, to: Airport?, days: Int) {
        val source = source ?: return
        val id = trip.id
        val current = _states.value[id]
        if (current is PlanState.Planning) return
        if (current != null && current != PlanState.Loading) publish(id, PlanState.Planning(days, current.itinerary))
        val before = jobs[id]
        jobs[id] =
            scope.launch {
                before?.join()
                // After the file read, its plan is the one this replaces.
                val previous = _states.value[id]?.itinerary
                publish(id, PlanState.Planning(days, previous))
                run(trip, from, to, days, previous, source)
            }
    }

    /** Cancel: [tripId]'s plan stops, and its previous plan, if any, shows again. */
    fun cancel(tripId: String) {
        val planning = _states.value[tripId] as? PlanState.Planning ?: return
        jobs[tripId]?.cancel()
        publish(tripId, planning.previous?.let { PlanState.Ready(it) } ?: PlanState.Empty)
        GhLog.evt("plan_cancelled", "trip" to tripId)
    }

    /** After a clean saved-trips read: the plans of trips no longer saved go. */
    suspend fun prune(keep: Set<String>) {
        val count = withContext(Dispatchers.IO) { store.prune(keep) }
        if (count > 0) GhLog.evt("plan_pruned", "count" to count)
    }

    /** Debug builds: [source] from now on (null turns Plan my trip off), with nothing kept in memory. */
    fun use(source: ItinerarySource?) {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        this.source = source
        _off.value = source == null
        _states.value = emptyMap()
        _revision.value += 1
    }

    /** Debug builds (DBG `plan_clear`): [tripId]'s plan goes, from memory and from disk, back to the ask card. */
    fun clear(tripId: String) {
        jobs.remove(tripId)?.cancel()
        publish(tripId, PlanState.Empty)
        scope.launch { withContext(NonCancellable + Dispatchers.IO) { store.delete(tripId) } }
        GhLog.evt("plan_cleared", "trip" to tripId)
    }

    private suspend fun run(trip: SavedTrip, from: Airport?, to: Airport?, days: Int, previous: Itinerary?, source: ItinerarySource) {
        val startMs = clock.uptimeMs()
        val facts = PlanFacts.of(trip, from, to, places(trip, to), days, language())
        GhLog.evt("plan_requested", "trip" to trip.id, "iata" to facts.airport, "days" to facts.days, "places" to facts.places.size)
        when (val response = source.plan(facts)) {
            is ItineraryResponse.Ok -> {
                val itinerary =
                    try {
                        ItineraryParser.parse(response.text, facts, response.model, response.promptVersion, clock.nowEpochMs())
                    } catch (e: IllegalArgumentException) {
                        return fail(trip.id, days, previous, PlanFailure.PARSE, PlanStage.PARSE, e.message, startMs)
                    }
                // Shown before it's written, so a Cancel from here on has nothing to stop.
                publish(trip.id, PlanState.Ready(itinerary))
                GhLog.evt(
                    "plan_ready",
                    "trip" to trip.id,
                    "days" to itinerary.days.size,
                    "stops" to itinerary.stopCount,
                    "model" to itinerary.model,
                    "ms" to clock.uptimeMs() - startMs,
                    "tokens_in" to response.inputTokens,
                    "tokens_out" to response.outputTokens,
                    "source" to source.name,
                )
                if (source.saved) save(itinerary)
            }
            is ItineraryResponse.Failed -> fail(trip.id, days, previous, response.failure, response.stage, response.detail, startMs)
        }
    }

    /** Things to do's places for [trip]: those kept, or a load's answer, waited for at most PLACES_WAIT_MS. */
    private suspend fun places(trip: SavedTrip, to: Airport?): List<Place> {
        val key = destinations.key(trip)
        if (to == null || destinations.placesOff()) return destinations.states.value[key]?.places.orEmpty()
        val startMs = clock.uptimeMs()
        val job = destinations.load(trip, to, withPlaces = true)
        val answered = withTimeoutOrNull(ItineraryConfig.PLACES_WAIT_MS) { job.join() } != null
        val places = destinations.states.value[key]?.places.orEmpty()
        GhLog.evt("plan_places", "count" to places.size, "ms" to clock.uptimeMs() - startMs, "timed_out" to !answered)
        return places
    }

    private fun fail(tripId: String, days: Int, previous: Itinerary?, failure: PlanFailure, stage: PlanStage, detail: String?, startMs: Long) {
        publish(tripId, previous?.let { PlanState.Ready(it, failure, stage) } ?: PlanState.Failed(days, failure, stage))
        GhLog.evt(
            "plan_failed",
            "trip" to tripId,
            "stage" to stage.code,
            "reason" to failure.code,
            "detail" to detail,
            "ms" to clock.uptimeMs() - startMs,
        )
    }

    private fun save(itinerary: Itinerary) {
        scope.launch {
            try {
                withContext(NonCancellable + Dispatchers.IO) { store.save(itinerary) }
            } catch (e: IOException) {
                GhLog.evt("store_write_failed", "file" to fileName(itinerary.tripId), "reason" to e.javaClass.simpleName)
            }
        }
    }

    private fun publish(tripId: String, state: PlanState) {
        _states.value = _states.value + (tripId to state)
    }

    private fun fileName(tripId: String): String = ItineraryConfig.ITINERARY_DIR + "/" + (ItineraryCodec.fileName(tripId) ?: tripId)
}
