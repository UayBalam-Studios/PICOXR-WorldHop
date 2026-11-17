package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3

/**
 * Which airports a level shows (FR-13) and where a pinch can land (FR-10). Since D42 every level shows all its tiers'
 * airports over the whole sphere, fading with their angle from the focus (MarkerFade), and a pinch picks where a
 * marker is at least half visible. Directions are view-frame unit vectors u = O·n, so u.z is the cosine of the angle
 * from the focus.
 */
object VisibleSet {
    fun shows(level: Int, tier: Tier): Boolean = tier.number <= LevelSpecs[level].maxTier

    /** [u] can be picked at [level]: its marker's opacity is at least 0.5 (D42). */
    fun pickable(level: Int, u: Vec3): Boolean = u.z >= MarkerFade.pickCos(level)

    /** Whether the airport at globe-frame [n] can be picked with the globe turned by [orientation]. */
    fun pickable(level: Int, orientation: Quat, n: Vec3): Boolean = pickable(level, orientation.rotate(n))
}
