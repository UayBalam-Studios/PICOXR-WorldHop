package com.uaybalam.globehop.core.companion.chat

import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.itinerary.PromptLayerTemplates
import com.uaybalam.globehop.core.itinerary.PromptRefused
import com.uaybalam.globehop.core.itinerary.PromptTemplate
import java.util.Locale

/**
 * Chupi's request settings, from its PromptLayer template (C4): the [model] and how it turns [thinking] off, the
 * [effort], [maxTokens] and the [system] prompt, the same bytes on every request so it can be cached.
 * [substitutedFrom] is the template's model when the app used DEFAULT_MODEL in its place.
 */
data class ChatPrompt(
    val model: String,
    val thinking: String,
    val effort: String,
    val maxTokens: Int,
    val system: String,
    val promptVersion: Int?,
    val substitutedFrom: String? = null,
)

/**
 * The rules for `globehop-companion` (C4; Plan my trip's, simplified): a chat template for Anthropic with exactly one
 * system message and no variables, since the date comes later in the conversation and the prompt must stay the same
 * byte for byte. PromptLayer's empty starting messages are skipped; any other message is refused.
 */
object ChatTemplates {
    /** @throws PromptRefused when [template] breaks a rule; its detail names the rule. */
    fun prepare(template: PromptTemplate): ChatPrompt {
        if (template.type != null && template.type != CHAT) throw PromptRefused(DETAIL_TYPE)
        if (template.provider != null && template.provider != ItineraryConfig.PROMPTLAYER_PROVIDER) throw PromptRefused(DETAIL_PROVIDER)
        val named = template.model?.takeIf { it.isNotBlank() }
        val model = named?.takeIf { it in ChupiChatConfig.ALLOWED_MODELS } ?: ChupiChatConfig.DEFAULT_MODEL
        val effort = template.effort?.lowercase(Locale.ROOT)?.takeIf { it in ChupiChatConfig.EFFORTS } ?: ChupiChatConfig.DEFAULT_EFFORT
        val maxTokens =
            (template.maxTokens ?: ChupiChatConfig.DEFAULT_MAX_TOKENS).coerceIn(ChupiChatConfig.MIN_MAX_TOKENS, ChupiChatConfig.MAX_MAX_TOKENS)
        val systems = mutableListOf<String>()
        for (message in template.messages) {
            // No variables: rendering with none refuses any `{name}` and turns `{{`/`}}` into braces.
            val text = PromptLayerTemplates.render(message.text, message.format, emptyMap()).trim()
            when (message.role) {
                SYSTEM -> if (text.isNotEmpty()) systems += text
                USER, ASSISTANT -> if (text.isNotEmpty()) throw PromptRefused(DETAIL_MESSAGES)
                else -> throw PromptRefused(DETAIL_ROLE)
            }
        }
        val system = systems.singleOrNull() ?: throw PromptRefused(if (systems.isEmpty()) DETAIL_NO_SYSTEM else DETAIL_SYSTEMS)
        return ChatPrompt(
            model = model,
            thinking = ChupiChatConfig.THINKING_OFF.getValue(model),
            effort = effort,
            maxTokens = maxTokens,
            system = system,
            promptVersion = template.version,
            substitutedFrom = named?.takeIf { it != model },
        )
    }

    private const val CHAT = "chat"
    private const val SYSTEM = "system"
    private const val USER = "user"
    private const val ASSISTANT = "assistant"

    private const val DETAIL_TYPE = "type"
    private const val DETAIL_PROVIDER = "provider"
    private const val DETAIL_ROLE = "role"
    private const val DETAIL_MESSAGES = "messages"
    private const val DETAIL_NO_SYSTEM = "no_system"
    private const val DETAIL_SYSTEMS = "systems"
}
