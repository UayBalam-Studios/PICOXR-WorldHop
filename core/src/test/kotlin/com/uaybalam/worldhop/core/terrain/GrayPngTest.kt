package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.TestData
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import javax.imageio.ImageIO

class GrayPngTest {
    @Test
    fun theBundledWorldGridDecodesLikeImageIo() {
        val image = GrayPng.decode(File(TestData.basemapDir, "terrain/t0.png").readBytes())
        assertEquals(2048, image.width)
        assertEquals(1024, image.height)
        assertArrayEquals(TestData.terrainWorld.codes, image.pixels)
    }

    @Test
    fun theWorldGridDecodesLikeImageIo() {
        // terrain/t0.png, as tools/build_basemap.py writes it (D48 dropped the t1 tiles this read until then).
        val file = File(TestData.basemapDir, "terrain/t0.png")
        val image = GrayPng.decode(file.readBytes())
        val reference = ImageIO.read(file).raster
        assertEquals(2048, image.width)
        assertEquals(1024, image.height)
        for (y in 0 until image.height step 37) {
            for (x in 0 until image.width step 41) assertEquals("$x $y", reference.getSample(x, y, 0), image.pixels[y * image.width + x].toInt() and 0xFF)
        }
    }

    @Test
    fun everyFilterRoundTrips() {
        // A gradient with noise, written by ImageIO (which picks filters per row), reads back exactly.
        val w = 61
        val h = 37
        val buffered = java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_BYTE_GRAY)
        val expected = ByteArray(w * h) { ((it % w) * 3 + (it / w) * 5 + (it * 7919) % 13).toByte() }
        for (i in expected.indices) buffered.raster.setSample(i % w, i / w, 0, expected[i].toInt() and 0xFF)
        val png = ByteArrayOutputStream().also { ImageIO.write(buffered, "png", it) }.toByteArray()
        assertArrayEquals(expected, GrayPng.decode(png).pixels)
    }

    @Test
    fun notAGrayPngIsRefused() {
        val rgb = java.awt.image.BufferedImage(4, 4, java.awt.image.BufferedImage.TYPE_INT_RGB)
        val png = ByteArrayOutputStream().also { ImageIO.write(rgb, "png", it) }.toByteArray()
        assertTrue(runCatching { GrayPng.decode(png) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(runCatching { GrayPng.decode(ByteArray(20)) }.exceptionOrNull() is IllegalArgumentException)
    }
}
