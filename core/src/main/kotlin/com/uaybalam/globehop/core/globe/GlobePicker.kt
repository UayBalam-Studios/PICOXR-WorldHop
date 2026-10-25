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
 * Picking by lat/lon math, never per-airport hit tests (FR-10, D-12, D-16). Phase 2 covers the Globe level:
 * the shape center is the content center and the surface radius is R0.
 */
class GlobePicker(private val index: AirportIndex, private val geometry: GlobeGeometry = GlobeGeometry()) {
    /** The lat/lon under a tap at [hit] (volume meters, D-24) when the globe faces [focus]. */
    fun latLonAt(hit: Vec3, focus: LatLon): LatLon =
        GlobeMath.latLonAtView(focus, Vec3(hit.x, hit.y - geometry.contentCenterYM, hit.z))

    /** The volume point that shows [latLon] on the sphere for [focus]; null when it faces away (DBG `tap`). */
    fun surfacePoint(latLon: LatLon, focus: LatLon): Vec3? {
        val u = GlobeMath.toView(focus, GlobeMath.unit(latLon))
        if (u.z <= 0) return null
        return Vec3(u.x * geometry.r0M, u.y * geometry.r0M + geometry.contentCenterYM, u.z * geometry.r0M)
    }

    /**
     * Airports shown at [level] that face the user and lie within PICK_RADIUS_M / R of [hit] in angle, nearest
     * first, then by tier. Distances compare chords, which stay precise for the small angles involved.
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
            if (chord > maxChord || !VisibleSet.facesUser(orientation, Vec3(x, y, z))) continue
            found += airport to chord
        }
        return found.sortedWith(compareBy({ it.second }, { it.first.tier.number })).map { it.first }
    }

    private companion object {
        const val AXES = 3
    }
}
