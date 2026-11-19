package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.config.ReliefConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class TerrainSlopesTest {
    private val metersPerDeg = ReliefConfig.EARTH_RADIUS_M * PI / 180.0

    private fun field(meters: (Int, Int) -> Double, ppd: Double = 10.0, latNorth: Double = 0.25): HeightField {
        val codes = ByteArray(5 * 5) { TerrainCode.encode(meters(it % 5, it / 5)).toByte() }
        return HeightField(codes, 5, 5, latNorth, 0.0, ppd, ppd)
    }

    private val world = ReliefConfig.SLOPE_MAX_WORLD

    @Test
    fun theEncodingIsASquareRootAroundOneTwentyEight() {
        assertEquals(128, TerrainSlopes.encode(0.0, world))
        assertEquals(255, TerrainSlopes.encode(world, world))
        assertEquals(1, TerrainSlopes.encode(-world, world))
        assertEquals(255, TerrainSlopes.encode(2.0, world))
        var last = Double.NEGATIVE_INFINITY
        for (byte in 1..255) {
            val s = TerrainSlopes.decode(byte, world)
            assertTrue(s > last)
            assertEquals(byte, TerrainSlopes.encode(s, world))
            last = s
        }
        // Gentle slopes keep fine steps on the world's scale: about 0.0005 a step at 0.01.
        val at = TerrainSlopes.encode(0.01, world)
        assertTrue(TerrainSlopes.decode(at + 1, world) - TerrainSlopes.decode(at, world) < 0.0006)
    }

    @Test
    fun anEastwardRampHasItsSlope() {
        val f = field({ x, _ -> 1000.0 + 300.0 * x })
        val out = DoubleArray(2)
        TerrainSlopes.slopeAt(f, 2, 2, out)
        val dx = metersPerDeg / 10.0
        assertEquals((f.land[2 * 5 + 3] - f.land[2 * 5 + 1]) / (2 * dx), out[0], 1e-9)
        assertEquals(0.0, out[1], 1e-9)
        assertTrue(out[0] > 0)
    }

    @Test
    fun aNorthwardRampHasItsSlope() {
        // Row 0 is north: heights fall southward.
        val f = field({ _, y -> 3000.0 - 400.0 * y })
        val out = DoubleArray(2)
        TerrainSlopes.slopeAt(f, 2, 2, out)
        val dy = metersPerDeg / 10.0
        assertEquals((f.land[1 * 5 + 2] - f.land[3 * 5 + 2]) / (2 * dy), out[1], 1e-9)
        assertEquals(0.0, out[0], 1e-9)
    }

    @Test
    fun eastSlopesWidenWithLatitude() {
        // At 60°N a degree of longitude is half as long, so the same rise is twice as steep.
        val equator = DoubleArray(2).also { TerrainSlopes.slopeAt(field({ x, _ -> 500.0 * x }), 2, 2, it) }
        val north = DoubleArray(2).also { TerrainSlopes.slopeAt(field({ x, _ -> 500.0 * x }, latNorth = 60.25), 2, 2, it) }
        assertEquals(2.0, north[0] / equator[0], 0.02)
    }

    @Test
    fun waterIsFlat() {
        val f = field({ x, _ -> if (x == 2) -3000.0 else 2000.0 * x })
        val out = DoubleArray(2)
        TerrainSlopes.slopeAt(f, 2, 2, out)
        assertEquals(0.0, out[0], 0.0)
        assertEquals(0.0, out[1], 0.0)
    }

    @Test
    fun theTexturePacksSlopesAndCode() {
        val f = field({ x, _ -> 1000.0 + 300.0 * x })
        val pixels = TerrainSlopes.texture(f, ReliefConfig.SLOPE_MAX_REGION)
        val p = pixels[2 * 5 + 2]
        val out = DoubleArray(2).also { TerrainSlopes.slopeAt(f, 2, 2, it) }
        assertEquals(0xFF, p ushr 24)
        assertEquals(TerrainSlopes.encode(out[0], ReliefConfig.SLOPE_MAX_REGION), (p shr 16) and 0xFF)
        assertEquals(TerrainSlopes.encode(out[1], ReliefConfig.SLOPE_MAX_REGION), (p shr 8) and 0xFF)
        assertEquals(f.code(2, 2), p and 0xFF)
    }
}
