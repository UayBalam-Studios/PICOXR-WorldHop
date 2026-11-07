package com.uaybalam.globehop.core.itinerary

import org.junit.Assert.assertEquals
import org.junit.Test

/** D39's Undo: only the last move or removal, while the plan is still what it left, within the window. */
class PlanUndoTest {
    private val before = ItineraryParser.parse(ItineraryFixtures.planText, ItineraryFixtures.facts(), "claude-opus-5-5", 3, nowEpochMs = 42)
    private val after = (ItineraryEdits.remove(before, StopRef(1, 1), nowEpochMs = 7) as EditResult.Done).itinerary
    private val last = LastEdit(id = 3, tripId = "trip-sjd", kind = EditKind.REMOVE, before = before, after = after, atMs = 1_000)

    private fun check(last: LastEdit? = this.last, id: Long? = 3, tripId: String? = "trip-sjd", current: Itinerary? = after, nowMs: Long = 2_000) =
        PlanUndo.check(last, id, tripId, current, nowMs, windowMs = 6_000)

    @Test
    fun theLastEditComesBack() {
        assertEquals(UndoCheck.Ok(before), check())
        // Without an id (DBG plan_undo), the last edit, of whichever trip.
        assertEquals(UndoCheck.Ok(before), check(id = null, tripId = null))
        assertEquals(UndoCheck.Ok(before), check(nowMs = 7_000))
    }

    @Test
    fun anythingElseIsRefused() {
        assertEquals(UndoCheck.Refused(UndoRefusal.NONE), check(last = null))
        assertEquals(UndoCheck.Refused(UndoRefusal.STALE), check(id = 2))
        assertEquals(UndoCheck.Refused(UndoRefusal.STALE), check(tripId = "trip-cun"))
        // The plan changed since: Plan again, another edit, a file read.
        assertEquals(UndoCheck.Refused(UndoRefusal.STALE), check(current = before))
        assertEquals(UndoCheck.Refused(UndoRefusal.STALE), check(current = null))
        assertEquals(UndoCheck.Refused(UndoRefusal.EXPIRED), check(nowMs = 7_001))
    }
}
