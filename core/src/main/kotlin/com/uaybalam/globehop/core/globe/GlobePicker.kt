package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Picking by lat/lon math, never per-airport hit tests (FR-10, D-12, D-16). A tap's direction is measured from the
 * sphere's center, the content center at every level (zoom-3d).
 */
class GlobePicker(private val index: AirportIndex, private val geometry: GlobeGeometry = GlobeGeometry()) {
    /** The lat/lon under a tap at [hit] (volume meters, D-24) when the view faces [focus], at any level. */
    fun latLonAt(hit: Vec3, focus: LatLon): LatLon = GlobeMath.latLonAtView(focus, hit - center)

    /**
     * The volume point that shows [latLon] on [level] for [focus]; null where a pinch can't pick it, its marker under
     * half visible (D42, DBG `tap`).
     */
    fun surfacePoint(latLon: LatLon, focus: LatLon, level: Int = 0): Vec3? {
        val u = GlobeMath.toView(focus, GlobeMath.unit(latLon))
        return if (VisibleSet.pickable(level, u)) center + u * LevelSpecs[level].surfaceRadiusM(geometry) else null
    }

    /**
     * Airports shown at [level] that the user can pinch (their markers at least half visible, D42) and that lie within
     * PICK_RADIUS_M / R_k of [hit] in angle, nearest first, then by tier. Distances compare chords, which stay precise
     * for the small angles involved.
     */
    fun candidates(hit: LatLon, focus: LatLon, level: Int = 0): List<Airport> {
        val spec = LevelSpecs[level]
        val radius = geometry.pickRadiusM / spec.surfaceRadiusM(geometry)
        val maxChord = 2 * sin(radius / 2)
        val h = GlobeMath.unit(hit)
        val orientation = GlobeMath.orientation(focus)
        val units = index.units
        val found = ArrayList<Pair<Airport, Double>>()
        for ((i, airport) in index.airports.withIndex()) {
            if (!VisibleSet.shows(level, airport.tier)) continue
            val x = units[AXES * i].toDouble()
            val y = units[AXES * i + 1].toDouble()
            val z = units[AXES * i + 2].toDouble()
            val dx = x - h.x
            val dy = y - h.y
            val dz = z - h.z
            val chord = sqrt(dx * dx + dy * dy + dz * dz)
            if (chord > maxChord || !VisibleSet.pickable(level, orientation, Vec3(x, y, z))) continue
            found += airport to chord
        }
        return found.sortedWith(compareBy({ it.second }, { it.first.tier.number })).map { it.first }
    }

    /** Every level's sphere is centered at the content center (zoom-3d), in volume coordinates. */
    private val center = Vec3(0.0, geometry.contentCenterYM, 0.0)

    private companion object {
        const val AXES = 3
    }
}
