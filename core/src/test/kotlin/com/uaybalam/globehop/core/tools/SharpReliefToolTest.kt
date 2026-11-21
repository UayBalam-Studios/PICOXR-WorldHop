package com.uaybalam.globehop.core.tools

import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.terrain.HeightField
import com.uaybalam.globehop.core.terrain.TerrainSlopes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

class SharpReliefToolTest {
    @get:Rule
    val dir = TemporaryFolder()

    @Test
    fun theReliefIsTerrainSlopesTextureExactly() {
        // A small world grid with a ridge across ±180°, a polar rise and some sea: the tool's PNG must hold exactly
        // TerrainSlopes' pixels (R east, G north, B the code, A opaque), so the sharp relief and the app share one slope rule.
        val w = 64
        val h = 32
        val codes = ByteArray(w * h) { i ->
            val x = i % w
            val y = i / w
            val code =
                when {
                    y < 2 -> 200 + x % 7
                    x < 3 || x > w - 4 -> 170 + 9 * (y % 5)
                    (x + y) % 11 == 0 -> 90
                    else -> 140 + (x * 3 + y * 5) % 40
                }
            code.toByte()
        }
        val input = dir.newFile("codes.png")
        val gray = BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY)
        gray.raster.setDataElements(0, 0, w, h, codes)
        ImageIO.write(gray, "png", input)
        val output = dir.root.resolve("relief.png")

        main(arrayOf(input.absolutePath, output.absolutePath))

        val expected = TerrainSlopes.texture(HeightField.world(codes, w, h), ReliefConfig.SLOPE_MAX_SHARP)
        val written = ImageIO.read(output)
        assertEquals(w, written.width)
        assertEquals(h, written.height)
        val actual = written.getRGB(0, 0, w, h, null, 0, w)
        for (i in expected.indices) assertEquals("pixel ${i % w}, ${i / w}", expected[i], actual[i])
    }
}
