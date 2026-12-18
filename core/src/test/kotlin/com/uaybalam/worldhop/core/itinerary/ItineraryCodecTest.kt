package com.uaybalam.worldhop.core.itinerary

import com.uaybalam.worldhop.core.trip.Decoded
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ItineraryCodecTest {
    private val plan = ItineraryParser.parse(ItineraryFixtures.planText, ItineraryFixtures.facts(), "claude-opus-5", null, 1_765_300_000_000)

    @Test
    fun aRoundTrip() {
        val text = ItineraryCodec.encode(plan)
        assertEquals(Decoded.Ok(plan), ItineraryCodec.decode(text))
        // The pinned stops keep their facts, and the place stops their snapshots.
        val decoded = (ItineraryCodec.decode(text) as Decoded.Ok).value
        assertEquals(plan.days[0].stops[0].flight, decoded.days[0].stops[0].flight)
        assertEquals(plan.days[0].stops[1].place, decoded.days[0].stops[1].place)
    }

    @Test
    fun missingFieldsTakeTheirDefaultsAndUnknownOnesAreIgnored() {
        val text =
            """{"version":1,"tripId":"t","createdAtEpochMs":1,"language":"en","model":"m","extra":true,""" +
                """"days":[{"number":1,"date":"2026-12-09","stops":[{"kind":"suggested","timeOfDay":"evening","title":"Dinner"}]}]}"""
        val decoded = (ItineraryCodec.decode(text) as Decoded.Ok).value
        assertNull(decoded.promptVersion)
        // A plan saved before D39 was never edited.
        assertNull(decoded.editedAtEpochMs)
        assertEquals(ItineraryStop(StopKind.SUGGESTED, TimeOfDay.EVENING, "Dinner"), decoded.days.single().stops.single())
    }

    @Test
    fun aMealIsKeptAndAnUnknownOneReadsAsNone() {
        // D58: Chupi's meal picks keep their meal; a code this build doesn't know never makes the file corrupt.
        val lunch = ItineraryStop(StopKind.SUGGESTED, TimeOfDay.MIDDAY, "Bifanas at a tasca in Baixa", meal = Meal.LUNCH)
        val withMeal = plan.copy(days = plan.days.mapIndexed { i, day -> if (i == 1) day.copy(stops = listOf(lunch)) else day })
        val text = ItineraryCodec.encode(withMeal)
        assertEquals(true, text.contains("\"meal\":\"lunch\""))
        assertEquals(Decoded.Ok(withMeal), ItineraryCodec.decode(text))
        val unknown =
            """{"version":1,"tripId":"t","createdAtEpochMs":1,"language":"en","model":"m",""" +
                """"days":[{"number":1,"date":"2026-12-09","stops":[{"kind":"suggested","timeOfDay":"midday","title":"Tapas","meal":"elevenses"}]}]}"""
        assertNull((ItineraryCodec.decode(unknown) as Decoded.Ok).value.days.single().stops.single().meal)
    }

    @Test
    fun anEditedPlanKeepsItsEdits() {
        // D39: a stop moved to Day 2 and one added past the AI's five a day; the codec doesn't count them.
        val moved = (ItineraryEdits.move(plan, StopRef(3, 1), toDay = 1, toIndex = 0, nowEpochMs = 1_800_000_000_000) as EditResult.Done).itinerary
        var edited = moved
        repeat(4) { edited = (ItineraryEdits.add(edited, 1, NewStop.Text("Stop $it"), nowEpochMs = 1_800_000_000_001) as EditResult.Done).itinerary }
        assertEquals(7, edited.days[1].stops.size)
        assertEquals(Decoded.Ok(edited), ItineraryCodec.decode(ItineraryCodec.encode(edited)))
        assertEquals(1_800_000_000_001, (ItineraryCodec.decode(ItineraryCodec.encode(edited)) as Decoded.Ok).value.editedAtEpochMs)
    }

    @Test
    fun theCorruptSignal() {
        val day = """{"version":1,"tripId":"t","createdAtEpochMs":1,"language":"en","model":"m","days":[%s]}"""
        assertEquals(Decoded.Corrupt("json"), ItineraryCodec.decode("{"))
        assertEquals(Decoded.Corrupt("json"), ItineraryCodec.decode("""{"tripId":"t"}"""))
        assertEquals(Decoded.Corrupt("date"), ItineraryCodec.decode(day.format("""{"number":1,"date":"Dec 9"}""")))
        assertEquals(
            Decoded.Corrupt("json"),
            ItineraryCodec.decode(day.format("""{"number":1,"date":"2026-12-09","stops":[{"kind":"teleport"}]}""")),
        )
        assertEquals(
            Decoded.Corrupt("json"),
            ItineraryCodec.decode(day.format("""{"number":1,"date":"2026-12-09","stops":[{"kind":"suggested","timeOfDay":"noon"}]}""")),
        )
        assertEquals(
            Decoded.Corrupt("date"),
            ItineraryCodec.decode(day.format("""{"number":1,"date":"2026-12-09","stops":[{"kind":"arrival","flight":{"time":"25:00","airport":"SJD"}}]}""")),
        )
    }

    @Test
    fun fileNames() {
        assertEquals("9b2e5c1a-7f0d-4c55-9d1e-2b8f3a4c6d7e.json", ItineraryCodec.fileName("9b2e5c1a-7f0d-4c55-9d1e-2b8f3a4c6d7e"))
        assertEquals("seed-sjd.json", ItineraryCodec.fileName("seed-sjd"))
        assertNull(ItineraryCodec.fileName("../trips"))
        assertNull(ItineraryCodec.fileName(""))
        assertEquals("seed-sjd", ItineraryCodec.tripId("seed-sjd.json"))
        assertNull(ItineraryCodec.tripId("seed-sjd.json.tmp"))
        assertNull(ItineraryCodec.tripId("seed-sjd.json.corrupt-1765300000000"))
        assertNull(ItineraryCodec.tripId("seed-sjd.tmp"))
        assertNull(ItineraryCodec.tripId(".json"))
    }
}
