package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.math.GlobeMath
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max

/**
 * Terrain codes on an equirectangular grid (D45, pure): [width] × [height] codes, row 0 along [latNorth] and column 0
 * along [lonWest], [pxPerDegLat] and [pxPerDegLon] pixels a degree, each code standing for its pixel's center. The
 * world grid (t0) spans 360° and wraps in longitude; a region's grid (`TerrainRegion`) is clamped at its edges.
 */
class HeightField(
    val codes: ByteArray,
    val width: Int,
    val height: Int,
    val latNorth: Double,
    val lonWest: Double,
    val pxPerDegLat: Double,
    val pxPerDegLon: Double,
) {
    init {
        require(width >= 2 && height >= 2 && codes.size == width * height) { "${codes.size} codes for $width x $height" }
    }

    val lonSpan: Double = width / pxPerDegLon
    val latSpan: Double = height / pxPerDegLat
    val wrapsLon: Boolean = lonSpan >= FULL_TURN - SPAN_EPSILON

    fun code(x: Int, y: Int): Int = codes[y * width + x].toInt() and BYTE

    /** Land heights in meters (water 0), row-major: a fresh array each call, so read it once (grids aren't kept decoded). */
    fun landMeters(): FloatArray = FloatArray(codes.size) { TerrainCode.LAND_METERS[codes[it].toInt() and BYTE] }

    /** [landMeters], for tests and one-off reads: it allocates the whole grid. */
    val land: FloatArray get() = landMeters()

    /** The latitude of row [y]'s pixel centers. */
    fun latOfRow(y: Int): Double = latNorth - (y + HALF) / pxPerDegLat

    /** The fractional row of [lat], 0 at the first row's centers. */
    fun row(lat: Double): Double = (latNorth - lat) * pxPerDegLat - HALF

    /** The fractional column of [lon], its offset east of [lonWest] wrapped into the grid's span. */
    fun column(lon: Double): Double = (GlobeMath.wrap180(lon - lonWest - lonSpan / 2) + lonSpan / 2) * pxPerDegLon - HALF

    /** Column [x] in the grid: wrapped for the world, clamped for a region. */
    fun xIndex(x: Int): Int = if (wrapsLon) Math.floorMod(x, width) else x.coerceIn(0, width - 1)

    /** The bilinear value of [values] (the [land] grid, or a [smoothed] one) at (lat, lon). */
    fun sample(values: FloatArray, lat: Double, lon: Double): Double {
        val fy = row(lat).coerceIn(0.0, height - 1.0)
        val y0 = floor(fy).toInt().coerceIn(0, height - 2)
        val ty = fy - y0
        val fx = column(lon)
        val x0 = floor(fx).toInt()
        val tx = (fx - x0).coerceIn(0.0, 1.0)
        val xa = xIndex(x0)
        val xb = xIndex(x0 + 1)
        val top = values[y0 * width + xa] * (1 - tx) + values[y0 * width + xb] * tx
        val bottom = values[(y0 + 1) * width + xa] * (1 - tx) + values[(y0 + 1) * width + xb] * tx
        return top * (1 - ty) + bottom * ty
    }

    /** The bilinear land height at (lat, lon), in meters, decoded from the four codes around it. */
    fun landAt(lat: Double, lon: Double): Double {
        val fy = row(lat).coerceIn(0.0, height - 1.0)
        val y0 = floor(fy).toInt().coerceIn(0, height - 2)
        val ty = fy - y0
        val fx = column(lon)
        val x0 = floor(fx).toInt()
        val tx = (fx - x0).coerceIn(0.0, 1.0)
        val xa = xIndex(x0)
        val xb = xIndex(x0 + 1)
        fun m(x: Int, y: Int) = TerrainCode.LAND_METERS[code(x, y)].toDouble()
        val top = m(xa, y0) * (1 - tx) + m(xb, y0) * tx
        val bottom = m(xa, y0 + 1) * (1 - tx) + m(xb, y0 + 1) * tx
        return top * (1 - ty) + bottom * ty
    }

    /**
     * The highest land, in meters, of the pixels whose centers lie within ±[radiusDeg] of latitude and
     * ±[radiusDeg] / cos φ of longitude of (lat, lon), or of the pixel under it when none do.
     */
    fun maxLandWithin(lat: Double, lon: Double, radiusDeg: Double): Double {
        // Land meters grow with the code, so the highest code is the highest land.
        val grid = codes
        val y0 = ceil(row(lat + radiusDeg)).toInt().coerceIn(0, height - 1)
        val y1 = floor(row(lat - radiusDeg)).toInt().coerceIn(0, height - 1)
        val cosLat = max(cos(Math.toRadians((abs(lat) + radiusDeg).coerceAtMost(POLE_DEG))), MIN_COS)
        val lonReach = (radiusDeg / cosLat).coerceAtMost(FULL_TURN / 2)
        val x0 = ceil(column(lon) - lonReach * pxPerDegLon).toInt()
        val x1 = floor(column(lon) + lonReach * pxPerDegLon).toInt()
        val under = floor(row(lat) + HALF).toInt().coerceIn(0, height - 1) * width + xIndex(floor(column(lon) + HALF).toInt())
        var best = grid[under].toInt() and BYTE
        for (y in y0..y1) {
            val base = y * width
            for (x in x0..x1) best = max(best, grid[base + xIndex(x)].toInt() and BYTE)
        }
        return TerrainCode.landMeters(best)
    }

    /**
     * The highest of [values] (a [smoothed] grid) over the pixels whose centers lie within ±[radiusDeg] of latitude and
     * ±[radiusDeg] / cos φ of longitude of (lat, lon), or the pixel under it when none do.
     */
    fun maxWithin(values: FloatArray, lat: Double, lon: Double, radiusDeg: Double): Double {
        val y0 = ceil(row(lat + radiusDeg)).toInt().coerceIn(0, height - 1)
        val y1 = floor(row(lat - radiusDeg)).toInt().coerceIn(0, height - 1)
        val cosLat = max(cos(Math.toRadians((abs(lat) + radiusDeg).coerceAtMost(POLE_DEG))), MIN_COS)
        val lonReach = (radiusDeg / cosLat).coerceAtMost(FULL_TURN / 2)
        val x0 = ceil(column(lon) - lonReach * pxPerDegLon).toInt()
        val x1 = floor(column(lon) + lonReach * pxPerDegLon).toInt()
        val under = floor(row(lat) + HALF).toInt().coerceIn(0, height - 1) * width + xIndex(floor(column(lon) + HALF).toInt())
        var best = values[under]
        for (y in y0..y1) {
            val base = y * width
            for (x in x0..x1) best = max(best, values[base + xIndex(x)])
        }
        return best.toDouble()
    }

    /**
     * [land] averaged over a [k] × [k] box around each pixel (k odd), the edges repeated (wrapped in longitude for the
     * world): the patch samples it at its spacing, so peaks between vertices aren't skipped or aliased.
     */
    fun smoothed(k: Int): FloatArray {
        require(k >= 1 && k % 2 == 1) { "k must be odd, got $k" }
        if (k == 1) return landMeters()
        val r = k / 2
        val src = landMeters()
        val across = FloatArray(src.size)
        for (y in 0 until height) {
            val base = y * width
            var sum = 0.0
            for (x in -r..r) sum += src[base + xIndex(x)]
            for (x in 0 until width) {
                across[base + x] = (sum / k).toFloat()
                sum += src[base + xIndex(x + r + 1)] - src[base + xIndex(x - r)]
            }
        }
        val out = FloatArray(src.size)
        for (x in 0 until width) {
            var sum = 0.0
            for (y in -r..r) sum += across[y.coerceIn(0, height - 1) * width + x]
            for (y in 0 until height) {
                out[y * width + x] = (sum / k).toFloat()
                sum += across[(y + r + 1).coerceIn(0, height - 1) * width + x] - across[(y - r).coerceIn(0, height - 1) * width + x]
            }
        }
        return out
    }

    companion object {
        private const val BYTE = 0xFF
        private const val HALF = 0.5
        private const val FULL_TURN = 360.0
        private const val SPAN_EPSILON = 1e-6
        private const val MIN_COS = 0.05
        private const val POLE_DEG = 89.9

        /** The world grid from tools/build_basemap.py's terrain/t0.png: [width] × [height] codes over the whole globe. */
        fun world(codes: ByteArray, width: Int, height: Int): HeightField =
            HeightField(codes, width, height, latNorth = 90.0, lonWest = -180.0, pxPerDegLat = height / 180.0, pxPerDegLon = width / FULL_TURN)
    }
}
