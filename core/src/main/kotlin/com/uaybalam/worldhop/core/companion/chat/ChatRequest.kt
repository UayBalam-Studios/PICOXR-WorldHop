package com.uaybalam.worldhop.core.companion.chat

import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Chupi's Claude request (C4; raw HTTPS, API version 2026-10-21, sent with ClaudeMessages.headers): streamed, the
 * template's system prompt as one cached block, thinking off, the effort, and the conversation. No tools, no
 * structured output and no `fallbacks`: a plain-text reply, read as it streams. No sampling parameters, which this
 * API version rejects.
 */
object ChatRequest {
    fun body(prompt: ChatPrompt, history: ChatHistory): String =
        buildJsonObject {
            put(MODEL, prompt.model)
            put(MAX_TOKENS, prompt.maxTokens)
            put(STREAM, true)
            putJsonArray(SYSTEM) {
                addJsonObject {
                    put(TYPE, TEXT)
                    put(TEXT, prompt.system)
                    putJsonObject(CACHE_CONTROL) { put(TYPE, EPHEMERAL) }
                }
            }
            putJsonObject(THINKING) { put(TYPE, prompt.thinking) }
            putJsonObject(OUTPUT_CONFIG) { put(EFFORT, prompt.effort) }
            putJsonArray(MESSAGES) {
                history.turns.forEach { turn ->
                    addJsonObject {
                        put(ROLE, turn.role.wire)
                        put(CONTENT, turn.text)
                    }
                }
            }
        }.toString()

    private const val MODEL = "model"
    private const val MAX_TOKENS = "max_tokens"
    private const val STREAM = "stream"
    private const val SYSTEM = "system"
    private const val TYPE = "type"
    private const val TEXT = "text"
    private const val CACHE_CONTROL = "cache_control"
    private const val EPHEMERAL = "ephemeral"
    private const val THINKING = "thinking"
    private const val OUTPUT_CONFIG = "output_config"
    private const val EFFORT = "effort"
    private const val MESSAGES = "messages"
    private const val ROLE = "role"
    private const val CONTENT = "content"
}
