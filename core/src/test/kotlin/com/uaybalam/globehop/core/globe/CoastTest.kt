package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A flick's coast (2026-11-26): the hand's speed sets the turn rate, and friction stops it at zero speed. */
class CoastTest {
    private val geometry = GlobeGeometry.REFERENCE

    @Test
    fun aSlowReleaseDoesNotCoast() {
        // 0.05 m/s on the Globe level's 0.28 m sphere is about 10°/s, under COAST_MIN_DEG_PER_S.
        assertNull(Coast.fromRelease(0.05, 0, geometry, nowMs = 0))
        assertNull(Coast.fromRelease(-0.05, 0, geometry, nowMs = 0))
        assertNull(Coast.fromRelease(Double.NaN, 0, geometry, nowMs = 0))
    }

    @Test
    fun movingRightTurnsTheFocusWestAsTheDragDoes() {
        val coast = checkNotNull(Coast.fromRelease(0.5, 0, geometry, nowMs = 10))
        // deg(0.5 / 0.28) = 102.3°/s, westward.
        assertEquals(-102.3, coast.degPerS, 0.1)
        assertEquals(10L, coast.startMs)
        assertTrue(coast.turnedDeg(1000) < 0)
        assertTrue(checkNotNull(Coast.fromRelease(-0.5, 0, geometry, nowMs = 0)).degPerS > 0)
    }

    @Test
    fun aWildThrowIsCapped() {
        assertEquals(-GlobeConfig.COAST_MAX_DEG_PER_S, checkNotNull(Coast.fromRelease(9.0, 0, geometry, nowMs = 0)).degPerS, 1e-9)
    }

    @Test
    fun theSameHandTurnsACloserLevelMoreSlowly() {
        val globe = checkNotNull(Coast.fromRelease(1.0, 0, geometry, nowMs = 0))
        val closeUp = checkNotNull(Coast.fromRelease(1.0, LevelSpecs.MAX_LEVEL, geometry, nowMs = 0))
        assertTrue(kotlin.math.abs(closeUp.degPerS) < kotlin.math.abs(globe.degPerS))
    }

    @Test
    fun itSlowsSmoothlyAndStopsAtZeroSpeed() {
        val coast = Coast(startMs = 0, degPerS = 100.0)
        // τ ln(1 + ω0 / (a τ)) = 2 ln(1 + 100 / 24) = 3.284 s.
        assertEquals(3284L, coast.durationMs)
        assertEquals(100.0, coast.speedAt(0), 1e-9)
        assertEquals(0.0, coast.speedAt(coast.endMs), 0.05)
        assertEquals(0.0, coast.speedAt(coast.endMs + 5000), 0.0)
        // (ω0 + aτ) τ (1 − e^(−T/τ)) − aτ T: about 121° in all.
        assertEquals(121.2, coast.turnedDeg(coast.endMs), 0.2)
        assertEquals(coast.turnedDeg(coast.endMs), coast.turnedDeg(coast.endMs + 10_000), 0.0)
        var last = 0.0
        var lastSpeed = Double.MAX_VALUE
        for (t in 0L..coast.durationMs step 50) {
            val turned = coast.turnedDeg(t)
            val speed = coast.speedAt(t)
            assertTrue(turned >= last)
            assertTrue(speed <= lastSpeed)
            last = turned
            lastSpeed = speed
        }
    }

    @Test
    fun itsSpeedIsTheTurnsRate() {
        val coast = Coast(startMs = 1_000, degPerS = -150.0)
        for (t in listOf(1_000L, 1_500L, 2_400L, 3_000L)) {
            val rate = (coast.turnedDeg(t + 1) - coast.turnedDeg(t)) * 1000.0
            assertEquals(coast.speedAt(t), rate, 0.2)
        }
    }

    @Test
    fun itTurnsTheLongitudeAndWraps() {
        val coast = Coast(startMs = 0, degPerS = 100.0)
        assertEquals(170.0, coast.lonAt(170.0, 0), 1e-9)
        assertEquals(-180.0 + (170.0 + coast.turnedDeg(coast.endMs) - 180.0), coast.lonAt(170.0, coast.endMs), 1e-9)
        assertTrue(coast.done(coast.endMs))
        assertTrue(!coast.done(coast.endMs - 1))
    }

    @Test
    fun aHandSpeedForARateGivesThatRate() {
        for (level in LevelSpecs.ALL.indices) {
            val hand = Coast.handSpeedFor(60.0, level, geometry)
            assertEquals(60.0, checkNotNull(Coast.fromRelease(hand, level, geometry, nowMs = 0)).degPerS, 1e-9)
        }
    }
}
