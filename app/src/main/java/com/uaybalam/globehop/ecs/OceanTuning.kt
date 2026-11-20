package com.uaybalam.globehop.ecs

import com.uaybalam.globehop.core.config.OceanConfig
import com.uaybalam.globehop.core.ocean.OceanLook

/**
 * The oceans as they're drawn now (D47): OceanConfig's default preset until a debug command changes it for the app's
 * life. DBG `ocean on|off` turns the material's ocean branch on or off (the relief stays), `ocean_preset` picks a
 * preset, `ocean_param` changes one input, and `ocean_probe` shows a probe tap instead. Main thread.
 */
class OceanTuning {
    var on: Boolean = true
    var preset: String = OceanConfig.DEFAULT_PRESET
    var look: OceanLook = checkNotNull(OceanConfig.PRESETS[OceanConfig.DEFAULT_PRESET])

    /** A probe tap (OceanConfig.PROBES) shown instead of the surface; null for none. */
    var probe: Int? = null

    /** The material's `ocean_mode`: off, a probe, or on. */
    val mode: Int get() = if (!on) OceanConfig.MODE_OFF else probe ?: OceanConfig.MODE_ON
}
