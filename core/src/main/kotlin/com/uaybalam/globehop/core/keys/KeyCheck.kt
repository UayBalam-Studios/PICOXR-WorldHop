package com.uaybalam.globehop.core.keys

import com.uaybalam.globehop.core.destination.int
import com.uaybalam.globehop.core.itinerary.ClaudeMessages
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * What a key's free check said (D60). [code] is logged and stored.
 * - [VALID]: the service took it; [NO_SEARCHES_LEFT] too, but its SerpApi plan has none left this month.
 * - [REJECTED]: a wrong key (401). It isn't saved.
 * - [REFUSED_ACCESS]: the key works but may not do this (403).
 * - [BUSY]: the service was busy or slow (429, 5xx, 529, a timeout); checked again when Live services turns on.
 * - [OFFLINE]: no connection, or Live services off; checked when it's on.
 * - [UNREADABLE]: an answer the app couldn't read; checked again later.
 */
enum class KeyCheckResult(val code: String) {
    VALID("valid"),
    NO_SEARCHES_LEFT("no_searches"),
    REJECTED("rejected"),
    REFUSED_ACCESS("refused"),
    BUSY("busy"),
    OFFLINE("offline"),
    UNREADABLE("unreadable"),
    ;

    /** Whether the key goes on to be saved after this answer: all but a wrong key. */
    val saves: Boolean get() = this != REJECTED

    /** Whether the answer said nothing about the key, so it's checked again once Live services is on. */
    val retries: Boolean get() = this == BUSY || this == OFFLINE || this == UNREADABLE

    companion object {
        fun fromCode(code: String?): KeyCheckResult? = entries.firstOrNull { it.code == code }
    }
}

/** A check's result, with the searches left this month for a SerpApi key that has a count. */
data class KeyCheckOutcome(val result: KeyCheckResult, val searchesLeft: Int? = null)

/**
 * SerpApi's account page (D60, `ApiKeyConfig.SERPAPI_ACCOUNT_URL`). Its body also holds the key and the account's
 * email, so only the counts are read, and the body is never kept, logged or captured.
 */
object SerpApiAccount {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * 200 with a JSON object is VALID with `total_searches_left` (else `plan_searches_left`, else no count), or
     * NO_SEARCHES_LEFT at 0; a 200 that isn't an object, or that carries an `error`, is UNREADABLE. 401 is REJECTED, 403
     * REFUSED_ACCESS, 429 and 5xx BUSY, anything else UNREADABLE. Timeouts and connection failures are the caller's
     * (BUSY and OFFLINE).
     */
    fun classify(status: Int, body: String?): KeyCheckOutcome =
        when {
            status == OK -> account(body)
            status == UNAUTHORIZED -> KeyCheckOutcome(KeyCheckResult.REJECTED)
            status == FORBIDDEN -> KeyCheckOutcome(KeyCheckResult.REFUSED_ACCESS)
            status == TOO_MANY_REQUESTS || status in SERVER_ERRORS -> KeyCheckOutcome(KeyCheckResult.BUSY)
            else -> KeyCheckOutcome(KeyCheckResult.UNREADABLE)
        }

    private fun account(body: String?): KeyCheckOutcome {
        val root = body?.let { runCatching { json.parseToJsonElement(it) as? JsonObject }.getOrNull() }
        if (root == null || root.containsKey(ERROR)) return KeyCheckOutcome(KeyCheckResult.UNREADABLE)
        val left = root.int(TOTAL_SEARCHES_LEFT) ?: root.int(PLAN_SEARCHES_LEFT)
        return KeyCheckOutcome(if (left == 0) KeyCheckResult.NO_SEARCHES_LEFT else KeyCheckResult.VALID, left)
    }

    private const val ERROR = "error"
    private const val TOTAL_SEARCHES_LEFT = "total_searches_left"
    private const val PLAN_SEARCHES_LEFT = "plan_searches_left"
}

/** Anthropic's model list (D60, `ApiKeyConfig.ANTHROPIC_MODELS_URL`): only its status and error type are read. */
object AnthropicKeyCheck {
    /**
     * 200 is VALID; 401 or `authentication_error` REJECTED; 403 or `permission_error` REFUSED_ACCESS; 429, 5xx, 529,
     * `rate_limit_error`, `overloaded_error` or `api_error` BUSY; anything else UNREADABLE. [errorType] comes from
     * [ClaudeMessages.errorType]; see [errorType].
     */
    fun classify(status: Int, errorType: String?): KeyCheckOutcome =
        KeyCheckOutcome(
            when {
                status == OK -> KeyCheckResult.VALID
                errorType == AUTHENTICATION_ERROR || status == UNAUTHORIZED -> KeyCheckResult.REJECTED
                errorType == PERMISSION_ERROR || status == FORBIDDEN -> KeyCheckResult.REFUSED_ACCESS
                (errorType != null && errorType in BUSY_TYPES) || status == TOO_MANY_REQUESTS || status == OVERLOADED || status in SERVER_ERRORS ->
                    KeyCheckResult.BUSY
                else -> KeyCheckResult.UNREADABLE
            },
        )

    /** An error answer's type, through the Messages API's parser (the same error shape). */
    fun errorType(body: String?): String? = body?.let(ClaudeMessages::errorType)

    private const val AUTHENTICATION_ERROR = "authentication_error"
    private const val PERMISSION_ERROR = "permission_error"
    private val BUSY_TYPES = setOf("rate_limit_error", "overloaded_error", "api_error")
    private const val OVERLOADED = 529
}

private const val OK = 200
private const val UNAUTHORIZED = 401
private const val FORBIDDEN = 403
private const val TOO_MANY_REQUESTS = 429
private val SERVER_ERRORS = 500..599
