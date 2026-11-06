package com.uaybalam.globehop.core.itinerary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanFailuresTest {
    @Test
    fun claudeErrorsByStatus() {
        assertEquals(PlanFailure.HTTP_401, PlanFailures.claude(401, null))
        assertEquals(PlanFailure.HTTP_401, PlanFailures.claude(403, null))
        assertEquals(PlanFailure.HTTP_429, PlanFailures.claude(429, null))
        assertEquals(PlanFailure.OVERLOADED, PlanFailures.claude(529, null))
        assertEquals(PlanFailure.OVERLOADED, PlanFailures.claude(500, null))
        assertEquals(PlanFailure.HTTP, PlanFailures.claude(400, null))
        assertEquals(PlanFailure.HTTP, PlanFailures.claude(404, null))
    }

    @Test
    fun claudeErrorsByType() {
        assertEquals(PlanFailure.HTTP_429, PlanFailures.claude(200, "rate_limit_error"))
        assertEquals(PlanFailure.HTTP_401, PlanFailures.claude(null, "authentication_error"))
        assertEquals(PlanFailure.HTTP_401, PlanFailures.claude(null, "permission_error"))
        assertEquals(PlanFailure.OVERLOADED, PlanFailures.claude(null, "overloaded_error"))
        assertEquals(PlanFailure.OVERLOADED, PlanFailures.claude(null, "api_error"))
        assertEquals(PlanFailure.HTTP, PlanFailures.claude(400, "invalid_request_error"))
        assertEquals(PlanFailure.HTTP, PlanFailures.claude(null, "something_new"))
    }

    @Test
    fun promptLayerErrors() {
        assertEquals(PlanFailure.PROMPT, PlanFailures.promptLayer(404))
        assertEquals(PlanFailure.HTTP_401, PlanFailures.promptLayer(401))
        assertEquals(PlanFailure.HTTP_401, PlanFailures.promptLayer(403))
        assertEquals(PlanFailure.HTTP_429, PlanFailures.promptLayer(429))
        assertEquals(PlanFailure.HTTP, PlanFailures.promptLayer(500))
    }

    @Test
    fun oneRetryForAnOverloadBeforeAnyText() {
        assertTrue(PlanRetry.shouldRetry(PlanFailure.OVERLOADED, attempt = 0, textSeen = false))
        assertFalse(PlanRetry.shouldRetry(PlanFailure.OVERLOADED, attempt = 1, textSeen = false))
        assertFalse(PlanRetry.shouldRetry(PlanFailure.OVERLOADED, attempt = 0, textSeen = true))
        assertFalse(PlanRetry.shouldRetry(PlanFailure.HTTP_429, attempt = 0, textSeen = false))
        assertFalse(PlanRetry.shouldRetry(PlanFailure.TIMEOUT, attempt = 0, textSeen = false))
    }

    @Test
    fun codes() {
        assertEquals(PlanFailure.TOO_LONG, PlanFailure.of("too_long"))
        assertNull(PlanFailure.of("nope"))
        assertEquals(PlanFailure.entries.size, PlanFailure.entries.map { it.code }.toSet().size)
    }
}
