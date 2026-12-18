package com.uaybalam.worldhop.platform

import com.uaybalam.worldhop.platform.RightSpot.FARES
import com.uaybalam.worldhop.platform.RightSpot.PREVIEW
import com.uaybalam.worldhop.platform.RightSpot.SHELF
import com.uaybalam.worldhop.platform.RightSpot.TRIPS
import com.uaybalam.worldhop.platform.SpotCommand.Close
import com.uaybalam.worldhop.platform.SpotCommand.Open
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RightSpotsTest {
    private val spots = RightSpots()

    /** Opens [spot] and lets its window show. */
    private fun shown(spot: RightSpot, reason: String = "test") {
        spots.open(spot, reason)
        spots.shown(spot)
    }

    @Test
    fun anOpenerClosesTheOthersWithItsCode() {
        shown(TRIPS)
        assertEquals(listOf(Close(TRIPS), Open(FARES)), spots.open(FARES, "search"))
        assertEquals(SpotEvent(TRIPS, open = false, reason = "search"), spots.gone(TRIPS).first)
        assertEquals(SpotEvent(FARES, open = true, reason = "search"), spots.shown(FARES).first)
        assertEquals(listOf(Close(FARES), Open(TRIPS)), spots.open(TRIPS, "button"))
        assertEquals("trips", spots.gone(FARES).first.reason)
        spots.shown(TRIPS)
        assertEquals(listOf(Close(TRIPS), Open(SHELF)), spots.open(SHELF, "button"))
        assertEquals("shelf", spots.gone(TRIPS).first.reason)
        spots.shown(SHELF)
        assertEquals(listOf(Close(SHELF), Open(PREVIEW)), spots.open(PREVIEW, "card"))
        assertEquals("preview", spots.gone(SHELF).first.reason)
    }

    @Test
    fun aCloseOnItsWayKeepsItsReason() {
        // SearchCoordinator's Save: the fares close with "save", then Trips opens with "save".
        shown(FARES)
        assertEquals(Close(FARES), spots.close(FARES, "save"))
        assertEquals(listOf(Open(TRIPS)), spots.open(TRIPS, "save"))
        assertEquals(SpotEvent(FARES, open = false, reason = "save"), spots.gone(FARES).first)
        assertEquals(SpotEvent(TRIPS, open = true, reason = "save"), spots.shown(TRIPS).first)
        // Back from the preview: it closes with "back", and the shelf opening doesn't change that.
        shown(PREVIEW)
        spots.close(PREVIEW, "back")
        spots.open(SHELF, "back")
        assertEquals("back", spots.gone(PREVIEW).first.reason)
    }

    @Test
    fun aCloseWhileOpeningRunsWhenTheWindowShows() {
        assertEquals(listOf(Open(SHELF)), spots.open(SHELF, "launch"))
        assertNull(spots.close(SHELF, "button"))
        assertFalse(spots.isWanted(SHELF))
        val (event, command) = spots.shown(SHELF)
        assertEquals(SpotEvent(SHELF, open = true, reason = "launch"), event)
        assertEquals(Close(SHELF), command)
        assertEquals(SpotEvent(SHELF, open = false, reason = "button"), spots.gone(SHELF).first)
        // Opening it again before it shows takes the close back.
        spots.open(PREVIEW, "card")
        spots.close(PREVIEW, "debug")
        assertEquals(emptyList<SpotCommand>(), spots.open(PREVIEW, "card"))
        assertTrue(spots.isWanted(PREVIEW))
        assertNull(spots.shown(PREVIEW).second)
    }

    @Test
    fun anOpenWhileClosingRunsAfterTheWindowGoes() {
        shown(SHELF)
        spots.close(SHELF, "debug")
        assertFalse(spots.isWanted(SHELF))
        assertEquals(emptyList<SpotCommand>(), spots.open(SHELF, "button"))
        assertTrue(spots.isWanted(SHELF))
        val (event, command) = spots.gone(SHELF)
        assertEquals(SpotEvent(SHELF, open = false, reason = "debug"), event)
        assertEquals(Open(SHELF), command)
        assertEquals(SpotEvent(SHELF, open = true, reason = "button"), spots.shown(SHELF).first)
    }

    @Test
    fun theGlobeGoingClosesAllAndDropsTheirReopens() {
        shown(TRIPS)
        spots.close(TRIPS, "debug")
        spots.open(TRIPS, "button")
        spots.open(SHELF, "launch")
        assertEquals(emptyList<SpotCommand>(), spots.closeAll("globe"))
        assertFalse(spots.anyWanted())
        assertEquals(SpotEvent(TRIPS, open = false, reason = "debug") to null, spots.gone(TRIPS))
        assertEquals(Close(SHELF), spots.shown(SHELF).second)
        assertEquals("globe", spots.gone(SHELF).first.reason)
    }

    @Test
    fun windowsWeDidntAskFor() {
        assertEquals(SpotEvent(FARES, open = true, reason = "system"), spots.shown(FARES).first)
        assertEquals(SpotEvent(FARES, open = false, reason = "user"), spots.gone(FARES).first)
        // Search again while the fares show brings them to the front, with no new reason.
        shown(FARES, "search")
        assertEquals(listOf(Open(FARES)), spots.open(FARES, "search"))
        assertTrue(spots.isWanted(FARES))
    }
}
