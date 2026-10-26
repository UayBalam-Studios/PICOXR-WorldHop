package com.uaybalam.globehop.core.links

import com.uaybalam.globehop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class KayakLinkTest {
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)

    private fun link(tripType: TripType, returnDate: LocalDate?, passengers: Int) =
        FlightLinkBuilder.build(FlightProvider.KAYAK, LinkQuery("TIJ", "CUN", tripType, dec10, returnDate, passengers))

    @Test
    fun roundTripTwoPassengers() {
        assertEquals("https://www.kayak.com/flights/TIJ-CUN/2026-12-10/2026-12-17/2adults", link(TripType.ROUND_TRIP, dec17, passengers = 2))
    }

    @Test
    fun oneWayOnePassenger() {
        assertEquals("https://www.kayak.com/flights/TIJ-CUN/2026-12-10", link(TripType.ONE_WAY, null, passengers = 1))
    }

    @Test
    fun roundTripOnePassengerHasNoAdultsPart() {
        assertEquals("https://www.kayak.com/flights/TIJ-CUN/2026-12-10/2026-12-17", link(TripType.ROUND_TRIP, dec17, passengers = 1))
    }

    @Test
    fun hostForTheEvent() {
        assertEquals("www.kayak.com", FlightLinkBuilder.host(link(TripType.ONE_WAY, null, passengers = 1)))
    }
}
