package com.uaybalam.worldhop.core.tools

import com.uaybalam.worldhop.core.config.ReliefConfig
import com.uaybalam.worldhop.core.terrain.GrayPng
import com.uaybalam.worldhop.core.terrain.HeightField
import com.uaybalam.worldhop.core.terrain.TerrainSlopes
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.system.exitProcess

/**
 * The sharp globe's relief texture (D48): `:core:sharpRelief` reads tools/build_basemap.py's codes.png (the world's
 * terrain codes at 8192 × 4096) and writes relief.png through the app's own [TerrainSlopes]: R the east slope and G the
 * north slope with [ReliefConfig.SLOPE_MAX_SHARP], B the code, A opaque. TextureConverter compresses it for the GPU. It
 * lives in the test source set so the app never ships it; javax.imageio is the desktop JDK's.
 */
fun main(args: Array<String>) {
    if (args.size !in 2..3) {
        System.err.println("usage: sharpRelief <codes.png> <relief.png> [slope max, default ${ReliefConfig.SLOPE_MAX_SHARP}]")
        exitProcess(2)
    }
    val input = args[0]
    val output = args[1]
    val slopeMax = args.getOrNull(2)?.toDouble() ?: ReliefConfig.SLOPE_MAX_SHARP
    val start = System.nanoTime()
    val image = GrayPng.decode(File(input).readBytes())
    val field = HeightField.world(image.pixels, image.width, image.height)
    val pixels = TerrainSlopes.texture(field, slopeMax)
    val out = BufferedImage(image.width, image.height, BufferedImage.TYPE_INT_ARGB)
    out.setRGB(0, 0, image.width, image.height, pixels, 0, image.width)
    File(output).parentFile?.mkdirs()
    check(ImageIO.write(out, "png", File(output))) { "no PNG writer" }
    println("sharp relief: ${image.width} x ${image.height}, slope max $slopeMax, ${(System.nanoTime() - start) / 1_000_000} ms")
}
