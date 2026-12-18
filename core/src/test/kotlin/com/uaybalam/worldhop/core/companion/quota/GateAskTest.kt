package com.uaybalam.worldhop.core.companion.quota

import com.uaybalam.worldhop.core.companion.chat.ChatConversation
import com.uaybalam.worldhop.core.companion.chat.ChatHistory
import com.uaybalam.worldhop.core.companion.chat.ChatRequest
import com.uaybalam.worldhop.core.companion.chat.ChatTemplates
import com.uaybalam.worldhop.core.itinerary.PromptLayerTemplates
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.time.LocalDate

/** The app's half of the gate's ask (D54): what it sends, and the Claude request the gate builds from it. */
class GateAskTest {
    private fun contract(name: String): String {
        val dir = System.getProperty("gateContract") ?: error("gateContract isn't set (core/build.gradle.kts)")
        return File(dir, name).readText()
    }

    private fun json(text: String) = Json.parseToJsonElement(text)

    /** contract/ask_request.json's conversation, as ChatConversation builds it on 2026-11-27. */
    private fun history(): ChatHistory {
        val day = LocalDate.of(2026, 11, 27)
        val first = ChatConversation.ask(ChatHistory(), "Help me pick a trip", day, 0)
        val answered = ChatConversation.answered(first, "Chirp! Happy to help you pick one. First things first: where would you be flying from?", 1)
        return ChatConversation.ask(answered, "From Tijuana", day, 2)
    }

    @Test
    fun sendsTheConversationExactlyAsTheContractSays() {
        assertEquals(json(contract("ask_request.json")), json(GateAsk.body(history())))
    }

    @Test
    fun theGatesClaudeRequestIsTheOneTheAppBuiltInC4() {
        // The gate's own request (contract/claude_body.json, which its tests check) against ChatRequest and ChatTemplates.
        val prompt = ChatTemplates.prepare(PromptLayerTemplates.parse(contract("promptlayer_companion.json"), "globehop-companion"))
        assertEquals(json(contract("claude_body.json")), json(ChatRequest.body(prompt, history())))
    }

    @Test
    fun aForgedLongAnswerIsCutWithoutBreakingACharacter() {
        val bird = "🐦"
        assertEquals("ab", GateAsk.cut("abc", 2))
        assertEquals("a$bird", GateAsk.cut("a$bird$bird", 2))
        assertEquals("abc", GateAsk.cut("abc", 8_000))
    }

    @Test
    fun readsTheGatesNewRefusals() {
        assertEquals(GateError.PROMPT, GateError.of(contract("error_prompt.json")))
        assertEquals(GateError.CLAUDE, GateError.of(contract("error_claude.json")))
        assertEquals(529 to "overloaded_error", GateError.claude(contract("error_claude.json")))
        assertEquals(GateError.BAD_CONVERSATION, GateError.of(contract("error_bad_conversation.json")))
        assertEquals(null to null, GateError.claude("nope"))
    }
}
