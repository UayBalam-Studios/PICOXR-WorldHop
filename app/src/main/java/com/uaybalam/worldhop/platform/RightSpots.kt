package com.uaybalam.worldhop.platform

/**
 * A window that opens right of the globe (D41, D43): [id] is its container id and tag, [evt] its EVT, and [code] the
 * reason the others close with when it opens (today's `trips_window … reason=search` and `fares_window … reason=trips`).
 */
enum class RightSpot(val id: String, val evt: String, val code: String) {
    FARES(ContainerIds.FARES, "fares_window", "search"),
    TRIPS(ContainerIds.TRIPS, "trips_window", "trips"),
    SHELF(ContainerIds.SHELF, "shelf_window", "shelf"),
    PREVIEW(ContainerIds.PREVIEW, "preview_window", "preview"),
    PICKS(ContainerIds.PICKS, "picks_window", "picks"),
}

/** What ContainerController asks the system for next. */
sealed interface SpotCommand {
    data class Open(val spot: RightSpot) : SpotCommand

    data class Close(val spot: RightSpot) : SpotCommand
}

/** A window that showed or went, and why: `<evt> state=open|closed reason=…`. */
data class SpotEvent(val spot: RightSpot, val open: Boolean, val reason: String)

/**
 * The windows right of the globe, pure (D43): the fares, Trips, the landmark shelf and its preview share one place, so
 * opening one closes the others with its [RightSpot.code]. Each is closed, opening (asked for, not shown yet), open or
 * closing (asked to close, not gone yet), because the system drops a close sent before a window shows, and a reopen
 * sent while it's still closing (V2 round 2's probe: a reopen 100 ms after a close never came). So a close while it's
 * opening waits for it to show, an open while it's closing waits for it to go, and a close already on its way keeps
 * its reason. Main thread.
 */
class RightSpots {
    private enum class Phase { CLOSED, OPENING, OPEN, CLOSING }

    private class Slot {
        var phase = Phase.CLOSED
        var openReason: String? = null
        var closeReason: String? = null
        var reopenReason: String? = null
        var closeOnShown = false
    }

    private val slots = RightSpot.entries.associateWith { Slot() }

    /** Asked for or showing, and not on its way out: the column's buttons show it pressed. */
    fun isWanted(spot: RightSpot): Boolean {
        val slot = slots.getValue(spot)
        return when (slot.phase) {
            Phase.CLOSED -> false
            Phase.OPENING -> !slot.closeOnShown
            Phase.OPEN -> true
            Phase.CLOSING -> slot.reopenReason != null
        }
    }

    /** Whether any window holds the right side, or is about to. */
    fun anyWanted(): Boolean = RightSpot.entries.any(::isWanted)

    /**
     * Opens [spot] with [reason], closing the others. One already open is asked again, which only brings it to the front;
     * one still closing opens once it's gone.
     */
    fun open(spot: RightSpot, reason: String): List<SpotCommand> {
        val commands = RightSpot.entries.filter { it != spot }.mapNotNull { close(it, spot.code) }.toMutableList()
        val slot = slots.getValue(spot)
        when (slot.phase) {
            Phase.CLOSED -> {
                slot.phase = Phase.OPENING
                slot.openReason = reason
                commands += SpotCommand.Open(spot)
            }
            Phase.OPENING ->
                if (slot.closeOnShown) {
                    slot.closeOnShown = false
                    slot.closeReason = null
                }
            Phase.OPEN -> commands += SpotCommand.Open(spot)
            Phase.CLOSING -> slot.reopenReason = reason
        }
        return commands
    }

    /** Closes [spot] with [reason]: at once when it shows, once it shows when it's opening, never twice. */
    fun close(spot: RightSpot, reason: String): SpotCommand? {
        val slot = slots.getValue(spot)
        return when (slot.phase) {
            Phase.CLOSED -> null
            Phase.OPENING -> {
                if (!slot.closeOnShown) {
                    slot.closeOnShown = true
                    slot.closeReason = reason
                }
                null
            }
            Phase.OPEN -> {
                slot.phase = Phase.CLOSING
                slot.closeReason = reason
                SpotCommand.Close(spot)
            }
            Phase.CLOSING -> {
                slot.reopenReason = null
                null
            }
        }
    }

    /** Closes them all with [reason] (the globe went), dropping the reopens they were waiting for. */
    fun closeAll(reason: String): List<SpotCommand> = RightSpot.entries.mapNotNull { close(it, reason) }

    /** [spot]'s window showed: its EVT (a window we didn't ask for is the system's), then a close asked for meanwhile. */
    fun shown(spot: RightSpot): Pair<SpotEvent, SpotCommand?> {
        val slot = slots.getValue(spot)
        val event = SpotEvent(spot, open = true, reason = slot.openReason ?: REASON_SYSTEM)
        slot.openReason = null
        slot.phase = Phase.OPEN
        if (!slot.closeOnShown) return event to null
        slot.closeOnShown = false
        slot.phase = Phase.CLOSING
        return event to SpotCommand.Close(spot)
    }

    /** [spot]'s window went: its EVT (a close we didn't ask for is the user's), then the reopen it was waiting for. */
    fun gone(spot: RightSpot): Pair<SpotEvent, SpotCommand?> {
        val slot = slots.getValue(spot)
        val event = SpotEvent(spot, open = false, reason = slot.closeReason ?: REASON_USER)
        slot.closeReason = null
        slot.closeOnShown = false
        val reopen = slot.reopenReason
        slot.reopenReason = null
        if (reopen == null) {
            slot.phase = Phase.CLOSED
            return event to null
        }
        slot.phase = Phase.OPENING
        slot.openReason = reopen
        return event to SpotCommand.Open(spot)
    }

    private companion object {
        const val REASON_SYSTEM = "system"
        const val REASON_USER = "user"
    }
}
