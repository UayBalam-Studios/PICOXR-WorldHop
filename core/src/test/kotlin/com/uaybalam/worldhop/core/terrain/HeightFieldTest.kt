package com.uaybalam.worldhop.core.terrain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HeightFieldTest {
    /** A grid of codes for the heights [meters] (row-major), one pixel a degree from (latNorth, lonWest). */
    private fun field(width: Int, height: Int, latNorth: Double = 10.0, lonWest: Double = 20.0, meters: (Int, Int) -> Double): HeightField {
        val codes = ByteArray(width * height) { TerrainCode.encode(meters(it % width, it / width)).toByte() }
        return HeightField(codes, width, height, latNorth, lonWest, pxPerDegLat = 1.0, pxPerDegLon = 1.0)
    }

    @Test
    fun pixelCentersReadTheirOwnHeight() {
        val f = field(4, 3) { x, y -> 1000.0 * (x + 1) + 100.0 * y }
        // Row 0's centers are half a degree south of latNorth; column 0's half a degree east of lonWest.
        assertEquals(f.land[0].toDouble(), f.landAt(9.5, 20.5), 1e-3)
        assertEquals(f.land[2 * 4 + 3].toDouble(), f.landAt(7.5, 23.5), 1e-3)
        assertFalse(f.wrapsLon)
    }

    @Test
    fun betweenCentersItInterpolates() {
        val f = field(3, 2) { x, _ -> if (x == 0) 1000.0 else 3000.0 }
        val midway = f.landAt(9.5, 21.0)
        assertEquals((f.land[0] + f.land[1]) / 2.0, midway, 1e-3)
    }

    @Test
    fun aRegionClampsAtItsEdges() {
        val f = field(3, 2) { x, _ -> 500.0 * (x + 1) }
        assertEquals(f.land[0].toDouble(), f.landAt(9.5, 15.0), 1e-3)
        assertEquals(f.land[2].toDouble(), f.landAt(9.5, 40.0), 1e-3)
        assertEquals(f.land[0].toDouble(), f.landAt(30.0, 20.5), 1e-3)
    }

    @Test
    fun theWorldWrapsInLongitude() {
        val codes = ByteArray(8 * 4) { TerrainCode.encode(if (it % 8 == 0) 2000.0 else if (it % 8 == 7) 1000.0 else 0.0).toByte() }
        val world = HeightField.world(codes, 8, 4)
        assertTrue(world.wrapsLon)
        // 45° a pixel: column 0's center is at -157.5 and column 7's at 157.5; ±180 lies midway between them.
        val seam = (world.land[0] + world.land[7]) / 2.0
        assertEquals(seam, world.landAt(22.5, 180.0), 1e-3)
        assertEquals(seam, world.landAt(22.5, -180.0), 1e-3)
        assertEquals(world.land[0].toDouble(), world.landAt(22.5, -157.5), 1e-3)
    }

    @Test
    fun theHighestLandWithinAReach() {
        val f = field(9, 9, latNorth = 4.5, lonWest = -4.5) { x, y -> if (x == 6 && y == 4) 5000.0 else 100.0 }
        // The peak's pixel center is (0, 2): within 2.1° of (0, 0), not within 1.5°.
        assertEquals(f.land[4 * 9 + 6].toDouble(), f.maxLandWithin(0.0, 0.0, 2.1), 1e-3)
        assertEquals(f.land[0].toDouble(), f.maxLandWithin(0.0, 0.0, 1.5), 1e-3)
        // With no pixel center inside the reach, the pixel underneath.
        assertEquals(f.land[4 * 9 + 6].toDouble(), f.maxLandWithin(0.0, 2.0, 0.1), 1e-3)
    }

    @Test
    fun theHighestValueWithinAReach() {
        // D46: the same reach over a smoothed grid's values.
        val f = field(9, 9, latNorth = 4.5, lonWest = -4.5) { _, _ -> 100.0 }
        val values = FloatArray(81) { if (it == 4 * 9 + 6) 3210f else 7f }
        assertEquals(3210.0, f.maxWithin(values, 0.0, 0.0, 2.1), 0.0)
        assertEquals(7.0, f.maxWithin(values, 0.0, 0.0, 1.5), 0.0)
        assertEquals(3210.0, f.maxWithin(values, 0.0, 2.0, 0.1), 0.0)
    }

    @Test
    fun smoothingAveragesABox() {
        val flat = field(5, 5) { _, _ -> 1500.0 }
        assertTrue(flat.smoothed(3).all { kotlin.math.abs(it - flat.land[0]) < 1e-3 })
        val peak = field(5, 5) { x, y -> if (x == 2 && y == 2) 6400.0 else 0.0 }
        val s = peak.smoothed(3)
        assertEquals(6400.0 / 9, s[2 * 5 + 2].toDouble(), 1e-2)
        assertEquals(6400.0 / 9, s[1 * 5 + 1].toDouble(), 1e-2)
        assertEquals(0.0, s[0].toDouble(), 1e-6)
        assertEquals(peak.land.toList(), peak.smoothed(1).toList())
    }
}
