package com.uaybalam.globehop.core.companion.chat

import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.itinerary.PromptLayerTemplates
import com.uaybalam.globehop.core.itinerary.PromptRefused
import com.uaybalam.globehop.core.itinerary.PromptTemplate
import com.uaybalam.globehop.core.itinerary.TemplateMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatTemplatesTest {
    private fun resource(path: String): String = checkNotNull(javaClass.getResource(path)) { path }.readText()

    private val system = TemplateMessage("system", "You are Chupi.", null)
    private val emptyUser = TemplateMessage("user", "", "jinja2")

    private fun template(
        messages: List<TemplateMessage> = listOf(system, emptyUser),
        model: String? = "claude-sonnet-5-5",
        provider: String? = "anthropic",
        maxTokens: Int? = null,
        effort: String? = null,
        type: String? = "chat",
    ) = PromptTemplate("globehop-companion", 4, type, messages, provider, model, maxTokens, effort)

    private fun refusal(template: PromptTemplate): String =
        assertThrows(PromptRefused::class.java) { ChatTemplates.prepare(template) }.detail

    @Test
    fun theFixtureTemplateIsTheStarterPrompt() {
        val prompt = ChatTemplates.prepare(PromptLayerTemplates.parse(resource("/promptlayer/template_globehop_companion.json"), "globehop-companion"))
        assertEquals("claude-sonnet-5-5", prompt.model)
        assertEquals("between_tools", prompt.thinking)
        assertEquals("low", prompt.effort)
        assertEquals(1024, prompt.maxTokens)
        assertEquals(1, prompt.promptVersion)
        assertNull(prompt.substitutedFrom)
        assertTrue(prompt.system.startsWith("You are Chupi, a small, warm and curious hummingbird"))
        assertTrue(prompt.system.endsWith("beyond where they fly from."))
    }

    @Test
    fun haikuTurnsThinkingOffItsOwnWay() {
        val prompt = ChatTemplates.prepare(template(model = "claude-haiku-5-5"))
        assertEquals("claude-haiku-5-5", prompt.model)
        assertEquals("disabled", prompt.thinking)
    }

    @Test
    fun anotherModelGetsTheDefault() {
        // PromptLayer kept serving Sonnet 4.6 for Plan my trip (D38); Opus 5.5 can't turn thinking off.
        for (named in listOf("claude-sonnet-4-6", "claude-opus-5-5")) {
            val prompt = ChatTemplates.prepare(template(model = named))
            assertEquals(ChupiChatConfig.DEFAULT_MODEL, prompt.model)
            assertEquals(named, prompt.substitutedFrom)
        }
        val unnamed = ChatTemplates.prepare(template(model = null))
        assertEquals(ChupiChatConfig.DEFAULT_MODEL, unnamed.model)
        assertNull(unnamed.substitutedFrom)
    }

    @Test
    fun effortStaysAtHighOrBelow() {
        assertEquals("medium", ChatTemplates.prepare(template(effort = "Medium")).effort)
        assertEquals("high", ChatTemplates.prepare(template(effort = "high")).effort)
        assertEquals("low", ChatTemplates.prepare(template(effort = "max")).effort)
        assertEquals("low", ChatTemplates.prepare(template(effort = "xhigh")).effort)
    }

    @Test
    fun maxTokensAreKeptToABubble() {
        assertEquals(ChupiChatConfig.MAX_MAX_TOKENS, ChatTemplates.prepare(template(maxTokens = 32_000)).maxTokens)
        assertEquals(ChupiChatConfig.MIN_MAX_TOKENS, ChatTemplates.prepare(template(maxTokens = 10)).maxTokens)
        assertEquals(ChupiChatConfig.DEFAULT_MAX_TOKENS, ChatTemplates.prepare(template(maxTokens = null)).maxTokens)
    }

    @Test
    fun exactlyOneSystemMessage() {
        assertEquals("no_system", refusal(template(messages = listOf(emptyUser))))
        assertEquals("no_system", refusal(template(messages = listOf(TemplateMessage("system", "  ", null)))))
        assertEquals("systems", refusal(template(messages = listOf(system, TemplateMessage("system", "More rules.", null)))))
    }

    @Test
    fun noOtherMessagesAndNoVariables() {
        assertEquals("messages", refusal(template(messages = listOf(system, TemplateMessage("user", "Hi", null)))))
        assertEquals("messages", refusal(template(messages = listOf(system, TemplateMessage("assistant", "Hello!", null)))))
        assertEquals("role", refusal(template(messages = listOf(system, TemplateMessage("tool", "", null)))))
        assertEquals("variable:today", refusal(template(messages = listOf(TemplateMessage("system", "Today is {today}.", null)))))
        assertEquals("variable:today", refusal(template(messages = listOf(TemplateMessage("system", "Today is {{ today }}.", "jinja2")))))
        // Escaped braces are text.
        assertEquals("Use {braces}.", ChatTemplates.prepare(template(messages = listOf(TemplateMessage("system", "Use {{braces}}.", null)))).system)
    }

    @Test
    fun onlyAnthropicChatTemplates() {
        assertEquals("type", refusal(template(type = "completion")))
        assertEquals("provider", refusal(template(provider = "openai")))
    }
}
