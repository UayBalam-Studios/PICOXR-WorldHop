package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.GlobeLayoutConfig
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.math.Vec3
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Picking by lat/lon math, never per-airport hit tests (FR-10, D-12, D-16). A tap's direction is measured from the
 * sphere's center, the content center at every level (zoom-3d). Since D46 the terrain globe raises every marker, so
 * a pinch aimed at a marker lands on R_k (the hit sphere) where the viewer's line of sight through the raised marker
 * meets it: with [lift] set, markers are measured from that apparent spot, seen from the viewer's usual place,
 * GlobeLayoutConfig.VIEW_DISTANCE_M in front of the volume's center.
 */
class GlobePicker(private val index: AirportIndex, private val geometry: GlobeGeometry = GlobeGeometry()) {
    /** Each marker's lift at a level, in meters (TerrainLift, D46), or null when markers aren't raised. */
    var lift: ((LatLon, Int) -> Double)? = null
        set(value) {
            field = value
            lifts.clear()
        }

    /** The lifts asked so far, by airport and level, until [lift] changes. */
    private val lifts = HashMap<Long, Double>()

    /** The lat/lon under a tap at [hit] (volume meters, D-24) when the view faces [focus], at any level. */
    fun latLonAt(hit: Vec3, focus: LatLon): LatLon = GlobeMath.latLonAtView(focus, hit - center)

    /**
     * The volume point a pinch on [latLon]'s marker lands on, at [level] for [focus]: the raised marker's apparent spot
     * on R_k ([lift]); null where a pinch can't pick it, its marker under half visible (D42, DBG `tap`).
     */
    fun surfacePoint(latLon: LatLon, focus: LatLon, level: Int = 0): Vec3? {
        val u = GlobeMath.toView(focus, GlobeMath.unit(latLon))
        if (!VisibleSet.pickable(level, u)) return null
        val r = LevelSpecs[level].surfaceRadiusM(geometry)
        val up = lift?.invoke(latLon, level) ?: 0.0
        val seen = if (up > 0.0) apparent(u, r, up) else u * r
        return seen?.let { center + it }
    }

    /**
     * Airports shown at [level] that the user can pinch (their markers at least half visible, D42) and whose markers
     * appear within PICK_RADIUS_M / R_k of [hit] in angle, nearest first, then by tier. Distances compare chords, which
     * stay precise for the small angles involved.
     */
    fun candidates(hit: LatLon, focus: LatLon, level: Int = 0): List<Airport> {
        val spec = LevelSpecs[level]
        val r = spec.surfaceRadiusM(geometry)
        val radius = geometry.pickRadiusM / r
        val maxChord = 2 * sin(radius / 2)
        val raise = lift
        // With raised markers, look PARALLAX_WINDOW_RAD further, then measure from each marker's apparent spot.
        val window = if (raise == null) maxChord else 2 * sin((radius + PARALLAX_WINDOW_RAD) / 2)
        val h = GlobeMath.unit(hit)
        val orientation = GlobeMath.orientation(focus)
        val hView = orientation.rotate(h)
        val units = index.units
        val found = ArrayList<Pair<Airport, Double>>()
        for ((i, airport) in index.airports.withIndex()) {
            if (!VisibleSet.shows(level, airport.tier)) continue
            val n = Vec3(units[AXES * i].toDouble(), units[AXES * i + 1].toDouble(), units[AXES * i + 2].toDouble())
            val chord = (n - h).length()
            if (chord > window || !VisibleSet.pickable(level, orientation, n)) continue
            if (raise == null) {
                found += airport to chord
                continue
            }
            val up = lifts.getOrPut(i.toLong() * LEVEL_KEYS + level) { raise(airport.latLon, level) }
            val seen = apparent(orientation.rotate(n), r, up) ?: continue
            val apparentChord = (seen * (1.0 / r) - hView).length()
            if (apparentChord <= maxChord) found += airport to apparentChord
        }
        return found.sortedWith(compareBy({ it.second }, { it.first.tier.number })).map { it.first }
    }

    /**
     * Where the viewer's line of sight through the view-frame point u · ([r] + [up]) meets the sphere r (from the
     * sphere's center), or null when it passes the sphere's edge.
     */
    private fun apparent(u: Vec3, r: Double, up: Double): Vec3? {
        if (up <= 0.0) return u * r
        val dir = (u * (r + up) - eye).normalized()
        val b = eye dot dir
        val disc = b * b - ((eye dot eye) - r * r)
        if (disc < 0.0) return null
        return eye + dir * (-b - sqrt(disc))
    }

    /** Every level's sphere is centered at the content center (zoom-3d), in volume coordinates. */
    private val center = Vec3(0.0, geometry.contentCenterYM, 0.0)

    /** The viewer's usual place, from the sphere's center: VIEW_DISTANCE_M in front of the volume's center. */
    private val eye = Vec3(0.0, -geometry.contentCenterYM, GlobeLayoutConfig.VIEW_DISTANCE_M)

    private companion object {
        const val AXES = 3
        const val LEVEL_KEYS = 8L

        /** How much further than the pick radius a raised marker's base may lie from where it appears: 25°. */
        const val PARALLAX_WINDOW_RAD = 0.436
    }
}
