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
        assertEquals(1, manifest.version)
        assertEquals(21600, manifest.sourceWidth)
        assertEquals(TileLevel("t0", px = 2048, tiles = 2), manifest.level("t0"))
        assertEquals(TileLevel("t1", px = 1024, rows = 4, cols = 8, deg = 45), manifest.level("t1"))
        // t2 is there because the source is 21,600 px wide.
        assertEquals(TileLevel("t2", px = 1024, rows = 12, cols = 24, deg = 15), manifest.level("t2"))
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
