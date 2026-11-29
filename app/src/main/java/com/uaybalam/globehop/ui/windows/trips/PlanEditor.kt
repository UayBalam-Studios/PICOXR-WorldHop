package com.uaybalam.globehop.ui.windows.trips

import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.finder.Idea
import com.uaybalam.globehop.core.itinerary.DropSpot
import com.uaybalam.globehop.core.itinerary.Itinerary
import com.uaybalam.globehop.core.itinerary.ItineraryEdits
import com.uaybalam.globehop.core.itinerary.ItineraryStop
import com.uaybalam.globehop.core.itinerary.NewStop
import com.uaybalam.globehop.core.itinerary.PlaceSnapshot
import com.uaybalam.globehop.core.itinerary.StopRef
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.domain.EditOutcome
import com.uaybalam.globehop.domain.PlanState
import com.uaybalam.globehop.domain.TripsTab
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * A stop being moved on the plan board (D39): drag [id] lifted [stop] from [from] of trip [tripId]'s plan [expected],
 * and would land it at [over] (null: nowhere). A [debug] drag is DBG's frozen one, drawn as a real one.
 */
data class PlanDrag(
    val id: Long,
    val tripId: String,
    val expected: Itinerary,
    val from: StopRef,
    val stop: ItineraryStop,
    val over: DropSpot?,
    val debug: Boolean,
)

/** Add a stop's sheet (D39), for day [day] (0-based) of trip [tripId]. */
data class AddSheet(val tripId: String, val day: Int)

/** An edit's toast (D39): "Moved to Day 2" and "Stop removed" offer Undo of edit [editId]; Plan again dismisses them. */
sealed interface PlanToast {
    data class Moved(val day: Int, val editId: Long) : PlanToast

    data class Removed(val editId: Long) : PlanToast

    data object Dismiss : PlanToast
}

/**
 * Plan my trip's edits in the Trips window (D39): the stop being dragged, Add a stop's sheet, Plan again's arm on an
 * edited plan ("Tap again to replace your changes", CONFIRM_ARM_MS) and the edit toasts with Undo. A drag ends without
 * an edit when its plan, its trip or the tab changes, or the window goes. TripsViewModel owns it, with its DBG
 * commands. Logs `plan_drag_started`, `plan_drag_over`, `plan_drag_ended`, `plan_again_armed` and `plan_add_sheet`;
 * the repository logs the edits. Main thread.
 */
class PlanEditor(private val app: AppContainer, private val scope: CoroutineScope, private val placesOff: () -> Boolean) {
    private val repository = app.itineraries

    private val _drag = MutableStateFlow<PlanDrag?>(null)
    val drag: StateFlow<PlanDrag?> = _drag.asStateFlow()
    private var nextDragId = 1L

    private val _addSheet = MutableStateFlow<AddSheet?>(null)
    val addSheet: StateFlow<AddSheet?> = _addSheet.asStateFlow()

    private val _armed = MutableStateFlow<String?>(null)

    /** The trip whose Plan again is armed, if any. */
    val planAgainArmed: StateFlow<String?> = _armed.asStateFlow()
    private var disarmJob: Job? = null

    private val _toasts = Channel<PlanToast>(Channel.CONFLATED)
    val toasts: Flow<PlanToast> = _toasts.receiveAsFlow()

    private val _added = Channel<StopRef>(Channel.CONFLATED)

    /** The stop that was just added, so its day's column scrolls to show it (D58: it may land mid-day). */
    val added: Flow<StopRef> = _added.receiveAsFlow()

    fun start() {
        scope.launch {
            combine(repository.states, app.savedTrips.items, app.tripsSession.selectedId, app.tripsSession.tab) { states, items, _, tab ->
                Shown(states, app.tripsSession.selected(items)?.id, tab)
            }
                .collect(::onShown)
        }
    }

    /** The window went: a drag ends, the sheet closes, Plan again disarms. */
    fun onWindowGone() {
        onDragCancel(null, REASON_WINDOW)
        closeSheet(REASON_WINDOW)
        disarm()
    }

    /**
     * A stop of [trip]'s plan is lifted from [from]: its drag id, or null when it can't move (a flight, no plan, a drag
     * already on, the sheet open).
     */
    fun onDragStart(trip: SavedTrip, from: StopRef, debug: Boolean = false): Long? {
        if (_drag.value != null || _addSheet.value != null) return null
        val ready = repository.states.value[trip.id] as? PlanState.Ready ?: return null
        val stop = ready.itinerary.days.getOrNull(from.day)?.stops?.getOrNull(from.index)?.takeIf { !it.pinned } ?: return null
        disarm()
        val id = nextDragId++
        // It starts over the place it came from, where a drop changes nothing.
        _drag.value = PlanDrag(id, trip.id, ready.itinerary, from, stop, DropSpot.InDay(from.day, from.index), debug)
        GhLog.evt("plan_drag_started", "trip" to trip.id, "from" to position(from), "kind" to kindOf(stop), "source" to sourceOf(debug))
        return id
    }

    /** Drag [id] is now over [spot]; `plan_drag_over` logs each change. */
    fun onDragOver(id: Long, spot: DropSpot?) {
        val drag = _drag.value?.takeIf { it.id == id } ?: return
        if (drag.over == spot) return
        _drag.value = drag.copy(over = spot)
        GhLog.evt("plan_drag_over", "trip" to drag.tripId, "target" to targetOf(spot))
    }

    /** Drag [id] is released over [spot]: the stop moves there, or goes when [spot] is the remove area. */
    fun onDrop(id: Long, spot: DropSpot?) {
        val drag = _drag.value?.takeIf { it.id == id } ?: return
        _drag.value = null
        val source = sourceOf(drag.debug)
        when (spot) {
            null -> ended(drag, RESULT_CANCELLED, REASON_RELEASED)
            DropSpot.Remove ->
                finish(drag, repository.remove(drag.tripId, drag.expected, drag.from, source), RESULT_REMOVED) { PlanToast.Removed(it) }
            is DropSpot.InDay ->
                finish(drag, repository.move(drag.tripId, drag.expected, drag.from, spot.day, spot.index, source), RESULT_MOVED) {
                    PlanToast.Moved(spot.day + 1, it)
                }
        }
    }

    /** Drag [id] (null: whichever) ends without an edit, for [reason]. */
    fun onDragCancel(id: Long?, reason: String) {
        val drag = _drag.value?.takeIf { id == null || it.id == id } ?: return
        _drag.value = null
        ended(drag, RESULT_CANCELLED, reason)
    }

    /**
     * Plan again on [trip] (D39): on a plan the human edited, the first tap arms it and the second, within
     * CONFIRM_ARM_MS, goes ahead. True when it goes ahead; the edit toast then goes too.
     */
    fun onPlanAgain(trip: SavedTrip): Boolean {
        val edited = (repository.states.value[trip.id] as? PlanState.Ready)?.itinerary?.editedAtEpochMs != null
        if (edited && _armed.value != trip.id) {
            _armed.value = trip.id
            disarmJob?.cancel()
            disarmJob =
                scope.launch {
                    delay(UiConfig.CONFIRM_ARM_MS)
                    _armed.value = null
                }
            GhLog.evt("plan_again_armed", "trip" to trip.id)
            return false
        }
        disarm()
        _toasts.trySend(PlanToast.Dismiss)
        return true
    }

    /** "Add a stop" under day [day] of [trip]'s plan: the sheet, and Things to do's places for it ([airport] is the trip's To). */
    fun onAddStop(trip: SavedTrip, day: Int, airport: Airport?) {
        if (_drag.value != null) return
        val ready = repository.states.value[trip.id] as? PlanState.Ready ?: return
        if (day !in ready.itinerary.days.indices) return
        disarm()
        _addSheet.value = AddSheet(trip.id, day)
        // Cached places cost nothing; otherwise this is Things to do's one search, never without the fares' key.
        if (airport != null && !placesOff()) app.destinations.load(trip, airport, withPlaces = true)
        GhLog.evt("plan_add_sheet", "state" to STATE_OPEN, "day" to day + 1, "places" to places(trip).size, "ideas" to ideas(trip).size)
    }

    /** Chupi's ideas for [trip]'s destination, which the sheet lists while Live services is off (D57); else none. */
    private fun ideas(trip: SavedTrip): List<Idea> {
        if (app.live.value) return emptyList()
        val guide = app.finderGuide.guide.value ?: return emptyList()
        return guide.placeAt(trip.query.link.to)?.let(guide::ideasFor).orEmpty()
    }

    /** The sheet's Things to do row [place]. */
    fun onAddPlace(trip: SavedTrip, place: Place, source: String = SOURCE_SHEET) {
        add(trip, NewStop.AtPlace(PlaceSnapshot.of(place)), places(trip).indexOf(place).takeIf { it >= 0 }?.plus(1), source)
    }

    /** The sheet's own words, from its text field. False when there are none, and the sheet stays. */
    fun onAddText(trip: SavedTrip, text: String, source: String = SOURCE_SHEET): Boolean = add(trip, NewStop.Text(text), null, source)

    /** One of Chupi's ideas from the sheet (D58): it lands at its own time of day, with its note and meal. */
    fun onAddIdea(trip: SavedTrip, idea: Idea, source: String = SOURCE_SHEET): Boolean = add(trip, idea.toNewStop(), null, source)

    fun onAddDismiss(reason: String = REASON_DISMISS) = closeSheet(reason)

    /** The toast's Undo for edit [editId]. */
    fun onUndo(editId: Long?) {
        repository.undo(editId)
    }

    /** Things to do's places for [trip], as they're loaded. */
    fun places(trip: SavedTrip): List<Place> = app.destinations.states.value[app.destinations.key(trip)]?.places.orEmpty()

    /**
     * DBG (D39), for the trip that shows: `plan_move D:N D[:I]`, `plan_remove D:N`, `plan_add D <text>|place:<n>`,
     * `plan_undo`, `plan_drag D:N`, `plan_drag_over D:I|remove|none`, `plan_drag_drop`, `plan_drag_end`,
     * `plan_add_open D`, `plan_add_close` and `plan_edit_state`. Days and positions are 1-based; a move without I goes
     * to the end of the day, before the trip home. True when [cmd] was one of them.
     */
    fun onDebugCommand(cmd: String, arg: String?, trip: SavedTrip?, airport: Airport?): Boolean {
        if (cmd !in DEBUG_COMMANDS) return false
        val text = arg?.trim().orEmpty()
        when (cmd) {
            "plan_undo" -> repository.undo(null)
            "plan_drag_over" ->
                _drag.value?.let { drag -> if (text == TARGET_NONE) onDragOver(drag.id, null) else spotOf(text)?.let { onDragOver(drag.id, it) } }
            "plan_drag_drop" -> _drag.value?.let { onDrop(it.id, it.over) }
            "plan_drag_end" -> onDragCancel(null, REASON_DEBUG)
            "plan_add_close" -> onAddDismiss(REASON_DEBUG)
            "plan_edit_state" -> logState()
            else -> if (trip != null) onTripCommand(cmd, text, trip, airport)
        }
        return true
    }

    private fun onTripCommand(cmd: String, text: String, trip: SavedTrip, airport: Airport?) {
        when (cmd) {
            "plan_drag" -> stopRef(text)?.let { onDragStart(trip, it, debug = true) }
            "plan_add_open" -> text.toIntOrNull()?.let { onAddStop(trip, it - 1, airport) }
            else -> {
                val plan = (repository.states.value[trip.id] as? PlanState.Ready)?.itinerary ?: return
                when (cmd) {
                    "plan_move" -> debugMove(trip, plan, text)
                    "plan_remove" -> stopRef(text)?.let { repository.remove(trip.id, plan, it, SOURCE_DEBUG) }
                    "plan_add" -> debugAdd(trip, plan, text)
                }
            }
        }
    }

    /** `plan_move D:N D[:I]`: without I, to the end of day D, before the trip home. A bad position is refused, not moved. */
    private fun debugMove(trip: SavedTrip, plan: Itinerary, text: String) {
        val parts = text.split(' ').filter { it.isNotEmpty() }
        if (parts.size != 2) return
        val from = stopRef(parts[0]) ?: return
        val target = parts[1].split(':').map { it.toIntOrNull() ?: return }
        val toDay = target[0] - 1
        val toIndex =
            target.getOrNull(1)?.minus(1)
                ?: plan.days.getOrNull(toDay)?.let { ItineraryEdits.insertRange(it, from.index.takeIf { from.day == toDay }).last }
                ?: 0
        repository.move(trip.id, plan, from, toDay, toIndex, SOURCE_DEBUG)
    }

    /** `plan_add D <text>` or `plan_add D place:<n>`, n in Things to do's order as All shows them. */
    private fun debugAdd(trip: SavedTrip, plan: Itinerary, text: String) {
        val day = text.substringBefore(' ').toIntOrNull()?.minus(1) ?: return
        val words = text.substringAfter(' ', "").trim().removeSurrounding("\"")
        val placeNumber = if (words.startsWith(PLACE_PREFIX)) words.removePrefix(PLACE_PREFIX).toIntOrNull() ?: 0 else null
        val ideaNumber = if (words.startsWith(IDEA_PREFIX)) words.removePrefix(IDEA_PREFIX).toIntOrNull() ?: 0 else null
        val stop =
            when {
                ideaNumber != null -> {
                    // `plan_add D idea:N`: the trip's Nth idea in Chupi's guide, as the sheet lists them (D58).
                    val idea = ideas(trip).getOrNull(ideaNumber - 1)
                    if (idea == null) {
                        GhLog.evt("plan_edit_refused", "trip" to trip.id, "action" to ACTION_ADD, "reason" to REASON_NO_IDEA)
                        return
                    }
                    idea.toNewStop()
                }
                placeNumber == null -> NewStop.Text(words)
                else -> {
                    val place = places(trip).getOrNull(placeNumber - 1)
                    if (place == null) {
                        GhLog.evt("plan_edit_refused", "trip" to trip.id, "action" to ACTION_ADD, "reason" to REASON_NO_PLACE)
                        return
                    }
                    NewStop.AtPlace(PlaceSnapshot.of(place))
                }
            }
        val outcome = repository.add(trip.id, plan, day, stop, placeNumber, SOURCE_DEBUG)
        if (outcome is EditOutcome.Done) _added.trySend(outcome.result.at)
    }

    private fun logState() {
        val drag = _drag.value
        GhLog.evt(
            "debug_plan_edit_state",
            "drag" to drag?.let { position(it.from) },
            "over" to drag?.let { targetOf(it.over) },
            "sheet" to _addSheet.value?.let { it.day + 1 },
            "armed" to (_armed.value != null),
            "undo" to repository.lastEditId,
        )
    }

    private fun onShown(shown: Shown) {
        _drag.value?.let { drag ->
            val reason =
                when {
                    shown.tab != TripsTab.PLAN -> REASON_TAB
                    shown.selected != drag.tripId -> REASON_TRIP
                    (shown.states[drag.tripId] as? PlanState.Ready)?.itinerary != drag.expected -> REASON_PLAN
                    else -> null
                }
            reason?.let { onDragCancel(drag.id, it) }
        }
        _armed.value?.let { armed -> if (shown.tab != TripsTab.PLAN || shown.selected != armed) disarm() }
        _addSheet.value?.let { sheet ->
            if (shown.tab != TripsTab.PLAN || shown.selected != sheet.tripId || shown.states[sheet.tripId] !is PlanState.Ready) {
                closeSheet(REASON_PLAN)
            }
        }
    }

    private fun finish(drag: PlanDrag, outcome: EditOutcome, result: String, toast: (Long) -> PlanToast) {
        when (outcome) {
            is EditOutcome.Done -> {
                ended(drag, result, REASON_RELEASED)
                outcome.editId?.let { _toasts.trySend(toast(it)) }
            }
            EditOutcome.Same -> ended(drag, RESULT_SAME, REASON_RELEASED)
            is EditOutcome.Refused -> ended(drag, RESULT_REFUSED, outcome.reason)
        }
    }

    private fun ended(drag: PlanDrag, result: String, reason: String) {
        GhLog.evt("plan_drag_ended", "trip" to drag.tripId, "result" to result, "reason" to reason)
    }

    private fun add(trip: SavedTrip, stop: NewStop, placeIndex: Int?, source: String): Boolean {
        val sheet = _addSheet.value?.takeIf { it.tripId == trip.id } ?: return false
        val ready = repository.states.value[trip.id] as? PlanState.Ready ?: return false
        val outcome = repository.add(trip.id, ready.itinerary, sheet.day, stop, placeIndex, source)
        if (outcome !is EditOutcome.Done) return false
        closeSheet(REASON_ADDED)
        _added.trySend(outcome.result.at)
        return true
    }

    private fun closeSheet(reason: String) {
        val sheet = _addSheet.value ?: return
        _addSheet.value = null
        GhLog.evt("plan_add_sheet", "state" to STATE_CLOSED, "day" to sheet.day + 1, "reason" to reason)
    }

    private fun disarm() {
        disarmJob?.cancel()
        _armed.value = null
    }

    private data class Shown(val states: Map<String, PlanState>, val selected: String?, val tab: TripsTab)

    companion object {
        const val SOURCE_SHEET = "sheet"
        const val SOURCE_DEBUG = "debug"
        private const val SOURCE_DRAG = "drag"
        private const val RESULT_MOVED = "moved"
        private const val RESULT_REMOVED = "removed"
        private const val RESULT_SAME = "same"
        private const val RESULT_CANCELLED = "cancelled"
        private const val RESULT_REFUSED = "refused"

        /** `plan_drag_ended reason`s: the gesture's own, the board's and the window's. */
        const val REASON_RELEASED = "released"
        const val REASON_POINTER = "pointer"
        const val REASON_BOARD_GONE = "board_gone"
        private const val REASON_WINDOW = "window"
        private const val REASON_TAB = "tab"
        private const val REASON_TRIP = "trip_changed"
        private const val REASON_PLAN = "plan_changed"
        private const val REASON_DEBUG = "debug"
        private const val REASON_ADDED = "added"
        private const val REASON_DISMISS = "dismiss"
        private const val REASON_NO_PLACE = "no_place"
        private const val REASON_NO_IDEA = "no_idea"
        private const val ACTION_ADD = "add"
        private const val STATE_OPEN = "open"
        private const val STATE_CLOSED = "closed"
        private const val PLACE_PREFIX = "place:"
        private const val IDEA_PREFIX = "idea:"
        private const val TARGET_NONE = "none"
        private const val TARGET_REMOVE = "remove"
        private val DEBUG_COMMANDS =
            setOf(
                "plan_move", "plan_remove", "plan_add", "plan_undo", "plan_drag", "plan_drag_over", "plan_drag_drop", "plan_drag_end",
                "plan_add_open", "plan_add_close", "plan_edit_state",
            )
        private const val KIND_PLACE = "place"
        private const val KIND_TEXT = "text"

        fun kindOf(stop: ItineraryStop): String = if (stop.place != null) KIND_PLACE else KIND_TEXT

        private fun sourceOf(debug: Boolean) = if (debug) SOURCE_DEBUG else SOURCE_DRAG

        /** "D:N", 1-based. */
        private fun position(ref: StopRef): String = "${ref.day + 1}:${ref.index + 1}"

        private fun targetOf(spot: DropSpot?): String =
            when (spot) {
                null -> TARGET_NONE
                DropSpot.Remove -> TARGET_REMOVE
                is DropSpot.InDay -> "${spot.day + 1}:${spot.index + 1}"
            }

        /** "D:N" (1-based) as a StopRef. */
        private fun stopRef(arg: String?): StopRef? {
            val (day, n) = arg?.trim()?.split(':')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 2 } ?: return null
            return StopRef(day - 1, n - 1)
        }

        /** DBG `plan_drag_over`'s "D:I", "remove" or "none". */
        private fun spotOf(arg: String): DropSpot? = if (arg == TARGET_REMOVE) DropSpot.Remove else stopRef(arg)?.let { DropSpot.InDay(it.day, it.index) }
    }
}

/** One of Chupi's ideas as a stop to add (D58): at its own time of day, keeping its note and meal. */
private fun Idea.toNewStop(): NewStop = NewStop.FromGuide(title, note, slot, meal)
