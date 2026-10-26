package com.uaybalam.globehop.core.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LevelSpecTest {
    private val reference = GlobeGeometry.REFERENCE

    @Test
    fun capRadii() {
        assertEquals(0.28, LevelSpecs.L0.surfaceRadiusM(reference), 1e-9)
        assertEquals(0.45, LevelSpecs.L1.surfaceRadiusM(reference), 1e-9)
        assertEquals(0.70, LevelSpecs.L2.surfaceRadiusM(reference), 1e-9)
        assertEquals(1.00, LevelSpecs.L3.surfaceRadiusM(reference), 1e-9)
    }

    @Test
    fun theVolumeGrowsWithTheGlobe() {
        // zoom-3d: GlobeVolume's side per level; L3's stays under the emulator's 2.16 m (2,700 dp) maximum.
        assertEquals(listOf(0.70, 1.02, 1.52, 2.12), LevelSpecs.ALL.map { it.volumeM(reference) })
        for (spec in LevelSpecs.ALL) assertTrue("L${spec.level}", spec.surfaceRadiusM(reference) <= spec.boundsHalfM(reference))
    }

    @Test
    fun everyDetailPatchIsAboutHalfAMeterAcross() {
        assertEquals(0.225, LevelSpecs.L1.patchHalfWidthM(reference), 1e-3)
        assertEquals(0.239, LevelSpecs.L2.patchHalfWidthM(reference), 1e-3)
        assertEquals(0.242, LevelSpecs.L3.patchHalfWidthM(reference), 1e-3)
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
