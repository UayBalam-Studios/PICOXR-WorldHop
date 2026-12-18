package com.uaybalam.worldhop.core.saved

import com.uaybalam.worldhop.core.links.LinkQuery
import com.uaybalam.worldhop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class ArrivalClockTest {
    private fun nonstop(departs: LocalDateTime, arrives: LocalDateTime?, minutes: Int) =
        SavedTripFixtures.nonstop(100, "Volaris", "Y4 900", "TIJ", "SJD", departs, departs, minutes).copy(arrival = arrives)

    @Test
    fun theSeedsLandAheadOfTijuana() {
        assertEquals(60, ArrivalClock.offsetMinutes(SavedTripFixtures.sjd.fare!!))
        assertEquals(120, ArrivalClock.offsetMinutes(SavedTripFixtures.pvr.fare!!))
        // CUN lands overnight.
        assertEquals(180, ArrivalClock.offsetMinutes(SavedTripFixtures.cun.fare!!))
    }

    @Test
    fun flyingBackWestIsBehind() {
        val back = nonstop(LocalDateTime.of(2026, 12, 16, 10, 40), LocalDateTime.of(2026, 12, 16, 11, 40), 120)
        assertEquals(-60, ArrivalClock.offsetMinutes(back))
    }

    @Test
    fun theFakeFlightKeepsTheSameTime() {
        // FakeFareSource's Y4 940 lands 215 minutes after it leaves, on the same clock.
        val fake = nonstop(LocalDateTime.of(2026, 12, 9, 8, 5), LocalDateTime.of(2026, 12, 9, 11, 40), 215)
        assertEquals(0, ArrivalClock.offsetMinutes(fake))
    }

    @Test
    fun missingOrUnbelievableTimesGiveNothing() {
        val departs = LocalDateTime.of(2026, 12, 9, 8, 0)
        assertNull(ArrivalClock.offsetMinutes(nonstop(departs, null, 120)))
        assertNull(ArrivalClock.offsetMinutes(nonstop(departs, departs.plusHours(2), 0)))
        assertNull(ArrivalClock.offsetMinutes(nonstop(departs, departs.plusHours(17), 120)))
    }

    @Test
    fun anOddMinuteRoundsToTheQuarterHour() {
        val departs = LocalDateTime.of(2026, 12, 9, 8, 0)
        assertEquals(60, ArrivalClock.offsetMinutes(nonstop(departs, departs.plusMinutes(181), 120)))
    }
}

class CountryCurrencyTest {
    @Test
    fun countriesAndTheirMoney() {
        assertEquals("MXN", CountryCurrency.code("MX"))
        assertEquals("USD", CountryCurrency.code("US"))
        assertNull(CountryCurrency.code("ZZ"))
    }
}

class TripNightsTest {
    @Test
    fun aWeekIsSevenNights() {
        val link = LinkQuery("TIJ", "SJD", TripType.ROUND_TRIP, LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 16), 1)
        assertEquals(7, TripNights.of(link))
        assertNull(TripNights.of(link.copy(tripType = TripType.ONE_WAY, returnDate = null)))
    }
}
