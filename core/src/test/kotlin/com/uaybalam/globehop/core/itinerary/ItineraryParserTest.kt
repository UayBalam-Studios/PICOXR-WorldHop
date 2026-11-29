package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.destination.DestinationFixtures
import com.uaybalam.globehop.core.saved.SavedTripFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class ItineraryParserTest {
    private fun parse(text: String, facts: PlanFacts = ItineraryFixtures.facts()): Itinerary =
        ItineraryParser.parse(text, facts, "claude-opus-5-5", 3, nowEpochMs = 42)

    private fun stop(time: String, title: String, note: String? = null, place: String? = null): String =
        """{"time_of_day":"$time","title":"$title","note":${note?.let { "\"$it\"" } ?: "null"},"place_id":${place?.let { "\"$it\"" } ?: "null"}}"""

    private fun days(vararg days: List<String>): String = days.joinToString(",", """{"days":[""", "]}") { """{"stops":[${it.joinToString(",")}]}""" }

    @Test
    fun boardFourB() {
        val plan = parse(ItineraryFixtures.planText)
        assertEquals("trip-sjd", plan.tripId)
        assertEquals(42, plan.createdAtEpochMs)
        assertEquals("en-US", plan.language)
        assertEquals("claude-opus-5-5", plan.model)
        assertEquals(3, plan.promptVersion)
        assertEquals((1..8).toList(), plan.days.map { it.number })
        assertEquals((9..16).map { LocalDate.of(2026, 12, it) }, plan.days.map { it.date })
        // "8 days · 20 stops", Day 1's three counting the landing.
        assertEquals(20, plan.stopCount)
        val day1 = plan.days[0].stops
        assertEquals(3, day1.size)
        assertEquals(listOf(StopKind.ARRIVAL, StopKind.SUGGESTED, StopKind.SUGGESTED), day1.map { it.kind })
        assertEquals(FlightFacts(LocalTime.of(9, 50), "SJD", "Tijuana", listOf("Volaris")), day1[0].flight)
        assertEquals(TimeOfDay.MORNING, day1[0].timeOfDay)
        assertTrue(day1[0].pinned)
        val walk = day1[1]
        assertEquals("Walk the old town", walk.title)
        assertEquals("Plaza Mijares", walk.note)
        assertEquals(PlaceSnapshot.of(DestinationFixtures.places[5]), walk.place)
        // The trip home closes Day 8, with no time.
        val day8 = plan.days[7].stops
        assertEquals(listOf("Pack and check out", ""), day8.map { it.title })
        assertEquals(StopKind.DEPARTURE, day8[1].kind)
        assertNull(day8[1].timeOfDay)
        assertEquals(FlightFacts(null, "SJD", "Tijuana", emptyList()), day8[1].flight)
    }

    @Test
    fun aMealOutsideClaudesSchemaIsRead() {
        // D58: Chupi's offline plans name a stop's meal; Claude's schema has no such key, and an unknown meal is dropped.
        val text =
            """{"days":[{"stops":[{"time_of_day":"midday","title":"Bifanas at a tasca","meal":"lunch"},""" +
                """{"time_of_day":"evening","title":"Fado and petiscos","meal":"supper"},{"time_of_day":"night","title":"Bars"}]}]}"""
        val stops = parse(text, ItineraryFixtures.facts(days = 1)).days.single().stops.filter { !it.pinned }
        assertEquals(listOf(Meal.LUNCH, null, null), stops.map { it.meal })
    }

    @Test
    fun aMealIsShownOnlyInItsPartOfTheDay() {
        val lunch = ItineraryStop(StopKind.SUGGESTED, TimeOfDay.MIDDAY, "Bifanas", meal = Meal.LUNCH)
        assertEquals(Meal.LUNCH, lunch.shownMeal)
        assertEquals(Meal.LUNCH, lunch.copy(timeOfDay = TimeOfDay.AFTERNOON).shownMeal)
        assertNull(lunch.copy(timeOfDay = TimeOfDay.EVENING).shownMeal)
        assertNull(lunch.copy(timeOfDay = null).shownMeal)
        assertEquals(Meal.BREAKFAST, ItineraryStop(StopKind.SUGGESTED, TimeOfDay.EARLY_MORNING, "Pastéis", meal = Meal.BREAKFAST).shownMeal)
        assertEquals(Meal.DINNER, ItineraryStop(StopKind.SUGGESTED, TimeOfDay.NIGHT, "Izakaya", meal = Meal.DINNER).shownMeal)
        assertEquals(listOf(TimeOfDay.MORNING, TimeOfDay.MIDDAY, TimeOfDay.EVENING), Meal.entries.map { it.slot })
    }

    @Test
    fun theRequestedDaysWin() {
        assertEquals(3, parse(ItineraryFixtures.planText, ItineraryFixtures.facts(days = 3)).days.size)
        // Ten days: Day 8 is still the trip home, and Days 9 and 10 come empty.
        val ten = parse(ItineraryFixtures.planText, ItineraryFixtures.facts(days = 10))
        assertEquals(10, ten.days.size)
        assertEquals(StopKind.DEPARTURE, ten.days[7].stops.last().kind)
        assertEquals(emptyList<ItineraryStop>(), ten.days[9].stops)
        assertEquals(LocalDate.of(2026, 12, 18), ten.days[9].date)
    }

    @Test
    fun aFullDayKeepsTheFirstStops() {
        val seven = (1..7).map { stop("evening", "Stop $it") }
        val plan = parse(days(seven, seven, seven), ItineraryFixtures.facts(days = 3))
        // Day 1 has the landing, so four of the AI's; Day 2 five.
        assertEquals(ItineraryConfig.MAX_STOPS_PER_DAY, plan.days[0].stops.size)
        assertEquals(listOf("", "Stop 1", "Stop 2", "Stop 3", "Stop 4"), plan.days[0].stops.map { it.title })
        assertEquals((1..5).map { "Stop $it" }, plan.days[1].stops.map { it.title })
    }

    @Test
    fun dayOneStartsWhenTheFlightLands() {
        val day1 = listOf(stop("early_morning", "Sunrise hike"), stop("morning", "Breakfast"), stop("midday", "Lunch"))
        val plan = parse(days(day1, day1), ItineraryFixtures.facts(days = 2))
        // The landing (9:50, morning) goes before the AI's morning stop; nothing before it stays.
        assertEquals(listOf(StopKind.ARRIVAL, StopKind.SUGGESTED, StopKind.SUGGESTED), plan.days[0].stops.map { it.kind })
        assertEquals(listOf("", "Breakfast", "Lunch"), plan.days[0].stops.map { it.title })
        assertEquals(listOf("Sunrise hike", "Breakfast", "Lunch"), plan.days[1].stops.map { it.title })
    }

    @Test
    fun withoutALandingTimeNothingIsPinnedOrDropped() {
        val trip = ItineraryFixtures.trip.copy(fare = ItineraryFixtures.trip.fare!!.copy(arrival = null))
        val plan = parse(days(listOf(stop("early_morning", "Sunrise hike"))), ItineraryFixtures.facts(days = 1, trip = trip))
        assertEquals(listOf("Sunrise hike"), plan.days[0].stops.map { it.title })
    }

    @Test
    fun aOneWayTripHasNoTripHome() {
        val facts = PlanFacts.of(SavedTripFixtures.oneWay, null, null, emptyList(), 3, "en")
        val plan = parse(days(listOf(), listOf(), listOf()), facts)
        assertEquals(listOf(StopKind.ARRIVAL), plan.days.flatMap { it.stops }.map { it.kind })
    }

    @Test
    fun theStopsAreChecked() {
        val long = "A".repeat(ItineraryConfig.MAX_TITLE + 10)
        val stops =
            listOf(
                stop("noon", "An unknown time"),
                stop("evening", "   "),
                stop("evening", "  Two\\n lines  ", note = "  "),
                stop("evening", long, note = "B".repeat(ItineraryConfig.MAX_NOTE + 1)),
                stop("night", "Nowhere", place = "p99"),
            )
        val plan = parse(days(listOf(), stops), ItineraryFixtures.facts(days = 2))
        val day2 = plan.days[1].stops
        assertEquals(3, day2.size)
        assertEquals("Two lines", day2[0].title)
        assertNull(day2[0].note)
        assertEquals(ItineraryConfig.MAX_TITLE, day2[1].title.length)
        assertTrue(day2[1].title.endsWith("…"))
        assertEquals(ItineraryConfig.MAX_NOTE, day2[1].note!!.length)
        assertNull(day2[2].place)
    }

    @Test
    fun cuttingKeepsWholeCharacters() {
        // Each 🌮 is two UTF-16 units; the cut counts code points and never splits one.
        val cut = ItineraryParser.clean("🌮".repeat(10), 4)
        assertEquals("🌮🌮🌮…", cut)
        assertEquals("short", ItineraryParser.clean(" short ", 4 + 1))
    }

    @Test
    fun anAnswerThatIsNotAPlan() {
        assertThrows(IllegalArgumentException::class.java) { parse("Here is your plan!") }
        assertThrows(IllegalArgumentException::class.java) { parse("""{"plan":[]}""") }
        assertThrows(IllegalArgumentException::class.java) { parse("[]") }
    }
}

class LivePlanTest {
    @Test
    fun theFactsTheAppSent() {
        val variables = LiveSeaFixtures.facts.variables()
        assertEquals("Seattle, United States", variables["destination"])
        assertEquals("2027-01-21", variables["start_date"])
        assertEquals("2027-01-26", variables["end_date"])
        assertEquals("6", variables["days"])
        assertEquals("2", variables["travellers"])
        assertEquals("19:55", variables["arrival_time"])
        assertTrue(variables.getValue("last_day_note").startsWith("Day 6 (2027-01-26)"))
        assertEquals(12, LiveSeaFixtures.facts.placeIds.size)
    }

    @Test
    fun claudeSonnetFivePointFivesPlan() {
        val result = ItineraryFixtures.stream("stream_live_sea.txt").result()
        assertEquals("claude-sonnet-5-5", result.model)
        assertNull(result.fallbackModel)
        assertEquals("end_turn", result.stopReason)
        assertEquals(2223, result.inputTokens)
        assertEquals(849, result.outputTokens)
        assertNull(PlanFailures.ofStream(result))
        val plan = ItineraryParser.parse(result.text, LiveSeaFixtures.facts, result.servedBy!!, 3, nowEpochMs = 0)
        // plan_ready days=6 stops=21: the AI's 19 and the two flights.
        assertEquals((21..26).map { LocalDate.of(2027, 1, it) }, plan.days.map { it.date })
        assertEquals(21, plan.stopCount)
        assertEquals(listOf(3, 4, 3, 4, 4, 3), plan.days.map { it.stops.size })
        // Day 1 starts with the landing at 19:55, in the evening.
        val day1 = plan.days[0].stops
        assertEquals(StopKind.ARRIVAL, day1[0].kind)
        assertEquals(TimeOfDay.EVENING, day1[0].timeOfDay)
        assertEquals(FlightFacts(LocalTime.of(19, 55), "SEA", "Tijuana", listOf("Aeromexico")), day1[0].flight)
        assertEquals(listOf("Light rail into the city", "Check in and easy dinner nearby"), day1.drop(1).map { it.title })
        // The trip home closes Day 6.
        assertEquals(StopKind.DEPARTURE, plan.days[5].stops.last().kind)
        // Six of the twelve places, each kept as a snapshot.
        val used = plan.days.flatMap { it.stops }.mapNotNull { it.place?.title }
        assertEquals(
            listOf("Waterfront Park", "Space Needle", "Pacific Science Center", "National Nordic Museum", "The Museum of Flight", "iFLY Indoor Skydiving - Seattle"),
            used,
        )
        plan.days.flatMap { it.stops }.forEach { stop ->
            assertTrue(stop.title, stop.title.length <= ItineraryConfig.MAX_TITLE)
            stop.note?.let { assertTrue(it, it.length <= ItineraryConfig.MAX_NOTE) }
        }
    }
}
