package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.itinerary.ItineraryParser
import com.uaybalam.globehop.core.itinerary.PlanFacts
import com.uaybalam.globehop.core.itinerary.StopKind
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import com.uaybalam.globehop.core.finder.GuidePlanner.Part
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.Month

class GuidePlannerTest {
    private val march27 = LocalDate.of(2027, 3, 27)

    private fun idea(title: String, slot: TimeOfDay, months: Set<Month>? = null) = Idea(title, null, slot, null, months)

    /** Five ideas for each part of the day, and a seasonal afternoon in spring. */
    private val ideas =
        (1..5).map { idea("Morning $it", TimeOfDay.MORNING) } +
            (1..5).map { idea("Afternoon $it", TimeOfDay.AFTERNOON) } +
            (1..5).map { idea("Evening $it", TimeOfDay.EVENING) } +
            idea("Cherry blossoms", TimeOfDay.MIDDAY, setOf(Month.MARCH, Month.APRIL))

    private fun titles(days: List<List<GuidePlanner.Stop>>) = days.map { day -> day.map { it.title } }

    @Test
    fun dayOneStartsInTheAfternoonFullDaysHaveThreePartsAndTheLastDayAMorning() {
        val days = GuidePlanner.days("Tokyo", ideas, march27, days = 5, departureDay = 5, seed = 0)
        assertEquals(5, days.size)
        assertEquals(listOf(Part.AFTERNOON, Part.EVENING), days[0].map { Part.of(it.slot) })
        for (day in days.subList(1, 4)) assertEquals(Part.entries, day.map { Part.of(it.slot) })
        assertEquals(listOf(Part.MORNING), days[4].map { Part.of(it.slot) })
        // The trip's seasonal idea comes first in its part; every idea is used once.
        assertEquals("Cherry blossoms", days[0][0].title)
        val used = days.flatten().map { it.title }
        assertEquals(used.toSet().size, used.size)
    }

    @Test
    fun aSeasonalIdeaStaysOutOfOtherMonths() {
        val july = GuidePlanner.days("Tokyo", ideas, LocalDate.of(2027, 7, 3), days = 4, departureDay = 4, seed = 0)
        assertTrue(july.flatten().none { it.title == "Cherry blossoms" })
    }

    @Test
    fun anotherSeedRearrangesTheDays() {
        val first = titles(GuidePlanner.days("Tokyo", ideas, march27, days = 4, departureDay = 4, seed = 0))
        val again = titles(GuidePlanner.days("Tokyo", ideas, march27, days = 4, departureDay = 4, seed = 1))
        assertNotEquals(first, again)
        assertEquals(first, titles(GuidePlanner.days("Tokyo", ideas, march27, days = 4, departureDay = 4, seed = 5)))
    }

    @Test
    fun whenTheIdeasRunOutADayIsFree() {
        // The trip home's morning and Day 1 choose first; the day left with nothing is free, the trip home's never.
        val few = listOf(idea("Morning", TimeOfDay.MORNING), idea("Afternoon", TimeOfDay.AFTERNOON), idea("Evening", TimeOfDay.NIGHT))
        val days = GuidePlanner.days("Tokyo", few, march27, days = 4, departureDay = 4, seed = 0)
        assertEquals(listOf(listOf("Afternoon"), listOf("Evening"), listOf("Free day to explore Tokyo"), listOf("Morning")), titles(days))
        val home = GuidePlanner.days("Tokyo", listOf(idea("Afternoon", TimeOfDay.AFTERNOON)), march27, days = 3, departureDay = 3, seed = 0)
        assertEquals(listOf(listOf("Afternoon"), listOf("Free day to explore Tokyo"), emptyList()), titles(home))
    }

    @Test
    fun aWeekSpreadsTooFewIdeasSoEveryDayGetsOneBeforeAnyGetsTwo() {
        // Lisbon's year-round ideas: six mornings, four afternoons and three evenings for a week that wants seven of each.
        val lisbon =
            (1..6).map { idea("Morning $it", TimeOfDay.MORNING) } +
                (1..4).map { idea("Afternoon $it", TimeOfDay.AFTERNOON) } +
                (1..3).map { idea("Evening $it", TimeOfDay.EVENING) }
        val week = GuidePlanner.days("Lisbon", lisbon, march27, days = 8, departureDay = 8, seed = 0)
        assertEquals(listOf(2, 2, 2, 2, 2, 1, 1, 1), week.map { it.size })
        assertEquals(listOf(Part.MORNING), week.last().map { Part.of(it.slot) })
        assertEquals(13, week.flatten().map { it.title }.toSet().size)
        for (day in week) assertEquals(day.map { it.slot }.sorted(), day.map { it.slot })
        // Two weeks: an idea a day, and the two days left over are free.
        val twoWeeks = GuidePlanner.days("Lisbon", lisbon, march27, days = 15, departureDay = 15, seed = 0)
        assertTrue(twoWeeks.all { it.size == 1 })
        assertEquals(2, twoWeeks.count { day -> day.single().title == "Free day to explore Lisbon" })
        // A part's ideas go to its days in order.
        assertEquals((1..6).map { "Morning $it" }, week.flatten().map { it.title }.filter { it.startsWith("Morning") })
    }

    @Test
    fun theJsonParsesIntoAPlanWithTheTripHomePinnedAndNoLanding() {
        val days = GuidePlanner.days("Tokyo", ideas, march27, days = 8, departureDay = 8, seed = 0)
        val facts =
            PlanFacts(
                tripId = "plan",
                destination = "Tokyo",
                country = "Japan",
                airport = "HND",
                airportName = null,
                airportLocation = null,
                fromCity = "Tijuana",
                airlines = emptyList(),
                start = march27,
                days = 8,
                returnDate = LocalDate.of(2027, 4, 3),
                travellers = 1,
                arrival = null,
                language = "en",
                places = emptyList(),
            )
        val plan = ItineraryParser.parse(GuidePlanner.json(days), facts, "chupi-guide", null, nowEpochMs = 1)
        assertEquals(8, plan.days.size)
        assertEquals(LocalDate.of(2027, 4, 3), plan.days.last().date)
        assertTrue(plan.days.flatMap { it.stops }.none { it.kind == StopKind.ARRIVAL })
        assertEquals(StopKind.DEPARTURE, plan.days.last().stops.last().kind)
        assertEquals(days.flatten().map { it.title }, plan.days.flatMap { day -> day.stops.filter { !it.pinned }.map { it.title } })
    }
}
