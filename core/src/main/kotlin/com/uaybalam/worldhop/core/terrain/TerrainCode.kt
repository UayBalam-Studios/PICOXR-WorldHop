package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.config.ReliefConfig
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * The terrain's signed square-root code (D45, tools/build_basemap.py): 0–127 is water, 127 at the shore and 0 at
 * SEA_MAX_M or deeper; 128–255 is land, 128 at sea level and 255 at LAND_MAX_M or higher. The steps are finest near
 * sea level, where the plains and the shelves are: 18 m at 200 m, 80 m at 4,000 m (a linear code's 50 m steps drew
 * contour lines across the plains, docs/evidence/relief/00_lookdev_plains_linear_vs_sqrt.png).
 */
object TerrainCode {
    const val SEA_LEVEL = 128
    const val SHORE = 127
    private const val STEPS = 127.0

    fun isWater(code: Int): Boolean = code < SEA_LEVEL

    /** Land's height above sea level in meters; 0 for water. */
    fun landMeters(code: Int): Double = if (code < SEA_LEVEL) 0.0 else square((code - SEA_LEVEL) / STEPS) * ReliefConfig.LAND_MAX_M

    /** Water's depth in meters; 0 for land. */
    fun depthMeters(code: Int): Double = if (code >= SEA_LEVEL) 0.0 else square((SHORE - code) / STEPS) * ReliefConfig.SEA_MAX_M

    /** Meters above sea level: negative under water. */
    fun meters(code: Int): Double = if (isWater(code)) -depthMeters(code) else landMeters(code)

    /** The code for [meters] above sea level (negative: a depth), clamped to the code's range; 0 m is land. */
    fun encode(meters: Double): Int =
        if (meters >= 0) {
            SEA_LEVEL + (sqrt((meters / ReliefConfig.LAND_MAX_M).coerceAtMost(1.0)) * STEPS).roundToInt()
        } else {
            SHORE - (sqrt((-meters / ReliefConfig.SEA_MAX_M).coerceAtMost(1.0)) * STEPS).roundToInt()
        }

    /** [landMeters] for every code, so grids decode without the arithmetic. */
    val LAND_METERS: FloatArray = FloatArray(256) { landMeters(it).toFloat() }

    private fun square(x: Double) = x * x
}
