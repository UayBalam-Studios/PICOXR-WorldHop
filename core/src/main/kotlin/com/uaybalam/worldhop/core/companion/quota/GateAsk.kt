package com.uaybalam.worldhop.core.companion.quota

import com.uaybalam.worldhop.core.companion.chat.ChatHistory
import com.uaybalam.worldhop.core.companion.chat.ChatRole
import com.uaybalam.worldhop.core.config.ChupiQuotaConfig
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * A question for World Hop's gate (D54, contract version 1, server/chupi-gate/contract/ask_request.json): the
 * conversation as ChatConversation built it, nothing else. The gate checks it strictly and builds the Claude request
 * itself (the template, the model, the length, its key), so the app can't choose any of those.
 */
object GateAsk {
    fun body(history: ChatHistory): String =
        buildJsonObject {
            put(VERSION, ChupiQuotaConfig.CONTRACT_VERSION)
            putJsonArray(MESSAGES) {
                history.turns.forEach { turn ->
                    addJsonObject {
                        put(ROLE, turn.role.wire)
                        put(CONTENT, if (turn.role == ChatRole.ASSISTANT) cut(turn.text, ChupiQuotaConfig.MAX_REPLY_SENT_CHARS) else turn.text)
                    }
                }
            }
        }.toString()

    /** [text] cut to [max] code points at most, never through a surrogate pair. */
    internal fun cut(text: String, max: Int): String {
        if (text.codePointCount(0, text.length) <= max) return text
        return text.substring(0, text.offsetByCodePoints(0, max))
    }

    private const val VERSION = "version"
    private const val MESSAGES = "messages"
    private const val ROLE = "role"
    private const val CONTENT = "content"
}
