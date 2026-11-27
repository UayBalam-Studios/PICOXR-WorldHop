package com.uaybalam.globehop.core.companion.quota

import com.uaybalam.globehop.core.config.ChupiQuotaConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuotaViewTest {
    private val hour = 3_600_000L
    private val serverNow = 1_795_700_000_000L

    private fun answer(open: Boolean = true, used: Int = 0, waitMs: Long? = null, paused: Boolean = false) =
        QuotaAnswer(open, 3, 24 * hour, used, maxOf(0, 3 - used), serverNow, waitMs?.let { serverNow + it }, paused)

    private val gate = QuotaState(gate = true)

    @Test
    fun aBuildWithoutAGateOpensSoonAndNeverAsksOrChecks() {
        val none = QuotaState(gate = false)
        val v = QuotaView.of(none, 0)
        assertEquals(QuotaLine.OPENS_SOON, v.line)
        assertEquals(ChupiQuotaConfig.LIMIT, v.limit)
        assertNull(v.left)
        assertFalse(v.canAsk)
        assertFalse(v.canRetry)
        assertFalse(none.needsCheck(0))
    }

    @Test
    fun thisStagesGateShowsTheCountButTakesNoQuestion() {
        val s = gate.answered(answer(open = false), atMs = 1_000)
        val v = QuotaView.of(s, 2_000)
        assertEquals(QuotaLine.OPENS_SOON, v.line)
        assertEquals(3, v.left)
        assertFalse(v.canAsk)
    }

    @Test
    fun anOpenGateWithQuestionsLeftLetsYouAsk() {
        val s = gate.answered(answer(used = 1, waitMs = 22 * hour), atMs = 1_000)
        val v = QuotaView.of(s, 2_000)
        assertEquals(QuotaLine.LEFT, v.line)
        assertEquals(2, v.left)
        assertTrue(v.canAsk)
    }

    @Test
    fun usedUpCountsDownOnElapsedTimeThenChecksAgain() {
        val s = gate.answered(answer(used = 3, waitMs = 5 * hour), atMs = 1_000)
        val early = QuotaView.of(s, 1_000 + hour)
        assertEquals(QuotaLine.USED_UP, early.line)
        assertEquals(4 * hour, early.waitMs)
        assertFalse(early.canAsk)
        // The wait is over: not a question free yet, but a check, since only the gate says so.
        val over = QuotaView.of(s, 1_000 + 5 * hour)
        assertEquals(QuotaLine.CHECKING, over.line)
        assertFalse(over.canAsk)
        assertTrue(s.needsCheck(1_000 + 5 * hour))
    }

    @Test
    fun aStaleAnswerIsCheckedAgainBeforeItLetsYouAsk() {
        val s = gate.answered(answer(used = 0), atMs = 1_000)
        assertTrue(QuotaView.of(s, 1_000 + ChupiQuotaConfig.FRESH_MS).canAsk)
        assertFalse(s.needsCheck(1_000 + ChupiQuotaConfig.FRESH_MS))
        val later = 1_001 + ChupiQuotaConfig.FRESH_MS
        assertFalse(QuotaView.of(s, later).canAsk)
        assertTrue(s.needsCheck(later))
        assertFalse(QuotaView.of(s.checking(), 2_000).canAsk)
    }

    @Test
    fun theHeadsetsWallClockPlaysNoPart() {
        // Only elapsed realtime moves the countdown: a QuotaState has no wall-clock input at all, and an elapsed time
        // before the answer (a reboot's reset) reads as no time passed, never as the wait being over.
        val s = gate.answered(answer(used = 3, waitMs = 5 * hour), atMs = 10 * hour)
        val v = QuotaView.of(s, 0)
        assertEquals(QuotaLine.USED_UP, v.line)
        assertEquals(5 * hour, v.waitMs)
    }

    @Test
    fun aPauseWinsOverQuestionsLeft() {
        val v = QuotaView.of(gate.answered(answer(used = 1, waitMs = hour, paused = true), 0), 0)
        assertEquals(QuotaLine.PAUSED, v.line)
        assertFalse(v.canAsk)
    }

    @Test
    fun aFailedCheckForgetsTheCountAndOffersTryAgain() {
        val known = gate.answered(answer(used = 1, waitMs = hour), 0)
        val offline = known.failed(QuotaTrouble.OFFLINE)
        assertNull(offline.answer)
        val v = QuotaView.of(offline, 0)
        assertEquals(QuotaLine.OFFLINE, v.line)
        assertTrue(v.canRetry)
        assertFalse(v.canAsk)
        assertEquals(QuotaLine.OFFLINE, QuotaView.of(known.failed(QuotaTrouble.TIMEOUT), 0).line)
        assertEquals(QuotaLine.TROUBLE, QuotaView.of(known.failed(QuotaTrouble.PARSE), 0).line)
        // No automatic retry after a failure: Try again, or the box opening again.
        assertFalse(offline.needsCheck(10 * hour))
    }

    @Test
    fun nothingAskedYetChecksFirst() {
        assertTrue(gate.needsCheck(0))
        assertEquals(QuotaLine.CHECKING, QuotaView.of(gate, 0).line)
        assertEquals(QuotaLine.CHECKING, QuotaView.of(gate.checking(), 0).line)
        assertFalse(gate.checking().needsCheck(0))
    }

    @Test
    fun waitsReadInWholeMinutesRoundedUp() {
        assertEquals(WaitParts(5, 13), WaitParts.of((5 * 60 + 13) * 60_000L))
        assertEquals(WaitParts(0, 1), WaitParts.of(1))
        assertEquals(WaitParts(1, 0), WaitParts.of(59 * 60_000L + 1))
        assertEquals(WaitParts(0, 0), WaitParts.of(-5))
    }
}
