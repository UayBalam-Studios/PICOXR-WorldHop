package com.uaybalam.globehop.core.config

/** Region textures for the caps and the bundled imagery tiles (FR-18, DATA-02). */
object BasemapConfig {
    /** The RegionBox reaches this far past the cap's edge. */
    const val BBOX_MARGIN_DEG = 0.5

    /** The tile pyramid in the APK's assets (DATA-02, §6.4): manifest.json, t0/{west,east}.jpg, t1/ and t2/ tiles. */
    const val ASSET_DIR = "basemap"
    const val MANIFEST_FILE = "manifest.json"

    const val PX_PER_DEG_L1 = 22.76
    const val PX_PER_DEG_L2_L3 = 60.0
    const val REGION_MAX_PX = 2048

    /** The placeholder region's graticule: lines every 10° when the box spans more than 40° of latitude, … */
    const val GRID_WIDE_SPAN_DEG = 40.0
    const val GRID_WIDE_STEP_DEG = 10

    /** … every 5° above 12°, … */
    const val GRID_MEDIUM_SPAN_DEG = 12.0
    const val GRID_MEDIUM_STEP_DEG = 5

    /** … and every degree below that. */
    const val GRID_FINE_STEP_DEG = 1

    fun pxPerDeg(level: Int): Double = if (level == 1) PX_PER_DEG_L1 else PX_PER_DEG_L2_L3

    fun gridStepDeg(latSpanDeg: Double): Int =
        when {
            latSpanDeg > GRID_WIDE_SPAN_DEG -> GRID_WIDE_STEP_DEG
            latSpanDeg > GRID_MEDIUM_SPAN_DEG -> GRID_MEDIUM_STEP_DEG
            else -> GRID_FINE_STEP_DEG
        }
}
