package com.uaybalam.globehop.platform

import com.uaybalam.globehop.platform.WindowSlot.Command.CLOSE
import com.uaybalam.globehop.platform.WindowSlot.Command.OPEN
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** D50: Chupi's perch window opens and closes without losing a request the system would drop. */
class WindowSlotTest {
    private val slot = WindowSlot()

    @Test
    fun itOpensShowsClosesAndGoesWithItsReasons() {
        assertFalse(slot.wanted)
        assertEquals(OPEN, slot.open("chupi"))
        assertTrue(slot.wanted)
        assertNull(slot.open("chupi"))
        assertEquals("chupi" to null, slot.shown())
        assertNull(slot.open("again"))
        assertEquals(CLOSE, slot.close("covered"))
        assertFalse(slot.wanted)
        assertNull(slot.close("globe"))
        assertEquals("covered" to null, slot.gone())
        assertNull(slot.close("off"))
    }

    @Test
    fun itTellsAWindowThePlayerClosedFromOneWeDid() {
        slot.open("chupi")
        slot.shown()
        // Its window bar: it goes with no close of ours on its way.
        assertFalse(slot.closeAsked)
        assertEquals("user" to null, slot.gone())
        slot.open("chupi")
        // Ours, while it opens and once it's closing.
        slot.close("room")
        assertTrue(slot.closeAsked)
        assertEquals("chupi" to CLOSE, slot.shown())
        assertTrue(slot.closeAsked)
        assertEquals("room" to null, slot.gone())
        assertFalse(slot.closeAsked)
    }

    @Test
    fun anOpenTheSystemDroppedCanBeAskedForAgain() {
        // The headset, 2026-11-26: an open sent while the app was paused never showed, and every later open waited on it.
        assertEquals(OPEN, slot.open("chupi"))
        assertNull(slot.open("chupi"))
        assertTrue(slot.abandonOpen())
        assertFalse(slot.wanted)
        assertEquals(OPEN, slot.open("chupi"))
        assertEquals("chupi" to null, slot.shown())
        // Only an open on its way can be dropped.
        assertFalse(slot.abandonOpen())
        assertTrue(slot.wanted)
    }

    @Test
    fun aCloseWhileOpeningWaitsForTheWindowToShow() {
        slot.open("chupi")
        assertNull(slot.close("off"))
        assertFalse(slot.wanted)
        assertEquals("chupi" to CLOSE, slot.shown())
        assertEquals("off" to null, slot.gone())
        // An open after the close, before the window showed, cancels the close.
        slot.open("chupi")
        slot.close("off")
        assertNull(slot.open("chupi"))
        assertEquals("chupi" to null, slot.shown())
    }

    @Test
    fun anOpenWhileClosingWaitsForTheWindowToGo() {
        slot.open("chupi")
        slot.shown()
        slot.close("covered")
        assertNull(slot.open("chupi"))
        assertTrue(slot.wanted)
        assertEquals("covered" to OPEN, slot.gone())
        assertEquals("chupi" to null, slot.shown())
    }

    @Test
    fun windowsWeDidNotAskForAreTheSystemsAndClosesTheUsers() {
        assertEquals("system" to null, slot.shown())
        assertEquals("user" to null, slot.gone())
    }
}
