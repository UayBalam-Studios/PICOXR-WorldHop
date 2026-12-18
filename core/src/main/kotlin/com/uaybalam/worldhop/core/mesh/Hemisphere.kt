package com.uaybalam.worldhop.core.mesh

/** The halves of the basemap's 180° × 180° hemisphere bitmaps (FR-18), joined side by side into the globe's texture. */
enum class Hemisphere(val lonMinDeg: Double) {
    WEST(-180.0),
    EAST(0.0),
}
