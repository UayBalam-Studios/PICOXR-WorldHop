package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.itinerary.ItineraryParser
import com.uaybalam.worldhop.core.itinerary.Meal
import com.uaybalam.worldhop.core.itinerary.PlanFacts
import com.uaybalam.worldhop.core.itinerary.StopKind
import com.uaybalam.worldhop.core.itinerary.TimeOfDay
import com.uaybalam.worldhop.core.itinerary.TimeOfDay.AFTERNOON
import com.uaybalam.worldhop.core.itinerary.TimeOfDay.EARLY_MORNING
import com.uaybalam.worldhop.core.itinerary.TimeOfDay.EVENING
import com.uaybalam.worldhop.core.itinerary.TimeOfDay.LATE_MORNING
import com.uaybalam.worldhop.core.itinerary.TimeOfDay.MIDDAY
import com.uaybalam.worldhop.core.itinerary.TimeOfDay.MORNING
import com.uaybalam.worldhop.core.itinerary.TimeOfDay.NIGHT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.Month

class GuidePlannerTest {
    private val july3 = LocalDate.of(2027, 7, 3)

    private fun sight(title: String, slot: TimeOfDay, area: String, months: Set<Month>? = null, trip: Boolean = false) =
        Idea(title, null, slot, null, months, area = area, dayTrip = trip)

    private fun pick(title: String, meal: Meal, area: String? = null, months: Set<Month>? = null) =
        Idea(title, null, meal.slot, null, months, area = area, meal = meal)

    /** Four morning and four afternoon sights in three areas, two evening ones, a day trip to the Abbey, and meal picks. */
    private val place =
        listOf(
            sight("M1", MORNING, OLD), sight("M2", MORNING, HARBOR), sight("M3", LATE_MORNING, OLD), sight("M4", EARLY_MORNING, HILLS),
            sight("A1", AFTERNOON, OLD), sight("A2", AFTERNOON, HARBOR), sight("A3", MIDDAY, HILLS), sight("A4", AFTERNOON, OLD),
            sight("E1", EVENING, HARBOR), sight("E2", NIGHT, HILLS),
            sight("T1", LATE_MORNING, ABBEY, trip = true),
            pick("B0", Meal.BREAKFAST), pick("B1", Meal.BREAKFAST), pick("B2", Meal.BREAKFAST), pick("B3", Meal.BREAKFAST, OLD),
            pick("L0", Meal.LUNCH), pick("L1", Meal.LUNCH), pick("L2", Meal.LUNCH), pick("L3", Meal.LUNCH, OLD), pick("L4", Meal.LUNCH, HARBOR),
            pick("D0", Meal.DINNER), pick("D1", Meal.DINNER), pick("D2", Meal.DINNER), pick("D3", Meal.DINNER, HARBOR), pick("D4", Meal.DINNER, HILLS),
        )

    private fun plan(
        days: Int,
        departureDay: Int? = days,
        landing: TimeOfDay? = null,
        seed: Int = 0,
        ideas: List<Idea> = place,
        start: LocalDate = july3,
    ) = GuidePlanner.days(CITY, ideas, start, days, departureDay, landing, seed)

    /** A day as what each stop is: a meal's code, check-in, check-out, a free day, or a sight. */
    private fun shape(day: List<GuidePlanner.Stop>): List<String> =
        day.map { stop ->
            when {
                stop.meal != null -> stop.meal!!.code
                stop.title == GuidePlanner.CHECK_IN -> "check_in"
                stop.title == GuidePlanner.CHECK_OUT -> "check_out"
                stop.title.startsWith("Free day") -> "free"
                else -> "sight"
            }
        }

    private fun titles(day: List<GuidePlanner.Stop>) = day.map { it.title }

    @Test
    fun aWeekendHasCheckInMealsAroundTwoSightsADayTripAndCheckOut() {
        val days = plan(5)
        // Day 1, no flight: from the afternoon, check-in, a sight then, the sunset spot and dinner near it.
        assertEquals(listOf("check_in", "sight", "sight", "dinner"), shape(days[0]))
        assertEquals(listOf(GuidePlanner.CHECK_IN, "A1", "E1", "D3"), titles(days[0]))
        // A full day: breakfast, a morning sight, lunch, an afternoon sight in the same area, dinner; meals from that area.
        assertEquals(listOf("breakfast", "sight", "lunch", "sight", "dinner"), shape(days[1]))
        assertEquals(listOf("B3", "M1", "L3", "A4", "D0"), titles(days[1]))
        // Three full days give one day trip, in the middle: lunch in its town, breakfast and dinner in the city.
        assertEquals(listOf("breakfast", "sight", "lunch", "dinner"), shape(days[2]))
        assertEquals(listOf("B0", "T1", GuidePlanner.LUNCH_IN.format(ABBEY), "D1"), titles(days[2]))
        assertEquals(listOf("B1", "M2", "L4", "A2", "D2"), titles(days[3]))
        // The trip home: breakfast, a morning sight, check-out (the parser adds the flight home after it).
        assertEquals(listOf("breakfast", "sight", "check_out"), shape(days[4]))
        assertEquals(listOf("B2", "M3", GuidePlanner.CHECK_OUT), titles(days[4]))
        for (day in days) assertEquals(day.map { it.slot }.sorted(), day.map { it.slot })
    }

    @Test
    fun dayOneStartsAfterTheLanding() {
        val expected =
            mapOf(
                null to listOf("check_in", "sight", "sight", "dinner"),
                EARLY_MORNING to listOf("check_in", "lunch", "sight", "dinner"),
                MORNING to listOf("check_in", "lunch", "sight", "dinner"),
                LATE_MORNING to listOf("check_in", "lunch", "sight", "dinner"),
                MIDDAY to listOf("check_in", "lunch", "sight", "dinner"),
                AFTERNOON to listOf("check_in", "sight", "sight", "dinner"),
                EVENING to listOf("check_in", "sight", "dinner"),
                NIGHT to listOf("check_in"),
            )
        for ((landing, shape) in expected) {
            val day = plan(5, landing = landing)[0]
            assertEquals("landing $landing", shape, shape(day))
            val from = landing ?: AFTERNOON
            assertTrue("landing $landing: $day", day.all { it.slot >= from })
            assertEquals(from, day.first().slot)
        }
    }

    @Test
    fun aSameDayTripAndAOneWayTrip() {
        // Back the same day: an afternoon sight, and lunch too when the flight lands in the morning; no check-in or out.
        assertEquals(listOf("sight"), shape(plan(1, departureDay = 1).single()))
        assertEquals(listOf("lunch", "sight"), shape(plan(1, departureDay = 1, landing = MORNING).single()))
        // One way: no trip home, so no check-out, and the last day is a full one.
        val oneWay = plan(4, departureDay = null)
        assertTrue(oneWay.flatten().none { it.title == GuidePlanner.CHECK_OUT })
        assertEquals(listOf("breakfast", "sight", "lunch", "sight", "dinner"), shape(oneWay.last()))
    }

    @Test
    fun theParserKeepsEveryStopThePlannerWrites() {
        for (days in 1..ItineraryConfig.MAX_PLAN_DAYS) {
            for (departure in listOf(null, 1, 2, days).distinct().filter { it == null || it <= days }) {
                for (landing in listOf<TimeOfDay?>(null) + TimeOfDay.entries) {
                    for (seed in 0..2) {
                        val planned = plan(days, departure, landing, seed)
                        val parsed = ItineraryParser.parse(GuidePlanner.json(planned), facts(days, departure, landing), FinderConfig_MODEL, null, 1)
                        val label = "days $days, home $departure, landing $landing, seed $seed"
                        planned.forEachIndexed { index, stops ->
                            val kept = parsed.days[index].stops
                            assertTrue("$label, day ${index + 1}: ${kept.size}", kept.size <= ItineraryConfig.MAX_STOPS_PER_DAY)
                            assertEquals(
                                "$label, day ${index + 1}",
                                stops.map { Triple(it.title, it.slot, it.meal) },
                                kept.filter { !it.pinned }.map { Triple(it.title, it.timeOfDay, it.meal) },
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun aMealComesFromTheDaysAreaThenFromAnywhereThenAPlainLine() {
        // Sights all in the Old Town; one Old Town lunch and three that work anywhere, for five full days.
        val oldTown =
            (1..5).map { sight("M$it", MORNING, OLD) } + (1..5).map { sight("A$it", AFTERNOON, OLD) } + sight("E1", EVENING, OLD) +
                listOf(pick("L-old", Meal.LUNCH, OLD), pick("L0", Meal.LUNCH), pick("L1", Meal.LUNCH), pick("L2", Meal.LUNCH))
        val days = plan(7, ideas = oldTown)
        val lunches = days.flatten().filter { it.meal == Meal.LUNCH }.map { it.title }
        assertEquals(listOf("L-old", "L0", "L1", "L2", GuidePlanner.LUNCH_IN.format(OLD)), lunches)
        // Breakfast's plain line never names an area; dinner's names the area, or the city with none.
        assertTrue(days.flatten().filter { it.meal == Meal.BREAKFAST }.all { it.title == GuidePlanner.BREAKFAST_ANYWHERE })
        assertEquals(GuidePlanner.DINNER_IN.format(OLD), days[1].last().title)
    }

    @Test
    fun theSecondSightPrefersTheFirstOnesAreaButASeasonalOneWins() {
        // Landing at night, Day 1 is just check-in, so Day 2 has the first pick of the afternoon sights.
        val ideas =
            listOf(sight("M1", MORNING, OLD), sight("M2", MORNING, OLD), sight("A-harbor", AFTERNOON, HARBOR), sight("A-old", AFTERNOON, OLD))
        val sights = { list: List<Idea> -> plan(3, landing = NIGHT, ideas = list)[1].filter { it.meal == null }.map { it.title } }
        assertEquals(listOf("M1", "A-old"), sights(ideas))
        assertEquals(listOf("M1", "A-bloom"), sights(ideas + sight("A-bloom", AFTERNOON, HARBOR, months = setOf(Month.JULY))))
    }

    @Test
    fun dayTripsNeedTwoFullDaysAndSpreadOverLongerTrips() {
        val trips = place + sight("T2", MORNING, HILLS, trip = true)
        // One full day: no day trip.
        assertTrue(plan(3, ideas = trips).flatten().none { it.title.startsWith("T") })
        // Two full days (a long weekend): one, on the second.
        assertEquals(listOf(2), dayTripDays(plan(4, ideas = trips)))
        // Six full days: two, spread out (Days 4 and 6); never on Day 1 or the trip home.
        assertEquals(listOf(3, 5), dayTripDays(plan(8, ideas = trips)))
        // Out of season, a day trip stays home.
        val summer = place.filter { !it.dayTrip } + sight("T-summer", LATE_MORNING, ABBEY, months = setOf(Month.JULY), trip = true)
        assertEquals(listOf(2), dayTripDays(plan(4, ideas = summer)))
        assertEquals(emptyList<Int>(), dayTripDays(plan(4, ideas = summer, start = LocalDate.of(2027, 1, 8))))
    }

    /** The 0-based days whose sight is a day trip. */
    private fun dayTripDays(days: List<List<GuidePlanner.Stop>>): List<Int> = days.indices.filter { i -> days[i].any { it.title.startsWith("T") } }

    @Test
    fun anEveningSightFillsInOnlyWhereSightsRunOut() {
        // A week with this place: full days keep a morning and an afternoon sight while they last.
        val week = plan(8)
        val sights = week.map { day -> day.filter { it.meal == null && it.title !in setOf(GuidePlanner.CHECK_IN, GuidePlanner.CHECK_OUT) }.map { it.title } }
        val fullDays = (1..6).filter { i -> week[i].none { it.title.startsWith("T") } }
        for (i in fullDays) assertTrue("day ${i + 1}: ${sights[i]}", sights[i].size <= 2)
        val evenings = setOf("E1", "E2")
        // An evening sight on a full day only shares it with at most one other sight.
        for (i in fullDays) {
            if (sights[i].any { it in evenings }) assertTrue("day ${i + 1}: ${sights[i]}", sights[i].size <= 2)
        }
        // Every sight and pick is used at most once.
        val used = week.flatten().map { it.title }.filter { !it.startsWith("A ") && it != GuidePlanner.CHECK_IN && it != GuidePlanner.CHECK_OUT }
        assertEquals(used.toSet().size, used.size)
    }

    @Test
    fun aSeasonalPickOnlyInItsMonths() {
        val hanami = pick("Hanami bento", Meal.LUNCH, area = OLD, months = setOf(Month.APRIL))
        assertTrue(plan(5, ideas = place + hanami).flatten().none { it.title == "Hanami bento" })
        // In season it comes before the Old Town's other lunch.
        val april = plan(5, ideas = place + hanami, start = LocalDate.of(2027, 4, 3))
        assertEquals("Hanami bento", april[1].single { it.meal == Meal.LUNCH }.title)
    }

    @Test
    fun anotherSeedRearrangesTheDaysAndTheSameSeedRepeats() {
        val first = plan(6).map(::titles)
        assertNotEquals(first, plan(6, seed = 1).map(::titles))
        assertEquals(first, plan(6).map(::titles))
    }

    @Test
    fun twoWeeksRunOutOfPicksAndKeepTheLimit() {
        val days = plan(15)
        assertTrue(days.flatten().any { it.title == GuidePlanner.BREAKFAST_ANYWHERE })
        assertTrue(days.flatten().any { it.title.startsWith("Free day") })
        for (day in days) assertTrue(day.size <= ItineraryConfig.MAX_STOPS_PER_DAY)
        // Every full day still has its three meals.
        for (i in 1 until 14) assertEquals("day ${i + 1}", 3, days[i].count { it.meal != null })
    }

    @Test
    fun theJsonCarriesTheMeals() {
        val planned = plan(4, landing = MORNING)
        val parsed = ItineraryParser.parse(GuidePlanner.json(planned), facts(4, 4, MORNING), FinderConfig_MODEL, null, 1)
        assertEquals(StopKind.ARRIVAL, parsed.days[0].stops.first().kind)
        assertEquals(GuidePlanner.CHECK_IN, parsed.days[0].stops[1].title)
        assertEquals(listOf(Meal.BREAKFAST, null, Meal.LUNCH, null, Meal.DINNER), parsed.days[1].stops.map { it.meal })
        assertEquals(StopKind.DEPARTURE, parsed.days.last().stops.last().kind)
        assertEquals(Meal.LUNCH, parsed.days[1].stops[2].shownMeal)
    }

    @Test
    fun aTranslatedPlaceGivesTheSamePlanInItsOwnWords() {
        // D59: titles, notes and area labels in Chinese, the keys and areas in English, and the planner's own lines.
        val labels = mapOf(OLD to "老城", HARBOR to "港口", HILLS to "山丘", ABBEY to "修道院")
        val translated = place.map { it.copy(title = "「${it.title}」", key = it.title, areaLabel = it.area?.let(labels::getValue)) }
        val lines =
            GuideLines(
                freeDay = "在%s自由漫步",
                checkIn = "入住，稍作休整",
                checkOut = "退房",
                checkOutNote = "可请酒店寄存行李",
                breakfastAnywhere = "住处附近的咖啡馆",
                lunchIn = "在%s随便吃点",
                lunchAnywhere = "附近随便吃点",
                dinnerIn = "在%s找家馆子",
            )
        val titles = place.map { it.title }.toSet()
        fun expected(stop: GuidePlanner.Stop): Pair<String, String?> {
            val en = GuideLines.EN
            val title =
                when {
                    stop.title in titles -> "「${stop.title}」"
                    stop.title == en.checkIn -> lines.checkIn
                    stop.title == en.checkOut -> lines.checkOut
                    stop.title == en.breakfastAnywhere -> lines.breakfastAnywhere
                    stop.title == en.lunchAnywhere -> lines.lunchAnywhere
                    stop.title == en.freeDay.format(CITY) -> lines.freeDay.format("里斯本")
                    stop.title == en.dinnerIn.format(CITY) -> lines.dinnerIn.format("里斯本")
                    else ->
                        labels.entries.firstNotNullOfOrNull { (area, label) ->
                            when (stop.title) {
                                en.lunchIn.format(area) -> lines.lunchIn.format(label)
                                en.dinnerIn.format(area) -> lines.dinnerIn.format(label)
                                else -> null
                            }
                        } ?: error("unexpected ${stop.title}")
                }
            return title to stop.note?.let { if (it == en.checkOutNote) lines.checkOutNote else it }
        }
        for (days in 1..9) {
            for (landing in listOf<TimeOfDay?>(null) + TimeOfDay.entries) {
                for (seed in 0..2) {
                    val english = plan(days, landing = landing, seed = seed)
                    val chinese = GuidePlanner.days("里斯本", translated, july3, days, days, landing, seed, lines)
                    val label = "$days days, landing $landing, seed $seed"
                    assertEquals(label, english.map { day -> day.map { it.slot to it.meal } }, chinese.map { day -> day.map { it.slot to it.meal } })
                    assertEquals(label, english.map { day -> day.map(::expected) }, chinese.map { day -> day.map { it.title to it.note } })
                }
            }
        }
    }

    private fun facts(days: Int, departure: Int?, landing: TimeOfDay?) =
        PlanFacts(
            tripId = "plan",
            destination = CITY,
            country = "Portugal",
            airport = "LIS",
            airportName = null,
            airportLocation = null,
            fromCity = "Tijuana",
            airlines = emptyList(),
            start = july3,
            days = days,
            returnDate = departure?.let { july3.plusDays(it - 1L) },
            travellers = 1,
            arrival = landing?.let { july3.atTime(LocalTime.of(it.fromHour, 0)) },
            language = "en",
            places = emptyList(),
        )

    private companion object {
        const val CITY = "Lisbon"
        const val OLD = "Old Town"
        const val HARBOR = "Harbor"
        const val HILLS = "Hills"
        const val ABBEY = "Abbey"
        const val FinderConfig_MODEL = "chupi-guide"
    }
}
