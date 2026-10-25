package com.uaybalam.globehop.data.basemap

import android.graphics.Bitmap
import com.uaybalam.globehop.core.mesh.Hemisphere

/** The globe's imagery (FR-18): the procedural graticule until the NASA tiles arrive in Phase 5. */
interface BasemapSource {
    /** `placeholder` or `tiles`, for `basemap_ready source`. */
    val sourceName: String

    /** A 2048×2048 bitmap covering the hemisphere's 180° × 180° (top-left = north-west corner). Off the main thread. */
    fun hemisphere(hemisphere: Hemisphere): Bitmap
}
