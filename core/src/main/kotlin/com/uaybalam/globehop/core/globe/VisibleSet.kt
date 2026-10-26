package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.cos

/**
 * Which airports a level shows (FR-09, FR-13) and where a pinch can land (FR-10). Directions are view-frame unit
 * vectors u = O·n; at a cap the axis is +z, so an angle from the focus is acos(u.z).
 */
object VisibleSet {
    fun shows(level: Int, tier: Tier): Boolean = tier.number <= LevelSpecs[level].maxTier

    /** At L0 an airport faces the user when its view-frame direction O·n has z > 0. */
    fun facesUser(orientation: Quat, n: Vec3): Boolean = orientation.rotate(n).z > 0

    /** [u] lies on the lens of cap [level], within θ_k of the focus: where a pinch can land (FR-10). */
    fun onCap(level: Int, u: Vec3): Boolean = u.z >= cos(Math.toRadians(theta(level)))

    /** [u] is drawn at cap [level]: within θ_k − CAP_VISIBLE_MARGIN_DEG of the focus, clear of the edge (FR-13). */
    fun drawnOnCap(level: Int, u: Vec3): Boolean =
        u.z >= cos(Math.toRadians(theta(level) - GlobeConfig.CAP_VISIBLE_MARGIN_DEG))

    /** Whether the airport at globe-frame [n] can be picked: facing the user at L0, on the lens at a cap. */
    fun pickable(level: Int, orientation: Quat, n: Vec3): Boolean =
        if (level == 0) facesUser(orientation, n) else onCap(level, orientation.rotate(n))

    /** The airports cap [level] draws around [focus]: its tiers, within the drawn angle. */
    fun shownOnCap(index: AirportIndex, level: Int, focus: LatLon): List<Airport> {
        val orientation = GlobeMath.orientation(focus)
        return index.airports.filter { shows(level, it.tier) && drawnOnCap(level, orientation.rotate(GlobeMath.unit(it.latLon))) }
    }

    private fun theta(level: Int): Double = checkNotNull(LevelSpecs[level].thetaDeg) { "level $level is the sphere" }
}
