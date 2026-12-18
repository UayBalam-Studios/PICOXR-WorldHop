package com.uaybalam.worldhop.core.itinerary

/** The edits Undo can take back (D39); [code] goes in `plan_edit_undone kind`. */
enum class EditKind(val code: String) {
    MOVE("move"),
    REMOVE("remove"),
}

/**
 * The one edit Undo can take back (D39): edit [id] of trip [tripId], made at [atMs] (uptime), which turned [before]
 * into [after].
 */
data class LastEdit(val id: Long, val tripId: String, val kind: EditKind, val before: Itinerary, val after: Itinerary, val atMs: Long)

/** Why Undo did nothing (D39); [code] goes in `plan_edit_refused reason`. */
enum class UndoRefusal(val code: String) {
    /** No edit to take back. */
    NONE("none"),

    /** Another edit came since, or the plan changed (Plan again, another file read). */
    STALE("stale"),

    /** The toast's Undo was gone. */
    EXPIRED("expired"),
}

sealed interface UndoCheck {
    /** Undo puts [before] back. */
    data class Ok(val before: Itinerary) : UndoCheck

    data class Refused(val reason: UndoRefusal) : UndoCheck
}

/** Whether an Undo can take back the last edit (D39), pure. */
object PlanUndo {
    /**
     * Undo of edit [id] ([id] null: whichever was last) on trip [tripId], whose plan is [current] at [nowMs]: only the
     * last edit, while the plan is still what it left, within [windowMs] of it.
     */
    fun check(last: LastEdit?, id: Long?, tripId: String?, current: Itinerary?, nowMs: Long, windowMs: Long): UndoCheck =
        when {
            last == null -> UndoCheck.Refused(UndoRefusal.NONE)
            (id != null && id != last.id) || (tripId != null && tripId != last.tripId) || current != last.after ->
                UndoCheck.Refused(UndoRefusal.STALE)
            nowMs - last.atMs > windowMs -> UndoCheck.Refused(UndoRefusal.EXPIRED)
            else -> UndoCheck.Ok(last.before)
        }
}
