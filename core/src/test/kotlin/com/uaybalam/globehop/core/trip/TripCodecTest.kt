package com.uaybalam.globehop.core.trip

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class TripCodecTest {
    private val example =
        """{"version":1,"from":"TIJ","to":"CUN","tripType":"ROUND_TRIP","passengers":2,""" +
            """"departure":"2026-12-10","return":"2026-12-17","active":"TO"}"""

    private fun ok(text: String) = (TripCodec.decode(text) as Decoded.Ok).value

    @Test
    fun dataThreesExampleRoundTrips() {
        val draft = ok(example)
        assertEquals(
            TripDraft(
                from = "TIJ",
                to = "CUN",
                tripType = TripType.ROUND_TRIP,
                passengers = 2,
                departure = LocalDate.of(2026, 12, 10),
                returnDate = LocalDate.of(2026, 12, 17),
                active = Field.TO,
            ),
            draft,
        )
        assertEquals(example, TripCodec.encode(draft))
    }

    @Test
    fun nullsAreWrittenAndRead() {
        val empty =
            """{"version":1,"from":null,"to":null,"tripType":"ROUND_TRIP","passengers":1,""" +
                """"departure":null,"return":null,"active":"FROM"}"""
        assertEquals(empty, TripCodec.encode(TripDraft()))
        assertEquals(TripDraft(), ok(empty))
        assertEquals(TripDraft(to = "CUN"), ok("""{"version":1,"from":null,"to":"CUN","departure":null}"""))
    }

    @Test
    fun anUnknownFieldIsIgnored() {
        assertEquals(TripDraft(from = "TIJ", passengers = 3), ok("""{"version":1,"from":"TIJ","passengers":3,"seat":"aisle","extra":{"a":[1]}}"""))
    }

    @Test
    fun malformedJsonIsTheCorruptSignal() {
        for (text in listOf("{broken", """{"version":1,"from":""", "", "[]", """{"from":42}""")) {
            assertTrue(text, TripCodec.decode(text) is Decoded.Corrupt)
        }
        assertEquals(Decoded.Corrupt("json"), TripCodec.decode("""{"tripType":"MULTI_CITY"}"""))
        assertEquals(Decoded.Corrupt("date"), TripCodec.decode("""{"departure":"2026-13-40"}"""))
    }

    @Test
    fun passengersClampToOneAndNine() {
        assertEquals(9, ok("""{"passengers":12}""").passengers)
        assertEquals(1, ok("""{"passengers":0}""").passengers)
    }
}
