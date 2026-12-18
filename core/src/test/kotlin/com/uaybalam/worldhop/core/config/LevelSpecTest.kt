package com.uaybalam.worldhop.core.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelSpecTest {
    private val reference = GlobeGeometry.REFERENCE

    @Test
    fun capRadii() {
        assertEquals(0.28, LevelSpecs.L0.surfaceRadiusM(reference), 1e-9)
        assertEquals(0.33, LevelSpecs.L1.surfaceRadiusM(reference), 1e-9)
        assertEquals(0.39, LevelSpecs.L2.surfaceRadiusM(reference), 1e-9)
        assertEquals(0.46, LevelSpecs.L3.surfaceRadiusM(reference), 1e-9)
    }

    @Test
    fun theVolumeGrowsWithTheGlobe() {
        // zoom-3d, re-spaced in D41: GlobeVolume's side per level in reference meters; the device's are 2.03× these.
        assertEquals(listOf(0.70, 0.80, 0.92, 1.06), LevelSpecs.ALL.map { it.volumeM(reference) })
        for (spec in LevelSpecs.ALL) assertTrue("L${spec.level}", spec.surfaceRadiusM(reference) <= spec.boundsHalfM(reference))
    }

    @Test
    fun theLatitudeLimitsStay() {
        // D48 dropped the detail patches that set the close levels' limits (90° − θ_k − 1°) and kept the limits (the
        // human's choice): 70° at the Globe level, then 59°, 69° and 75°.
        assertEquals(listOf(70.0, 59.0, 69.0, 75.0), LevelSpecs.ALL.map { it.focusLatLimitDeg })
    }

    @Test
    fun everyLevelFitsUnderTheSystemsLargestVolume() {
        // D41: on the device geometry, at the emulator's dp size, no level's volume passes 2,700 dp (2.16 m).
        val device = GlobeGeometry()
        for (spec in LevelSpecs.ALL) {
            val dp = spec.volumeM(device) / GlobeConfig.EMULATOR_M_PER_DP
            assertTrue("L${spec.level}: $dp dp", dp <= GlobeConfig.MAX_VOLUME_DP)
        }
    }

    @Test
    fun globePickRadiusIs455Km() {
        assertEquals(455.0, LevelSpecs.L0.pickRadiusKm(reference), 1.0)
    }

    @Test
    fun focusLatitudeLimits() {
        assertEquals(70.0, LevelSpecs.L0.focusLatLimitDeg, 0.0)
        assertEquals(59.0, LevelSpecs.L1.focusLatLimitDeg, 0.0)
        assertEquals(69.0, LevelSpecs.L2.focusLatLimitDeg, 0.0)
        assertEquals(75.0, LevelSpecs.L3.focusLatLimitDeg, 0.0)
    }

    @Test
    fun metersScaleWithVolume() {
        val half = GlobeGeometry(0.50, ToolbarMode.TOOLBAR)
        val factor = 0.50 / 0.70
        for (spec in LevelSpecs.ALL) {
            assertEquals(spec.surfaceRadiusM(reference) * factor, spec.surfaceRadiusM(half), 1e-9)
            assertEquals(spec.volumeM(reference) * factor, spec.volumeM(half), 1e-9)
            assertEquals(spec.dotRadiusM(reference) * factor, spec.dotRadiusM(half), 1e-12)
            // A ground distance doesn't depend on the volume size.
            assertEquals(spec.pickRadiusKm(reference), spec.pickRadiusKm(half), 1e-9)
        }
        assertEquals(0.70 / 2 * factor, half.volumeM / 2, 1e-9)
    }
}
