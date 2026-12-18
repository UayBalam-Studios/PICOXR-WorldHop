package com.uaybalam.worldhop.core.companion.quota

import com.uaybalam.worldhop.core.config.ChupiQuotaConfig

/** Why a check with the gate failed (`chupi_quota … trouble`). */
enum class QuotaTrouble(val code: String) {
    /** No connection, or the gate's host can't be reached. */
    OFFLINE("offline"),
    TIMEOUT("timeout"),

    /** The gate answered with an error (the detail names its code). */
    HTTP("http"),

    /** The gate's answer broke the contract (QuotaCodec). */
    PARSE("parse"),

    /** This headset has no usable ID, so the gate can't count for it. */
    NO_ID("no_id"),
    ;

    /** Offline and timeouts read as "Chupi needs the internet"; the rest as trouble. */
    val offline: Boolean get() = this == OFFLINE || this == TIMEOUT
}

/**
 * What the app knows of this headset's questions (D53). [gate] is false in a build without a gate (CHUPI_GATE_URL
 * empty): nothing is asked, and no question can be. [answer] came [answeredAtMs] (elapsed realtime, which no date or
 * time change on the headset moves); a failed check clears it and sets [trouble], so a stale count never stands in for
 * the gate. [checking] while a check is on its way.
 */
data class QuotaState(
    val gate: Boolean,
    val answer: QuotaAnswer? = null,
    val answeredAtMs: Long = 0L,
    val trouble: QuotaTrouble? = null,
    val checking: Boolean = false,
) {
    fun checking(): QuotaState = copy(checking = true)

    fun answered(a: QuotaAnswer, atMs: Long): QuotaState = copy(answer = a, answeredAtMs = atMs, trouble = null, checking = false)

    fun failed(t: QuotaTrouble): QuotaState = copy(answer = null, trouble = t, checking = false)

    /**
     * Whether to ask the gate now, without being told to: never in a build without one or while a check is on its way;
     * when nothing has been asked yet; when the answer is stale (older than FRESH_MS, or the wait it gave is over).
     * After a failed check it waits for Try again or the box opening again, so a broken gate isn't asked every tick.
     */
    fun needsCheck(nowMs: Long): Boolean {
        if (!gate || checking) return false
        val a = answer ?: return trouble == null
        return stale(a, nowMs)
    }

    /**
     * The answer's clock now (D54): its `now` plus the elapsed realtime since it came, so the headset's date plays no
     * part. Null without an answer.
     */
    fun gateNowMs(nowMs: Long): Long? = answer?.let { it.serverNowMs + ageMs(nowMs) }

    internal fun ageMs(nowMs: Long): Long = (nowMs - answeredAtMs).coerceAtLeast(0L)

    internal fun waitLeftMs(a: QuotaAnswer, nowMs: Long): Long? = a.waitMs?.let { (it - ageMs(nowMs)).coerceAtLeast(0L) }

    internal fun freed(a: QuotaAnswer, nowMs: Long): Boolean = a.left == 0 && waitLeftMs(a, nowMs) == 0L

    internal fun stale(a: QuotaAnswer, nowMs: Long): Boolean = ageMs(nowMs) > ChupiQuotaConfig.FRESH_MS || freed(a, nowMs)
}

/** The line Chupi's box shows about its questions (`chupi_quota line`). */
enum class QuotaLine(val code: String) {
    /** The gate takes no questions yet, or this build has none (D53's stage). */
    OPENS_SOON("opens_soon"),
    CHECKING("checking"),
    OFFLINE("offline"),
    TROUBLE("trouble"),

    /** Questions are open, and [QuotaView.left] of [QuotaView.limit] are free. */
    LEFT("left"),

    /** All of them are used; the next frees up in [QuotaView.waitMs]. */
    USED_UP("used_up"),

    /** Every headset together reached the gate's cap. */
    PAUSED("paused"),
}

/**
 * What Chupi's box shows about its questions at [of]'s moment (D53): the [line], the dots ([limit], [left]; [left] is
 * null until the gate has answered), the countdown ([waitMs]), and whether Send may be offered ([canAsk]) or Try again
 * ([canRetry]). [canAsk] needs an open gate, a question free, no pause and a fresh answer; the gate checks again
 * whatever the app thinks.
 */
data class QuotaView(
    val line: QuotaLine,
    val limit: Int,
    val left: Int?,
    val waitMs: Long?,
    val canAsk: Boolean,
    val canRetry: Boolean,
) {
    companion object {
        /** Before anything's known: a build's first box, and the default ChatUi. */
        val NONE = QuotaView(QuotaLine.OPENS_SOON, ChupiQuotaConfig.LIMIT, left = null, waitMs = null, canAsk = false, canRetry = false)

        fun of(state: QuotaState, nowMs: Long): QuotaView {
            if (!state.gate) return NONE
            val a = state.answer
            if (a == null) {
                val t = state.trouble
                return when {
                    state.checking || t == null -> NONE.copy(line = QuotaLine.CHECKING)
                    t.offline -> NONE.copy(line = QuotaLine.OFFLINE, canRetry = true)
                    else -> NONE.copy(line = QuotaLine.TROUBLE, canRetry = true)
                }
            }
            val wait = state.waitLeftMs(a, nowMs)
            val freed = state.freed(a, nowMs)
            val line =
                when {
                    a.paused -> QuotaLine.PAUSED
                    !a.open -> QuotaLine.OPENS_SOON
                    freed -> QuotaLine.CHECKING
                    a.left == 0 -> QuotaLine.USED_UP
                    else -> QuotaLine.LEFT
                }
            val canAsk = line == QuotaLine.LEFT && !state.checking && !state.stale(a, nowMs)
            return QuotaView(line, a.limit, a.left, wait, canAsk, canRetry = false)
        }
    }
}

/** A wait in whole hours and minutes, the minutes rounded up so it never reads 0 before it's over. */
data class WaitParts(val hours: Int, val minutes: Int) {
    companion object {
        fun of(ms: Long): WaitParts {
            val totalMinutes = ((ms.coerceAtLeast(0L) + MINUTE_MS - 1) / MINUTE_MS).toInt()
            return WaitParts(totalMinutes / MINUTES_PER_HOUR, totalMinutes % MINUTES_PER_HOUR)
        }

        private const val MINUTE_MS = 60_000L
        private const val MINUTES_PER_HOUR = 60
    }
}
