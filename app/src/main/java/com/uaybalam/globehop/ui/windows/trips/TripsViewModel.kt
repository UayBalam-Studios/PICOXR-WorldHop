package com.uaybalam.globehop.ui.windows.trips

import android.content.Context
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.SavedTripsConfig
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.data.fares.LogoCache
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.TripsMessage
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
 * window goes (FR-36). DBG `trip_select`, `trip_note`, `trip_refresh`, `trip_delete`, `trip_undo` and `trip_book`
 * arrive here like UI intents (TECH-03). Main thread.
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
        scope.launch { app.debugCommands.collect(::onDebugCommand) }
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
        }
    }

    private companion object {
        const val SOURCE_TAP = "tap"
        const val SOURCE_DEBUG = "debug"
        const val FORCE = "force"
    }
}
