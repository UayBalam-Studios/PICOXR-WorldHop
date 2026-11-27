package com.uaybalam.globehop.debug

import com.uaybalam.globehop.core.companion.quota.QuotaTrouble
import com.uaybalam.globehop.core.companion.quota.QuotaWindowRule
import com.uaybalam.globehop.core.config.ChupiQuotaConfig
import com.uaybalam.globehop.data.companion.ChupiGate
import com.uaybalam.globehop.data.companion.GateReply
import com.uaybalam.globehop.data.companion.QuestionCounter
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.delay

/**
 * Debug builds (D53, DBG `chupi_gate fake`): World Hop's gate without the network, counting as server/chupi-gate does
 * (LIMIT questions in any WINDOW_MS) on a clock of its own, elapsed realtime from a fixed epoch, so like the real gate
 * nothing on the headset's date moves it. With DBG `chupi_chat_source fake` the box's whole cycle can be seen without
 * a request: 3 questions, then used up.
 * As a QuestionCounter, ChupiChat counts each question on it as it's taken, as the gate will before Claude is asked.
 */
class FakeChupiGate(private val clock: Clock) : ChupiGate, QuestionCounter {
    override val name = "fake"

    @Volatile var open = true

    @Volatile var paused = false

    /** Every check fails with this until it's cleared (DBG `chupi_gate_fail`). */
    @Volatile var fail: QuotaTrouble? = null

    private val times = mutableListOf<Long>()

    private fun now(): Long = EPOCH_MS + clock.elapsedRealtimeMs()

    override suspend fun quota(): GateReply {
        delay(ANSWER_MS)
        fail?.let { return GateReply.Failed(it, DETAIL) }
        val now = now()
        val counted = synchronized(times) { times.toList() }
        return GateReply.Quota(QuotaWindowRule.answer(counted, now, LIMIT, WINDOW_MS, open, paused))
    }

    /** One question counted at [atMs] (this fake's clock, through ChupiChat), unless the window is full (the gate's rule). */
    override suspend fun take(atMs: Long): Boolean =
        synchronized(times) {
            val next = QuotaWindowRule.take(times.toList(), atMs, LIMIT, WINDOW_MS) ?: return@synchronized false
            times.clear()
            times.addAll(next)
            true
        }

    override suspend fun giveBack(atMs: Long) {
        synchronized(times) {
            val next = QuotaWindowRule.giveBack(times.toList(), atMs)
            times.clear()
            times.addAll(next)
        }
    }

    /**
     * DBG `chupi_gate_used "<n> [<wait_min>]"`: [n] questions counted, the oldest freeing up in [waitMin] minutes (a
     * whole window when absent), the rest just now.
     */
    fun setUsed(n: Int, waitMin: Long?) {
        synchronized(times) {
            times.clear()
            val now = now()
            for (i in 0 until n.coerceIn(0, LIMIT)) {
                val wait = if (i == 0 && waitMin != null) waitMin.coerceIn(1, WINDOW_MS / MINUTE_MS) * MINUTE_MS else WINDOW_MS
                times.add(now - WINDOW_MS + wait - (n - 1 - i).coerceAtLeast(0))
            }
            times.sort()
        }
    }

    private companion object {
        const val LIMIT = ChupiQuotaConfig.LIMIT
        const val WINDOW_MS = ChupiQuotaConfig.WINDOW_MS
        const val MINUTE_MS = 60_000L

        /** 2026-11-26 00:00 UTC: the fake gate's clock starts here at boot. */
        const val EPOCH_MS = 1_795_651_200_000L
        const val ANSWER_MS = 250L
        const val DETAIL = "debug"
    }
}
