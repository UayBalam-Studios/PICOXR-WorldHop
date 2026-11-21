package com.uaybalam.globehop.ecs

import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.terrain.ReliefLight
import com.uaybalam.globehop.core.terrain.ReliefShade

/**
 * The relief as it's drawn now (D45): ReliefConfig's values until a debug command changes one for the app's life.
 * DBG `relief on|off` swaps the globe to the unlit fallback, `relief_shade "<level> <x>"` sets a level's slope strength
 * ([shade]: the sharp relief's per level, or t0's one strength when the globe wears t0's, D48), `relief_rise <x>` the
 * whole globe's rise (D46), and `relief_light "<x> <y> <z>"` the light in the view frame. Main thread.
 */
class ReliefTuning {
    val shade = ReliefShade()
    var rise: Double = ReliefConfig.RISE
    var light: Vec3 = ReliefLight.VIEW
    var on: Boolean = true
}
