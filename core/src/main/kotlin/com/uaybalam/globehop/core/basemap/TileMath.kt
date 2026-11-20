package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.config.BasemapConfig
import kotlin.math.ceil
import kotlin.math.floor

/**
 * One tile a region uses (FR-18): tile [row], [col] of its level, covering latitudes [south]…[north] and longitudes
 * [west]…[east]. The longitudes are unwrapped into the region's own range, so a tile across ±180° reads as 180…225.
 */
data class TilePlacement(val row: Int, val col: Int, val west: Double, val east: Double, val north: Double, val south: Double)

/** Which tiles a cap's region needs (FR-18, pure). */
object TileMath {
    /** The level cap [level] composes from: t1 at Region, t2 at Area and Close-up, or t1 when there's no t2. */
    fun levelFor(manifest: BasemapManifest, level: Int): TileLevel {
        val region = checkNotNull(manifest.level(BasemapManifest.REGION)) { "the manifest has no t1" }
        return if (level <= 1) region else manifest.level(BasemapManifest.AREA) ?: region
    }

    /** The tiles of [tiles] (t1 or t2) that overlap [box], north to south, then west to east. */
    fun tiles(box: RegionBox, tiles: TileLevel): List<TilePlacement> {
        val deg = tiles.deg.toDouble()
        val firstRow = floor((NORTH - box.latMax) / deg).toInt().coerceIn(0, tiles.rows - 1)
        val lastRow = (ceil((NORTH - box.latMin) / deg).toInt() - 1).coerceIn(0, tiles.rows - 1)
        val west = box.focus.lon - box.lonHalfDeg
        val east = box.focus.lon + box.lonHalfDeg
        val firstColumn = floor((west - WEST) / deg).toInt()
        val lastColumn = ceil((east - WEST) / deg).toInt() - 1
        val placed = ArrayList<TilePlacement>()
        for (row in firstRow..lastRow) {
            for (k in firstColumn..lastColumn) {
                val col = Math.floorMod(k, tiles.cols)
                placed += TilePlacement(row, col, WEST + k * deg, WEST + (k + 1) * deg, NORTH - row * deg, NORTH - (row + 1) * deg)
            }
        }
        return placed
    }

    /** A t1 or t2 tile's asset path, e.g. `basemap/t2/r3_c10.jpg`. */
    fun path(tiles: TileLevel, row: Int, col: Int): String = "${BasemapConfig.ASSET_DIR}/${tiles.id}/r${row}_c$col.jpg"

    /** The terrain's world grid (D45): `basemap/terrain/t0.png`. */
    fun terrainWorldPath(): String = "${BasemapConfig.ASSET_DIR}/terrain/t0.png"

    /** A terrain tile's asset path (D45), e.g. `basemap/terrain/t1/r1_c2.png`. */
    fun terrainTilePath(row: Int, col: Int): String = "${BasemapConfig.ASSET_DIR}/terrain/t1/r${row}_c$col.png"

    /** A t0 hemisphere's asset path: `basemap/t0/west.jpg` or `east.jpg`. */
    fun hemispherePath(name: String): String = "${BasemapConfig.ASSET_DIR}/${BasemapManifest.HEMISPHERES}/$name.jpg"

    private const val NORTH = 90.0
    private const val WEST = -180.0
}
