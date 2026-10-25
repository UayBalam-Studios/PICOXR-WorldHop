package com.uaybalam.globehop.core.config

import org.junit.Assert.assertEquals
import org.junit.Test

class LevelSpecTest {
    private val reference = GlobeGeometry.REFERENCE

    @Test
    fun capRadii() {
        assertEquals(0.28, LevelSpecs.L0.surfaceRadiusM(reference), 1e-9)
        assertEquals(0.6000, LevelSpecs.L1.surfaceRadiusM(reference), 1e-4)
        assertEquals(1.7276, LevelSpecs.L2.surfaceRadiusM(reference), 1e-4)
        assertEquals(4.9141, LevelSpecs.L3.surfaceRadiusM(reference), 1e-4)
    }

    @Test
    fun globePickRadiusIs455Km() {
        assertEquals(455.0, LevelSpecs.L0.pickRadiusKm(reference), 1.0)
    }

    @Test
    fun focusLatitudeLimits() {
        assertEquals(70.0, LevelSpecs.L0.focusLatLimitDeg, 0.0)
        assertEquals(59.0, LevelSpecs.L1.focusLatLimitDeg, 0.0)
        assertEquals(79.0, LevelSpecs.L2.focusLatLimitDeg, 0.0)
        assertEquals(85.5, LevelSpecs.L3.focusLatLimitDeg, 0.0)
    }

    @Test
    fun metersScaleWithVolume() {
        val half = GlobeGeometry(0.50, ToolbarMode.TOOLBAR)
        val factor = 0.50 / 0.70
        for (spec in LevelSpecs.ALL) {
            assertEquals(spec.surfaceRadiusM(reference) * factor, spec.surfaceRadiusM(half), 1e-9)
            assertEquals(spec.dotRadiusM(reference) * factor, spec.dotRadiusM(half), 1e-12)
            // A ground distance doesn't depend on the volume size.
            assertEquals(spec.pickRadiusKm(reference), spec.pickRadiusKm(half), 1e-9)
        }
        assertEquals(0.70 / 2 * factor, half.volumeM / 2, 1e-9)
    }
}
