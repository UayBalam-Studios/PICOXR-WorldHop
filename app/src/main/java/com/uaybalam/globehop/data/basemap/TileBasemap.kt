package com.uaybalam.globehop.data.basemap

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.uaybalam.globehop.core.basemap.BasemapManifest
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.basemap.TileLevel
import com.uaybalam.globehop.core.basemap.TileMath
import com.uaybalam.globehop.core.mesh.Hemisphere
import java.io.IOException
import kotlin.math.max

/**
 * NASA's Blue Marble imagery from the bundled tile pyramid (FR-18, D-15, DATA-02).
 * - **Hemispheres** decode t0's two 2048² JPEGs.
 * - **Regions** are composited at the RegionBox's size from t1 (Region) or t2 (Area and Close-up; t1 when there's
 *   no t2) with a filtered Canvas. Both pyramid and region are lat/lon-linear, so each tile is one scaled rectangle.
 * - **Decoding.** A region's tiles decode one at a time into one reused bitmap (`inBitmap`), and a tile at least
 *   twice as sharp as the region needs decodes with `inSampleSize`. No decoded tile outlives its region: on PICO OS
 *   each decoded 1024² tile takes an 8 MiB slot of the SDK's shared image pool, so the PRD's 12-tile cache held
 *   about 96 MiB, past PERF-08 (D23).
 *
 * Off the main thread; calls are serialized.
 */
class TileBasemap(private val assets: AssetManager, private val manifest: BasemapManifest) : BasemapSource {
    override val sourceName = "tiles"

    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)

    @Synchronized
    override fun hemisphere(hemisphere: Hemisphere): Bitmap = decode(TileMath.hemispherePath(hemisphere.name.lowercase()), options(sampleSize = 1))

    @Synchronized
    override fun region(box: RegionBox, level: Int): RegionImage {
        val tiles = TileMath.levelFor(manifest, level)
        val (width, height) = box.bitmapSize(level)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val options = options(sampleSize(tiles, box, width, height)).apply { inMutable = true }
        val west = box.focus.lon - box.lonHalfDeg
        val placements = TileMath.tiles(box, tiles)
        try {
            for (tile in placements) {
                // The tile's rectangle in the region; the canvas clips what falls outside.
                val rect =
                    RectF(
                        ((tile.west - west) / box.lonSpan * width).toFloat(),
                        (box.v(tile.north) * height).toFloat(),
                        ((tile.east - west) / box.lonSpan * width).toFloat(),
                        (box.v(tile.south) * height).toFloat(),
                    )
                // A level's tiles share one size, so each decodes into the previous one's pixels.
                val decoded = decode(TileMath.path(tiles, tile.row, tile.col), options)
                options.inBitmap = decoded
                canvas.drawBitmap(decoded, null, rect, paint)
            }
        } finally {
            options.inBitmap?.recycle()
        }
        return RegionImage(bitmap, box, placements.size)
    }

    /** The largest power of 2 that keeps a tile at least as sharp as the region along both axes. */
    private fun sampleSize(tiles: TileLevel, box: RegionBox, width: Int, height: Int): Int {
        val tilePxPerDeg = tiles.px.toDouble() / tiles.deg
        val neededPxPerDeg = max(width / box.lonSpan, height / box.latSpan)
        var sample = 1
        while (tilePxPerDeg / (sample * 2) >= neededPxPerDeg) sample *= 2
        return sample
    }

    private fun options(sampleSize: Int) =
        BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

    private fun decode(path: String, options: BitmapFactory.Options): Bitmap =
        assets.open(path).use { BitmapFactory.decodeStream(it, null, options) } ?: throw IOException("can't decode $path")
}
