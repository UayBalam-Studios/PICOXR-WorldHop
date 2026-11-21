package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.BasemapConfig
import com.uaybalam.globehop.core.config.ReliefConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BasemapManifestTest {
    private val manifest = checkNotNull(BasemapManifest.parse(File(TestData.basemapDir, "manifest.json").readText()))

    @Test
    fun theBundledImagery() {
        // D48: version 3, t0 (the sharp globe's fallback) only; t1 and t2 went with the detail patches.
        assertEquals(3, manifest.version)
        assertEquals("world.200412.3x21600x10800.jpg", manifest.source)
        assertEquals(21600, manifest.sourceWidth)
        assertEquals(listOf(TileLevel("t0", px = 2048, tiles = 2)), manifest.levels)
        val dir = TestData.basemapDir.parentFile
        for (name in listOf("west", "east")) assertTrue(name, File(dir, TileMath.hemispherePath(name)).isFile)
        for (gone in listOf("t1", "t2", "terrain/t1")) assertTrue(gone, !File(TestData.basemapDir, gone).exists())
    }

    @Test
    fun theBundledTerrain() {
        // D45: the square-root code over 0-6400 m and 0-8000 m, a 2048 x 1024 world grid and the ocean ramp.
        val terrain = checkNotNull(manifest.readableTerrain)
        assertEquals("sqrt", terrain.encoding)
        assertEquals(TerrainWorld(2048, 1024), terrain.t0)
        assertEquals(listOf(0, 16, 32, 48, 64, 80, 96, 108, 116, 122, 126, 127), terrain.rampStops.map { it.code })
        assertEquals(2, terrain.sources.size)
        assertTrue(File(TestData.basemapDir.parentFile, TileMath.terrainWorldPath()).isFile)
    }

    @Test
    fun theSharpGlobe() {
        // D48: the whole globe's imagery and relief, as tools/build_basemap.py --sharp-ktx records them.
        val imagery = checkNotNull(manifest.readableSharpImagery)
        assertEquals("sharp/earth.ktx", imagery.file)
        assertEquals(BasemapConfig.SHARP_IMAGERY_FORMAT, imagery.format)
        assertEquals(BasemapConfig.SHARP_IMAGERY_WIDTH to BasemapConfig.SHARP_IMAGERY_HEIGHT, imagery.width to imagery.height)
        assertEquals(15, imagery.mips)
        assertEquals(0x93D4, imagery.glInternalFormat)
        assertEquals(BasemapConfig.SHARP_IMAGERY_GAMUT, imagery.gamut)
        val relief = checkNotNull(manifest.readableSharpRelief)
        assertEquals("sharp/relief.ktx", relief.file)
        assertEquals(BasemapConfig.SHARP_RELIEF_FORMAT, relief.format)
        assertEquals(BasemapConfig.SHARP_RELIEF_WIDTH to BasemapConfig.SHARP_RELIEF_HEIGHT, relief.width to relief.height)
        assertEquals(14, relief.mips)
        assertEquals(0x93B0, relief.glInternalFormat)
        assertEquals(ReliefConfig.SLOPE_MAX_SHARP, checkNotNull(relief.slopeMax), 0.0)
    }

    @Test
    fun aSharpTextureThisAppDoesntDrawIsIgnored() {
        val imagery = checkNotNull(manifest.sharp).imagery
        val relief = checkNotNull(manifest.sharp).relief
        fun with(sharp: SharpManifest) = manifest.copy(sharp = sharp)
        // Another format, a smaller size, a cut mip chain, or slopes written with another max.
        assertNull(with(SharpManifest(imagery.copy(format = "ASTC8x8_SRGB"), relief)).readableSharpImagery)
        assertNull(with(SharpManifest(imagery.copy(width = 8192, height = 4096), relief)).readableSharpImagery)
        assertNull(with(SharpManifest(imagery.copy(mips = 1), relief)).readableSharpImagery)
        // Imagery in sRGB (a manifest from before the P3 encoding) would show too saturated in the Shader Graph.
        assertNull(with(SharpManifest(imagery.copy(gamut = "sRGB"), relief)).readableSharpImagery)
        assertNull(with(SharpManifest(imagery, relief.copy(slopeMax = 0.1))).readableSharpRelief)
        assertNotNull(with(SharpManifest(imagery, relief.copy(slopeMax = 0.1))).readableSharpImagery)
        assertEquals(15, SharpTexture.fullChain(16384, 8192))
        assertEquals(14, SharpTexture.fullChain(8192, 4096))
        assertEquals(1, SharpTexture.fullChain(1, 1))
    }

    @Test
    fun olderManifestsStillParse() {
        // Version 2 had t1 and t2 and the terrain's t1: they're ignored, and there's no sharp globe.
        val v2 = """{"version":2,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c",
            "levels":[{"id":"t0","tiles":2,"px":2048},{"id":"t1","rows":4,"cols":8,"deg":45,"px":1024}],
            "terrain":{"encoding":"sqrt","landMaxM":6400,"seaMaxM":8000,"t0":{"width":2048,"height":1024},"t1":{"rows":4,"cols":8,"deg":45,"px":1024}}}"""
        val parsed = checkNotNull(BasemapManifest.parse(v2))
        assertNotNull(parsed.readableTerrain)
        assertNull(parsed.sharp)
        assertNull(parsed.readableSharpImagery)
        // Another encoding isn't read; a version 1 manifest has no terrain.
        assertNull(checkNotNull(BasemapManifest.parse(v2.replace("\"sqrt\"", "\"linear\""))).readableTerrain)
        val v1 = """{"version":1,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c","levels":[{"id":"t0","tiles":2,"px":2048}]}"""
        assertNull(checkNotNull(BasemapManifest.parse(v1)).terrain)
    }

    @Test
    fun theCredit() {
        assertEquals("NASA Earth Observatory — Blue Marble: Next Generation", manifest.credit)
    }

    @Test
    fun aBrokenOrIncompleteManifestIsNull() {
        assertNull(BasemapManifest.parse("{broken"))
        assertNull(BasemapManifest.parse("""{"version":3,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c","levels":[]}"""))
        val unknownField = """{"version":3,"source":"s","sourceWidth":1,"sourceHeight":1,"credit":"c","extra":true,
            "levels":[{"id":"t0","tiles":2,"px":2048}]}"""
        assertNotNull(BasemapManifest.parse(unknownField))
    }
}
