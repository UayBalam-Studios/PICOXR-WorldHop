package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.config.ReliefConfig

/**
 * The relief's slope strength on the one globe (D48, pure): the sharp relief's per-level strength ([perLevel], from
 * ReliefConfig.SHADE_SHARP), eased along a level change's growth, or t0's one strength ([world]) at every level when
 * the globe fell back to t0. During a growth from [from] to [to] the strength follows the growth's eased [progress]
 * (0 to 1, ZoomGeometry.progressAt), so it changes while the globe grows and never while it turns.
 */
class ReliefShade(
    val perLevel: DoubleArray = ReliefConfig.SHADE_SHARP.copyOf(),
    var world: Double = ReliefConfig.SHADE_WORLD,
) {
    /** The strength at [level] for the [sharp] relief, or t0's. */
    fun at(
        level: Int,
        sharp: Boolean,
    ): Double = if (sharp) perLevel[level] else world

    /** The strength [progress] (0…1) of the way from [from]'s to [to]'s. */
    fun during(
        from: Int,
        to: Int,
        progress: Double,
        sharp: Boolean,
    ): Double {
        if (!sharp) return world
        val p = progress.coerceIn(0.0, 1.0)
        return perLevel[from] + (perLevel[to] - perLevel[from]) * p
    }
}
