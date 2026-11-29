package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig

/** Why a plan failed (D38): `plan_failed reason`, and the line the card shows. */
enum class PlanFailure(val code: String) {
    /** The key was refused (401 or 403). */
    HTTP_401("http_401"),

    /** Too many requests (429, `rate_limit_error`). */
    HTTP_429("http_429"),

    /** Claude was busy or failed on its side (5xx, 529, `overloaded_error`, `api_error`): worth trying again. */
    OVERLOADED("overloaded"),
    HTTP("http"),
    TIMEOUT("timeout"),
    OFFLINE("offline"),

    /** PromptLayer has no such template or label, or the template breaks a rule (PromptLayerTemplates.prepare). */
    PROMPT("prompt"),

    /** Claude, and its fallback, declined (`stop_reason: refusal`). */
    DECLINED("declined"),

    /** The answer ran out of room (`max_tokens`): fewer days fit. */
    TOO_LONG("too_long"),

    /** The answer wasn't the plan's JSON. */
    PARSE("parse"),

    /** Offline (D57): Chupi's guide has no ideas for the trip's destination. */
    NO_GUIDE("no_guide"),
    ;

    companion object {
        fun of(code: String): PlanFailure? = entries.firstOrNull { it.code == code }
    }
}

/** Where a plan failed (`plan_failed stage`). */
enum class PlanStage(val code: String) {
    PROMPT("prompt"),
    CLAUDE("claude"),
    PARSE("parse"),

    /** Chupi's guide (D57), offline or without the Claude keys. */
    GUIDE("guide"),
}

/** The failure rules (D38), shared by the network source and its tests. */
object PlanFailures {
    /** A Claude error: by its [errorType] when it has one (in the body, or in-band in the stream), else by [status]. */
    fun claude(status: Int?, errorType: String?): PlanFailure =
        when (errorType) {
            AUTHENTICATION_ERROR, PERMISSION_ERROR -> PlanFailure.HTTP_401
            RATE_LIMIT_ERROR -> PlanFailure.HTTP_429
            OVERLOADED_ERROR, API_ERROR -> PlanFailure.OVERLOADED
            else -> byStatus(status)
        }

    /** A PromptLayer error: a 404 is a missing template or label. */
    fun promptLayer(status: Int): PlanFailure =
        when (status) {
            NOT_FOUND -> PlanFailure.PROMPT
            UNAUTHORIZED, FORBIDDEN -> PlanFailure.HTTP_401
            TOO_MANY_REQUESTS -> PlanFailure.HTTP_429
            else -> PlanFailure.HTTP
        }

    /**
     * How a stream that answered HTTP 200 ended: null when it finished its turn (`end_turn`), so the text is the plan.
     * An in-band error goes by its type; a refusal is [PlanFailure.DECLINED], whatever text came before it; `max_tokens`
     * is [PlanFailure.TOO_LONG]; a stream that stopped without a stop reason is [PlanFailure.OFFLINE].
     */
    fun ofStream(result: StreamResult): PlanFailure? =
        when {
            result.errorType != null -> claude(null, result.errorType)
            result.stopReason == END_TURN -> null
            result.stopReason == REFUSAL -> PlanFailure.DECLINED
            result.stopReason == MAX_TOKENS || result.stopReason == CONTEXT_EXCEEDED -> PlanFailure.TOO_LONG
            result.stopReason == null && !result.complete -> PlanFailure.OFFLINE
            else -> PlanFailure.PARSE
        }

    /** The `plan_failed detail` for a stream: the error type, the refusal's category, `eof`, or the stop reason. */
    fun detail(result: StreamResult): String =
        result.errorType
            ?: result.stopCategory?.takeIf { result.stopReason == REFUSAL }
            ?: result.stopReason
            ?: EOF

    private fun byStatus(status: Int?): PlanFailure =
        when {
            status == UNAUTHORIZED || status == FORBIDDEN -> PlanFailure.HTTP_401
            status == TOO_MANY_REQUESTS -> PlanFailure.HTTP_429
            status != null && status >= SERVER_ERROR -> PlanFailure.OVERLOADED
            else -> PlanFailure.HTTP
        }

    private const val UNAUTHORIZED = 401
    private const val FORBIDDEN = 403
    private const val NOT_FOUND = 404
    private const val TOO_MANY_REQUESTS = 429
    private const val SERVER_ERROR = 500

    private const val AUTHENTICATION_ERROR = "authentication_error"
    private const val PERMISSION_ERROR = "permission_error"
    private const val RATE_LIMIT_ERROR = "rate_limit_error"
    private const val OVERLOADED_ERROR = "overloaded_error"
    private const val API_ERROR = "api_error"

    private const val END_TURN = "end_turn"
    private const val REFUSAL = "refusal"
    private const val MAX_TOKENS = "max_tokens"
    private const val CONTEXT_EXCEEDED = "model_context_window_exceeded"
    private const val EOF = "eof"
}

/**
 * The one retry (D38): only an overload, only before any text arrived (after that, a retry would bill the text twice),
 * and at most MAX_RETRIES times. Try again covers everything else.
 */
object PlanRetry {
    /** [attempt] is 0 for the first try. */
    fun shouldRetry(failure: PlanFailure, attempt: Int, textSeen: Boolean): Boolean =
        failure == PlanFailure.OVERLOADED && !textSeen && attempt < ItineraryConfig.MAX_RETRIES
}
