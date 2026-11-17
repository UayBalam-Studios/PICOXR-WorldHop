package com.uaybalam.globehop.core.config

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
        assertEquals(listOf(0.70, 0.78, 0.92, 1.04), LevelSpecs.ALL.map { it.volumeM(reference) })
        for (spec in LevelSpecs.ALL) assertTrue("L${spec.level}", spec.surfaceRadiusM(reference) <= spec.boundsHalfM(reference))
    }

    @Test
    fun everyDetailPatchIsAboutHalfAMeterAcross() {
        // R_k · sin θ_k in reference meters: 0.67, 0.54 and 0.45 m across in the device's 1.42 m geometry (D41).
        assertEquals(0.165, LevelSpecs.L1.patchHalfWidthM(reference), 1e-3)
        assertEquals(0.133, LevelSpecs.L2.patchHalfWidthM(reference), 1e-3)
        assertEquals(0.111, LevelSpecs.L3.patchHalfWidthM(reference), 1e-3)
        val device = GlobeGeometry()
        for (spec in listOf(LevelSpecs.L1, LevelSpecs.L2, LevelSpecs.L3)) {
            val across = 2 * spec.patchHalfWidthM(device)
            assertTrue("L${spec.level}: $across", across in 0.4..0.7)
        }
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
