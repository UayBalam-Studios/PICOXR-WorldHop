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
        // zoom-3d: Area's patch reaches 20° from the focus.
        val box = RegionBox.of(TestData.airport("LHR").latLon, level = 2)
        assertEquals(30.97, box.latMin, 5e-3)
        assertEquals(71.97, box.latMax, 5e-3)
        assertEquals(34.709, box.lonHalfDeg, 5e-4)
        // 69.4° × 41° at 60 px per degree is capped at REGION_MAX_PX both ways.
        assertEquals(2048 to 2048, box.bitmapSize(2))
    }

    @Test
    fun closeUpAtJfk() {
        // zoom-3d: Close-up's 14° patch: 39.5° × 29° at 60 px per degree, the width capped at REGION_MAX_PX.
        assertEquals(2048 to 1740, RegionBox.of(TestData.airport("JFK").latLon, level = 3).bitmapSize(3))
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
        // Spans of 61°, 41° and 29° (zoom-3d's patches), then a 10° box.
        assertEquals(10, BasemapConfig.gridStepDeg(RegionBox.of(equator, 1).latSpan))
        assertEquals(10, BasemapConfig.gridStepDeg(RegionBox.of(equator, 2).latSpan))
        assertEquals(5, BasemapConfig.gridStepDeg(RegionBox.of(equator, 3).latSpan))
        assertEquals(1, BasemapConfig.gridStepDeg(RegionBox(equator, latHalfDeg = 5.0, lonHalfDeg = 5.0).latSpan))
    }
}
