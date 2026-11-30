package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.itinerary.EditKind
import com.uaybalam.globehop.core.itinerary.EditResult
import com.uaybalam.globehop.core.itinerary.Itinerary
import com.uaybalam.globehop.core.itinerary.ItineraryCodec
import com.uaybalam.globehop.core.itinerary.ItineraryEdits
import com.uaybalam.globehop.core.itinerary.ItineraryParser
import com.uaybalam.globehop.core.itinerary.LastEdit
import com.uaybalam.globehop.core.itinerary.NewStop
import com.uaybalam.globehop.core.itinerary.PlanFacts
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.core.itinerary.PlanUndo
import com.uaybalam.globehop.core.itinerary.StopRef
import com.uaybalam.globehop.core.itinerary.UndoCheck
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.data.itinerary.ItineraryResponse
import com.uaybalam.globehop.data.itinerary.ItinerarySource
import com.uaybalam.globehop.data.store.FileItineraryStore
import com.uaybalam.globehop.data.store.StoreRead
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.yield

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

/** What an edit of a plan did (D39). */
sealed interface EditOutcome {
    /** Applied, as [result] says; [editId] is the edit an Undo names (moves and removals; null for an add). */
    data class Done(val result: EditResult.Done, val editId: Long?) : EditOutcome

    /** Dropped where it was: nothing changed. */
    data object Same : EditOutcome

    /** Nothing changed, for [reason] (`plan_edit_refused reason`). */
    data class Refused(val reason: String) : EditOutcome
}

/**
 * Plan my trip (D38), app-scoped. A trip's plan is kept in `filesDir/itineraries/<tripId>.json`. [plan] waits for
 * Things to do's places (cached, fetched or failed; at most PLACES_WAIT_MS), then asks the source, reads the answer
 * with ItineraryParser and keeps it. It runs on the app's scope, so closing the Trips window or choosing another trip
 * doesn't stop it; [cancel] does. A trip's file read and its plans run one after another. The fake source's plans stay
 * in memory. Logs `plan_requested`, `plan_places`, `plan_ready`, `plan_failed`, `plan_cancelled`, `plan_loaded` and
 * `plan_pruned`. Main thread; files and requests run on Dispatchers.IO.
 *
 * The human's edits (D39): [move], [remove] and [add] change the plan that shows (ItineraryEdits), only while it's the
 * one the caller saw, and save it at once. One edit can be taken back: the last move or removal, by [undo], within
 * EDIT_UNDO_WINDOW_MS and while the plan is what it left; an add, a plan or a source change ends that. Writes go one at
 * a time, each with the trip's plan as it is then, so the latest edit is the one on disk. Logs `plan_stop_moved`,
 * `plan_stop_removed`, `plan_stop_added`, `plan_edit_undone` and `plan_edit_refused`.
 */
class ItineraryRepository(
    private val store: FileItineraryStore,
    private val destinations: DestinationRepository,
    private val scope: CoroutineScope,
    private val clock: Clock,
    source: ItinerarySource?,
    private val language: () -> String,
) {
    /** Where plans come from (Claude, or offline Chupi's guide, D57); null turns Plan my trip off (DBG `plan off`). */
    var source: ItinerarySource? = source
        private set

    private val _off = MutableStateFlow(source == null)
    val off: StateFlow<Boolean> = _off.asStateFlow()

    /** Whether plans come from Chupi's guide on the headset (D57) rather than AI, for the Plan tab's wording. */
    private val _guide = MutableStateFlow(source?.guide == true)
    val guide: StateFlow<Boolean> = _guide.asStateFlow()

    private val _states = MutableStateFlow<Map<String, PlanState>>(emptyMap())
    val states: StateFlow<Map<String, PlanState>> = _states.asStateFlow()

    private val _revision = MutableStateFlow(0)

    /** Bumped when the source changes (Live services, D57, or debug builds), so an open Plan tab reads its plan again. */
    val revision: StateFlow<Int> = _revision.asStateFlow()

    private val jobs = HashMap<String, Job>()

    /** The edit Undo can take back (D39), and the next edit's id. */
    private var lastEdit: LastEdit? = null
    private var nextEditId = 1L

    /** The edit an Undo would take back, if any (debug builds' `plan_edit_state`). */
    val lastEditId: Long? get() = lastEdit?.id

    /** One write or delete of a plan file at a time: JsonFile writes every save through the same `<name>.tmp`. */
    private val writes = Mutex()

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
                            GhLog.evt(
                                "plan_loaded",
                                "trip" to id,
                                "days" to read.value.days.size,
                                "stops" to read.value.stopCount,
                                "edited" to (read.value.editedAtEpochMs != null),
                            )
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
        // The new plan replaces the edits: there's nothing to take back any more.
        if (lastEdit?.tripId == id) lastEdit = null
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

    /**
     * [source] from now on (null turns Plan my trip off), with nothing kept in memory: a plan in progress stops, and an
     * open Plan tab reads its file again ([revision]). Live services switching (D57: Claude or Chupi's guide) and debug
     * builds' DBG `plan`.
     */
    fun use(source: ItinerarySource?) {
        jobs.values.forEach { it.cancel() }
        jobs.clear()
        lastEdit = null
        this.source = source
        _off.value = source == null
        _guide.value = source?.guide == true
        _states.value = emptyMap()
        _revision.value += 1
    }

    /** Debug builds (DBG `plan_clear`): [tripId]'s plan goes, from memory and from disk, back to the ask card. */
    fun clear(tripId: String) {
        jobs.remove(tripId)?.cancel()
        if (lastEdit?.tripId == tripId) lastEdit = null
        publish(tripId, PlanState.Empty)
        // After any write still waiting, so the file can't come back.
        scope.launch { writes.withLock { withContext(NonCancellable + Dispatchers.IO) { store.delete(tripId) } } }
        GhLog.evt("plan_cleared", "trip" to tripId)
    }

    /**
     * D39: moves stop [from] of [tripId]'s plan to position [toIndex] of day [toDay] (ItineraryEdits.move), if the plan
     * that shows is still [expected]. [source] is `drag` or `debug`.
     */
    fun move(tripId: String, expected: Itinerary, from: StopRef, toDay: Int, toIndex: Int, source: String): EditOutcome =
        edit(tripId, expected, ACTION_MOVE, source, from = from) { ItineraryEdits.move(it, from, toDay, toIndex, clock.nowEpochMs()) }

    /** D39: removes stop [from] of [tripId]'s plan, if it's still [expected]. */
    fun remove(tripId: String, expected: Itinerary, from: StopRef, source: String): EditOutcome =
        edit(tripId, expected, ACTION_REMOVE, source) { ItineraryEdits.remove(it, from, clock.nowEpochMs()) }

    /**
     * D39: adds [stop] to day [day] of [tripId]'s plan, if it's still [expected]: at the end, or one of Chupi's ideas at
     * its own time of day (D58). [placeIndex] is the place's 1-based position in Things to do, for `plan_stop_added`.
     */
    fun add(tripId: String, expected: Itinerary, day: Int, stop: NewStop, placeIndex: Int?, source: String): EditOutcome =
        edit(tripId, expected, ACTION_ADD, source, placeIndex, idea = stop is NewStop.FromGuide) {
            ItineraryEdits.add(it, day, stop, clock.nowEpochMs())
        }

    /**
     * Undo (D39): edit [editId] (null: the last one, DBG `plan_undo`) is taken back, if it's still the last edit, its
     * plan still shows unchanged, and it's at most EDIT_UNDO_WINDOW_MS old. True when it was.
     */
    fun undo(editId: Long?): Boolean {
        val last = lastEdit
        val tripId = last?.tripId
        val current = tripId?.let { (_states.value[it] as? PlanState.Ready)?.itinerary }
        return when (val check = PlanUndo.check(last, editId, tripId, current, clock.uptimeMs(), ItineraryConfig.EDIT_UNDO_WINDOW_MS)) {
            is UndoCheck.Ok -> {
                lastEdit = null
                publish(tripId!!, PlanState.Ready(check.before))
                if (this.source?.saved == true) save(tripId)
                GhLog.evt("plan_edit_undone", "trip" to tripId, "kind" to last.kind.code)
                true
            }
            is UndoCheck.Refused -> {
                GhLog.evt("plan_edit_refused", "trip" to tripId, "action" to ACTION_UNDO, "reason" to check.reason.code)
                false
            }
        }
    }

    private fun edit(
        tripId: String,
        expected: Itinerary,
        action: String,
        source: String,
        placeIndex: Int? = null,
        from: StopRef? = null,
        idea: Boolean = false,
        change: (Itinerary) -> EditResult,
    ): EditOutcome {
        val current = (_states.value[tripId] as? PlanState.Ready)?.itinerary
        if (current == null || current != expected) return refused(tripId, action, REASON_STALE)
        val result =
            when (val edited = change(current)) {
                is EditResult.Done -> edited
                EditResult.Same -> return EditOutcome.Same
                is EditResult.Refused -> return refused(tripId, action, edited.reason.code)
            }
        // A plan that's shown edited drops the "Couldn't plan again" notice: it isn't that plan any more.
        publish(tripId, PlanState.Ready(result.itinerary))
        if (this.source?.saved == true) save(tripId)
        val kind = if (idea) KIND_IDEA else if (result.stop.place != null) KIND_PLACE else KIND_TEXT
        val editId: Long?
        when (action) {
            ACTION_MOVE -> {
                editId = remember(tripId, EditKind.MOVE, current, result.itinerary)
                GhLog.evt(
                    "plan_stop_moved",
                    "trip" to tripId,
                    "from" to position(from),
                    "to" to position(result.at),
                    "slot_from" to result.slotFrom?.code,
                    "slot_to" to result.stop.timeOfDay?.code,
                    "source" to source,
                )
            }
            ACTION_REMOVE -> {
                editId = remember(tripId, EditKind.REMOVE, current, result.itinerary)
                GhLog.evt("plan_stop_removed", "trip" to tripId, "from" to position(result.at), "kind" to kind, "source" to source)
            }
            else -> {
                editId = null
                lastEdit = null
                GhLog.evt(
                    "plan_stop_added",
                    "trip" to tripId,
                    "day" to result.at.day + 1,
                    "index" to result.at.index + 1,
                    "slot" to result.stop.timeOfDay?.code,
                    "kind" to kind,
                    "meal" to result.stop.meal?.code,
                    "place_index" to placeIndex,
                    "source" to source,
                )
            }
        }
        return EditOutcome.Done(result, editId)
    }

    private fun remember(tripId: String, kind: EditKind, before: Itinerary, after: Itinerary): Long {
        val id = nextEditId++
        lastEdit = LastEdit(id, tripId, kind, before, after, clock.uptimeMs())
        return id
    }

    private fun refused(tripId: String, action: String, reason: String): EditOutcome.Refused {
        GhLog.evt("plan_edit_refused", "trip" to tripId, "action" to action, "reason" to reason)
        return EditOutcome.Refused(reason)
    }

    /** "D:N", 1-based. */
    private fun position(ref: StopRef?): String? = ref?.let { "${it.day + 1}:${it.index + 1}" }

    private suspend fun run(trip: SavedTrip, from: Airport?, to: Airport?, days: Int, previous: Itinerary?, source: ItinerarySource) {
        val startMs = clock.uptimeMs()
        val places = if (source.usesPlaces) places(trip, to) else emptyList()
        val facts = PlanFacts.of(trip, from, to, places, days, language())
        GhLog.evt(
            "plan_requested",
            "trip" to trip.id,
            "iata" to facts.airport,
            "days" to facts.days,
            "places" to facts.places.size,
            "prompt" to (source.promptVersion ?: "-"),
        )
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
                if (source.saved) save(trip.id)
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

    /**
     * Writes [tripId]'s plan. Writes go one at a time, and each takes the plan as it is when its turn comes, so two
     * quick edits can't leave the older one on disk. A plan gone by then (DBG `plan_clear`, a source change) isn't
     * written.
     */
    private fun save(tripId: String) {
        scope.launch {
            writes.withLock {
                val itinerary = _states.value[tripId]?.itinerary ?: return@withLock
                try {
                    withContext(NonCancellable + Dispatchers.IO) { store.save(itinerary) }
                } catch (e: IOException) {
                    GhLog.evt("store_write_failed", "file" to fileName(tripId), "reason" to e.javaClass.simpleName)
                }
            }
        }
    }

    /** Waits for the plans' writes already asked for: World Hop is about to restart (D59). */
    suspend fun flush() {
        yield()
        writes.withLock {}
    }

    private fun publish(tripId: String, state: PlanState) {
        _states.value = _states.value + (tripId to state)
    }

    private fun fileName(tripId: String): String = ItineraryConfig.ITINERARY_DIR + "/" + (ItineraryCodec.fileName(tripId) ?: tripId)

    private companion object {
        const val ACTION_MOVE = "move"
        const val ACTION_REMOVE = "remove"
        const val ACTION_ADD = "add"
        const val ACTION_UNDO = "undo"
        const val REASON_STALE = "stale"
        const val KIND_PLACE = "place"
        const val KIND_TEXT = "text"
        const val KIND_IDEA = "idea"
    }
}
