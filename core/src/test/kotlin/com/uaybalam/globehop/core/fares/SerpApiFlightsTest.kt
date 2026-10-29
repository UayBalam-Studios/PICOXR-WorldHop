package com.uaybalam.globehop.core.fares

import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class SerpApiFlightsTest {
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)
    private val roundTrip = FareQuery(LinkQuery("TIJ", "CUN", TripType.ROUND_TRIP, dec10, dec17, 1), "USD", "en", "us")

    private fun fixture(): String = checkNotNull(javaClass.getResource("/serpapi/google_flights_tij_cun.json")).readText()

    @Test
    fun aRoundTripSearch() {
        assertEquals(
            "https://serpapi.com/search.json?engine=google_flights&departure_id=TIJ&arrival_id=CUN&outbound_date=2026-12-10" +
                "&return_date=2026-12-17&type=1&adults=1&currency=USD&hl=en&gl=us&api_key=KEY",
            SerpApiFlights.url(roundTrip, "KEY"),
        )
    }

    @Test
    fun aOneWaySearchHasNoReturnDate() {
        val oneWay = FareQuery(LinkQuery("TIJ", "CUN", TripType.ONE_WAY, dec10, null, 2), "MXN", "es", "")
        val url = SerpApiFlights.url(oneWay, "KEY")
        assertTrue(url, url.contains("&type=2&adults=2&currency=MXN&hl=es&api_key=KEY"))
        assertFalse(url, url.contains("return_date"))
        assertFalse(url, url.contains("gl="))
    }

    @Test
    fun theKeyIsEncodedAndRedactedForLogs() {
        val url = SerpApiFlights.url(roundTrip, "a&b c")
        assertTrue(url, url.endsWith("&api_key=a%26b+c"))
        assertTrue(SerpApiFlights.redacted(url).endsWith("&api_key=REDACTED"))
        assertFalse(SerpApiFlights.redacted(url).contains("a%26b"))
    }

    @Test
    fun theBestFlightsComeFirstThenTheOthers() {
        val result = SerpApiFlights.parse(fixture())
        assertEquals(listOf(142, 231, 158, null), result.options.map { it.price })
        val volaris = result.options[0]
        assertEquals(215, volaris.minutes)
        assertEquals(0, volaris.stops)
        assertEquals(listOf("Volaris"), volaris.airlines)
        assertEquals(LocalDateTime.of(2026, 12, 10, 8, 5), volaris.departure)
        assertEquals(LocalDateTime.of(2026, 12, 10, 14, 40), volaris.arrival)
        assertEquals(listOf("Y4 940"), volaris.flightNumbers)
        assertEquals(listOf(FareSegment("TIJ", "CUN", LocalDateTime.of(2026, 12, 10, 8, 5), "Y4", "940")), volaris.segments)
        assertEquals("https://www.gstatic.com/flights/airline_logos/70px/Y4.png", volaris.logoUrl)
    }

    @Test
    fun aConnectionCountsItsStopsAndNamesEachAirlineOnce() {
        val viaMexico = SerpApiFlights.parse(fixture()).options[1]
        assertEquals(1, viaMexico.stops)
        assertEquals(395, viaMexico.minutes)
        assertEquals(listOf("Aeromexico"), viaMexico.airlines)
        assertEquals(listOf("AM 151", "AM 503"), viaMexico.flightNumbers)
        assertEquals(LocalDateTime.of(2026, 12, 10, 16, 35), viaMexico.arrival)
        assertEquals(listOf("TIJ" to "MEX", "MEX" to "CUN"), viaMexico.segments.map { it.from to it.to })
        assertEquals(LocalDateTime.of(2026, 12, 10, 13, 10), viaMexico.segments[1].departure)
        assertNull(viaMexico.logoUrl)
    }

    @Test
    fun thePriceInsights() {
        val result = SerpApiFlights.parse(fixture())
        assertEquals(142, result.lowestPrice)
        assertEquals(PriceLevel.LOW, result.priceLevel)
        assertEquals(180..260, result.typicalRange)
        assertEquals(142, result.cheapest)
        assertNull(result.error)
    }

    @Test
    fun missingFieldsReadAsAbsent() {
        val result =
            SerpApiFlights.parse(
                """{"best_flights":[{"flights":[{"airline":"Volaris","flight_number":"Y4940"}],"price":99}],"other_flights":[{"price":5}]}""",
            )
        assertEquals(1, result.options.size)
        assertEquals(0, result.options[0].minutes)
        assertNull(result.options[0].departure)
        assertEquals(listOf(FareSegment(null, null, null, null, null)), result.options[0].segments)
        assertEquals(emptyList<String>(), result.options[0].flightNumbers)
        assertNull(result.lowestPrice)
        assertNull(result.priceLevel)
        assertEquals(99, result.cheapest)
    }

    @Test
    fun serpApiErrorsAreKept() {
        val result = SerpApiFlights.parse("""{"error":"Invalid API key. Your API key should be here: https://serpapi.com/manage-api-key"}""")
        assertTrue(result.error!!.startsWith("Invalid API key"))
        assertTrue(result.options.isEmpty())
        assertNull(result.cheapest)
    }

    @Test(expected = IllegalArgumentException::class)
    fun anUnreadableBodyThrows() {
        SerpApiFlights.parse("<html>Bad gateway</html>")
    }

    @Test
    fun theDestinationComesFromTheAirports() {
        // TIJ → SJD, Dec 9–16, 1 adult (SerpApi, 2026-10-29 UTC, trimmed): airports[0].arrival[0].
        val live = checkNotNull(javaClass.getResource("/serpapi/google_flights_tij_sjd_airports.json")).readText()
        val result = SerpApiFlights.parse(live)
        assertEquals(
            FareDestination(
                "San José del Cabo",
                "Mexico",
                "MX",
                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcRcSs_gg5nuABeQIunBB3NktSrCMFwR7Ww8fvE0oVe4a9jDClF9kCuhpLhhDtqNS-XUOfyng84J4h4maw",
            ),
            result.destination,
        )
        assertEquals(listOf(171, 347), result.options.map { it.price })
        // This route came without price insights.
        assertNull(result.lowestPrice)
        assertNull(result.priceLevel)
        // The two older fixtures were trimmed before `airports` was read.
        assertNull(SerpApiFlights.parse(fixture()).destination)
        val laxKul = checkNotNull(javaClass.getResource("/serpapi/google_flights_lax_kul_live.json")).readText()
        assertNull(SerpApiFlights.parse(laxKul).destination)
    }

    @Test
    fun aLiveRoundTripResponse() {
        // LAX → KUL, Dec 16–25, 2 adults (SerpApi, 2026-10-26, trimmed): round trips carry departure tokens, and this
        // route came without price insights.
        val live = checkNotNull(javaClass.getResource("/serpapi/google_flights_lax_kul_live.json")).readText()
        val result = SerpApiFlights.parse(live)
        assertEquals(listOf(2963, 4553, 4604, 3818, 3978), result.options.map { it.price })
        val first = result.options[0]
        assertEquals(1570, first.minutes)
        assertEquals(1, first.stops)
        assertEquals(listOf("China Eastern", "Shanghai Airlines"), first.airlines)
        assertEquals(listOf("MU 586", "FM 863"), first.flightNumbers)
        assertEquals(LocalDateTime.of(2026, 12, 16, 11, 30), first.departure)
        assertEquals(LocalDateTime.of(2026, 12, 18, 5, 40), first.arrival)
        assertEquals(
            listOf(
                FareSegment("LAX", "PVG", LocalDateTime.of(2026, 12, 16, 11, 30), "MU", "586"),
                FareSegment("PVG", "KUL", LocalDateTime.of(2026, 12, 18, 0, 10), "FM", "863"),
            ),
            first.segments,
        )
        // Mixed airlines get Google's "multi" logo; one airline gets its own.
        assertEquals("https://www.gstatic.com/flights/airline_logos/70px/multi.png", first.logoUrl)
        assertEquals("https://www.gstatic.com/flights/airline_logos/70px/JX.png", result.options[1].logoUrl)
        assertNull(result.priceLevel)
        assertNull(result.lowestPrice)
        assertEquals(2963, result.cheapest)
        assertNull(result.error)
    }
}
