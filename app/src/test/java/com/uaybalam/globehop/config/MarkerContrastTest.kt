package com.uaybalam.globehop.config

import com.uaybalam.globehop.core.basemap.BasemapManifest
import com.uaybalam.globehop.core.config.OceanConfig
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.ocean.OceanLook
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Markers win (the Living Globe brief, D47): with every ocean preset, the brightest water the oceans draw leaves every
 * marker that can sit over water (the dots and the From and To pins; the IATA labels have their own plate) at least
 * OceanConfig.MIN_MARKER_CONTRAST, through the runtime's measured tone curve. The water's own colour is the ocean
 * ramp's brightest stop over the dark gate's brightest albedo, the shallows the shimmer runs in.
 */
class MarkerContrastTest {
    private val markers =
        mapOf(
            "T1" to GlobeVisualConfig.DOT_T1,
            "T2" to GlobeVisualConfig.DOT_T2,
            "T3" to GlobeVisualConfig.DOT_T3,
            "from" to GlobeVisualConfig.PIN_FROM,
            "to" to GlobeVisualConfig.PIN_TO,
        )

    private val shallows: Vec3 by lazy {
        val manifest = checkNotNull(BasemapManifest.parse(File("src/main/assets/basemap/manifest.json").readText()))
        val ramp = checkNotNull(manifest.readableTerrain).rampStops.maxBy { OceanLook.luminance(Vec3(it.r, it.g, it.b)) }
        Vec3(ramp.r, ramp.g, ramp.b) + Vec3(OceanConfig.DARK_LOW, OceanConfig.DARK_LOW, OceanConfig.DARK_LOW)
    }

    private fun linear(argb: Int): Vec3 = Vec3(channel(argb shr 16), channel(argb shr 8), channel(argb))

    private fun channel(bits: Int): Double {
        val v = (bits and 0xFF) / 255.0
        return if (v <= 0.04045) v / 12.92 else Math.pow((v + 0.055) / 1.055, 2.4)
    }

    @Test
    fun everyPresetLeavesTheMarkersLegible() {
        for ((preset, look) in OceanConfig.PRESETS) {
            val water = OceanLook.displayedLuminance(look.brightestWater(shallows))
            for ((name, argb) in markers) {
                val marker = OceanLook.displayedLuminance(linear(argb))
                val contrast = OceanLook.contrast(marker, water)
                assertTrue("$preset vs $name: $contrast", contrast >= OceanConfig.MIN_MARKER_CONTRAST)
            }
        }
    }

    @Test
    fun theOceansOnlyEverBrighten() {
        // Without the glint the brightest water is the shallows' own, shaded at most to twice it.
        for ((preset, look) in OceanConfig.PRESETS) {
            assertTrue(preset, look.maxShade() <= 1.0)
            assertTrue(preset, OceanLook.luminance(look.brightestWater(shallows)) >= OceanLook.luminance(shallows))
        }
    }
}
