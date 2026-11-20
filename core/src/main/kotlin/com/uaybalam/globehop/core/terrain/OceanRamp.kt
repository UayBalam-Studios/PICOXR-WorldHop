package com.uaybalam.globehop.core.terrain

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

    /** [lut] as a 256 × 1 texture's ARGB pixels, each channel sRGB-encoded when [srgb], else linear × 255. */
    fun pixels(stops: List<RampStop>, srgb: Boolean): IntArray {
        val lut = lut(stops)
        return IntArray(CODES) { code ->
            var argb = OPAQUE
            for (ch in 0 until 3) {
                val v = lut[code * 3 + ch].toDouble().coerceIn(0.0, 1.0)
                val byte = ((if (srgb) linearToSrgb(v) else v) * BYTE).roundToInt()
                argb = argb or (byte shl (16 - 8 * ch))
            }
            argb
        }
    }

    fun linearToSrgb(v: Double): Double = if (v <= 0.0031308) v * 12.92 else 1.055 * v.pow(1 / 2.4) - 0.055
}
