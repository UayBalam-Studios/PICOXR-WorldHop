package com.uaybalam.worldhop.core.itinerary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClaudeStreamTest {
    @Test
    fun aWholePlan() {
        val stream = ItineraryFixtures.stream("stream_itinerary_sjd.txt")
        val result = stream.result()
        // Thinking and signature deltas and the ping are skipped; the text pieces join into the plan.
        assertEquals(ItineraryFixtures.planText, result.text)
        assertEquals("claude-opus-5-5", result.model)
        assertNull(result.fallbackModel)
        assertEquals("claude-opus-5-5", result.servedBy)
        assertEquals("end_turn", result.stopReason)
        assertEquals(1834, result.inputTokens)
        assertEquals(2412, result.outputTokens)
        assertTrue(result.complete)
        assertTrue(stream.textSeen)
        assertNull(PlanFailures.ofStream(result))
    }

    @Test
    fun aRefusalIsDeclinedWhateverCameBefore() {
        val result = ItineraryFixtures.stream("stream_refusal.txt").result()
        assertEquals("refusal", result.stopReason)
        assertEquals("cyber", result.stopCategory)
        assertEquals(PlanFailure.DECLINED, PlanFailures.ofStream(result))
        assertEquals("cyber", PlanFailures.detail(result))
    }

    @Test
    fun runningOutOfRoomIsTooLong() {
        val result = ItineraryFixtures.stream("stream_max_tokens.txt").result()
        assertEquals(PlanFailure.TOO_LONG, PlanFailures.ofStream(result))
        assertEquals("max_tokens", PlanFailures.detail(result))
    }

    @Test
    fun anInBandErrorAfterHttp200() {
        val stream = ItineraryFixtures.stream("stream_error.txt")
        val result = stream.result()
        assertEquals("overloaded_error", result.errorType)
        assertFalse(stream.textSeen)
        assertEquals(PlanFailure.OVERLOADED, PlanFailures.ofStream(result))
        assertTrue(PlanRetry.shouldRetry(PlanFailure.OVERLOADED, attempt = 0, textSeen = stream.textSeen))
    }

    @Test
    fun aMidStreamFallbackContinuesTheText() {
        val result = ItineraryFixtures.stream("stream_fallback.txt").result()
        assertEquals(ItineraryFixtures.planText, result.text)
        assertEquals("claude-opus-5-5", result.model)
        assertEquals("claude-opus-5", result.fallbackModel)
        assertEquals("claude-opus-5", result.servedBy)
        assertNull(PlanFailures.ofStream(result))
    }

    @Test
    fun aStreamThatStopsIsOffline() {
        val result = ItineraryFixtures.stream("stream_eof.txt").result()
        assertFalse(result.complete)
        assertNull(result.stopReason)
        assertEquals(PlanFailure.OFFLINE, PlanFailures.ofStream(result))
        assertEquals("eof", PlanFailures.detail(result))
    }

    @Test
    fun theWireDetails() {
        val stream = ClaudeStream()
        listOf(
            ": a comment\r",
            "event: content_block_delta\r",
            // One event's data over two lines, joined by a line break, which JSON reads as whitespace.
            "data: {\"type\":\"content_block_delta\",\r",
            "data: \"delta\":{\"type\":\"text_delta\",\"text\":\"Hi\"}}\r",
            "\r",
            "data: not json",
            "",
            "data:{\"type\":\"content_block_delta\",\"delta\":{\"type\":\"text_delta\",\"text\":\" there\"}}",
        ).forEach(stream::onLine)
        // The last event has no blank line after it: result() still reads it.
        assertEquals("Hi there", stream.result().text)
    }

    @Test
    fun chupisReplyGrowsAsItStreamsAndCountsTheCache() {
        // Chupi's chat (C4) shows the text so far after each line.
        val stream = ClaudeStream()
        val seen = mutableListOf<String>()
        ItineraryFixtures.resource("/claude/stream_chat.txt").lines().forEach { line ->
            stream.onLine(line)
            if (seen.lastOrNull() != stream.textSoFar) seen += stream.textSoFar
        }
        val reply = "Tokyo in late March is magic: the cherry blossoms peak then! Do you love big cities, or would you rather have beaches?"
        // Each piece shows once the blank line after its event arrives.
        assertEquals(5, seen.size)
        assertEquals("", seen.first())
        assertEquals(reply, seen.last())
        val result = stream.result()
        assertEquals(reply, result.text)
        assertEquals("claude-sonnet-5-5", result.model)
        assertEquals(172, result.inputTokens)
        assertEquals(640, result.cacheReadTokens)
        assertEquals(31, result.outputTokens)
        assertNull(PlanFailures.ofStream(result))
    }
}
