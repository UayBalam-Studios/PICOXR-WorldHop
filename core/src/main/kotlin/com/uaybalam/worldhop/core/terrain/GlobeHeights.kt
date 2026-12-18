package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.config.ReliefConfig
import kotlin.math.roundToInt

/**
 * The terrain the whole globe stands on (D46, pure): [world]'s land (t0) smoothed over the terrain globe's spacing,
 * so a peak between vertices is neither skipped nor aliased. Every terrain-globe vertex samples it bilinearly ([at]),
 * the detail patches lie on the globe's triangles, and a marker stands on its highest point within reach ([maxWithin]),
 * so nothing under a marker is above it. Water is 0. The smoothed grid stays in memory while the globe is built (8 MB
 * at t0's 2048 × 1024).
 */
class GlobeHeights(
    val world: HeightField,
    val spacingDeg: Double = ReliefConfig.GLOBE_SPACING_DEG,
) {
    val smoothed: FloatArray = world.smoothed(boxSize(world, spacingDeg))

    /**
     * The smoothed land at (lat, lon), in meters: what a terrain-globe vertex there rises from; at least 0, since the
     * box's running sums leave crumbs of rounding over the sea.
     */
    fun at(
        lat: Double,
        lon: Double,
    ): Double = maxOf(0.0, world.sample(smoothed, lat, lon))

    /**
     * The highest smoothed land within [radiusDeg] of (lat, lon), in meters, one grid pixel wider, since a vertex's
     * bilinear read takes the pixels round it.
     */
    fun maxWithin(
        lat: Double,
        lon: Double,
        radiusDeg: Double,
    ): Double = world.maxWithin(smoothed, lat, lon, radiusDeg + 1.0 / world.pxPerDegLat)

    companion object {
        /** The smoothing box for [spacingDeg]: [field]'s pixels across one spacing, rounded to odd. */
        fun boxSize(
            field: HeightField,
            spacingDeg: Double,
        ): Int = (spacingDeg * field.pxPerDegLat).roundToInt().coerceAtLeast(1) or 1
    }
}
