package com.uaybalam.worldhop.core.trip

import com.uaybalam.worldhop.core.links.FlightProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RecentsTest {
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)

    private fun search(from: String, to: String, at: Long, provider: FlightProvider = FlightProvider.GOOGLE_FLIGHTS) =
        RecentSearch(from, to, TripType.ROUND_TRIP, passengers = 2, dec10, dec17, provider, searchedAtEpochMs = at)

    @Test
    fun newestFirst() {
        val items = Recents.add(Recents.add(emptyList(), search("TIJ", "CUN", 1)), search("TIJ", "MEX", 2))
        assertEquals(listOf("MEX", "CUN"), items.map { it.to })
    }

    @Test
    fun theSameSearchTwiceIsOneEntryMovedToTheTop() {
        var items = emptyList<RecentSearch>()
        items = Recents.add(items, search("TIJ", "CUN", 1))
        items = Recents.add(items, search("TIJ", "MEX", 2))
        val again = search("TIJ", "CUN", 3, FlightProvider.KAYAK)
        items = Recents.add(items, again)
        assertEquals(listOf(again, search("TIJ", "MEX", 2)), items)
        // A different passenger count or date is a different trip.
        items = Recents.add(items, again.copy(passengers = 3))
        items = Recents.add(items, again.copy(returnDate = null, tripType = TripType.ONE_WAY))
        assertEquals(4, items.size)
    }

    @Test
    fun theNinthSearchDropsTheOldest() {
        var items = emptyList<RecentSearch>()
        for (i in 1..9) items = Recents.add(items, search("TIJ", "A%02d".format(i), i.toLong()))
        assertEquals(8, items.size)
        assertEquals("A09", items.first().to)
        assertEquals("A02", items.last().to)
    }

    @Test
    fun aRecentBecomesADraft() {
        assertEquals(
            TripDraft("TIJ", "CUN", TripType.ROUND_TRIP, 2, dec10, dec17, Field.TO),
            search("TIJ", "CUN", 1).toDraft(Field.TO),
        )
    }

    @Test
    fun theCodecRoundTripsAndFlagsCorruption() {
        val items = listOf(search("MEX", "CUN", 3), search("TIJ", "MEX", 2, FlightProvider.SKYSCANNER).copy(tripType = TripType.ONE_WAY, returnDate = null))
        val text = RecentsCodec.encode(items)
        assertTrue(text, text.startsWith("""{"version":1,"items":[{"from":"MEX","to":"CUN","tripType":"ROUND_TRIP","passengers":2,"departure":"2026-12-10","return":"2026-12-17","provider":"GOOGLE_FLIGHTS","searchedAtEpochMs":3}"""))
        assertEquals(Decoded.Ok(items), RecentsCodec.decode(text))
        assertEquals(Decoded.Ok(emptyList<RecentSearch>()), RecentsCodec.decode("""{"version":1,"items":[],"note":"x"}"""))
        assertTrue(RecentsCodec.decode("""{"version":1,"items":[{"from":"TIJ"}]}""") is Decoded.Corrupt)
        assertTrue(RecentsCodec.decode("not json") is Decoded.Corrupt)
    }
}
