package com.uaybalam.globehop.core.links

import com.uaybalam.globehop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class SkyscannerLinkTest {
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)

    private fun link(tripType: TripType, returnDate: LocalDate?, passengers: Int) =
        FlightLinkBuilder.build(FlightProvider.SKYSCANNER, LinkQuery("TIJ", "CUN", tripType, dec10, returnDate, passengers))

    @Test
    fun roundTripOnePassenger() {
        assertEquals(
            "https://www.skyscanner.com/transport/flights/tij/cun/261210/261217/?adultsv2=1",
            link(TripType.ROUND_TRIP, dec17, passengers = 1),
        )
    }

    @Test
    fun oneWayTwoPassengers() {
        assertEquals("https://www.skyscanner.com/transport/flights/tij/cun/261210/?adultsv2=2", link(TripType.ONE_WAY, null, passengers = 2))
    }

    @Test
    fun hostForTheEvent() {
        assertEquals("www.skyscanner.com", FlightLinkBuilder.host(link(TripType.ONE_WAY, null, passengers = 1)))
    }
}
