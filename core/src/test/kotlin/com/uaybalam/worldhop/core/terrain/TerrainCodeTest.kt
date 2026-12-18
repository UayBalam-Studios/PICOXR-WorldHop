package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TerrainCodeTest {
    @Test
    fun belowOneTwentyEightIsWater() {
        assertTrue(TerrainCode.isWater(0))
        assertTrue(TerrainCode.isWater(127))
        assertFalse(TerrainCode.isWater(128))
        assertEquals(0.0, TerrainCode.landMeters(100), 0.0)
        assertEquals(0.0, TerrainCode.depthMeters(200), 0.0)
        assertEquals(0.0, TerrainCode.depthMeters(TerrainCode.SHORE), 0.0)
        assertEquals(0.0, TerrainCode.landMeters(TerrainCode.SEA_LEVEL), 0.0)
    }

    @Test
    fun theEndsAreTheRange() {
        assertEquals(6400.0, TerrainCode.landMeters(255), 1e-9)
        assertEquals(8000.0, TerrainCode.depthMeters(0), 1e-9)
        assertEquals(255, TerrainCode.encode(9000.0))
        assertEquals(0, TerrainCode.encode(-11000.0))
        assertEquals(128, TerrainCode.encode(0.0))
    }

    @Test
    fun everyCodeRoundTrips() {
        // 127 is the shore, depths under 0.12 m; 0 m itself encodes as land.
        for (code in (0..255) - TerrainCode.SHORE) assertEquals("$code", code, TerrainCode.encode(TerrainCode.meters(code)))
    }

    @Test
    fun theStepsAreFinestNearSeaLevel() {
        fun step(meters: Double): Double {
            val code = TerrainCode.encode(meters)
            return TerrainCode.landMeters(code + 1) - TerrainCode.landMeters(code)
        }
        assertEquals(18.0, step(200.0), 1.0)
        assertEquals(80.0, step(4000.0), 2.0)
        // Lake Titicaca's surface, 3,812 m, reads back within a step (the self-test read 3,811 m in the bundled tiles).
        assertEquals(226, TerrainCode.encode(3812.0))
        assertEquals(3812.0, TerrainCode.landMeters(226), 2.0)
    }

    @Test
    fun theTableMatchesTheFormula() {
        for (code in 0..255) assertEquals(TerrainCode.landMeters(code), TerrainCode.LAND_METERS[code].toDouble(), 1e-3)
    }

    @Test
    fun theBundledWorldReadsTheRightHeights() {
        val world = TestData.terrainWorld
        assertEquals(2048, world.width)
        assertEquals(1024, world.height)
        // t0's 19.5 km pixels are means: the Altiplano, Kansas, and water in the mid-Pacific.
        assertEquals(3800.0, world.landAt(-15.8, -69.4), 300.0)
        assertEquals(500.0, world.landAt(38.5, -98.0), 120.0)
        assertTrue(TerrainCode.isWater(world.code(world.column(-150.0).toInt(), world.row(0.0).toInt())))
        assertTrue(world.maxLandWithin(27.99, 86.93, 0.5) > 5000.0)
    }
}
