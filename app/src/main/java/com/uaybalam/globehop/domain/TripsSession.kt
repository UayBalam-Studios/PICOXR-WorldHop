package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/** A message the Trips window shows (UI-36): Delete's offers Undo. */
sealed interface TripsMessage {
    data object AlreadySaved : TripsMessage

    data object Deleted : TripsMessage

    /** A Refresh price that found the flight at [price]. */
    data class PriceChecked(val price: Int, val currency: String) : TripsMessage

    /** A Refresh price that didn't find the flight; [cheapest] is that search's cheapest fare, if any. */
    data class NotListed(val cheapest: Int?, val currency: String) : TripsMessage

    data object CheckFailed : TripsMessage

    /** Offline mode's Save plan (D57): "Plan saved to your trips", whose Undo takes plan [id] back out. */
    data class PlanSaved(val id: String) : TripsMessage

    /** Save plan was refused: [max] trips are saved already. */
    data class Full(val max: Int) : TripsMessage
}

/** The detail pane's tabs (UI-37, D38); [code] goes in `saved_trip_tab tab`. */
enum class TripsTab(val code: String) {
    OVERVIEW("overview"),
    THINGS("things"),
    PLAN("plan"),
}

/**
 * What the Trips window shows (D30), app-scoped: it survives the window closing, not the process. [selectedId] is the
 * trip in the detail pane; with none chosen, or after a relaunch, the newest trip shows ([ensureSelection]). [newId]
 * is the trip Save just added: it keeps the New badge until another trip is selected or the window goes (FR-33).
 * Deleting selects the trip now at the same index, else the one before it, else none (FR-37). [tab] stays as trips
 * are selected (UI-37). Logs `saved_trip_selected id index source` and `saved_trip_tab tab`. Main thread.
 */
class TripsSession(private val trips: SavedTripsRepository, private val scope: CoroutineScope) {
    private val _selectedId = MutableStateFlow<String?>(null)
    val selectedId: StateFlow<String?> = _selectedId.asStateFlow()

    private val _newId = MutableStateFlow<String?>(null)
    val newId: StateFlow<String?> = _newId.asStateFlow()

    private val _tab = MutableStateFlow(TripsTab.OVERVIEW)
    val tab: StateFlow<TripsTab> = _tab.asStateFlow()

    private val _messages = Channel<TripsMessage>(Channel.BUFFERED)

    /** The Trips window's messages, kept until it shows them. */
    val messages: Flow<TripsMessage> = _messages.receiveAsFlow()

    /** The trip in the detail pane: the selected one, else the newest. */
    fun selected(items: List<SavedTrip> = trips.items.value): SavedTrip? =
        items.firstOrNull { it.id == _selectedId.value } ?: items.firstOrNull()

    /** Trip [id] goes in the detail pane. [isNew] marks the trip Save just added. */
    fun select(id: String, source: String, isNew: Boolean = false) {
        val index = trips.items.value.indexOfFirst { it.id == id }
        if (index < 0) return
        _newId.value = if (isNew) id else _newId.value?.takeIf { it == id }
        _selectedId.value = id
        GhLog.evt("saved_trip_selected", "id" to id, "index" to index + 1, "source" to source)
    }

    /** UI-37's tab row; logged on every choice, even of the current tab. */
    fun selectTab(tab: TripsTab) {
        _tab.value = tab
        GhLog.evt("saved_trip_tab", "tab" to tab.code)
    }

    /** The window opened with no valid selection: the newest trip, if there's one (`source=default`). */
    fun ensureSelection() {
        val items = trips.items.value
        if (items.none { it.id == _selectedId.value }) items.firstOrNull()?.let { select(it.id, SOURCE_DEFAULT) }
    }

    /**
     * Delete (FR-37): the trip at the same index then shows, else the one before it; "Trip deleted" offers Undo, unless
     * it's a plan's Undo taking it back out ([toast] false, D57).
     */
    fun delete(id: String, toast: Boolean = true) {
        scope.launch {
            val removal = trips.delete(id) ?: return@launch
            val next = removal.items.getOrNull(removal.index) ?: removal.items.getOrNull(removal.index - 1)
            if (next != null) {
                select(next.id, SOURCE_DELETE)
            } else {
                _selectedId.value = null
                _newId.value = null
            }
            if (toast) post(TripsMessage.Deleted)
        }
    }

    /** "Plan saved to your trips"'s Undo (D57): plan [id] goes again, with no "Trip deleted" (`saved_plan_undone`). */
    fun undoPlan(id: String) {
        GhLog.evt("saved_plan_undone", "id" to id)
        delete(id, toast = false)
    }

    /** Undo (FR-37): the deleted trip comes back at its index and shows. */
    fun undoDelete() {
        scope.launch { trips.undoDelete()?.let { select(it.id, SOURCE_RESTORE) } }
    }

    fun post(message: TripsMessage) {
        _messages.trySend(message)
    }

    /** The Trips window went: the New badge goes, and so do messages it didn't show. */
    fun onWindowGone() {
        _newId.value = null
        while (_messages.tryReceive().isSuccess) Unit
    }

    companion object {
        const val SOURCE_DEFAULT = "default"
        const val SOURCE_DELETE = "delete"
        const val SOURCE_RESTORE = "restore"
    }
}
