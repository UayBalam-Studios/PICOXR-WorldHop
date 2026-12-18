package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.config.PreviewConfig
import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PreviewFitTest {
    private val radius = PreviewConfig.FIT_RADIUS_M
    private val height = PreviewConfig.FIT_HEIGHT_M

    @Test
    fun theVolumesFit() {
        assertEquals(0.21, radius, 1e-6)
        assertEquals(0.45, height, 1e-6)
        assertEquals(-0.24, PreviewConfig.FLOOR_Y_M, 1e-6)
    }

    @Test
    fun aTallModelFitsItsHeight() {
        // The Space Needle as the emulator measured it: 48.8 × 184.4 × 48.8 model units, its base at its origin.
        val fit = PreviewFit.of(ModelBox(-24.4, 0.0, -24.4, 24.4, 184.4, 24.4))!!
        assertEquals(height / 184.4, fit.scale, 1e-12)
        assertEquals(height, fit.height, 1e-9)
        assertEquals(0.0842, fit.radius, 1e-4)
        assertEquals(Vec3(0.0, 0.0, 0.0), Vec3(fit.offsetX + 0.0, fit.offsetY + 0.0, fit.offsetZ + 0.0))
    }

    @Test
    fun aWideModelFitsItsTurn() {
        // Griffith Observatory: 2.80 × 0.92 × 3.00 across, wider than tall; any turn stays within the fit's radius.
        val fit = PreviewFit.of(ModelBox(-1.4, 0.0, -1.5, 1.4, 0.92, 1.5))!!
        assertEquals(radius, fit.radius, 1e-9)
        assertEquals(0.92 * fit.scale, fit.height, 1e-12)
        assertEquals(radius / Math.hypot(1.4, 1.5), fit.scale, 1e-12)
    }

    @Test
    fun anOffCenterOriginAndASunkBaseStandOnThePivot() {
        val fit = PreviewFit.of(ModelBox(1.0, -0.1, 1.0, 3.0, 1.9, 3.0))!!
        val s = fit.scale
        assertEquals(-2.0 * s, fit.offsetX, 1e-12)
        assertEquals(0.1 * s, fit.offsetY, 1e-12)
        assertEquals(-2.0 * s, fit.offsetZ, 1e-12)
        // The base's middle (2, -0.1, 2) lands on the pivot.
        assertEquals(0.0, 2.0 * s + fit.offsetX, 1e-12)
        assertEquals(0.0, -0.1 * s + fit.offsetY, 1e-12)
    }

    @Test
    fun flatAndEmptyBoxes() {
        assertEquals(height / 2.0, PreviewFit.of(ModelBox(0.0, 0.0, 0.0, 0.0, 2.0, 0.0))!!.scale, 1e-12)
        assertEquals(radius, PreviewFit.of(ModelBox(-1.0, 0.0, 0.0, 1.0, 0.0, 0.0))!!.radius, 1e-12)
        assertNull(PreviewFit.of(ModelBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)))
        assertNull(PreviewFit.of(ModelBox(0.0, 0.0, 0.0, Double.NaN, 1.0, 0.0)))
    }
}
