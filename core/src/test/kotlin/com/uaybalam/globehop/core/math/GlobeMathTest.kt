package com.uaybalam.globehop.core.math

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class GlobeMathTest {
    private fun assertVec(expected: Vec3, actual: Vec3, tolerance: Double = 1e-6) {
        assertEquals(expected.x, actual.x, tolerance)
        assertEquals(expected.y, actual.y, tolerance)
        assertEquals(expected.z, actual.z, tolerance)
    }

    @Test
    fun unitVectors() {
        assertVec(Vec3(0.0, 0.0, 1.0), GlobeMath.unit(0.0, 0.0))
        assertVec(Vec3(1.0, 0.0, 0.0), GlobeMath.unit(0.0, 90.0))
        assertVec(Vec3(0.0, 1.0, 0.0), GlobeMath.unit(90.0, 0.0))
        assertVec(Vec3(0.0, 1.0, 0.0), GlobeMath.unit(90.0, 137.0))
    }

    @Test
    fun orientationMapsFocusToForward() {
        val foci =
            listOf(
                LatLon(0.0, 0.0),
                LatLon(32.541043, -116.969976),
                LatLon(-33.9461, 151.177),
                LatLon(70.0, 179.9),
                LatLon(-70.0, -179.9),
            )
        for (focus in foci) {
            assertVec(Vec3.FORWARD, GlobeMath.toView(focus, GlobeMath.unit(focus)))
        }
    }

    @Test
    fun fromToTurnsOneDirectionOntoAnother() {
        for (to in listOf(GlobeMath.unit(32.54, -116.97), GlobeMath.unit(-45.0, 150.0), Vec3(0.0, -1.0, 0.0), Vec3.UP)) {
            assertVec(to, Quat.fromTo(Vec3.UP, to).rotate(Vec3.UP))
        }
    }

    @Test
    fun orientationIntoMatchesOrientation() {
        val out = DoubleArray(4)
        for (focus in listOf(LatLon(32.54, -116.97), LatLon(-70.0, 179.9), LatLon(0.0, 0.0))) {
            GlobeMath.orientationInto(focus.lat, focus.lon, out)
            val q = GlobeMath.orientation(focus)
            assertEquals(q.x, out[0], 1e-12)
            assertEquals(q.y, out[1], 1e-12)
            assertEquals(q.z, out[2], 1e-12)
            assertEquals(q.w, out[3], 1e-12)
        }
    }

    @Test
    fun northStaysUp() {
        val up = GlobeMath.toView(LatLon(40.0, -100.0), Vec3.UP)
        assertEquals(0.0, up.x, 1e-6)
        assertTrue(up.y > 0)
    }

    @Test
    fun roundTripThroughViewFrame() {
        val random = Random(1_000)
        repeat(1_000) {
            val focus = LatLon(random.nextDouble(-70.0, 70.0), random.nextDouble(-180.0, 180.0))
            // Stay off the poles, where longitude is undefined.
            val point = LatLon(random.nextDouble(-89.0, 89.0), random.nextDouble(-180.0, 180.0))
            val u = GlobeMath.toView(focus, GlobeMath.unit(point))
            val back = GlobeMath.latLonAtView(focus, u)
            assertEquals(point.lat, back.lat, 1e-4)
            assertEquals(0.0, abs(GlobeMath.wrap180(point.lon - back.lon)), 1e-4)
        }
    }

    @Test
    fun wrap180() {
        assertEquals(-170.0, GlobeMath.wrap180(190.0), 1e-9)
        assertEquals(170.0, GlobeMath.wrap180(-190.0), 1e-9)
        assertEquals(180.0, GlobeMath.wrap180(180.0), 1e-9)
        assertEquals(0.0, GlobeMath.wrap180(360.0), 1e-9)
    }
}
