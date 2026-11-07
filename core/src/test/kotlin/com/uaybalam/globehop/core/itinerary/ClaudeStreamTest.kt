package com.uaybalam.globehop.core.itinerary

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
}
