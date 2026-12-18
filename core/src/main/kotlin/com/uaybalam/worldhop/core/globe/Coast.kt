package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.GlobeMath
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.roundToLong
import kotlin.math.sign

/**
 * A flick's coast (pure; 2026-11-26): after a drag let go at [degPerS] (signed: + turns the focus east), the globe
 * keeps turning about its axis from [startMs] and slows under friction, dω/dt = −ω/τ − a·sign(ω) (GlobeConfig's
 * COAST_TAU_S and COAST_DECEL_DEG_PER_S2), so it stops at [endMs] at zero speed, like a desk globe, with no snap at
 * the end. Only the longitude turns; the latitude stays where the drag left it.
 */
data class Coast(val startMs: Long, val degPerS: Double) {
    private val speed = abs(degPerS)
    private val direction = sign(degPerS)
    private val tau = GlobeConfig.COAST_TAU_S
    private val drag = GlobeConfig.COAST_DECEL_DEG_PER_S2 * tau

    /** How long it coasts: τ ln(1 + |ω0| / (a τ)). */
    val durationMs: Long = (tau * ln(1 + speed / drag) * MS_PER_S).roundToLong()

    val endMs: Long get() = startMs + durationMs

    /** Degrees turned by [nowMs] (signed), the whole turn from [endMs] on. */
    fun turnedDeg(nowMs: Long): Double {
        val t = ((nowMs - startMs).coerceIn(0L, durationMs)) / MS_PER_S
        return direction * ((speed + drag) * tau * (1 - exp(-t / tau)) - drag * t)
    }

    /** The turn rate at [nowMs] in degrees per second (signed), 0 from [endMs] on. */
    fun speedAt(nowMs: Long): Double {
        if (nowMs >= endMs) return 0.0
        val t = ((nowMs - startMs).coerceAtLeast(0L)) / MS_PER_S
        return direction * ((speed + drag) * exp(-t / tau) - drag).coerceAtLeast(0.0)
    }

    /** The longitude drawn at [nowMs] for a coast that started at [startLon]. */
    fun lonAt(startLon: Double, nowMs: Long): Double = GlobeMath.wrap180(startLon + turnedDeg(nowMs))

    fun done(nowMs: Long): Boolean = nowMs >= endMs

    companion object {
        /**
         * The coast for a drag let go with the hand moving at [handMps] (volume meters a second, +x right) on [level]'s
         * sphere: moving right turns the focus west, as the drag does. Null under COAST_MIN_DEG_PER_S; capped at
         * COAST_MAX_DEG_PER_S.
         */
        fun fromRelease(handMps: Double, level: Int, geometry: GlobeGeometry, nowMs: Long): Coast? {
            val degPerS = -Math.toDegrees(handMps / LevelSpecs[level].surfaceRadiusM(geometry))
            if (!degPerS.isFinite() || abs(degPerS) < GlobeConfig.COAST_MIN_DEG_PER_S) return null
            val capped = degPerS.coerceIn(-GlobeConfig.COAST_MAX_DEG_PER_S, GlobeConfig.COAST_MAX_DEG_PER_S)
            return Coast(nowMs, capped)
        }

        /** The hand speed (m/s, +x right) that [fromRelease] turns into [degPerS] on [level]'s sphere: DBG `fling`. */
        fun handSpeedFor(degPerS: Double, level: Int, geometry: GlobeGeometry): Double =
            -Math.toRadians(degPerS) * LevelSpecs[level].surfaceRadiusM(geometry)

        private const val MS_PER_S = 1000.0
    }
}
