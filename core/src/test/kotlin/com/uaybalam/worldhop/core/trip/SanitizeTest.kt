package com.uaybalam.worldhop.core.trip

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SanitizeTest {
    private val today = LocalDate.of(2026, 10, 22)
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)
    private val trip = TripDraft(from = "TIJ", to = "CUN", passengers = 2, departure = dec10, returnDate = dec17, active = Field.TO)

    private fun sanitize(draft: TripDraft) = TripRules.sanitize(draft, today)

    @Test
    fun aPastDepartureClearsBothDates() {
        val past = trip.copy(departure = LocalDate.of(2026, 10, 21))
        assertEquals(trip.copy(departure = null, returnDate = null), sanitize(past))
    }

    @Test
    fun aReturnBeforeTheDepartureClearsTheReturn() {
        assertEquals(trip.copy(returnDate = null), sanitize(trip.copy(returnDate = dec10.minusDays(1))))
    }

    @Test
    fun futureDatesAreKept() {
        assertEquals(trip, sanitize(trip))
        // Today and a same-day return are fine too.
        assertEquals(trip.copy(departure = today, returnDate = today), sanitize(trip.copy(departure = today, returnDate = today)))
    }

    @Test
    fun datesBeyondTheWindowAreCleared() {
        val last = today.plusDays(330)
        assertEquals(trip.copy(departure = null, returnDate = null), sanitize(trip.copy(departure = last.plusDays(1), returnDate = null)))
        assertEquals(trip.copy(returnDate = null), sanitize(trip.copy(returnDate = last.plusDays(1))))
        assertEquals(trip.copy(returnDate = last), sanitize(trip.copy(returnDate = last)))
    }

    @Test
    fun aReturnWithoutADepartureIsCleared() {
        assertEquals(trip.copy(departure = null, returnDate = null), sanitize(trip.copy(departure = null)))
    }
}
