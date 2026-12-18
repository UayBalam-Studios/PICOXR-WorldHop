package com.uaybalam.worldhop.data.basemap

import android.graphics.Bitmap
import com.uaybalam.worldhop.core.mesh.Hemisphere

/**
 * The globe's t0 imagery (FR-18): NASA's hemispheres, or the procedural graticule when they aren't bundled. Since D48
 * it's the sharp globe's fallback (and DBG `basemap t0|placeholder`); the cap regions went with the detail patches.
 */
interface BasemapSource {
    /** `placeholder` or `t0`, for `basemap_ready source`. */
    val sourceName: String

    /** A 2048×2048 bitmap covering the hemisphere's 180° × 180° (top-left = north-west corner). Off the main thread. */
    fun hemisphere(hemisphere: Hemisphere): Bitmap
}
