package com.uaybalam.worldhop.core.companion.quota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuotaWindowRuleTest {
    private val hour = 3_600_000L
    private val day = 24 * hour
    private val now = 1_795_700_000_000L

    @Test
    fun aFirstVisitHasEveryQuestion() {
        val a = QuotaWindowRule.answer(emptyList(), now, 3, day)
        assertTrue(a.open)
        assertEquals(3, a.left)
        assertNull(a.nextFreeAtMs)
        assertTrue(QuotaView.of(QuotaState(gate = true).answered(a, 0), 0).canAsk)
    }

    @Test
    fun takesUpToTheLimitAndNeverPast() {
        var times = emptyList<Long>()
        for (i in 0 until 3) times = QuotaWindowRule.take(times, now + i, 3, day)!!
        assertNull(QuotaWindowRule.take(times, now + 10, 3, day))
        val a = QuotaWindowRule.answer(times, now + 10, 3, day)
        assertEquals(0, a.left)
        assertEquals(now + day, a.nextFreeAtMs)
    }

    @Test
    fun theOldestFreesUpExactlyAWindowLater() {
        val times = listOf(now, now + hour, now + 2 * hour)
        assertNull(QuotaWindowRule.take(times, now + day - 1, 3, day))
        assertEquals(listOf(now + hour, now + 2 * hour, now + day), QuotaWindowRule.take(times, now + day, 3, day))
    }

    @Test
    fun matchesTheGatesContractAnswers() {
        // quota_used_up.json and quota_two_left.json, built from the same times the gate's tests use.
        val usedUp = QuotaWindowRule.answer(listOf(now - (18 * 60 + 47) * 60_000L, now - 10 * hour, now - hour), now, 3, day)
        assertEquals(now + 18_780_000L, usedUp.nextFreeAtMs)
        val two = QuotaWindowRule.answer(listOf(now - 2 * hour), now, 3, day)
        assertEquals(2, two.left)
        assertEquals(now + 22 * hour, two.nextFreeAtMs)
    }

    @Test
    fun aTimeAfterNowStillCounts() {
        val a = QuotaWindowRule.answer(listOf(now + hour), now, 3, day)
        assertEquals(1, a.used)
        assertTrue(a.nextFreeAtMs!! <= now + day)
    }

    @Test
    fun givesBackOnlyAKnownTime() {
        assertEquals(listOf(now, now + 1), QuotaWindowRule.giveBack(listOf(now, now, now + 1), now))
        assertEquals(listOf(now), QuotaWindowRule.giveBack(listOf(now), now + 5))
    }
}
