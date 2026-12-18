package com.uaybalam.worldhop.core.keys

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The free checks' answers (D60): SerpApi's account page and Anthropic's model list. */
class KeyCheckTest {
    private fun serp(status: Int, body: String? = null) = SerpApiAccount.classify(status, body)

    private fun claude(status: Int, body: String? = null) = AnthropicKeyCheck.classify(status, AnthropicKeyCheck.errorType(body))

    @Test
    fun serpApisAccountPage() {
        // The live page also has the key and the account's email; only the counts are read.
        val account = """{"account_id":"x","api_key":"made-up","account_email":"a@b.c","plan_searches_left":212,"total_searches_left":230}"""
        assertEquals(KeyCheckOutcome(KeyCheckResult.VALID, 230), serp(200, account))
        assertEquals(KeyCheckOutcome(KeyCheckResult.VALID, 212), serp(200, """{"plan_searches_left":212}"""))
        assertEquals(KeyCheckOutcome(KeyCheckResult.VALID, null), serp(200, """{"account_status":"Active"}"""))
        assertEquals(KeyCheckOutcome(KeyCheckResult.NO_SEARCHES_LEFT, 0), serp(200, """{"total_searches_left":0,"plan_searches_left":0}"""))
        assertEquals(KeyCheckResult.UNREADABLE, serp(200, "<html>").result)
        assertEquals(KeyCheckResult.UNREADABLE, serp(200, null).result)
        assertEquals(KeyCheckResult.UNREADABLE, serp(200, """{"error":"Something"}""").result)
        assertEquals(KeyCheckResult.REJECTED, serp(401, """{"error":"Invalid API key."}""").result)
        assertEquals(KeyCheckResult.REFUSED_ACCESS, serp(403).result)
        assertEquals(KeyCheckResult.BUSY, serp(429).result)
        assertEquals(KeyCheckResult.BUSY, serp(503).result)
        assertEquals(KeyCheckResult.UNREADABLE, serp(404).result)
    }

    @Test
    fun anthropicsModelList() {
        fun error(type: String) = """{"type":"error","error":{"type":"$type","message":"m"}}"""
        assertEquals(KeyCheckResult.VALID, claude(200, """{"data":[{"id":"claude-sonnet-5-5"}]}""").result)
        assertEquals(KeyCheckResult.REJECTED, claude(401, error("authentication_error")).result)
        assertEquals(KeyCheckResult.REJECTED, claude(401).result)
        assertEquals(KeyCheckResult.REJECTED, claude(400, error("authentication_error")).result)
        assertEquals(KeyCheckResult.REFUSED_ACCESS, claude(403, error("permission_error")).result)
        assertEquals(KeyCheckResult.BUSY, claude(429, error("rate_limit_error")).result)
        assertEquals(KeyCheckResult.BUSY, claude(529, error("overloaded_error")).result)
        assertEquals(KeyCheckResult.BUSY, claude(500).result)
        assertEquals(KeyCheckResult.UNREADABLE, claude(400, error("invalid_request_error")).result)
        assertEquals(KeyCheckResult.UNREADABLE, claude(404).result)
    }

    @Test
    fun whatEachResultMeans() {
        assertFalse(KeyCheckResult.REJECTED.saves)
        assertTrue(KeyCheckResult.entries.filter { it != KeyCheckResult.REJECTED }.all { it.saves })
        assertEquals(setOf(KeyCheckResult.BUSY, KeyCheckResult.OFFLINE, KeyCheckResult.UNREADABLE), KeyCheckResult.entries.filter { it.retries }.toSet())
        for (result in KeyCheckResult.entries) assertEquals(result, KeyCheckResult.fromCode(result.code))
    }
}
