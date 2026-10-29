package com.uaybalam.globehop.core.destination

import com.uaybalam.globehop.core.trip.Decoded
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class DestinationCodecTest {
    private val sjd =
        Destination(
            iata = "SJD",
            language = "en",
            about = DestinationFixtures.about,
            aboutFetchedAtEpochMs = 1_000,
            places = DestinationFixtures.places,
            placesFetchedAtEpochMs = 2_000,
        )

    private fun decoded(text: String): Destination = (DestinationCodec.decode(text) as Decoded.Ok).value

    @Test
    fun aDestinationSurvivesARoundTrip() {
        assertEquals(sjd, decoded(DestinationCodec.encode(sjd)))
        val nothingFound = Destination("XYZ", "es", about = null, aboutFetchedAtEpochMs = 5)
        assertEquals(nothingFound, decoded(DestinationCodec.encode(nothingFound)))
    }

    @Test
    fun unknownFieldsAreIgnoredAndMissingOnesTakeDefaults() {
        val destination = decoded("""{"version":1,"iata":"SJD","lang":"en","weather":"sunny"}""")
        assertNull(destination.about)
        assertNull(destination.aboutFetchedAtEpochMs)
        assertTrue(destination.places.isEmpty())
        assertNull(destination.placesFetchedAtEpochMs)
    }

    @Test
    fun theCorruptSignal() {
        assertEquals(Decoded.Corrupt("json"), DestinationCodec.decode("x"))
        assertEquals(Decoded.Corrupt("json"), DestinationCodec.decode("""{"version":1,"lang":"en"}"""))
    }

    @Test
    fun theFileName() {
        assertEquals("SJD_en.json", DestinationCodec.fileName("SJD", "en"))
    }
}

class DestinationFreshnessTest {
    private val day = TimeUnit.DAYS.toMillis(1)

    @Test
    fun freshForThirtyDays() {
        val fetched = 1_000_000L
        assertTrue(DestinationFreshness.isFresh(fetched, fetched + 29 * day))
        assertTrue(DestinationFreshness.isFresh(fetched, fetched + 30 * day))
        assertFalse(DestinationFreshness.isFresh(fetched, fetched + 30 * day + 1))
        assertFalse(DestinationFreshness.isFresh(null, fetched))
    }
}
