package com.uaybalam.worldhop.core.terrain

import kotlin.math.pow
import kotlin.math.roundToInt

/** One stop of the ocean ramp (D45): a water code and the linear colour added to the water there. */
data class RampStop(val code: Int, val r: Double, val g: Double, val b: Double)

/**
 * The ocean coloured by depth (D45, the human's choice, 2026-11-19). The plain Blue Marble's water is near black; the
 * ramp is what it gets added, per depth code, in linear light: today's topography-and-bathymetry imagery's mean ocean
 * colour less the plain map's, which tools/build_basemap.py measures into the manifest's stops. So shelves, ridges and
 * trenches show as they did, and sea ice, bright in the imagery, stays white. Pure.
 */
object OceanRamp {
    const val CODES = 256
    private const val BYTE = 255.0
    private const val OPAQUE = 0xFF shl 24

    /** The ramp at every code as r, g, b triples (linear light): between stops interpolated, past the ends held; land 0. */
    fun lut(stops: List<RampStop>): FloatArray {
        val out = FloatArray(CODES * 3)
        if (stops.isEmpty()) return out
        val sorted = stops.sortedBy { it.code }
        for (code in 0 until TerrainCode.SEA_LEVEL) {
            val upper = sorted.indexOfFirst { it.code >= code }
            val (a, b) =
                when (upper) {
                    -1 -> sorted.last() to sorted.last()
                    0 -> sorted.first() to sorted.first()
                    else -> sorted[upper - 1] to sorted[upper]
                }
            val t = if (b.code == a.code) 0.0 else (code - a.code).toDouble() / (b.code - a.code)
            out[code * 3] = (a.r + (b.r - a.r) * t).toFloat()
            out[code * 3 + 1] = (a.g + (b.g - a.g) * t).toFloat()
            out[code * 3 + 2] = (a.b + (b.b - a.b) * t).toFloat()
        }
        return out
    }

    /**
     * [lut] as a 256 × 1 texture's ARGB pixels, each channel sRGB-encoded when [srgb], else linear × 255. With [legacy]
     * the code c gets the ramp's colour at [legacyCode] (c), interpolated (D48).
     */
    fun pixels(
        stops: List<RampStop>,
        srgb: Boolean,
        legacy: Boolean = false,
    ): IntArray {
        val lut = lut(stops)
        return IntArray(CODES) { code ->
            val at = if (legacy && code < TerrainCode.SEA_LEVEL) legacyCode(code.toDouble()).coerceIn(0.0, (TerrainCode.SEA_LEVEL - 1).toDouble()) else code.toDouble()
            val lo = at.toInt()
            val hi = minOf(lo + 1, CODES - 1)
            val t = at - lo
            var argb = OPAQUE
            for (ch in 0 until 3) {
                val v = (lut[lo * 3 + ch] + (lut[hi * 3 + ch] - lut[lo * 3 + ch]) * t).toDouble().coerceIn(0.0, 1.0)
                val byte = ((if (srgb) linearToSrgb(v) else v) * BYTE).roundToInt()
                argb = argb or (byte shl (16 - 8 * ch))
            }
            argb
        }
    }

    /**
     * The code D45's t0 relief made the graph read in open water (D48). The SDK samples a Bitmap texture as sRGB and
     * turns it into its working colour space, Display P3 (measured with DBG `ocean_ramp_probe` on the emulator, where
     * t0 read codes 31 and 58 as 50 and 67), which mixes the slopes' channels into the code's: with flat water's slopes
     * (128) a depth code c reads as P3's blue of (128, 128, c). So 0 read as 38, 31 as 50, 58 as 68, and the shore's
     * 127 as 127 (coasts didn't move). The sharp relief's KTX is read raw, so its ramp goes through this to keep the
     * ocean the human approved on t0.
     */
    fun legacyCode(code: Double): Double {
        val flat = srgbToLinear(FLAT_SLOPE / BYTE)
        val blue = P3_BLUE_FROM_R * flat + P3_BLUE_FROM_G * flat + P3_BLUE_FROM_B * srgbToLinear(code / BYTE)
        return linearToSrgb(blue) * BYTE
    }

    fun linearToSrgb(v: Double): Double = if (v <= 0.0031308) v * 12.92 else 1.055 * v.pow(1 / 2.4) - 0.055

    fun srgbToLinear(v: Double): Double = if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)

    /** The flat slope TerrainSlopes writes on water. */
    private const val FLAT_SLOPE = 128.0

    /** The blue row of the linear sRGB → Display P3 matrix. */
    private const val P3_BLUE_FROM_R = 0.0170827
    private const val P3_BLUE_FROM_G = 0.0723974
    private const val P3_BLUE_FROM_B = 0.9105199
}
