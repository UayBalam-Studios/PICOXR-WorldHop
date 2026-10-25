package com.uaybalam.globehop.core.trip

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchThrottleTest {
    @Test
    fun aRepeatWithinTheWindowIsIgnored() {
        val throttle = SearchThrottle()
        assertEquals(SearchDecision.START, throttle.decide(nowMs = 10_000, ready = true))
        assertEquals(SearchDecision.IGNORE, throttle.decide(nowMs = 11_499, ready = true))
    }

    @Test
    fun aRepeatAfterTheWindowStarts() {
        val throttle = SearchThrottle()
        assertEquals(SearchDecision.START, throttle.decide(nowMs = 10_000, ready = true))
        assertEquals(SearchDecision.START, throttle.decide(nowMs = 11_501, ready = true))
    }

    @Test
    fun aBlockedAttemptDoesNotResetTheClock() {
        val throttle = SearchThrottle()
        assertEquals(SearchDecision.START, throttle.decide(nowMs = 10_000, ready = true))
        assertEquals(SearchDecision.BLOCKED, throttle.decide(nowMs = 11_000, ready = false))
        // Measured from the started search at 10,000, not the blocked one at 11,000.
        assertEquals(SearchDecision.START, throttle.decide(nowMs = 11_501, ready = true))
    }
}
