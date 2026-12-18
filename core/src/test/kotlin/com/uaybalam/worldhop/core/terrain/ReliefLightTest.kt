package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Test

class ReliefLightTest {
    private val foci = listOf(LatLon(0.0, 0.0), LatLon(0.0, 90.0), LatLon(35.0, -120.0), LatLon(-62.0, 170.0), LatLon(70.0, 10.0))

    @Test
    fun theLightIsTheViewersAtTheFocus() {
        // Seen from the focus, the light keeps its place: upper left, toward the viewer, however the globe is turned.
        for (focus in foci) {
            val light = ReliefLight.globeDir(GlobeMath.orientation(focus))
            val n = GlobeMath.unit(focus)
            val east = Vec3(Math.cos(Math.toRadians(focus.lon)), 0.0, -Math.sin(Math.toRadians(focus.lon)))
            val north = n cross east
            assertEquals("$focus toward", ReliefLight.VIEW.z, light dot n, 1e-12)
            assertEquals("$focus up", ReliefLight.VIEW.y, light dot north, 1e-12)
            assertEquals("$focus right", ReliefLight.VIEW.x, light dot east, 1e-12)
        }
    }

    @Test
    fun aQuarterTurnOfTheGlobeTurnsTheLightAQuarterTheOtherWay() {
        val atZero = ReliefLight.globeDir(GlobeMath.orientation(LatLon(0.0, 0.0)))
        val turned = ReliefLight.globeDir(GlobeMath.orientation(LatLon(0.0, 90.0)))
        assertEquals(ReliefLight.VIEW.x, atZero.x, 1e-12)
        assertEquals(ReliefLight.VIEW.y, atZero.y, 1e-12)
        assertEquals(ReliefLight.VIEW.z, atZero.z, 1e-12)
        // Facing 90°E instead of 0°: the light swings round +y by 90°, (x, y, z) -> (z, y, -x).
        assertEquals(atZero.z, turned.x, 1e-12)
        assertEquals(atZero.y, turned.y, 1e-12)
        assertEquals(-atZero.x, turned.z, 1e-12)
    }

    @Test
    fun theAllocationFreePathMatches() {
        val q = DoubleArray(4)
        val out = DoubleArray(3)
        for (focus in foci) {
            GlobeMath.orientationInto(focus.lat, focus.lon, q)
            ReliefLight.globeDirInto(q, out)
            val expected = ReliefLight.globeDir(GlobeMath.orientation(focus))
            assertEquals(expected.x, out[0], 1e-12)
            assertEquals(expected.y, out[1], 1e-12)
            assertEquals(expected.z, out[2], 1e-12)
        }
    }
}
