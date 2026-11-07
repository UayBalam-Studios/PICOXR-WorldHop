package com.uaybalam.globehop.core.itinerary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * D39's drop geometry, in px: a row from y 100 to 700 with two 300 px columns 16 px apart. Day 0 has the landing and
 * two stops; day 1 three stops; day 2 none. Cards are 76 px tall, 10 px apart; the slot is 84 px, so with its gap it
 * pushes the cards after it 94 px down.
 */
class DropTargetsTest {
    private fun card(top: Float) = Bounds(32f, top, 308f, top + 76f)

    private fun cards(vararg tops: Float) = tops.map(::card)

    private val restDay1 = cards(150f, 236f, 322f)

    private fun frame(slot: DropSpot.InDay? = null, remove: Bounds? = null, day1: List<Bounds> = restDay1) =
        DropFrame(
            row = Bounds(0f, 100f, 1000f, 700f),
            days =
                listOf(
                    DayFrame(0, 20f, 320f, cards(150f, 236f, 322f), range = 1..3),
                    DayFrame(1, 336f, 636f, day1, range = 0..3),
                    DayFrame(2, 652f, 952f, emptyList(), range = 0..0),
                ),
            remove = remove,
            slot = slot,
            slotExtent = 94f,
            gap = 16f,
        )

    @Test
    fun theRemoveAreaWins() {
        val remove = Bounds(0f, 650f, 1000f, 706f)
        assertEquals(DropSpot.Remove, DropTargets.spot(500f, 680f, frame(remove = remove)))
        assertEquals(DropSpot.Remove, DropTargets.spot(500f, 703f, frame(remove = remove)))
        // Without it, the same point is in the row's last pixels.
        assertEquals(DropSpot.InDay(1, 3), DropTargets.spot(500f, 680f, frame()))
    }

    @Test
    fun outsideTheRowIsNowhere() {
        assertNull(DropTargets.spot(500f, 99f, frame()))
        assertNull(DropTargets.spot(500f, 700f, frame()))
        assertNull(DropTargets.spot(-1f, 300f, frame()))
        // Past the last column's half gap.
        assertNull(DropTargets.spot(961f, 300f, frame()))
    }

    @Test
    fun theGapIsSharedBetweenColumns() {
        // Day 0 ends at 320 and day 1 starts at 336: each takes 8 px of the gap.
        assertEquals(0, (DropTargets.spot(327f, 300f, frame()) as DropSpot.InDay).day)
        assertEquals(1, (DropTargets.spot(329f, 300f, frame()) as DropSpot.InDay).day)
        assertEquals(1, (DropTargets.spot(643f, 300f, frame()) as DropSpot.InDay).day)
        assertEquals(2, (DropTargets.spot(645f, 300f, frame()) as DropSpot.InDay).day)
    }

    @Test
    fun thePositionIsAfterEveryCardWhoseMiddleIsAbove() {
        // Day 1's middles are at 188, 274 and 360.
        assertEquals(DropSpot.InDay(1, 0), DropTargets.spot(500f, 120f, frame()))
        assertEquals(DropSpot.InDay(1, 0), DropTargets.spot(500f, 187f, frame()))
        assertEquals(DropSpot.InDay(1, 1), DropTargets.spot(500f, 189f, frame()))
        assertEquals(DropSpot.InDay(1, 2), DropTargets.spot(500f, 300f, frame()))
        assertEquals(DropSpot.InDay(1, 3), DropTargets.spot(500f, 600f, frame()))
        // An empty column takes it at 0, wherever it's held.
        assertEquals(DropSpot.InDay(2, 0), DropTargets.spot(800f, 650f, frame()))
    }

    @Test
    fun nothingLandsBeforeTheLanding() {
        // Above the landing's middle, day 0 still gives the first place after it.
        assertEquals(DropSpot.InDay(0, 1), DropTargets.spot(100f, 120f, frame()))
        assertEquals(DropSpot.InDay(0, 3), DropTargets.spot(100f, 600f, frame()))
    }

    @Test
    fun theSlotIsAFixedPoint() {
        var y = 101f
        while (y < 700f) {
            val first = DropTargets.spot(500f, y, frame()) as DropSpot.InDay
            // The board then draws the slot there: the cards from that position on move down by its extent.
            val drawn = restDay1.mapIndexed { index, bounds -> if (index >= first.index) bounds.copy(top = bounds.top + 94f, bottom = bounds.bottom + 94f) else bounds }
            assertEquals("y=$y", first, DropTargets.spot(500f, y, frame(slot = first, day1 = drawn)))
            y += 3f
        }
    }

    @Test
    fun theEdgesScroll() {
        // A 600 px view with 80 px bands, at most 1000 px/s.
        assertEquals(0f, DropTargets.edgeSpeed(300f, 0f, 600f, 80f, 1000f), 0f)
        assertEquals(-500f, DropTargets.edgeSpeed(40f, 0f, 600f, 80f, 1000f), 0.01f)
        assertEquals(-1000f, DropTargets.edgeSpeed(0f, 0f, 600f, 80f, 1000f), 0.01f)
        assertEquals(-1000f, DropTargets.edgeSpeed(-200f, 0f, 600f, 80f, 1000f), 0.01f)
        assertEquals(250f, DropTargets.edgeSpeed(540f, 0f, 600f, 80f, 1000f), 0.01f)
        assertEquals(1000f, DropTargets.edgeSpeed(900f, 0f, 600f, 80f, 1000f), 0.01f)
        assertEquals(0f, DropTargets.edgeSpeed(10f, 0f, 600f, 0f, 1000f), 0f)
    }
}
