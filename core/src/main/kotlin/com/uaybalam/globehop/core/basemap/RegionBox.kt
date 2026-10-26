package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.config.BasemapConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import kotlin.math.asin
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * The lat/lon box a cap's region texture covers (FR-18, pure): latitudes φ0 ± [latHalfDeg] (θ + m) and longitude
 * offsets Δλ = wrap180(λ − λ0) within ± [lonHalfDeg] (asin(min(1, sin(θ + m) / cos φ0)) + m), with
 * m = BBOX_MARGIN_DEG. Focus latitudes are clamped per level (FR-09), so a box never reaches a pole and its
 * offsets never wrap.
 */
data class RegionBox(val focus: LatLon, val latHalfDeg: Double, val lonHalfDeg: Double) {
    val latMin: Double get() = focus.lat - latHalfDeg
    val latMax: Double get() = focus.lat + latHalfDeg
    val latSpan: Double get() = 2 * latHalfDeg
    val lonSpan: Double get() = 2 * lonHalfDeg

    /** [lon]'s offset from the focus, Δλ, in −180…180. */
    fun lonOffset(lon: Double): Double = GlobeMath.wrap180(lon - focus.lon)

    /** The texture's u at [lon]: 0 at the box's west edge, 1 at its east edge. */
    fun u(lon: Double): Double = (lonOffset(lon) + lonHalfDeg) / lonSpan

    /** The texture's v at [lat], from a top-left origin: 0 at the box's north edge, 1 at its south edge. */
    fun v(lat: Double): Double = (latMax - lat) / latSpan

    /** The region bitmap's width and height for [level]: px per degree, at most REGION_MAX_PX each way. */
    fun bitmapSize(level: Int): Pair<Int, Int> {
        val pxPerDeg = BasemapConfig.pxPerDeg(level)
        return pixels(lonSpan * pxPerDeg) to pixels(latSpan * pxPerDeg)
    }

    companion object {
        /** The box for the cap of [level] (1–3) centered on [focus]. */
        fun of(focus: LatLon, level: Int): RegionBox {
            val theta = checkNotNull(LevelSpecs[level].thetaDeg) { "level $level is the sphere; it has no region" }
            val margin = BasemapConfig.BBOX_MARGIN_DEG
            val reach = theta + margin
            val lonReach = asin(min(1.0, sin(Math.toRadians(reach)) / cos(Math.toRadians(focus.lat))))
            return RegionBox(focus, latHalfDeg = reach, lonHalfDeg = Math.toDegrees(lonReach) + margin)
        }

        /** Rounds up, ignoring floating-point noise, and caps at REGION_MAX_PX. */
        private fun pixels(exact: Double): Int = min(BasemapConfig.REGION_MAX_PX, ceil(exact - EPSILON).toInt())

        private const val EPSILON = 1e-9
    }
}
