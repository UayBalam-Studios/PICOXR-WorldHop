package com.uaybalam.worldhop.core.saved

import com.uaybalam.worldhop.core.fares.FareDestination
import com.uaybalam.worldhop.core.trip.Decoded
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class SavedTripsCodecTest {
    private fun decoded(text: String): List<SavedTrip> = (SavedTripsCodec.decode(text) as Decoded.Ok).value

    @Test
    fun theSeedsAndAOneWayTripSurviveARoundTrip() {
        val items = SavedTripFixtures.seeds + SavedTripFixtures.oneWay
        assertEquals(items, decoded(SavedTripsCodec.encode(items)))
    }

    @Test
    fun theDocumentedShapeDecodesAndUnknownFieldsAreIgnored() {
        val text =
            """
            {"version":1,"device":"PICO","trips":[{"id":"a","from":"TIJ","to":"SJD","tripType":"ROUND_TRIP","passengers":1,
             "departure":"2026-12-09","return":"2026-12-16","currency":"USD","language":"en","country":"US","color":"blue",
             "fare":{"price":142,"minutes":215,"stops":0,"airlines":["Volaris"],"departure":"2026-12-09T08:05",
                     "arrival":"2026-12-09T11:40","logoUrl":"https://www.gstatic.com/flights/airline_logos/70px/Y4.png",
                     "segments":[{"from":"TIJ","to":"SJD","departure":"2026-12-09T08:05","carrier":"Y4","number":"940","seat":"7A"}]},
             "savedAtEpochMs":5,"prices":[{"epochMs":5,"price":142}],"lastCheck":null,"note":"","noteEditedEpochMs":null}]}
            """.trimIndent()
        val trip = decoded(text).single()
        assertEquals("SJD", trip.query.link.to)
        assertEquals(LocalDate.of(2026, 12, 16), trip.query.link.returnDate)
        assertEquals("US", trip.query.country)
        assertEquals(listOf("Y4 940"), trip.fare!!.flightNumbers)
        assertEquals(LocalDateTime.of(2026, 12, 9, 11, 40), trip.fare!!.arrival)
        assertEquals(listOf(PricePoint(5, 142)), trip.prices)
    }

    @Test
    fun missingPricesCheckAndNoteTakeTheirDefaults() {
        val text =
            """
            {"version":1,"trips":[{"id":"a","from":"TIJ","to":"SJD","tripType":"ONE_WAY","passengers":1,"departure":"2026-12-09",
             "currency":"USD","language":"en","fare":{"minutes":215,"stops":0},"savedAtEpochMs":5}]}
            """.trimIndent()
        val trip = decoded(text).single()
        assertTrue(trip.prices.isEmpty())
        assertNull(trip.lastCheck)
        assertEquals("", trip.note)
        assertNull(trip.noteEditedEpochMs)
        assertNull(trip.fare!!.price)
        assertEquals("", trip.query.country)
    }

    @Test
    fun aDestinationSurvivesARoundTripAndPartOneFilesStillDecode() {
        val destination = FareDestination("San José del Cabo", "Mexico", "MX", "https://encrypted-tbn1.gstatic.com/i")
        val withDestination = SavedTripFixtures.sjd.copy(destination = destination)
        assertEquals(listOf(withDestination), decoded(SavedTripsCodec.encode(listOf(withDestination))))
        // A Part 1 file has no `destination`.
        val partOne = SavedTripsCodec.encode(SavedTripFixtures.seeds).replace(",\"destination\":null", "")
        assertFalse(partOne.contains("destination"))
        assertEquals(SavedTripFixtures.seeds, decoded(partOne))
    }

    @Test
    fun textThatIsNotJsonIsCorrupt() {
        assertEquals(Decoded.Corrupt("json"), SavedTripsCodec.decode("x"))
    }

    @Test
    fun aBadDateIsCorrupt() {
        val good = SavedTripsCodec.encode(listOf(SavedTripFixtures.pvr))
        assertEquals(Decoded.Corrupt("date"), SavedTripsCodec.decode(good.replace("2026-12-09T13:20", "2026-12-09T25:20")))
    }

    @Test
    fun aPlanSurvivesARoundTripWithAStandInFareForOlderBuilds() {
        val plan = SavedTrip.plan("p", SavedTripFixtures.query("HND", LocalDate.of(2027, 3, 27), LocalDate.of(2027, 4, 3)), 5)
        val text = SavedTripsCodec.encode(listOf(plan) + SavedTripFixtures.seeds)
        assertEquals(listOf(plan) + SavedTripFixtures.seeds, decoded(text))
        // Older builds require "fare": the plan carries an empty one, and "plan" says what it is.
        val record = text.substringAfter("\"id\":\"p\"").substringBefore("\"savedAtEpochMs\"")
        assertTrue(record, "\"fare\":{" in record && "\"minutes\":0" in record && "\"stops\":0" in record)
        assertTrue(record, "\"plan\":true" in record)
        assertTrue(decoded(text).first().isPlan)
    }

    @Test
    fun aTripWithoutThePlanFieldIsAFare() {
        val trip = decoded(SavedTripsCodec.encode(listOf(SavedTripFixtures.sjd)).replace("\"plan\":false,", "")).single()
        assertFalse(trip.isPlan)
        assertEquals(SavedTripFixtures.sjd, trip)
    }
}
