package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.math.Quat
import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.acos

class OrientationAnimatorTest {
    private val tij = LatLon(32.54104, -116.96998)
    private val cun = LatLon(21.04082, -86.87347)

    private fun angle(a: LatLon, b: LatLon) = acos((GlobeMath.unit(a) dot GlobeMath.unit(b)).coerceIn(-1.0, 1.0))

    private fun assertLatLon(expected: LatLon, actual: LatLon) {
        assertEquals(expected.lat, actual.lat, 1e-9)
        assertEquals(0.0, abs(GlobeMath.wrap180(expected.lon - actual.lon)), 1e-9)
    }

    @Test
    fun startsAtTheStartAndLandsOnTheTarget() {
        val animator = OrientationAnimator(tij, cun)
        assertLatLon(tij, animator.focusAt(0))
        assertLatLon(cun, animator.focusAt(animator.durationMs))
        assertLatLon(cun, animator.focusAt(animator.durationMs + 500))
    }

    @Test
    fun durationFollowsTheSpeedWithinTheClamp() {
        assertEquals(1_200L, OrientationAnimator(LatLon(0.0, 0.0), LatLon(0.0, 180.0)).durationMs)
        assertEquals(400L, OrientationAnimator(LatLon(0.0, 0.0), LatLon(0.0, 30.0)).durationMs)
        assertEquals(800L, OrientationAnimator(LatLon(0.0, 0.0), LatLon(0.0, 120.0)).durationMs)
    }

    @Test
    fun theAngleToTheTargetDecreasesMonotonically() {
        val flights = listOf(tij to cun, LatLon(0.0, 0.0) to LatLon(0.0, 180.0), LatLon(60.0, 10.0) to LatLon(-45.0, 150.0))
        for ((from, to) in flights) {
            val animator = OrientationAnimator(from, to)
            var previous = angle(animator.focusAt(0), to)
            for (t in 20L..animator.durationMs step 20L) {
                val current = angle(animator.focusAt(t), to)
                assertTrue("$from → $to at $t ms", current < previous || current < 1e-9)
                previous = current
            }
            assertEquals(0.0, angle(animator.focusAt(animator.durationMs), to), 1e-9)
        }
    }

    @Test
    fun sampleIntoIsTheOrientationOfTheFocus() {
        val animator = OrientationAnimator(LatLon(60.0, 10.0), LatLon(-45.0, 150.0))
        val out = DoubleArray(4)
        for (t in listOf(0L, animator.durationMs / 3, animator.durationMs / 2, animator.durationMs)) {
            val landed = animator.sampleInto(t, out)
            assertEquals(t >= animator.durationMs, landed)
            val expected = GlobeMath.orientation(animator.focusAt(t))
            assertEquals(expected.x, out[0], 1e-9)
            assertEquals(expected.y, out[1], 1e-9)
            assertEquals(expected.z, out[2], 1e-9)
            assertEquals(expected.w, out[3], 1e-9)
        }
    }

    @Test
    fun northStaysUpMidFlight() {
        val animator = OrientationAnimator(LatLon(60.0, 10.0), LatLon(-45.0, 150.0))
        val out = DoubleArray(4)
        assertFalse(animator.sampleInto(animator.durationMs / 2, out))
        val up = Quat(out[0], out[1], out[2], out[3]).rotate(Vec3.UP)
        assertEquals(0.0, up.x, 1e-9)
        assertTrue(up.y > 0)
    }
}
