package com.uaybalam.globehop.data.basemap

import android.content.res.AssetManager
import android.os.SystemClock
import android.util.LruCache
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.basemap.TerrainManifest
import com.uaybalam.globehop.core.basemap.TileMath
import com.uaybalam.globehop.core.terrain.GrayPng
import com.uaybalam.globehop.core.terrain.HeightField
import com.uaybalam.globehop.core.terrain.RampStop
import com.uaybalam.globehop.core.terrain.TerrainRegion
import com.uaybalam.globehop.log.GhLog
import java.io.IOException

/** The globe's terrain (D45): the world grid and each cap's region grid, as terrain codes. Off the main thread. */
interface TerrainSource {
    /** The ocean ramp's stops, from the manifest. */
    val rampStops: List<RampStop>

    /** The world grid (terrain/t0.png), decoded once and kept (2 MB of codes): the Globe level's texture, the markers' lift. */
    fun world(): HeightField

    /** [box]'s grid at the t1 tiles' resolution (TerrainRegion). */
    fun region(box: RegionBox): HeightField
}

/**
 * The bundled terrain (D45): tools/build_basemap.py's 8-bit codes, decoded with `:core`'s GrayPng rather than as
 * Android Bitmaps, which on PICO OS take slots of the SDK's shared image pool (D23). The world grid stays decoded
 * (`terrain_loaded ms width height`); a region's t1 tiles are kept in an LruCache of TILE_CACHE (1 MB each), so a drag
 * within the same tiles decodes nothing. Calls are serialized.
 */
class TerrainBasemap(private val assets: AssetManager, private val manifest: TerrainManifest) : TerrainSource {
    override val rampStops: List<RampStop> = manifest.rampStops

    private var worldField: HeightField? = null
    private val tiles = LruCache<Int, ByteArray>(TILE_CACHE)

    @Synchronized
    override fun world(): HeightField =
        worldField ?: run {
            val start = SystemClock.elapsedRealtime()
            val image = GrayPng.decode(read(TileMath.terrainWorldPath()))
            check(image.width == manifest.t0.width && image.height == manifest.t0.height) { "terrain/t0.png is ${image.width} x ${image.height}" }
            HeightField.world(image.pixels, image.width, image.height).also {
                worldField = it
                GhLog.evt("terrain_loaded", "ms" to SystemClock.elapsedRealtime() - start, "width" to image.width, "height" to image.height)
            }
        }

    @Synchronized
    override fun region(box: RegionBox): HeightField = TerrainRegion.compose(box, manifest.t1, ::tile)

    private fun tile(row: Int, col: Int): ByteArray? {
        val key = row * manifest.t1.cols + col
        tiles.get(key)?.let { return it }
        val image = runCatching { GrayPng.decode(read(TileMath.terrainTilePath(row, col))) }.getOrNull() ?: return null
        if (image.width != manifest.t1.px || image.height != manifest.t1.px) return null
        tiles.put(key, image.pixels)
        return image.pixels
    }

    private fun read(path: String): ByteArray = assets.open(path).use { it.readBytes() } ?: throw IOException("can't read $path")

    private companion object {
        const val TILE_CACHE = 6
    }
}
