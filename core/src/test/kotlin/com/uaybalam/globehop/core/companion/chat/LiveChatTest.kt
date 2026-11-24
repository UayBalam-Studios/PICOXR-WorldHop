package com.uaybalam.globehop.core.companion.chat

import com.uaybalam.globehop.core.itinerary.ClaudeStream
import com.uaybalam.globehop.core.itinerary.PlanFailures
import com.uaybalam.globehop.core.itinerary.PromptLayerTemplates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * D50 C4's first live run (2026-11-23, the emulator): `globehop-companion` as PromptLayer served it, and two of
 * Claude's streams, the first answer and the three picks (message ids replaced with `msg_fixture`).
 */
class LiveChatTest {
    private fun resource(path: String): String = checkNotNull(javaClass.getResource(path)) { path }.readText()

    private fun stream(name: String): ClaudeStream = ClaudeStream().apply { resource("/claude/$name").lines().forEach(::onLine) }

    @Test
    fun theTemplateAsPromptLayerServedIt() {
        val template = PromptLayerTemplates.parse(resource("/promptlayer/template_live_companion.json"), "globehop-companion")
        assertEquals(1, template.version)
        // Published as claude-sonnet-5-5 and served as claude-sonnet-4-6, as Plan my trip's was (D38): the default stands in.
        assertEquals("claude-sonnet-4-6", template.model)
        val prompt = ChatTemplates.prepare(template)
        assertEquals("claude-sonnet-5-5", prompt.model)
        assertEquals("claude-sonnet-4-6", prompt.substitutedFrom)
        assertEquals("between_tools", prompt.thinking)
        assertEquals("low", prompt.effort)
        assertEquals(1024, prompt.maxTokens)
        // The prompt companion_prompt.md holds, byte for byte.
        val handMade = PromptLayerTemplates.parse(resource("/promptlayer/template_globehop_companion.json"), "globehop-companion")
        assertEquals(ChatTemplates.prepare(handMade).system, prompt.system)
    }

    @Test
    fun theFirstAnswerAsksWhereYouFlyFrom() {
        val result = stream("stream_live_chupi.txt").result()
        assertEquals("Chirp! Happy to help you pick one. First things first: where would you be flying from?", result.text)
        assertEquals("claude-sonnet-5-5", result.model)
        assertEquals("end_turn", result.stopReason)
        assertNull(PlanFailures.ofStream(result))
        // The first request wrote the 603-token prompt to the cache; only the question and the date were billed in full.
        assertEquals(30, result.inputTokens)
        assertEquals(0, result.cacheReadTokens)
        assertEquals(29, result.outputTokens)
        // chupi_answer sentences=3.
        assertEquals(
            listOf("talk_short_exclaim", "talk_short_statement", "talk_medium_question"),
            TalkPhrases().take(result.text, final = true).map { it.soundId },
        )
    }

    @Test
    fun thePicksReadThePromptFromTheCache() {
        val result = stream("stream_live_chupi_picks.txt").result()
        assertTrue(result.text.startsWith("Three ideas for a week in March or April. Oaxaca:"))
        assertTrue("bloom dates shift each year" in result.text)
        // Two paragraphs, longer than the prompt's 300 characters: the box takes up to MAX_REPLY_CHARS.
        assertTrue("\n\n" in result.text)
        assertEquals(439, result.text.length)
        assertEquals(603, result.cacheReadTokens)
        assertEquals(193, result.inputTokens)
        assertEquals(157, result.outputTokens)
        // chupi_answer sentences=6.
        assertEquals(6, TalkPhrases().take(result.text, final = true).size)
    }
}
