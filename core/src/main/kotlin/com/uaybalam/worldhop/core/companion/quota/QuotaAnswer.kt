package com.uaybalam.worldhop.core.companion.quota

import com.uaybalam.worldhop.core.config.ChupiQuotaConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.longOrNull

/**
 * What World Hop's gate (server/chupi-gate) says about this headset's questions to Chupi (D53), all on the gate's
 * clock: at most [limit] questions in any [windowMs]; [used] of them counted in the window that ends at [serverNowMs],
 * [left] still free; [nextFreeAtMs] is when [left] next grows (null while none is counted). [open] is false while the
 * gate takes no questions (this stage); [paused] while every headset together has reached the gate's total cap.
 */
data class QuotaAnswer(
    val open: Boolean,
    val limit: Int,
    val windowMs: Long,
    val used: Int,
    val left: Int,
    val serverNowMs: Long,
    val nextFreeAtMs: Long?,
    val paused: Boolean,
) {
    /** How long after the answer the next question frees up, on the gate's clock (null while none is counted). */
    val waitMs: Long? get() = nextFreeAtMs?.let { it - serverNowMs }
}

/**
 * Reads the gate's `GET /v1/chupi/quota` answer (contract version 1, server/chupi-gate/contract/). An answer that
 * breaks a rule reads as null, so the box treats it as trouble rather than trusting it:
 * - `version` 1; `open` and `paused` booleans; `limit` 1..MAX_LIMIT; `window_ms` MIN_WINDOW_MS..MAX_WINDOW_MS;
 * - `used` ≥ 0 and `left` = max(0, limit − used); `now` > 0;
 * - `next_free_at` null exactly when `used` is 0, else after `now` and at most a window later.
 */
object QuotaCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun decode(text: String): QuotaAnswer? {
        val o = runCatching { json.parseToJsonElement(text) as? JsonObject }.getOrNull() ?: return null
        if (o.long("version") != ChupiQuotaConfig.CONTRACT_VERSION.toLong()) return null
        val open = o.bool("open") ?: return null
        val paused = o.bool("paused") ?: return null
        val limit = o.long("limit")?.takeIf { it in 1L..ChupiQuotaConfig.MAX_LIMIT.toLong() } ?: return null
        val windowMs = o.long("window_ms")?.takeIf { it in ChupiQuotaConfig.MIN_WINDOW_MS..ChupiQuotaConfig.MAX_WINDOW_MS } ?: return null
        val used = o.long("used")?.takeIf { it in 0L..Int.MAX_VALUE.toLong() } ?: return null
        val left = o.long("left") ?: return null
        if (left != maxOf(0L, limit - used)) return null
        val now = o.long("now")?.takeIf { it > 0 } ?: return null
        val next =
            when (val raw = o["next_free_at"]) {
                null, JsonNull -> null
                else -> (raw as? JsonPrimitive)?.takeIf { !it.isString }?.longOrNull ?: return null
            }
        if ((next == null) != (used == 0L)) return null
        if (next != null && (next <= now || next - now > windowMs)) return null
        return QuotaAnswer(open, limit.toInt(), windowMs, used.toInt(), left.toInt(), now, next, paused)
    }

    private fun JsonObject.long(key: String): Long? = (this[key] as? JsonPrimitive)?.takeIf { !it.isString }?.longOrNull

    private fun JsonObject.bool(key: String): Boolean? = (this[key] as? JsonPrimitive)?.takeIf { !it.isString }?.booleanOrNull
}

/**
 * The gate's refusals (contract version 1): an error answer's body is `{"error": "<code>", …}`. [of] reads the code
 * of a known one, else null.
 */
enum class GateError(val code: String) {
    /** The gate takes no questions (no AI keys on it): `POST /v1/chupi/ask` answers it with 403 before counting anything. */
    NOT_OPEN("not_open"),

    /** The conversation isn't one the app builds (400, with the broken rule as `detail`); nothing was counted. */
    BAD_CONVERSATION("bad_conversation"),

    /** The ask's body is over the gate's 64 KB (413); nothing was counted. */
    TOO_LARGE("too_large"),

    /** The gate couldn't get or use Chupi's prompt from PromptLayer (502); the question was given back. */
    PROMPT("prompt"),

    /** Claude refused or failed before answering (502, with its `status` and error `type`); the question was given back. */
    CLAUDE("claude"),

    /** This headset's questions are used up for now (429), with `now` and `next_free_at`. */
    USED_UP("used_up"),

    /** Every headset together reached the gate's total cap (503). */
    PAUSED("paused"),

    /** No headset ID, or one that isn't 64 hex characters (400). */
    BAD_HEADSET("bad_headset"),

    /** The gate is missing its secret or has a setting out of bounds (500): it refuses everything. */
    NOT_CONFIGURED("not_configured"),

    /** Anything else went wrong in the gate (500): it refuses rather than guess. */
    GATE("gate"),
    METHOD("method"),
    NOT_FOUND("not_found"),
    ;

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun of(body: String): GateError? {
            val o = runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull() ?: return null
            val code = (o["error"] as? JsonPrimitive)?.takeIf { it.isString }?.content ?: return null
            return entries.firstOrNull { it.code == code }
        }

        /** A [CLAUDE] refusal's Claude HTTP status and error type, either null when absent (0 is a broken connection). */
        fun claude(body: String): Pair<Int?, String?> {
            val o = runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull() ?: return null to null
            val status = (o["status"] as? JsonPrimitive)?.takeIf { !it.isString }?.content?.toIntOrNull()
            val type = (o["type"] as? JsonPrimitive)?.takeIf { it.isString }?.content
            return status to type
        }
    }
}
