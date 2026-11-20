package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.basemap.BasemapManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OceanRampTest {
    private val stops = listOf(RampStop(0, 0.0, 0.0, 0.0), RampStop(100, 0.1, 0.2, 0.3), RampStop(120, 0.2, 0.4, 0.6))

    @Test
    fun betweenStopsItInterpolatesAndPastThemItHolds() {
        val lut = OceanRamp.lut(stops)
        assertEquals(0.05, lut[50 * 3].toDouble(), 1e-6)
        assertEquals(0.15, lut[50 * 3 + 2].toDouble(), 1e-6)
        assertEquals(0.3, lut[110 * 3 + 1].toDouble(), 1e-6)
        // Past the last stop it holds; land gets nothing.
        assertEquals(0.6, lut[127 * 3 + 2].toDouble(), 1e-6)
        assertEquals(0.0, lut[128 * 3 + 2].toDouble(), 0.0)
        assertEquals(0.0, lut[255 * 3].toDouble(), 0.0)
        assertTrue(OceanRamp.lut(emptyList()).all { it == 0f })
    }

    @Test
    fun pixelsEncodeLinearOrSrgb() {
        val srgb = OceanRamp.pixels(stops, srgb = true)
        val linear = OceanRamp.pixels(stops, srgb = false)
        assertEquals(256, srgb.size)
        assertEquals(0xFF, srgb[127] ushr 24)
        assertEquals(153, linear[127] and 0xFF)
        assertEquals(203, srgb[127] and 0xFF)
        assertEquals(0, srgb[200] and 0xFFFFFF)
    }

    @Test
    fun theBundledRampIsBlueAtTheShoreAndDarkInTheAbyss() {
        val manifest = checkNotNull(BasemapManifest.parse(File(TestData.basemapDir, "manifest.json").readText()))
        val stops = checkNotNull(manifest.readableTerrain).rampStops
        assertEquals(12, stops.size)
        val shore = stops.last()
        assertTrue("$shore", shore.b > shore.g && shore.g > shore.r && shore.b > 0.1)
        assertTrue(stops.first().b < 0.01)
        // Bluer the shallower, from the abyss up to the shelves.
        val lut = OceanRamp.lut(stops)
        assertTrue(lut[110 * 3 + 2] > lut[60 * 3 + 2] && lut[60 * 3 + 2] > lut[20 * 3 + 2])
    }
}
