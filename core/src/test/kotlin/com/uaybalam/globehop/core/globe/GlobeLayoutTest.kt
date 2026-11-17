package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.GlobeLayoutConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import kotlin.math.abs
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** D41: where the search dock and the controls column sit at every level of the device's 1.42 m globe. */
class GlobeLayoutTest {
    private val geometry = GlobeGeometry()
    private val zoom = ZoomGeometry(geometry)
    private val layout = GlobeLayout(zoom)

    private fun points(level: Int) = listOf("dock" to layout.dockTop(level), "column" to layout.columnRight(level))

    @Test
    fun theAttachmentsAreNeverInsideTheGlobe() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            for ((what, p) in points(level)) {
                val fromCenter = sqrt(p.x * p.x + p.y * p.y + p.z * p.z)
                assertTrue("L$level $what: $fromCenter", fromCenter >= zoom.radiusM(level) + GlobeLayoutConfig.CLEAR_M)
            }
        }
    }

    @Test
    fun theAttachmentsStayInsideTheLevelsVolume() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            val half = zoom.volumeM(level) / 2
            for ((what, p) in points(level)) {
                assertTrue("L$level $what: $p in $half", abs(p.x) <= half && abs(p.y) <= half && abs(p.z) <= half)
            }
        }
    }

    @Test
    fun theyStayInComfortableViewAsTheGlobeGrows() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            for ((what, p) in points(level)) {
                val off = GlobeLayout.offAxisDeg(p)
                assertTrue("L$level $what: $off°", off <= GlobeLayoutConfig.MAX_DOWN_DEG + 1e-9)
            }
        }
    }

    @Test
    fun atTheGlobeLevelTheyHugTheSilhouette() {
        // The Globe level's 1.14 m globe is 37.9° across from 1.75 m; the dock's top and the column's edge sit 1.5° outside.
        val silhouette = layout.silhouetteDeg(0)
        assertEquals(18.94, silhouette, 0.01)
        assertEquals(silhouette + GlobeLayoutConfig.MARGIN_DEG, GlobeLayout.offAxisDeg(layout.dockTop(0)), 1e-9)
        assertEquals(silhouette + GlobeLayoutConfig.MARGIN_DEG, GlobeLayout.offAxisDeg(layout.columnRight(0)), 1e-9)
        assertTrue(layout.dockTop(0).y < 0)
        assertTrue(layout.columnRight(0).x < 0)
    }

    @Test
    fun pastAreaTheyCrossInFrontOfTheGlobesEdge() {
        // Close-up's globe is wider than the comfortable 30°, so the dock stops there, in front of the globe.
        assertTrue(layout.silhouetteDeg(3) + GlobeLayoutConfig.MARGIN_DEG > GlobeLayoutConfig.MAX_DOWN_DEG)
        assertEquals(GlobeLayoutConfig.MAX_DOWN_DEG, GlobeLayout.offAxisDeg(layout.dockTop(3)), 1e-9)
        assertTrue(layout.frontZ(3) > zoom.radiusM(3))
    }
}
