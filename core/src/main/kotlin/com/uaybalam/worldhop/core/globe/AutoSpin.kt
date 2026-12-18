package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import kotlin.math.max

/**
 * FR-16's idle spin (pure): at L0 only, with Auto-rotate on and reduce motion off, while no route is shown, no list
 * is open, no first-flight tour card shows (D44) and nothing else moves the globe, IDLE_BEFORE_SPIN_MS after the last interaction λ0 increases by
 * SPIN_DEG_PER_S per second. The reducer starts and stops it; FrameDriver draws it with [lonAt].
 */
object AutoSpin {
    fun eligible(state: GlobeViewState): Boolean =
        state.level == 0 &&
            state.autoRotate &&
            !state.spinHeld &&
            !state.reduceMotion &&
            state.route == null &&
            state.candidates == null &&
            state.flight == null &&
            state.transition == null &&
            state.dragStart == null &&
            state.coast == null

    fun shouldStart(state: GlobeViewState, nowMs: Long): Boolean =
        eligible(state) && !state.spinning && nowMs - state.lastInteractionMs >= GlobeConfig.IDLE_BEFORE_SPIN_MS

    /**
     * When the app should send Tick: IDLE_BEFORE_SPIN_MS after the last interaction, or after [sinceMs] (when the
     * volume opened or came back) if that's later. Null while the spin runs or can't start.
     */
    fun startAtMs(state: GlobeViewState, sinceMs: Long): Long? =
        if (!eligible(state) || state.spinning) null else max(state.lastInteractionMs, sinceMs) + GlobeConfig.IDLE_BEFORE_SPIN_MS

    /** λ0 at [nowMs] for a spin that started at [startLon] at [startMs]. */
    fun lonAt(startLon: Double, startMs: Long, nowMs: Long): Double =
        GlobeMath.wrap180(startLon + GlobeConfig.SPIN_DEG_PER_S * (nowMs - startMs) / MS_PER_S)

    /**
     * The focus drawn at [nowMs]: while the spin runs, [GlobeViewState.focus] turned east since it started; while a
     * flick coasts (2026-11-26), turned as far as the coast has taken it.
     */
    fun focusAt(state: GlobeViewState, nowMs: Long): LatLon {
        state.coast?.let { return LatLon(state.focus.lat, it.lonAt(state.focus.lon, nowMs)) }
        val startMs = state.spinStartMs ?: return state.focus
        return LatLon(state.focus.lat, lonAt(state.focus.lon, startMs, nowMs))
    }

    private const val MS_PER_S = 1000.0
}
