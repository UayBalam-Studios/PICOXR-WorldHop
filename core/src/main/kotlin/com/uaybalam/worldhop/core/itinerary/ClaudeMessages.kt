package com.uaybalam.worldhop.core.itinerary

import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.destination.obj
import com.uaybalam.worldhop.core.destination.string
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * The Claude Messages API request (D38; raw HTTPS, API version 2026-10-21): streamed, with the plan's JSON schema as
 * structured output and Anthropic's default fallback for a declined request. It sends no `temperature`, `top_p`,
 * `top_k` or `thinking`: this API version rejects sampling parameters, and the allowed models think adaptively.
 */
object ClaudeMessages {
    /** The request headers, [apiKey] included. `accept-encoding: identity` keeps gzip from holding events back. */
    fun headers(apiKey: String): Map<String, String> =
        linkedMapOf(
            API_KEY_HEADER to apiKey,
            VERSION_HEADER to ItineraryConfig.ANTHROPIC_VERSION,
            BETA_HEADER to ItineraryConfig.ANTHROPIC_BETA,
            CONTENT_TYPE to JSON_TYPE,
            ACCEPT to EVENT_STREAM,
            ACCEPT_ENCODING to IDENTITY,
        )

    fun body(prompt: PlanPrompt): String =
        buildJsonObject {
            put(MODEL, prompt.model)
            put(MAX_TOKENS, prompt.maxTokens)
            put(STREAM, true)
            put(SYSTEM, prompt.system)
            putJsonArray(MESSAGES) {
                prompt.messages.forEach { message ->
                    addJsonObject {
                        put(ROLE, message.role)
                        put(CONTENT, message.text)
                    }
                }
            }
            putJsonObject(OUTPUT_CONFIG) {
                put(EFFORT, prompt.effort)
                putJsonObject(FORMAT) {
                    put(TYPE, JSON_SCHEMA)
                    put(SCHEMA, ItinerarySchema.schema)
                }
            }
            put(FALLBACKS, ItineraryConfig.FALLBACKS)
        }.toString()

    /** An error answer's `error.type` (`{"type":"error","error":{"type":"overloaded_error",…}}`), or null. */
    fun errorType(body: String): String? =
        runCatching { (Json.parseToJsonElement(body) as? JsonObject)?.obj(ERROR)?.string(TYPE) }.getOrNull()

    private const val ERROR = "error"
    private const val API_KEY_HEADER = "x-api-key"
    private const val VERSION_HEADER = "anthropic-version"
    private const val BETA_HEADER = "anthropic-beta"
    private const val CONTENT_TYPE = "content-type"
    private const val ACCEPT = "accept"
    private const val ACCEPT_ENCODING = "accept-encoding"
    private const val JSON_TYPE = "application/json"
    private const val EVENT_STREAM = "text/event-stream"
    private const val IDENTITY = "identity"

    private const val MODEL = "model"
    private const val MAX_TOKENS = "max_tokens"
    private const val STREAM = "stream"
    private const val SYSTEM = "system"
    private const val MESSAGES = "messages"
    private const val ROLE = "role"
    private const val CONTENT = "content"
    private const val OUTPUT_CONFIG = "output_config"
    private const val EFFORT = "effort"
    private const val FORMAT = "format"
    private const val TYPE = "type"
    private const val JSON_SCHEMA = "json_schema"
    private const val SCHEMA = "schema"
    private const val FALLBACKS = "fallbacks"
}
