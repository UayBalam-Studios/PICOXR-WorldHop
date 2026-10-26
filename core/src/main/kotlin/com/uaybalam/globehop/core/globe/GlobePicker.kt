package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.mesh.CapMeshBuilder
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Picking by lat/lon math, never per-airport hit tests (FR-10, D-12, D-16). A tap's direction is measured from the
 * shape's center: the content center at L0, the content center plus c_k at a cap.
 */
class GlobePicker(private val index: AirportIndex, private val geometry: GlobeGeometry = GlobeGeometry()) {
    /** The lat/lon under a tap at [hit] (volume meters, D-24) on [level] when the view faces [focus]. */
    fun latLonAt(hit: Vec3, focus: LatLon, level: Int = 0): LatLon = GlobeMath.latLonAtView(focus, hit - shapeCenter(level))

    /** The volume point that shows [latLon] on [level] for [focus]; null when it isn't shown there (DBG `tap`). */
    fun surfacePoint(latLon: LatLon, focus: LatLon, level: Int = 0): Vec3? {
        val u = GlobeMath.toView(focus, GlobeMath.unit(latLon))
        val shown = if (level == 0) u.z > 0 else VisibleSet.onCap(level, u)
        return if (shown) shapeCenter(level) + u * LevelSpecs[level].surfaceRadiusM(geometry) else null
    }

    /**
     * Airports shown at [level] that the user can pinch (facing at L0, on the lens at a cap) and that lie within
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

    /** The center of the shape that [level] draws, in volume coordinates. */
    private fun shapeCenter(level: Int): Vec3 {
        val content = Vec3(0.0, geometry.contentCenterYM, 0.0)
        return if (level == 0) content else content + CapMeshBuilder.center(level, geometry)
    }

    private companion object {
        const val AXES = 3
    }
}
