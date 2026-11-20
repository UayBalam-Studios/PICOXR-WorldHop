package com.uaybalam.globehop.core.ocean

import com.uaybalam.globehop.core.config.OceanConfig
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The oceans' motion (D47, pure): Kotlin drives it rather than the Shader Graph's Time node, which is one float of the
 * renderer's uptime (coarse at mediump after minutes) with a start the app can't read, so freezing it would pop.
 *
 * Each wave train's phase turns at its own speed (OceanLook's trains), in double, wrapped to [0, 2π), by the time
 * between steps, at most MAX_STEP_MS; the warp's offset circles in noise space, R (cos θ, sin θ, 0), once every
 * WARP_DRIFT_PERIOD_S. So the inputs stay bounded and [pause] (Reduce motion, the background, the oceans off) holds
 * them: the next [advance] continues from where they stood. [look] changes the trains' speeds, not their phases.
 *
 * [gain] fades the trains while the globe turns fast, from the angle between successive view directions in the globe
 * frame (the focus, conj(O) · ẑ), eased over GAIN_TAU_MS: the glint is fixed to the viewer, so waves sliding under it
 * flicker at about speed × radius / wavelength.
 */
class OceanClock(look: OceanLook = OceanConfig.TODAY) {
    private var omegas = look.trains.map { it.omega }.toDoubleArray()
    private val phases = look.trains.map { it.phase0 }.toDoubleArray()
    private var warpTheta = 0.0
    private var lastMs = NONE
    private val lastView = DoubleArray(AXES)
    private var hasView = false

    /** The trains' gain now, 0 to 1. */
    var gain: Double = 1.0
        private set

    /** The globe's turning speed at the last step, in degrees a second (0 before two steps). */
    var speedDegPerS: Double = 0.0
        private set

    /** The trains' speeds follow [look]; their phases carry on from where they are. */
    fun use(look: OceanLook) {
        omegas = look.trains.map { it.omega }.toDoubleArray()
    }

    /** Steps to [nowMs] with the view direction [view] (a unit vector in the globe frame). */
    fun advance(
        nowMs: Long,
        view: DoubleArray,
    ) {
        val dtMs = if (lastMs == NONE) 0L else (nowMs - lastMs).coerceIn(0L, OceanConfig.MAX_STEP_MS)
        lastMs = nowMs
        if (dtMs > 0) {
            val dt = dtMs / MS_PER_S
            for (i in phases.indices) phases[i] = wrap(phases[i] - omegas[i] * dt)
            warpTheta = wrap(warpTheta + TAU * dt / OceanConfig.WARP_DRIFT_PERIOD_S)
            if (hasView) {
                speedDegPerS = Math.toDegrees(angle(lastView, view)) / dt
                val target = OceanLook.waveGain(speedDegPerS)
                gain += (target - gain) * (1 - exp(-dtMs / OceanConfig.GAIN_TAU_MS))
            }
        }
        view.copyInto(lastView, endIndex = AXES)
        hasView = true
    }

    /** Holds the phases: the next [advance] continues from them, so a resume never jumps. The gain is kept too. */
    fun pause() {
        lastMs = NONE
        hasView = false
        speedDegPerS = 0.0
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
        const val AXES = 3
        const val MS_PER_S = 1000.0
        const val TAU = 2 * PI

        fun wrap(a: Double): Double {
            val r = a % TAU
            return if (r < 0) r + TAU else r
        }

        /** The angle between unit vectors [a] and [b], from their chord (exact for small angles, unlike acos). */
        fun angle(
            a: DoubleArray,
            b: DoubleArray,
        ): Double {
            val dx = a[0] - b[0]
            val dy = a[1] - b[1]
            val dz = a[2] - b[2]
            return 2 * asin((sqrt(dx * dx + dy * dy + dz * dz) / 2).coerceAtMost(1.0))
        }
    }
}
