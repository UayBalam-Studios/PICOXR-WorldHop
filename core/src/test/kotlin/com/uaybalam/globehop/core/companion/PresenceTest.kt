package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.config.CompanionConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 2026-11-29: whether Chupi is on the scene, and when Talk to Chupi may be used. */
class PresenceTest {
    private val here = PresenceFacts(wanted = true, expected = true, absence = null)

    private fun gone(why: Absence) = here.copy(absence = why)

    /** Looks at the scene once a second, from [from] for [seconds], as CompanionSession does. */
    private fun watch(s: PresenceState, facts: PresenceFacts, from: Long, seconds: Int): PresenceState =
        (0..seconds).fold(s) { state, i -> PresenceTracker.next(state, facts, from + i * 1_000L) }

    @Test
    fun switchedOffThereIsNothingToLookFor() {
        val s = watch(PresenceState(), PresenceFacts(wanted = false, expected = true, absence = Absence.NO_ROOM), 0L, 600)
        assertEquals(Presence.OFF, s.presence)
        assertFalse(s.missing)
    }

    @Test
    fun beforeTheGlobeOrInTheBackgroundItIsNotExpected() {
        val s = watch(PresenceState(), PresenceFacts(wanted = true, expected = false, absence = Absence.NO_ROOM), 0L, 600)
        assertEquals(Presence.WAITING, s.presence)
    }

    @Test
    fun aFirstArrivalGetsItsTimeThenItIsMissing() {
        val grace = (CompanionConfig.COMING_GRACE_MS / 1_000L).toInt()
        val coming = watch(PresenceState(), gone(Absence.NO_MODEL), 0L, grace - 1)
        assertEquals(Presence.COMING, coming.presence)
        val missing = PresenceTracker.next(coming, gone(Absence.NO_MODEL), CompanionConfig.COMING_GRACE_MS)
        assertEquals(Presence.MISSING, missing.presence)
        assertEquals(Absence.NO_MODEL, missing.absence)
    }

    @Test
    fun oneThatWasHereIsMissingSooner() {
        val on = PresenceTracker.next(PresenceState(), here, 0L)
        assertEquals(Presence.ON_SCENE, on.presence)
        val grace = (CompanionConfig.LOST_GRACE_MS / 1_000L).toInt()
        val just = watch(on, gone(Absence.NO_ROOM), 10_000L, grace - 1)
        assertEquals(Presence.ON_SCENE, just.presence)
        assertTrue(watch(on, gone(Absence.NO_ROOM), 10_000L, grace).missing)
        assertTrue(CompanionConfig.LOST_GRACE_MS < CompanionConfig.COMING_GRACE_MS)
    }

    @Test
    fun aBriefAbsenceIsForgotten() {
        val on = PresenceTracker.next(PresenceState(), here, 0L)
        val blink = watch(on, gone(Absence.NO_FRAMES), 1_000L, 2)
        val back = PresenceTracker.next(blink, here, 4_000L)
        assertEquals(Presence.ON_SCENE, back.presence)
        assertNull(back.absentSinceMs)
        // The next absence starts its own count.
        assertFalse(watch(back, gone(Absence.NO_FRAMES), 5_000L, 2).missing)
    }

    @Test
    fun missingLastsUntilItIsSeenAgainCalledOrNotExpected() {
        val missing = PresenceState(Presence.MISSING, Absence.HIDDEN, 0L, CompanionConfig.LOST_GRACE_MS)
        assertTrue(watch(missing, gone(Absence.NO_ROOM), 10_000L, 600).missing)
        assertEquals(Absence.NO_ROOM, PresenceTracker.next(missing, gone(Absence.NO_ROOM), 10_000L).absence)
        assertEquals(Presence.ON_SCENE, PresenceTracker.next(missing, here, 10_000L).presence)
        assertEquals(Presence.WAITING, PresenceTracker.next(missing, gone(Absence.NO_ROOM).copy(expected = false), 10_000L).presence)
        assertEquals(Presence.OFF, PresenceTracker.next(missing, gone(Absence.NO_ROOM).copy(wanted = false), 10_000L).presence)
    }

    @Test
    fun calledBackItGetsAFirstArrivalsTimeAgainAndIsMissingIfItNeverComes() {
        val called = PresenceTracker.called(1_000L)
        assertEquals(Presence.COMING, called.presence)
        val grace = (CompanionConfig.COMING_GRACE_MS / 1_000L).toInt()
        assertEquals(Presence.COMING, watch(called, gone(Absence.NO_ROOM), 1_000L, grace - 1).presence)
        assertTrue(watch(called, gone(Absence.NO_ROOM), 1_000L, grace).missing)
        // The wait for the call itself outlasts that, so a Chupi that comes late is still called to its perch.
        assertTrue(CompanionConfig.SUMMON_WAIT_MS >= CompanionConfig.COMING_GRACE_MS)
    }

    @Test
    fun aChupiThePlayerSentOffIsNeverMissing() {
        val s = watch(PresenceState(Presence.ON_SCENE), gone(Absence.HIDDEN).copy(dismissed = true), 0L, 600)
        assertEquals(Presence.DISMISSED, s.presence)
        assertFalse(s.missing)
        // Called back, it gets a first arrival's time; switched off, it's off.
        assertEquals(Presence.COMING, watch(PresenceTracker.called(1_000L), gone(Absence.HIDDEN), 1_000L, 3).presence)
        assertEquals(Presence.OFF, PresenceTracker.next(s, gone(Absence.HIDDEN).copy(dismissed = true, wanted = false), 0L).presence)
    }

    @Test
    fun sentOffTheButtonBringsItBackAtAnyTimeWithNoNote() {
        for (walkthrough in listOf(false, true)) {
            for (panel in listOf(false, true)) {
                val b = ChupiButton.of(Presence.DISMISSED, walkthrough, panel)
                assertTrue("walkthrough=$walkthrough panel=$panel", b.usable)
                assertFalse("walkthrough=$walkthrough panel=$panel", b.tip)
            }
        }
    }

    private val notGone = Presence.entries - setOf(Presence.MISSING, Presence.DISMISSED)

    @Test
    fun theWalkThroughLocksTheButtonWhileChupiIsHereComingOrOff() {
        for (presence in notGone) {
            for (panel in listOf(false, true)) {
                val b = ChupiButton.of(presence, walkthrough = true, panelOpen = panel)
                assertFalse("$presence panel=$panel", b.usable)
                assertFalse("$presence panel=$panel", b.tip)
            }
        }
    }

    @Test
    fun aMissingChupiAlwaysUnlocksTheButtonAndShowsTheNote() {
        for (walkthrough in listOf(false, true)) {
            for (panel in listOf(false, true)) {
                val b = ChupiButton.of(Presence.MISSING, walkthrough, panel)
                assertTrue("walkthrough=$walkthrough panel=$panel", b.usable)
                assertTrue("walkthrough=$walkthrough panel=$panel", b.tip)
            }
        }
    }

    @Test
    fun afterTheWalkThroughTheButtonWaitsOnlyForTheDatePanel() {
        for (presence in notGone) {
            assertTrue("$presence", ChupiButton.of(presence, walkthrough = false, panelOpen = false).usable)
            assertFalse("$presence", ChupiButton.of(presence, walkthrough = false, panelOpen = true).usable)
            assertFalse("$presence", ChupiButton.of(presence, walkthrough = false, panelOpen = false).tip)
        }
    }
}
