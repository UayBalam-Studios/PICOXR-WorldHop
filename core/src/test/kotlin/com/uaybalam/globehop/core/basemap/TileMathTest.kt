package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TileMathTest {
    private val t1 = TileLevel("t1", px = 1024, rows = 4, cols = 8, deg = 45)
    private val t2 = TileLevel("t2", px = 1024, rows = 12, cols = 24, deg = 15)

    private fun cells(placements: List<TilePlacement>) = placements.map { it.row to it.col }

    @Test
    fun regionAtTheEquatorUsesFourRegionTiles() {
        val placed = TileMath.tiles(RegionBox.of(LatLon(0.0, 0.0), 1), t1)
        assertEquals(listOf(1 to 3, 1 to 4, 2 to 3, 2 to 4), cells(placed))
    }

    @Test
    fun regionsWrapAcrossTheDateLine() {
        val placed = TileMath.tiles(RegionBox.of(LatLon(0.0, 179.0), 1), t1)
        assertEquals(listOf(1 to 7, 1 to 0, 2 to 7, 2 to 0), cells(placed))
        // Column 0 sits east of column 7, in the region's own longitudes.
        assertEquals(135.0, placed[0].west, 0.0)
        assertEquals(180.0, placed[1].west, 0.0)
        assertEquals(225.0, placed[1].east, 0.0)
    }

    @Test
    fun areaAtHeathrowUsesEighteenAreaTiles() {
        val box = RegionBox.of(TestData.airport("LHR").latLon, 2)
        val placed = TileMath.tiles(box, t2)
        assertEquals((1..3).flatMap { row -> (9..14).map { row to it } }, cells(placed))
        // Together they cover lat 30.97–71.97 and Δλ ± 34.709 (zoom-3d's 20° patch).
        assertTrue(placed.minOf { it.south } <= box.latMin && placed.maxOf { it.north } >= box.latMax)
        assertTrue(placed.minOf { it.west } <= box.focus.lon - box.lonHalfDeg && placed.maxOf { it.east } >= box.focus.lon + box.lonHalfDeg)
    }

    @Test
    fun aBoxOnATileEdgeDoesNotTakeTheNextTile() {
        // Lat 15.5 ± 15.5 stops exactly at the equator and at 31°; the box reaches neither row 2 nor past row 1.
        val box = RegionBox(LatLon(15.5, 22.5), latHalfDeg = 15.5, lonHalfDeg = 22.5)
        assertEquals(listOf(1 to 4), cells(TileMath.tiles(box, t1)))
    }

    @Test
    fun capsPickTheirLevel() {
        val withArea = BasemapManifest(1, "s.jpg", 21600, 10800, "c", listOf(TileLevel("t0", 2048, tiles = 2), t1, t2))
        val regionOnly = withArea.copy(levels = listOf(TileLevel("t0", 2048, tiles = 2), t1))
        assertEquals("t1", TileMath.levelFor(withArea, 1).id)
        assertEquals("t2", TileMath.levelFor(withArea, 2).id)
        assertEquals("t2", TileMath.levelFor(withArea, 3).id)
        assertEquals("t1", TileMath.levelFor(regionOnly, 3).id)
    }

    @Test
    fun tilePaths() {
        assertEquals("basemap/t2/r3_c10.jpg", TileMath.path(t2, 3, 10))
        assertEquals("basemap/t0/west.jpg", TileMath.hemispherePath("west"))
    }
}
