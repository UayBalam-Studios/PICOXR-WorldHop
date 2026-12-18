package com.uaybalam.worldhop.core.globe

import org.junit.Assert.assertEquals
import org.junit.Test

/** The hand's speed as a drag is let go (2026-11-26). */
class DragVelocityTest {
    @Test
    fun aSteadyHandReadsItsSpeed() {
        val v = DragVelocity(windowMs = 100)
        v.start(0)
        var x = 0.0
        for (t in 11L..550L step 11) {
            x = t / 1000.0
            v.add(t, x)
        }
        assertEquals(1.0, v.speedAt(550, x), 1e-6)
    }

    @Test
    fun aHandHeldStillBeforeLettingGoReadsZero() {
        val v = DragVelocity(windowMs = 100)
        v.start(0)
        for (t in 10L..300L step 10) v.add(t, t / 1000.0)
        // No events while it's still: let go 250 ms later.
        assertEquals(0.0, v.speedAt(550, 0.3), 1e-9)
        // Events while it's still, at the same x.
        val w = DragVelocity(windowMs = 100)
        w.start(0)
        for (t in 10L..300L step 10) w.add(t, t / 1000.0)
        for (t in 310L..550L step 10) w.add(t, 0.3)
        assertEquals(0.0, w.speedAt(550, 0.3), 1e-9)
    }

    @Test
    fun onlyTheLastWindowCounts() {
        val v = DragVelocity(windowMs = 100)
        v.start(0)
        var x = 0.0
        // Fast to the right, then slower for the last 200 ms.
        for (t in 10L..300L step 10) {
            x += 0.02
            v.add(t, x)
        }
        for (t in 310L..500L step 10) {
            x += 0.002
            v.add(t, x)
        }
        assertEquals(0.2, v.speedAt(500, x), 1e-6)
    }

    @Test
    fun aQuickFlickUsesTheDragsStart() {
        val v = DragVelocity(windowMs = 100)
        v.start(1_000)
        v.add(1_020, -0.02)
        v.add(1_040, -0.05)
        assertEquals(-1.25, v.speedAt(1_040, -0.05), 1e-9)
    }

    @Test
    fun aReleaseAsItStartsReadsZero() {
        val v = DragVelocity()
        assertEquals(0.0, v.speedAt(10, 0.0), 0.0)
        v.start(10)
        assertEquals(0.0, v.speedAt(10, 0.0), 0.0)
    }

    @Test
    fun aLongDragKeepsItsLatestSamples() {
        val v = DragVelocity(windowMs = 100)
        v.start(0)
        var x = 0.0
        for (t in 5L..5_000L step 5) {
            x = -t / 2000.0
            v.add(t, x)
        }
        assertEquals(-0.5, v.speedAt(5_000, x), 1e-6)
    }
}
