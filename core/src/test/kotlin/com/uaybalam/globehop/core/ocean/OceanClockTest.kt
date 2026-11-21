package com.uaybalam.globehop.core.ocean

import com.uaybalam.globehop.core.config.OceanConfig
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sqrt

class OceanClockTest {
    private val look = OceanConfig.TODAY
    private fun phases(clock: OceanClock) = DoubleArray(look.trains.size).also(clock::phasesInto)

    private fun warp(clock: OceanClock) = DoubleArray(3).also(clock::warpOffsetInto)

    @Test
    fun theTrainsStartAtTheirPhasesAndTurnAtTheirSpeeds() {
        val clock = OceanClock(look)
        assertArrayEquals(look.trains.map { it.phase0 }.toDoubleArray(), phases(clock), 0.0)
        clock.advance(0)
        clock.advance(50)
        val after = phases(clock)
        look.trains.forEachIndexed { i, t ->
            val expected = ((t.phase0 - t.omega * 0.05) % (2 * PI) + 2 * PI) % (2 * PI)
            assertEquals("train $i", expected, after[i], 1e-9)
        }
    }

    @Test
    fun thePhasesAndTheWarpStayBounded() {
        val clock = OceanClock(look)
        var t = 0L
        repeat(20_000) {
            clock.advance(t)
            t += 16
        }
        assertTrue(phases(clock).all { it >= 0 && it < 2 * PI })
        val w = warp(clock)
        assertEquals(OceanConfig.WARP_DRIFT_RADIUS, sqrt(w[0] * w[0] + w[1] * w[1]), 1e-9)
        assertEquals(0.0, w[2], 0.0)
    }

    @Test
    fun aPauseHoldsThePhasesAndAResumeContinuesWithoutAJump() {
        val clock = OceanClock(look)
        clock.advance(0)
        clock.advance(1_000)
        val before = phases(clock)
        clock.pause()
        // An hour in the background: the first step after it moves nothing.
        clock.advance(3_600_000)
        assertArrayEquals(before, phases(clock), 0.0)
        clock.advance(3_600_016)
        val after = phases(clock)
        val expected = (((before[0] - look.trains[0].omega * 0.016) % (2 * PI)) + 2 * PI) % (2 * PI)
        assertEquals(expected, after[0], 1e-9)
    }

    @Test
    fun aStallStepsAtMostMaxStep() {
        val a = OceanClock(look)
        a.advance(0)
        a.advance(5_000)
        val b = OceanClock(look)
        b.advance(0)
        b.advance(OceanConfig.MAX_STEP_MS)
        assertArrayEquals(phases(b), phases(a), 1e-12)
    }

    @Test
    fun aNewLookChangesTheSpeedsNotThePhases() {
        val clock = OceanClock(look)
        clock.advance(0)
        clock.advance(500)
        val before = phases(clock)
        clock.use(look.copy(waveSpeed = 0.0))
        clock.advance(1_000)
        assertArrayEquals(before, phases(clock), 0.0)
    }

    @Test
    fun theWavesKeepMovingAtTheirOwnSpeedsWhileTheGlobeTurns() {
        // D48: no turn fade any more (the human's choice: nothing changes as you turn it); the clock knows only time.
        val a = OceanClock(look)
        val b = OceanClock(look)
        var t = 0L
        repeat(120) {
            t += 16
            a.advance(t)
            b.advance(t)
        }
        assertArrayEquals(phases(a), phases(b), 0.0)
    }
}
