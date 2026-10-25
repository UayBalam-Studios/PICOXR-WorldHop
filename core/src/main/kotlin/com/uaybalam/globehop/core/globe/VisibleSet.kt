package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3

/** Which airports a level shows (FR-09, FR-13). Phase 2 has the Globe level; the caps arrive in Phase 4. */
object VisibleSet {
    fun shows(level: Int, tier: Tier): Boolean = tier.number <= LevelSpecs[level].maxTier

    /** At L0 an airport faces the user when its view-frame direction O·n has z > 0. */
    fun facesUser(orientation: Quat, n: Vec3): Boolean = orientation.rotate(n).z > 0
}
