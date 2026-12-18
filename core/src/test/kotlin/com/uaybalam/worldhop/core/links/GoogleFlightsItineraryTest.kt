package com.uaybalam.worldhop.core.links

import com.uaybalam.worldhop.core.config.LinkConfig
import com.uaybalam.worldhop.core.fares.FareOption
import com.uaybalam.worldhop.core.fares.FareQuery
import com.uaybalam.worldhop.core.fares.FareSegment
import com.uaybalam.worldhop.core.fares.SerpApiFlights
import com.uaybalam.worldhop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class GoogleFlightsItineraryTest {
    private val dec16 = LocalDate.of(2026, 12, 16)
    private val dec25 = LocalDate.of(2026, 12, 25)
    private val roundTrip = FareQuery(LinkQuery("LAX", "KUL", TripType.ROUND_TRIP, dec16, dec25, 2), "USD", "en", "us")
    private val oneWay = FareQuery(LinkQuery("LAX", "KUL", TripType.ONE_WAY, dec16, null, 2), "USD", "en", "us")

    /** ANA's LAX → NRT → KUL, the flights whose links were opened in a browser on 2026-10-26. */
    private val ana =
        FareOption(
            price = 4598,
            minutes = 1255,
            stops = 1,
            airlines = listOf("ANA"),
            departure = LocalDateTime.of(2026, 12, 16, 11, 30),
            arrival = LocalDateTime.of(2026, 12, 18, 0, 25),
            segments =
                listOf(
                    FareSegment("LAX", "NRT", LocalDateTime.of(2026, 12, 16, 11, 30), "NH", "5"),
                    FareSegment("NRT", "KUL", LocalDateTime.of(2026, 12, 17, 17, 35), "NH", "815"),
                ),
        )

    @Test
    fun theStateRebuildsGooglesOwnSearch() {
        // SerpApi's google_flights_url for LAX → KUL, Dec 16–25, 2 adults (2026-10-26).
        assertEquals(
            "CBwQAhoeEgoyMDI2LTEyLTE2agcIARIDTEFYcgcIARIDS1VMGh4SCjIwMjYtMTItMjVqBwgBEgNLVUxyBwgBEgNMQVhAAUABSAFwAZgBAQ",
            GoogleFlightsItinerary.state(
                listOf(GoogleFlightsItinerary.Leg(dec16, "LAX", "KUL"), GoogleFlightsItinerary.Leg(dec25, "KUL", "LAX")),
                passengers = 2,
                tripType = TripType.ROUND_TRIP,
            ),
        )
    }

    @Test
    fun aRoundTripOpensItsOutboundsReturnFlights() {
        // Google Flights showed "Choose return to Los Angeles" for this outbound, at $4,598 for 2.
        assertEquals(
            "https://www.google.com/travel/flights/search?tfs=CBwQAhpeEgoyMDI2LTEyLTE2Ih0KA0xBWBIKMjAyNi0xMi0xNhoDTlJUKgJOSDIBNSIf" +
                "CgNOUlQSCjIwMjYtMTItMTcaA0tVTCoCTkgyAzgxNWoHCAESA0xBWHIHCAESA0tVTBoeEgoyMDI2LTEyLTI1agcIARIDS1VMcgcIARIDTEFY" +
                "QAFAAUgBcAGYAQE&hl=en&gl=us&curr=USD",
            GoogleFlightsItinerary.itinerary(roundTrip, ana),
        )
    }

    @Test
    fun aOneWayOpensItsBookingPage() {
        // Google Flights showed the booking options: "Book with ANA", "Book with United" and agencies.
        assertEquals(
            "https://www.google.com/travel/flights/search?tfs=CBwQAhpeEgoyMDI2LTEyLTE2Ih0KA0xBWBIKMjAyNi0xMi0xNhoDTlJUKgJOSDIBNSIf" +
                "CgNOUlQSCjIwMjYtMTItMTcaA0tVTCoCTkgyAzgxNWoHCAESA0xBWHIHCAESA0tVTEABQAFIAXABmAEC&hl=en&gl=us&curr=USD",
            GoogleFlightsItinerary.itinerary(oneWay, ana),
        )
    }

    @Test
    fun theLiveFixturesFirstItinerary() {
        val live = checkNotNull(javaClass.getResource("/serpapi/google_flights_lax_kul_live.json")).readText()
        assertEquals(
            LinkConfig.GOOGLE_FLIGHTS_ITINERARY_BASE +
                "CBwQAhpgEgoyMDI2LTEyLTE2Ih8KA0xBWBIKMjAyNi0xMi0xNhoDUFZHKgJNVTIDNTg2Ih8KA1BWRxIKMjAyNi0xMi0xOBoDS1VMKgJGTTID" +
                "ODYzagcIARIDTEFYcgcIARIDS1VMGh4SCjIwMjYtMTItMjVqBwgBEgNLVUxyBwgBEgNMQVhAAUABSAFwAZgBAQ&hl=en&gl=us&curr=USD",
            GoogleFlightsItinerary.itinerary(roundTrip, SerpApiFlights.parse(live).options[0]),
        )
    }

    @Test
    fun aSegmentWithoutANumberHasNoLink() {
        val unnumbered = ana.copy(segments = listOf(ana.segments[0], ana.segments[1].copy(number = null)))
        assertNull(GoogleFlightsItinerary.itinerary(roundTrip, unnumbered))
        assertNull(GoogleFlightsItinerary.itinerary(roundTrip, ana.copy(segments = emptyList())))
    }

    @Test
    fun noCountryLeavesOutGl() {
        val link = checkNotNull(GoogleFlightsItinerary.itinerary(roundTrip.copy(currency = "MXN", language = "es", country = ""), ana))
        assertTrue(link, link.endsWith("&hl=es&curr=MXN"))
        assertFalse(link, link.contains("gl="))
    }

    @Test
    fun simplifiedChineseIsZhCnToGoogle() {
        val link = checkNotNull(GoogleFlightsItinerary.itinerary(roundTrip.copy(language = "zh"), ana))
        assertTrue(link, link.endsWith("&hl=zh-CN&gl=us&curr=USD"))
    }
}
