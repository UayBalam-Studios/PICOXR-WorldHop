package com.uaybalam.globehop.data.itinerary

import com.uaybalam.globehop.core.config.ApiKeyConfig
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.keys.AnthropicKeyCheck
import com.uaybalam.globehop.core.keys.KeyCheckOutcome
import com.uaybalam.globehop.core.keys.KeyCheckResult
import com.uaybalam.globehop.platform.NetworkGate
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URL

/**
 * An Anthropic key's free check (D60): the model list, which uses no tokens. The key goes in the `x-api-key` header,
 * with the Messages API's version and no beta header; only the answer's status and error type are read.
 */
internal object ClaudeKeyCheck {
    suspend fun check(key: String): KeyCheckOutcome =
        try {
            val headers = mapOf(API_KEY to key, VERSION to ItineraryConfig.ANTHROPIC_VERSION)
            val reply =
                PlannerHttp.get(URL(ApiKeyConfig.ANTHROPIC_MODELS_URL), headers, NetworkGate.KEY_CHECK, ApiKeyConfig.CONNECT_TIMEOUT_MS, ApiKeyConfig.READ_TIMEOUT_MS)
            AnthropicKeyCheck.classify(reply.code, AnthropicKeyCheck.errorType(reply.body.takeIf { reply.code !in PlannerHttp.OK_RANGE }))
        } catch (e: SocketTimeoutException) {
            KeyCheckOutcome(KeyCheckResult.BUSY)
        } catch (e: IOException) {
            KeyCheckOutcome(KeyCheckResult.OFFLINE)
        }

    private const val API_KEY = "x-api-key"
    private const val VERSION = "anthropic-version"
}
