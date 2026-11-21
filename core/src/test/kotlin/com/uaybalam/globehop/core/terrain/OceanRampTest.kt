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

    @Test
    fun theLegacyCodeIsWhatT0MadeTheGraphRead() {
        // D48's probe on the emulator: t0 read 31 as 50 and 58 as 67; the shore and land are unchanged, so coasts stay put.
        assertEquals(50.0, OceanRamp.legacyCode(31.0), 1.0)
        assertEquals(68.0, OceanRamp.legacyCode(58.0), 1.0)
        assertEquals(38.0, OceanRamp.legacyCode(0.0), 1.0)
        assertEquals(127.0, OceanRamp.legacyCode(127.0), 0.5)
        // Monotonic: deeper still reads deeper.
        for (c in 1..127) assertTrue("$c", OceanRamp.legacyCode(c.toDouble()) > OceanRamp.legacyCode(c - 1.0))
    }

    @Test
    fun theLegacyRampGivesEachCodeTheColourT0Gave() {
        val stops = listOf(RampStop(0, 0.0, 0.0, 0.0), RampStop(64, 0.0, 0.02, 0.1), RampStop(127, 0.01, 0.05, 0.18))
        val plain = OceanRamp.pixels(stops, srgb = false)
        val legacy = OceanRamp.pixels(stops, srgb = false, legacy = true)
        // Code 31's legacy colour is the plain ramp's at code 50, within a step.
        fun blue(argb: Int) = argb and 0xFF
        assertEquals(blue(plain[50]).toDouble(), blue(legacy[31]).toDouble(), 1.0)
        assertEquals(blue(plain[127]), blue(legacy[127]))
        // Land has no ramp either way.
        assertEquals(plain[200], legacy[200])
    }
}
