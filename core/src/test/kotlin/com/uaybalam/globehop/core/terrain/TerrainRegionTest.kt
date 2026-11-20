package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.basemap.TerrainTiles
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TerrainRegionTest {
    // Two rows of four 90° tiles, a pixel a degree; tile (row, col) is filled with code 10 · row + col + 1.
    private val tiles = TerrainTiles(rows = 2, cols = 4, deg = 90, px = 90)

    private fun tile(row: Int, col: Int): ByteArray = ByteArray(90 * 90) { (10 * row + col + 1).toByte() }

    @Test
    fun eachPixelReadsTheTileUnderIt() {
        // 60° wide across ±180: west of it is tile column 3 (90…180), east of it column 0 (-180…-90).
        val box = RegionBox(LatLon(0.0, 180.0), latHalfDeg = 10.0, lonHalfDeg = 30.0)
        val field = TerrainRegion.compose(box, tiles, ::tile)
        assertEquals(60, field.width)
        assertEquals(20, field.height)
        assertEquals(4, field.code(0, 0))
        assertEquals(1, field.code(59, 0))
        // South of the equator, the second row of tiles.
        assertEquals(14, field.code(0, 19))
        assertEquals(11, field.code(59, 19))
        assertEquals(10.0, field.latNorth, 0.0)
        assertEquals(150.0, field.lonWest, 0.0)
    }

    @Test
    fun aMissingTileReadsAsTheShore() {
        val box = RegionBox(LatLon(45.0, 45.0), latHalfDeg = 5.0, lonHalfDeg = 5.0)
        val field = TerrainRegion.compose(box, tiles) { _, _ -> null }
        assertTrue(field.codes.all { it.toInt() == TerrainCode.SHORE })
    }

    @Test
    fun aWideBoxIsCapped() {
        val big = TerrainTiles(rows = 4, cols = 8, deg = 45, px = 1024)
        val (w, h) = TerrainRegion.size(RegionBox(LatLon(59.0, 0.0), latHalfDeg = 30.5, lonHalfDeg = 80.0), big)
        assertEquals(ReliefConfig.TERRAIN_REGION_MAX_PX, w)
        assertEquals(ReliefConfig.TERRAIN_REGION_MAX_PX, h)
        // Close-up's box keeps t1's 22.76 px a degree.
        val closeUp = RegionBox.of(LatLon(-22.0, -68.0), 3)
        val (cw, ch) = TerrainRegion.size(closeUp, big)
        assertEquals(kotlin.math.ceil(closeUp.lonSpan * 1024 / 45), cw.toDouble(), 0.0)
        assertEquals(kotlin.math.ceil(closeUp.latSpan * 1024 / 45), ch.toDouble(), 0.0)
    }
}
