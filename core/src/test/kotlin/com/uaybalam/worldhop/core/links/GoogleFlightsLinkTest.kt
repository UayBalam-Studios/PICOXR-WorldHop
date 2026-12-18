package com.uaybalam.worldhop.core.links

import com.uaybalam.worldhop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GoogleFlightsLinkTest {
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)

    private fun link(tripType: TripType, returnDate: LocalDate?, passengers: Int) =
        FlightLinkBuilder.build(FlightProvider.GOOGLE_FLIGHTS, LinkQuery("TIJ", "CUN", tripType, dec10, returnDate, passengers))

    @Test
    fun roundTripOnePassenger() {
        assertEquals(
            "https://www.google.com/travel/flights?q=Flights+from+TIJ+to+CUN+on+2026-12-10+returning+2026-12-17",
            link(TripType.ROUND_TRIP, dec17, passengers = 1),
        )
    }

    @Test
    fun oneWayTwoPassengers() {
        assertEquals(
            "https://www.google.com/travel/flights?q=Flights+from+TIJ+to+CUN+on+2026-12-10+one+way+2+adults",
            link(TripType.ONE_WAY, null, passengers = 2),
        )
    }

    @Test
    fun roundTripThreePassengers() {
        val url = link(TripType.ROUND_TRIP, dec17, passengers = 3)
        assertTrue(url, url.endsWith("+returning+2026-12-17+3+adults"))
    }

    @Test
    fun hostForTheEvent() {
        assertEquals("www.google.com", FlightLinkBuilder.host(link(TripType.ONE_WAY, null, passengers = 1)))
    }
}
