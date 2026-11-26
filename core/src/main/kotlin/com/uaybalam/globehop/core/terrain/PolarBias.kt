package com.uaybalam.globehop.core.terrain

import kotlin.math.cos
import kotlin.math.ln

/**
 * GlobeSurface's polar mip bias (pure, 2026-11-26; ReliefConfig.POLAR_BIAS_*): the graph samples its imagery and relief
 * with bias = clamp(log2 √max(1 − N.y², 1e-8) + [offset], [min], 0), N.y being sin φ, so from [fromDeg] on the textures are
 * sampled up to −[min] mips finer, cancelling the extra mips u's 1 / cos φ stretch costs near the poles. [at] mirrors the
 * graph, for the tests and the DBG log.
 */
object PolarBias {
    /** The graph's `polar_bias_offset`: −log2 cos [fromDeg], so the bias starts at 0 there. */
    fun offset(fromDeg: Double): Double = -ln(cos(Math.toRadians(fromDeg))) / LN2

    /** The graph's `polar_bias_min`: the most mips finer, as a negative bias. */
    fun min(maxMips: Double): Double = -maxMips

    /** The bias the graph samples with at latitude [latDeg] (either hemisphere). */
    fun at(latDeg: Double, fromDeg: Double, maxMips: Double): Double {
        val sin = kotlin.math.sin(Math.toRadians(latDeg))
        val cos2 = (1 - sin * sin).coerceAtLeast(MIN_COS2)
        return (ln(cos2) * HALF_OVER_LN2 + offset(fromDeg)).coerceIn(min(maxMips), 0.0)
    }

    /** The graph's floor under cos² φ, so the log stays finite at the poles. */
    const val MIN_COS2 = 1e-8

    /** 0.5 / ln 2: the graph's `PoleLog2Cos` factor, log2 √x = ln x · 0.5 / ln 2. */
    const val HALF_OVER_LN2 = 0.7213475

    private val LN2 = ln(2.0)
}
