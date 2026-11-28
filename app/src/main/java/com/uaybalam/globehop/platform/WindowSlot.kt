package com.uaybalam.globehop.platform

/**
 * One window that GlobeHop opens and closes by itself (D50: Chupi's perch), pure: it's closed, opening (asked for, not
 * shown yet), open or closing (asked to close, not gone yet), because the system drops a close sent before a window
 * shows and a reopen sent while it's still closing ([RightSpots] learned both, V2 round 2). So a close while it's
 * opening waits for it to show, an open while it's closing waits for it to go, and a close already on its way keeps
 * its reason. Main thread.
 */
class WindowSlot {
    enum class Command { OPEN, CLOSE }

    private enum class Phase { CLOSED, OPENING, OPEN, CLOSING }

    private var phase = Phase.CLOSED
    private var openReason: String? = null
    private var closeReason: String? = null
    private var reopenReason: String? = null
    private var closeOnShown = false

    /** Asked for or showing, and not on its way out. */
    val wanted: Boolean
        get() =
            when (phase) {
                Phase.CLOSED -> false
                Phase.OPENING -> !closeOnShown
                Phase.OPEN -> true
                Phase.CLOSING -> reopenReason != null
            }

    /** We asked it to close, or will once it shows; a window going without that was closed by the player (or the system). */
    val closeAsked: Boolean get() = phase == Phase.CLOSING || closeOnShown

    /** Opens it with [reason]; one still closing opens once it's gone, one opening or open stays. */
    fun open(reason: String): Command? =
        when (phase) {
            Phase.CLOSED -> {
                phase = Phase.OPENING
                openReason = reason
                Command.OPEN
            }
            Phase.OPENING -> {
                closeOnShown = false
                closeReason = null
                null
            }
            Phase.OPEN -> null
            Phase.CLOSING -> {
                reopenReason = reason
                null
            }
        }

    /** Closes it with [reason]: at once when it shows, once it shows when it's opening, never twice. */
    fun close(reason: String): Command? =
        when (phase) {
            Phase.CLOSED -> null
            Phase.OPENING -> {
                if (!closeOnShown) {
                    closeOnShown = true
                    closeReason = reason
                }
                null
            }
            Phase.OPEN -> {
                phase = Phase.CLOSING
                closeReason = reason
                Command.CLOSE
            }
            Phase.CLOSING -> {
                reopenReason = null
                null
            }
        }

    /**
     * An open that never showed: the system dropped it (asked while the app was paused, on the headset, 2026-11-26), and
     * every later open waited on it. Back to closed, so the next open asks again; true when there was one to drop.
     */
    fun abandonOpen(): Boolean {
        if (phase != Phase.OPENING) return false
        phase = Phase.CLOSED
        openReason = null
        closeReason = null
        closeOnShown = false
        return true
    }

    /** It showed: the reason for its EVT (a window we didn't ask for is the system's), then a close asked for meanwhile. */
    fun shown(): Pair<String, Command?> {
        val reason = openReason ?: REASON_SYSTEM
        openReason = null
        phase = Phase.OPEN
        if (!closeOnShown) return reason to null
        closeOnShown = false
        phase = Phase.CLOSING
        return reason to Command.CLOSE
    }

    /** It went: the reason for its EVT (a close we didn't ask for is the user's), then the reopen it was waiting for. */
    fun gone(): Pair<String, Command?> {
        val reason = closeReason ?: REASON_USER
        closeReason = null
        closeOnShown = false
        val reopen = reopenReason
        reopenReason = null
        if (reopen == null) {
            phase = Phase.CLOSED
            return reason to null
        }
        phase = Phase.OPENING
        openReason = reopen
        return reason to Command.OPEN
    }

    private companion object {
        const val REASON_SYSTEM = "system"
        const val REASON_USER = "user"
    }
}
