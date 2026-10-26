package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.BasemapConfig
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Test

class RegionBoxTest {
    @Test
    fun regionAtTheEquator() {
        val box = RegionBox.of(LatLon(0.0, 0.0), level = 1)
        assertEquals(-30.5, box.latMin, 1e-9)
        assertEquals(30.5, box.latMax, 1e-9)
        assertEquals(31.0, box.lonHalfDeg, 1e-9)
        assertEquals(1412 to 1389, box.bitmapSize(1))
    }

    @Test
    fun regionAtItsLatitudeLimit() {
        val box = RegionBox.of(LatLon(59.0, 0.0), level = 1)
        assertEquals(28.5, box.latMin, 1e-9)
        assertEquals(89.5, box.latMax, 1e-9)
        assertEquals(80.71, box.lonHalfDeg, 5e-3)
        // 161.4° × 22.76 px is capped at REGION_MAX_PX.
        assertEquals(2048 to 1389, box.bitmapSize(1))
    }

    @Test
    fun areaAtHeathrow() {
        val box = RegionBox.of(TestData.airport("LHR").latLon, level = 2)
        assertEquals(40.97, box.latMin, 5e-3)
        assertEquals(61.97, box.latMax, 5e-3)
        assertEquals(17.511, box.lonHalfDeg, 5e-4)
    }

    @Test
    fun closeUpAtJfk() {
        assertEquals(693 to 480, RegionBox.of(TestData.airport("JFK").latLon, level = 3).bitmapSize(3))
    }

    @Test
    fun texturesSpanTheBoxAcrossTheDateLine() {
        val box = RegionBox.of(LatLon(0.0, 175.0), level = 1)
        assertEquals(0.5, box.u(175.0), 1e-12)
        assertEquals(0.0, box.u(144.0), 1e-12)
        // 175° + 31° is −154°.
        assertEquals(1.0, box.u(-154.0), 1e-12)
        assertEquals(0.0, box.v(30.5), 1e-12)
        assertEquals(1.0, box.v(-30.5), 1e-12)
    }

    @Test
    fun theGraticuleGetsFinerAsTheBoxShrinks() {
        val equator = LatLon(0.0, 0.0)
        // Spans of 61°, 21° and 8°.
        assertEquals(10, BasemapConfig.gridStepDeg(RegionBox.of(equator, 1).latSpan))
        assertEquals(5, BasemapConfig.gridStepDeg(RegionBox.of(equator, 2).latSpan))
        assertEquals(1, BasemapConfig.gridStepDeg(RegionBox.of(equator, 3).latSpan))
    }
}
