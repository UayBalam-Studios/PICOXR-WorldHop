package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.log.GhLog
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** DBG `dates_panel ok|pick` (TECH-03): what the human would do with the open panel's own state. */
sealed interface DatesPanelCommand {
    /** Picks [departure] and, on a round trip, [returnDate], as taps on the month grid would. */
    data class Pick(val departure: LocalDate, val returnDate: LocalDate?) : DatesPanelCommand

    /** Taps OK. */
    data object Confirm : DatesPanelCommand
}

/**
 * The date panel (UI-04), app-scoped since 2026-11-29: it shows over whichever window is on the globe's right, so it isn't
 * the dock's alone. While it's open, the rest of the dock and the controls column are disabled. Logs `dates_panel`. Main
 * thread.
 */
class DatesSession(private val trip: TripRepository) {
    private val _open = MutableStateFlow(false)
    val open: StateFlow<Boolean> = _open.asStateFlow()

    /** DBG `dates_panel pick|ok` for the open panel, which holds the picker's state (TECH-03). */
    private val _commands = MutableSharedFlow<DatesPanelCommand>(extraBufferCapacity = COMMAND_BUFFER)
    val commands: SharedFlow<DatesPanelCommand> = _commands

    fun command(command: DatesPanelCommand) {
        _commands.tryEmit(command)
    }

    /** `dates_panel state=open reason=user|tour`. */
    fun show(reason: String) {
        if (_open.value) return
        _open.value = true
        GhLog.evt("dates_panel", "state" to "open", "reason" to reason)
    }

    /** The panel's Cancel, OK with no departure picked, or the globe going (`dates_panel state=closed reason`). */
    fun close(reason: String) {
        if (!_open.value) return
        _open.value = false
        GhLog.evt("dates_panel", "state" to "closed", "reason" to reason)
    }

    /** The panel's OK: the dates go to the trip (`dates_set`, FR-05), then the panel closes. */
    fun confirm(departure: LocalDate, returnDate: LocalDate?) {
        trip.dispatch(TripAction.SetDates(departure, returnDate))
        close(REASON_OK)
    }

    companion object {
        const val REASON_OK = "ok"
        const val REASON_CANCEL = "cancel"
        const val REASON_GLOBE = "globe"
        private const val COMMAND_BUFFER = 4
    }
}
