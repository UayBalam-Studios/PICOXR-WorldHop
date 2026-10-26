package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.Entity
import com.uaybalam.globehop.core.math.LatLon

/**
 * Where a level's markers go (SP-06). At the Globe level [parent] is L0Group and markers are built in the globe
 * frame (its rotation turns them); at a cap it's that CapGroup's root and markers are built in view coordinates for
 * [focus]. [focus] only matters at caps.
 */
class MarkerFrame(val parent: Entity, val level: Int, val focus: LatLon) {
    val isCap: Boolean get() = level > 0
}
