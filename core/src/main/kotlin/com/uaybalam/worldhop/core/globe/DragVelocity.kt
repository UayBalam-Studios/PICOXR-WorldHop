package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.config.GlobeConfig

/**
 * The hand's speed when a drag is let go (pure, 2026-11-26): the drag's cumulative x (volume meters) at each event's
 * time, and at the release, the speed over the last [windowMs]: from the last sample at or before the window's start
 * (the drag's start when it's shorter) to the release. A hand held still before letting go gives 0, whether or not the
 * SDK sends events while it's still. A fixed ring of samples, so a drag allocates nothing. Main thread.
 */
class DragVelocity(private val windowMs: Long = GlobeConfig.FLING_WINDOW_MS) {
    private val times = LongArray(CAPACITY)
    private val xs = DoubleArray(CAPACITY)
    private var count = 0
    private var next = 0

    /** A drag starts at [nowMs], at x = 0. */
    fun start(nowMs: Long) {
        count = 0
        next = 0
        add(nowMs, 0.0)
    }

    /** The drag's cumulative [x] at [nowMs]. */
    fun add(nowMs: Long, x: Double) {
        times[next] = nowMs
        xs[next] = x
        next = (next + 1) % CAPACITY
        if (count < CAPACITY) count++
    }

    /** Meters a second along x at a release at [nowMs] with the drag's cumulative [x]; 0 without a sample. */
    fun speedAt(nowMs: Long, x: Double): Double {
        if (count == 0) return 0.0
        val from = nowMs - windowMs
        // The newest sample at or before the window's start; the oldest kept when every sample is newer.
        var refTime = Long.MIN_VALUE
        var refX = 0.0
        var oldestTime = Long.MAX_VALUE
        var oldestX = 0.0
        for (k in 0 until count) {
            val i = (next - 1 - k + CAPACITY) % CAPACITY
            val t = times[i]
            if (t <= from && t > refTime) {
                refTime = t
                refX = xs[i]
            }
            if (t < oldestTime) {
                oldestTime = t
                oldestX = xs[i]
            }
        }
        if (refTime == Long.MIN_VALUE) {
            refTime = oldestTime
            refX = oldestX
        }
        val dtMs = nowMs - refTime
        return if (dtMs <= 0L) 0.0 else (x - refX) / (dtMs / MS_PER_S)
    }

    private companion object {
        /** About a second of events at the headset's 72–90 Hz: far more than one window needs. */
        const val CAPACITY = 96
        const val MS_PER_S = 1000.0
    }
}
