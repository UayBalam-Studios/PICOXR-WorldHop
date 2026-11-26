package com.uaybalam.globehop.core.globe

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The airport dots fade out while the user turns the globe and back in once it rests (2026-11-26). */
class DotsVeilTest {
    @Test
    fun theDotsStartShown() {
        val veil = DotsVeil(outMs = 200, inMs = 400)
        assertEquals(1.0, veil.alphaAt(0), 0.0)
        assertFalse(veil.hidden)
        assertFalse(veil.fading(0))
        assertFalse(veil.set(hide = false, nowMs = 0))
    }

    @Test
    fun theyFadeOutThenBackIn() {
        val veil = DotsVeil(outMs = 200, inMs = 400)
        assertTrue(veil.set(hide = true, nowMs = 1_000))
        assertTrue(veil.fading(1_000))
        assertEquals(1.0, veil.alphaAt(1_000), 1e-9)
        assertEquals(0.5, veil.alphaAt(1_100), 1e-9)
        assertEquals(0.0, veil.alphaAt(1_200), 1e-9)
        assertFalse(veil.fading(1_200))
        assertFalse(veil.set(hide = true, nowMs = 1_300))

        assertTrue(veil.set(hide = false, nowMs = 2_000))
        assertEquals(0.0, veil.alphaAt(2_000), 1e-9)
        assertEquals(0.5, veil.alphaAt(2_200), 1e-9)
        assertEquals(1.0, veil.alphaAt(2_400), 1e-9)
        assertFalse(veil.fading(2_400))
    }

    @Test
    fun turningAgainMidFadeReversesFromWhereItGot() {
        val veil = DotsVeil(outMs = 200, inMs = 400)
        veil.set(hide = true, nowMs = 0)
        val reached = veil.alphaAt(100)
        assertEquals(0.5, reached, 1e-9)
        veil.set(hide = false, nowMs = 100)
        assertEquals(reached, veil.alphaAt(100), 1e-9)
        // Half the way back takes half of inMs.
        assertTrue(veil.fading(299))
        assertEquals(1.0, veil.alphaAt(300), 1e-9)
        assertFalse(veil.fading(300))
    }

    @Test
    fun reduceMotionHidesAndShowsAtOnce() {
        val veil = DotsVeil(outMs = 200, inMs = 400)
        veil.set(hide = true, nowMs = 0, instant = true)
        assertEquals(0.0, veil.alphaAt(0), 0.0)
        assertFalse(veil.fading(0))
        veil.set(hide = false, nowMs = 10, instant = true)
        assertEquals(1.0, veil.alphaAt(10), 0.0)
    }

    @Test
    fun aRetimeAppliesFromTheNextChange() {
        val veil = DotsVeil(outMs = 200, inMs = 400)
        veil.outMs = 1000
        veil.inMs = 2000
        veil.set(hide = true, nowMs = 0)
        assertEquals(0.5, veil.alphaAt(500), 1e-9)
        veil.set(hide = false, nowMs = 1000)
        assertEquals(0.5, veil.alphaAt(2000), 1e-9)
    }

    @Test
    fun theDefaultsAreTheConfigs() {
        val veil = DotsVeil()
        assertEquals(com.uaybalam.globehop.core.config.GlobeConfig.DOTS_FADE_OUT_MS, veil.outMs)
        assertEquals(com.uaybalam.globehop.core.config.GlobeConfig.DOTS_FADE_IN_MS, veil.inMs)
    }

    @Test
    fun theFadeEasesInAndOut() {
        val veil = DotsVeil(outMs = 1000, inMs = 1000)
        veil.set(hide = true, nowMs = 0)
        // Smoothstep: slow at both ends.
        assertTrue(1.0 - veil.alphaAt(100) < 0.1)
        assertTrue(veil.alphaAt(900) < 0.1)
        assertTrue(veil.alphaAt(900) > 0.0)
    }
}
