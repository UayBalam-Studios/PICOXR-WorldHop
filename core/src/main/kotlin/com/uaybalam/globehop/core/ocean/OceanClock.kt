package com.uaybalam.globehop.core.ocean

import com.uaybalam.globehop.core.config.OceanConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The oceans' motion (D47, pure): Kotlin drives it rather than the Shader Graph's Time node, which is one float of the
 * renderer's uptime (coarse at mediump after minutes) with a start the app can't read, so freezing it would pop.
 *
 * Each wave train's phase turns at its own speed (OceanLook's trains), in double, wrapped to [0, 2π), by the time
 * between steps, at most MAX_STEP_MS; the warp's offset circles in noise space, R (cos θ, sin θ, 0), once every
 * WARP_DRIFT_PERIOD_S. So the inputs stay bounded and [pause] (Reduce motion, the background, the oceans off) holds
 * them: the next [advance] continues from where they stood. [look] changes the trains' speeds, not their phases.
 *
 * The waves stay at full strength while the globe turns (D48, the human's choice: nothing changes as you turn it). D47
 * faded them above 6°/s so the view-fixed glint wouldn't sparkle while the sea slid under it.
 */
class OceanClock(look: OceanLook = OceanConfig.TODAY) {
    private var omegas = look.trains.map { it.omega }.toDoubleArray()
    private val phases = look.trains.map { it.phase0 }.toDoubleArray()
    private var warpTheta = 0.0
    private var lastMs = NONE

    /** The trains' speeds follow [look]; their phases carry on from where they are. */
    fun use(look: OceanLook) {
        omegas = look.trains.map { it.omega }.toDoubleArray()
    }

    /** Steps to [nowMs]. */
    fun advance(nowMs: Long) {
        val dtMs = if (lastMs == NONE) 0L else (nowMs - lastMs).coerceIn(0L, OceanConfig.MAX_STEP_MS)
        lastMs = nowMs
        if (dtMs > 0) {
            val dt = dtMs / MS_PER_S
            for (i in phases.indices) phases[i] = wrap(phases[i] - omegas[i] * dt)
            warpTheta = wrap(warpTheta + TAU * dt / OceanConfig.WARP_DRIFT_PERIOD_S)
        }
    }

    /** Holds the phases: the next [advance] continues from them, so a resume never jumps. */
    fun pause() {
        lastMs = NONE
    }

    /** The trains' phases now, in [0, 2π), into [out]. */
    fun phasesInto(out: DoubleArray) = phases.copyInto(out)

    /** The warp's offset, R (cos θ, sin θ, 0), into [out]. */
    fun warpOffsetInto(out: DoubleArray) {
        out[0] = OceanConfig.WARP_DRIFT_RADIUS * cos(warpTheta)
        out[1] = OceanConfig.WARP_DRIFT_RADIUS * sin(warpTheta)
        out[2] = 0.0
    }

    private companion object {
        const val NONE = Long.MIN_VALUE
        const val MS_PER_S = 1000.0
        const val TAU = 2 * PI

        fun wrap(a: Double): Double {
            val r = a % TAU
            return if (r < 0) r + TAU else r
        }
    }
}
