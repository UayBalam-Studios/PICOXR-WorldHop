package com.uaybalam.worldhop.data.basemap

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.uaybalam.worldhop.core.basemap.TileMath
import com.uaybalam.worldhop.core.mesh.Hemisphere
import java.io.IOException

/**
 * NASA's Blue Marble at t0 (FR-18, D-15, DATA-02): the two 2048² JPEG hemispheres, the sharp globe's fallback since
 * D48, which dropped the t1 and t2 tiles the detail patches were composed from. Off the main thread; calls are
 * serialized.
 */
class TileBasemap(private val assets: AssetManager) : BasemapSource {
    override val sourceName = SOURCE_NAME

    @Synchronized
    override fun hemisphere(hemisphere: Hemisphere): Bitmap =
        assets.open(TileMath.hemispherePath(hemisphere.name.lowercase())).use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 })
        } ?: throw IOException("can't decode the ${hemisphere.name} hemisphere")

    companion object {
        const val SOURCE_NAME = "t0"
    }
}
