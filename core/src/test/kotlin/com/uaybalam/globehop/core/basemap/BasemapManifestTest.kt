package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BasemapManifestTest {
    private val manifest = checkNotNull(BasemapManifest.parse(File(TestData.basemapDir, "manifest.json").readText()))

    @Test
    fun theBundledPyramid() {
        assertEquals(2, manifest.version)
        assertEquals("world.200412.3x21600x10800.jpg", manifest.source)
        assertEquals(21600, manifest.sourceWidth)
        assertEquals(TileLevel("t0", px = 2048, tiles = 2), manifest.level("t0"))
        assertEquals(TileLevel("t1", px = 1024, rows = 4, cols = 8, deg = 45), manifest.level("t1"))
        // t2 is there because the source is 21,600 px wide.
        assertEquals(TileLevel("t2", px = 1024, rows = 12, cols = 24, deg = 15), manifest.level("t2"))
    }

    @Test
    fun theBundledTerrain() {
        // D45: the square-root code over 0-6400 m and 0-8000 m, a 2048 x 1024 world grid, 4 x 8 tiles, and the ocean ramp.
        val terrain = checkNotNull(manifest.readableTerrain)
        assertEquals("sqrt", terrain.encoding)
        assertEquals(TerrainWorld(2048, 1024), terrain.t0)
        assertEquals(TerrainTiles(rows = 4, cols = 8, deg = 45, px = 1024), terrain.t1)
        assertEquals(listOf(0, 16, 32, 48, 64, 80, 96, 108, 116, 122, 126, 127), terrain.rampStops.map { it.code })
        assertEquals(2, terrain.sources.size)
        val dir = TestData.basemapDir.parentFile
        assertTrue(File(dir, TileMath.terrainWorldPath()).isFile)
        for (row in 0 until terrain.t1.rows) {
            for (col in 0 until terrain.t1.cols) assertTrue("$row $col", File(dir, TileMath.terrainTilePath(row, col)).isFile)
        }
    }

    @Test
    fun anotherEncodingIsntRead() {
        val other = """{"version":2,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c",
            "levels":[{"id":"t0","tiles":2,"px":2048},{"id":"t1","rows":4,"cols":8,"deg":45,"px":1024}],
            "terrain":{"encoding":"linear","landMaxM":6400,"seaMaxM":8000,"t0":{"width":2048,"height":1024},"t1":{"rows":4,"cols":8,"deg":45,"px":1024}}}"""
        val parsed = checkNotNull(BasemapManifest.parse(other))
        assertNotNull(parsed.terrain)
        assertNull(parsed.readableTerrain)
        // A version 1 manifest has no terrain.
        val v1 = """{"version":1,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c",
            "levels":[{"id":"t0","tiles":2,"px":2048},{"id":"t1","rows":4,"cols":8,"deg":45,"px":1024}]}"""
        assertNull(checkNotNull(BasemapManifest.parse(v1)).terrain)
    }

    @Test
    fun theCredit() {
        assertEquals("NASA Earth Observatory — Blue Marble: Next Generation", manifest.credit)
    }

    @Test
    fun everyTileTheManifestNamesIsBundled() {
        val dir = TestData.basemapDir.parentFile
        for (name in listOf("west", "east")) assertTrue(name, File(dir, TileMath.hemispherePath(name)).isFile)
        for (id in listOf("t1", "t2")) {
            val level = checkNotNull(manifest.level(id))
            for (row in 0 until level.rows) {
                for (col in 0 until level.cols) assertTrue("$id $row $col", File(dir, TileMath.path(level, row, col)).isFile)
            }
        }
    }

    @Test
    fun aBrokenOrIncompleteManifestIsNull() {
        assertNull(BasemapManifest.parse("{broken"))
        assertNull(BasemapManifest.parse("""{"version":1,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c","levels":[]}"""))
        val unknownField = """{"version":1,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c","extra":true,
            "levels":[{"id":"t0","tiles":2,"px":2048},{"id":"t1","rows":4,"cols":8,"deg":45,"px":1024}]}"""
        assertNotNull(BasemapManifest.parse(unknownField))
    }
}
