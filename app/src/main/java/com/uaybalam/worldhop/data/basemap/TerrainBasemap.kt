package com.uaybalam.worldhop.data.basemap

import android.content.res.AssetManager
import android.os.SystemClock
import com.uaybalam.worldhop.core.basemap.TerrainManifest
import com.uaybalam.worldhop.core.basemap.TileMath
import com.uaybalam.worldhop.core.terrain.GrayPng
import com.uaybalam.worldhop.core.terrain.HeightField
import com.uaybalam.worldhop.core.terrain.RampStop
import com.uaybalam.worldhop.log.GhLog
import java.io.IOException

/** The globe's terrain (D45): the world grid of terrain codes. Off the main thread. */
interface TerrainSource {
    /** The ocean ramp's stops, from the manifest. */
    val rampStops: List<RampStop>

    /**
     * The world grid (terrain/t0.png), decoded once and kept (2 MB of codes): the terrain globe's rise and the markers'
     * lift, and the relief's fallback when the sharp relief (D48) isn't there.
     */
    fun world(): HeightField
}

/**
 * The bundled terrain (D45): tools/build_basemap.py's 8-bit codes, decoded with `:core`'s GrayPng rather than as
 * Android Bitmaps, which on PICO OS take slots of the SDK's shared image pool (D23). The world grid stays decoded
 * (`terrain_loaded ms width height`). D48 dropped the t1 tiles the detail patches' terrain came from. Calls are
 * serialized.
 */
class TerrainBasemap(private val assets: AssetManager, private val manifest: TerrainManifest) : TerrainSource {
    override val rampStops: List<RampStop> = manifest.rampStops

    private var worldField: HeightField? = null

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

    private fun read(path: String): ByteArray = assets.open(path).use { it.readBytes() } ?: throw IOException("can't read $path")
}
