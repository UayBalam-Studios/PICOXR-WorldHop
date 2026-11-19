package com.uaybalam.globehop.ecs

import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.terrain.ReliefLight

/**
 * The relief as it's drawn now (D45): ReliefConfig's values until a debug command changes one for the app's life.
 * DBG `relief on|off` swaps the surfaces to the unlit fallback, `relief_shade "<level> <x>"` sets a level's slope
 * strength, `relief_rise "<level> <x>"` its rise, and `relief_light "<x> <y> <z>"` the light in the view frame.
 * Main thread.
 */
class ReliefTuning {
    val shade: DoubleArray = ReliefConfig.SHADE.copyOf()
    val rise: DoubleArray = ReliefConfig.RISE.copyOf()
    var light: Vec3 = ReliefLight.VIEW
    var on: Boolean = true
}
