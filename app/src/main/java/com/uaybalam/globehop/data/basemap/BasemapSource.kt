package com.uaybalam.globehop.data.basemap

import android.graphics.Bitmap
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.mesh.Hemisphere

/**
 * A cap's region texture (FR-18): [bitmap] covers [box], its top-left corner at the box's north-west corner, composed
 * from [tiles] tiles (0 for the placeholder), for `region_texture_composed`.
 */
class RegionImage(val bitmap: Bitmap, val box: RegionBox, val tiles: Int = 0)

/** The globe's imagery (FR-18): NASA's tiles, or the procedural graticule when they aren't bundled. */
interface BasemapSource {
    /** `placeholder` or `tiles`, for `basemap_ready source`. */
    val sourceName: String

    /** A 2048×2048 bitmap covering the hemisphere's 180° × 180° (top-left = north-west corner). Off the main thread. */
    fun hemisphere(hemisphere: Hemisphere): Bitmap

    /** Cap [level]'s texture for [box], at RegionBox.bitmapSize (at most REGION_MAX_PX each way). Off the main thread. */
    fun region(box: RegionBox, level: Int): RegionImage
}
