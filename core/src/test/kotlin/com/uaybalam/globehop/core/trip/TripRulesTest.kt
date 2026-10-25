package com.uaybalam.globehop.core.trip

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class TripRulesTest {
    private val today = LocalDate.of(2026, 10, 22)
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)
    private val ready = TripDraft(from = "TIJ", to = "CUN", departure = dec10, returnDate = dec17)

    private fun check(draft: TripDraft) = TripRules.check(draft, today)

    private fun blocked(reason: BlockReason) = TripCheck.Blocked(reason)

    @Test
    fun everyReasonInOrder() {
        assertEquals(blocked(BlockReason.NO_FROM), check(TripDraft()))
        assertEquals(blocked(BlockReason.NO_TO), check(TripDraft(from = "TIJ")))
        assertEquals(blocked(BlockReason.SAME_AIRPORT), check(TripDraft(from = "TIJ", to = "TIJ")))
        assertEquals(blocked(BlockReason.NO_DEPARTURE), check(TripDraft(from = "TIJ", to = "CUN")))
        assertEquals(blocked(BlockReason.DEPARTURE_PAST), check(ready.copy(departure = today.minusDays(1))))
        assertEquals(blocked(BlockReason.TOO_FAR_AHEAD), check(ready.copy(returnDate = today.plusDays(331))))
        assertEquals(blocked(BlockReason.NO_RETURN), check(ready.copy(returnDate = null)))
        assertEquals(blocked(BlockReason.RETURN_BEFORE_DEPARTURE), check(ready.copy(returnDate = dec10.minusDays(1))))
        assertEquals(TripCheck.Ready, check(ready))
    }

    @Test
    fun theOrderDecidesBetweenSeveralProblems() {
        // Same airport and no dates: SAME_AIRPORT comes first.
        assertEquals(blocked(BlockReason.SAME_AIRPORT), check(TripDraft(from = "CUN", to = "CUN")))
        // A past departure without a return: DEPARTURE_PAST comes before NO_RETURN.
        assertEquals(blocked(BlockReason.DEPARTURE_PAST), check(ready.copy(departure = LocalDate.of(2026, 10, 20), returnDate = null)))
    }

    @Test
    fun departingTodayOneWayIsReady() {
        assertEquals(TripCheck.Ready, check(TripDraft(from = "TIJ", to = "CUN", tripType = TripType.ONE_WAY, departure = today)))
    }

    @Test
    fun theWindowEndsAt330Days() {
        val oneWay = TripDraft(from = "TIJ", to = "CUN", tripType = TripType.ONE_WAY)
        assertEquals(TripCheck.Ready, check(oneWay.copy(departure = LocalDate.of(2027, 9, 17))))
        assertEquals(blocked(BlockReason.TOO_FAR_AHEAD), check(oneWay.copy(departure = LocalDate.of(2027, 9, 18))))
    }

    @Test
    fun aSameDayReturnIsReady() {
        assertEquals(TripCheck.Ready, check(ready.copy(returnDate = dec10)))
    }

    @Test
    fun sanitizeClearsDatesThatNoLongerFit() {
        val past = ready.copy(departure = today.minusDays(1))
        assertEquals(ready.copy(departure = null, returnDate = null), TripRules.sanitize(past, today))
        val returnTooFar = ready.copy(returnDate = today.plusDays(331))
        assertEquals(ready.copy(returnDate = null), TripRules.sanitize(returnTooFar, today))
        assertEquals(ready, TripRules.sanitize(ready, today))
    }
}
