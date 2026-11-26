package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * The airport dots' opacity while the user turns the globe (pure, 2026-11-26): [hidden] fades them out over
 * [outMs] and back in over [inMs], eased (smoothstep), from wherever a fade got to, so turning again mid-fade reverses
 * it smoothly and a partial fade takes its share of the time. Instant ones (reduce motion) jump. [outMs] and [inMs]
 * apply from the next change (DBG `dots_fade_ms`). Main thread.
 */
class DotsVeil(var outMs: Long = GlobeConfig.DOTS_FADE_OUT_MS, var inMs: Long = GlobeConfig.DOTS_FADE_IN_MS) {
    var hidden = false
        private set

    private var from = 1.0
    private var to = 1.0
    private var startMs = 0L
    private var durationMs = 0L

    /** Hides or shows the dots from [nowMs]; false when they were already going that way. */
    fun set(hide: Boolean, nowMs: Long, instant: Boolean = false): Boolean {
        if (hide == hidden) return false
        val current = alphaAt(nowMs)
        hidden = hide
        from = current
        to = if (hide) 0.0 else 1.0
        startMs = nowMs
        durationMs = if (instant) 0L else ((if (hide) outMs else inMs) * abs(to - current)).roundToLong()
        return true
    }

    /** The dots' opacity at [nowMs], 0 to 1. */
    fun alphaAt(nowMs: Long): Double {
        if (durationMs <= 0L || nowMs >= startMs + durationMs) return to
        val t = ((nowMs - startMs).toDouble() / durationMs).coerceIn(0.0, 1.0)
        val eased = t * t * (3 - 2 * t)
        return from + (to - from) * eased
    }

    /** True while a fade runs at [nowMs]. */
    fun fading(nowMs: Long): Boolean = durationMs > 0L && nowMs < startMs + durationMs
}
