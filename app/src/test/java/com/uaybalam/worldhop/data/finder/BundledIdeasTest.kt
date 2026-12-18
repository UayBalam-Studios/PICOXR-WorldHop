package com.uaybalam.worldhop.data.finder

import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.finder.GuideCodec
import com.uaybalam.worldhop.core.finder.GuideFile
import com.uaybalam.worldhop.core.finder.GuidePlanner
import com.uaybalam.worldhop.core.finder.IdeasCodec
import com.uaybalam.worldhop.core.finder.IdeasFile
import com.uaybalam.worldhop.core.itinerary.ItineraryParser
import com.uaybalam.worldhop.core.itinerary.Meal
import com.uaybalam.worldhop.core.itinerary.PlanFacts
import com.uaybalam.worldhop.core.itinerary.TimeOfDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
import java.time.LocalTime

/**
 * Chupi's ideas as the app ships them (D57, D58) follow IdeasCodec's rules against the guide, every guide place has
 * them, and plans made from them offline fill their days: a long weekend anywhere, in any season, has two sights (or a
 * day trip) each full day and real picks for its meals; a week has a sight every day; and the parser keeps every stop
 * the planner writes, whenever the flight lands. tools/finder_ideas/build_ideas.py checks the same content rules.
 */
class BundledIdeasTest {
    private val guide by lazy {
        val file = GuideCodec.decode(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.FILE}").readText())
        assertTrue(file.toString(), file is GuideFile.Ok)
        (file as GuideFile.Ok).guide
    }

    private val ideas by lazy {
        val file = IdeasCodec.decode(File("src/main/assets/${FinderConfig.DIR}/${FinderConfig.IDEAS_FILE}").readText(), guide)
        assertTrue(file.toString(), file is IdeasFile.Ok)
        (file as IdeasFile.Ok).ideas
    }

    /** Friday to Monday in each season: the finder's long weekend. */
    private val weekends = listOf(LocalDate.of(2027, 1, 8), LocalDate.of(2027, 4, 9), LocalDate.of(2027, 7, 9), LocalDate.of(2027, 10, 8))

    private fun isSight(stop: GuidePlanner.Stop) = stop.meal == null && stop.title != GuidePlanner.CHECK_IN && stop.title != GuidePlanner.CHECK_OUT

    private fun isPlainLine(stop: GuidePlanner.Stop) =
        stop.title == GuidePlanner.BREAKFAST_ANYWHERE || stop.title == GuidePlanner.LUNCH_ANYWHERE ||
            stop.title.startsWith(GuidePlanner.LUNCH_IN.substringBefore("%s")) || stop.title.startsWith(GuidePlanner.DINNER_IN.substringBefore("%s"))

    @Test
    fun everyGuidePlaceHasIdeasInTheGuidesOrder() {
        assertEquals(guide.places.map { it.id }, ideas.keys.toList())
    }

    @Test
    fun everyPlaceHasEnoughSightsForEachPartOfTheDayAndNoMealTitleNamesItsMeal() {
        val mealWords = Regex("\\b(breakfast|brunch|lunch|dinner|supper)\\b", RegexOption.IGNORE_CASE)
        for ((id, items) in ideas) {
            val steady = items.filter { it.meal == null && it.months == null && !it.dayTrip }
            val part = { slots: ClosedRange<TimeOfDay> -> steady.count { it.slot in slots } }
            assertTrue(id, part(TimeOfDay.EARLY_MORNING..TimeOfDay.LATE_MORNING) >= FinderConfig.MIN_MORNING_SIGHTS)
            assertTrue(id, part(TimeOfDay.MIDDAY..TimeOfDay.AFTERNOON) >= FinderConfig.MIN_AFTERNOON_SIGHTS)
            assertTrue(id, steady.count { it.slot == TimeOfDay.AFTERNOON } >= FinderConfig.MIN_AT_AFTERNOON)
            assertTrue(id, part(TimeOfDay.EVENING..TimeOfDay.NIGHT) >= FinderConfig.MIN_EVENING_SIGHTS)
            for (pick in items.filter { it.meal != null }) assertTrue("$id: ${pick.title}", !mealWords.containsMatchIn(pick.title))
        }
    }

    @Test
    fun aLongWeekendAnywhereHasTwoSightsAFullDayAndRealPicks() {
        for (place in guide.places) {
            for (start in weekends) {
                val days = GuidePlanner.days(place.name, ideas.getValue(place.id), start, days = 4, departureDay = 4, landing = null, seed = 0)
                val label = "${place.id} from $start: ${days.map { day -> day.map { it.title } }}"
                // Day 1: check-in, a sight, dinner.
                assertEquals(label, GuidePlanner.CHECK_IN, days[0].first().title)
                assertTrue(label, days[0].any(::isSight) && days[0].any { it.meal == Meal.DINNER })
                // The two full days: two sights each, or a day trip.
                for (day in days.subList(1, 3)) {
                    val sights = day.filter(::isSight)
                    val trip = sights.singleOrNull()?.let { s -> ideas.getValue(place.id).any { it.dayTrip && it.title == s.title } } == true
                    assertTrue(label, sights.size == 2 || trip)
                    // Picks for every meal; only a day trip's lunch may be a plain line in its town.
                    assertTrue(label, day.filter(::isPlainLine).all { trip && it.meal == Meal.LUNCH })
                    assertEquals(label, 3, day.count { it.meal != null })
                }
                // The trip home: breakfast and a sight (a sunrise one before breakfast), then check-out.
                assertEquals(label, 1, days[3].count { it.meal == Meal.BREAKFAST })
                assertEquals(label, 1, days[3].count(::isSight))
                assertEquals(label, GuidePlanner.CHECK_OUT, days[3].last().title)
                assertTrue(label, days.flatten().filter { it.meal == Meal.BREAKFAST }.none(::isPlainLine))
            }
        }
    }

    @Test
    fun aWeekAnywhereHasASightEveryDayAndThreeMealsEachFullDay() {
        for (place in guide.places) {
            for (start in weekends.map { it.plusDays(1) }) {
                val days = GuidePlanner.days(place.name, ideas.getValue(place.id), start, days = 8, departureDay = 8, landing = null, seed = 0)
                val label = "${place.id} from $start: ${days.map { day -> day.map { it.title } }}"
                for (day in days.subList(0, 7)) {
                    assertTrue(label, day.any { isSight(it) && !it.title.startsWith(GuidePlanner.FREE_DAY.substringBefore("%s")) })
                }
                for (day in days.subList(1, 7)) assertEquals(label, 3, day.count { it.meal != null })
                for (day in days) assertTrue(label, day.size <= ItineraryConfig.MAX_STOPS_PER_DAY)
            }
        }
    }

    @Test
    fun theParserKeepsEveryStopWheneverTheFlightLands() {
        val start = LocalDate.of(2027, 5, 1)
        for (place in guide.places) {
            for (landing in listOf<TimeOfDay?>(null) + TimeOfDay.entries) {
                val planned = GuidePlanner.days(place.name, ideas.getValue(place.id), start, days = 8, departureDay = 8, landing = landing, seed = 0)
                val facts = facts(place.name, place.iata, start, 8, landing)
                val parsed = ItineraryParser.parse(GuidePlanner.json(planned), facts, FinderConfig.GUIDE_MODEL, null, 1)
                planned.forEachIndexed { index, stops ->
                    assertEquals(
                        "${place.id}, landing $landing, day ${index + 1}",
                        stops.map { Triple(it.title, it.slot, it.meal) },
                        parsed.days[index].stops.filter { !it.pinned }.map { Triple(it.title, it.timeOfDay, it.meal) },
                    )
                }
            }
        }
    }

    private fun facts(city: String, iata: String, start: LocalDate, days: Int, landing: TimeOfDay?) =
        PlanFacts(
            tripId = "plan",
            destination = city,
            country = null,
            airport = iata,
            airportName = null,
            airportLocation = null,
            fromCity = "Tijuana",
            airlines = emptyList(),
            start = start,
            days = days,
            returnDate = start.plusDays(days - 1L),
            travellers = 1,
            arrival = landing?.let { start.atTime(LocalTime.of(it.fromHour, 0)) },
            language = "en",
            places = emptyList(),
        )
}
