package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.basemap.TerrainTiles
import com.uaybalam.globehop.core.config.ReliefConfig
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

/**
 * A cap's terrain grid (D45, pure): the codes over its [RegionBox] at the t1 terrain tiles' resolution, at most
 * TERRAIN_REGION_MAX_PX a side, each the code of the tile pixel under its center. The colour region (RegionBox,
 * TileBasemap) covers the same box, so the patch's UVs serve both.
 */
object TerrainRegion {
    /** The grid's width and height for [box]. */
    fun size(
        box: RegionBox,
        tiles: TerrainTiles,
    ): Pair<Int, Int> {
        val ppd = tiles.px.toDouble() / tiles.deg
        fun px(span: Double) = min(ReliefConfig.TERRAIN_REGION_MAX_PX, ceil(span * ppd - EPSILON).toInt()).coerceAtLeast(2)
        return px(box.lonSpan) to px(box.latSpan)
    }

    /** The grid over [box] from [tile], which gives tile (row, col)'s px² codes, row-major, or null when it's missing. */
    fun compose(
        box: RegionBox,
        tiles: TerrainTiles,
        tile: (row: Int, col: Int) -> ByteArray?,
    ): HeightField {
        val (width, height) = size(box, tiles)
        val ppdLon = width / box.lonSpan
        val ppdLat = height / box.latSpan
        val west = box.focus.lon - box.lonHalfDeg
        val deg = tiles.deg.toDouble()
        val px = tiles.px
        // Per column: its tile column and the pixel within it.
        val cols = IntArray(width)
        val xs = IntArray(width)
        for (x in 0 until width) {
            val east = west + (x + HALF) / ppdLon + EAST_OF_WEST_EDGE
            val k = floor(east / deg).toInt()
            cols[x] = Math.floorMod(k, tiles.cols)
            xs[x] = ((east - k * deg) / deg * px).toInt().coerceIn(0, px - 1)
        }
        val codes = ByteArray(width * height)
        val loaded = HashMap<Int, ByteArray?>()
        for (y in 0 until height) {
            val south = NORTH - (box.latMax - (y + HALF) / ppdLat)
            val row = floor(south / deg).toInt().coerceIn(0, tiles.rows - 1)
            val ty = ((south - row * deg) / deg * px).toInt().coerceIn(0, px - 1)
            for (x in 0 until width) {
                val data = loaded.getOrPut(row * tiles.cols + cols[x]) { tile(row, cols[x]) }
                codes[y * width + x] = data?.get(ty * px + xs[x]) ?: TerrainCode.SHORE.toByte()
            }
        }
        return HeightField(codes, width, height, box.latMax, west, ppdLat, ppdLon)
    }

    private const val HALF = 0.5
    private const val NORTH = 90.0
    private const val EAST_OF_WEST_EDGE = 180.0
    private const val EPSILON = 1e-9
}
