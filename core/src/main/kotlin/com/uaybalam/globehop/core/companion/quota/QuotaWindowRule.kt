package com.uaybalam.globehop.core.companion.quota

/**
 * Chupi's questions in a rolling window: the gate's rule (`server/chupi-gate/src/quota.js`) in Kotlin, over the times
 * when questions were counted, on the counter's own clock. The gate is the only real counter; debug builds' fake gate
 * (FakeChupiGate) counts with this, so the box's states can be seen without a request. Nothing here reads a clock.
 */
object QuotaWindowRule {
    /**
     * The counted times still inside the window that ends at [nowMs], oldest first. A time after [nowMs] still counts,
     * so the window errs toward counting, never toward a free question.
     */
    fun kept(times: List<Long>, nowMs: Long, windowMs: Long): List<Long> = times.filter { it > nowMs - windowMs }.sorted()

    /**
     * The window at [nowMs] as the gate's answer: `used`, `left` = max(0, limit − used), and when `left` next grows
     * (null while nothing is counted), never more than a window after [nowMs].
     */
    fun answer(times: List<Long>, nowMs: Long, limit: Int, windowMs: Long, open: Boolean = true, paused: Boolean = false): QuotaAnswer {
        val k = kept(times, nowMs, windowMs)
        val used = k.size
        val left = maxOf(0, limit - used)
        val next =
            if (used == 0) {
                null
            } else {
                val oldest = if (left > 0) k[0] else k[used - limit]
                (oldest + windowMs).coerceIn(nowMs + 1, nowMs + windowMs)
            }
        return QuotaAnswer(open, limit, windowMs, used, left, nowMs, next, paused)
    }

    /** The times to keep after counting one question at [atMs], or null when the window is full. */
    fun take(times: List<Long>, atMs: Long, limit: Int, windowMs: Long): List<Long>? {
        val k = kept(times, atMs, windowMs)
        return if (k.size >= limit) null else k + atMs
    }

    /** The times after giving back the one counted at [atMs] (a question Claude never took); unknown times change nothing. */
    fun giveBack(times: List<Long>, atMs: Long): List<Long> {
        val i = times.indexOf(atMs)
        return if (i < 0) times else times.filterIndexed { j, _ -> j != i }
    }
}
