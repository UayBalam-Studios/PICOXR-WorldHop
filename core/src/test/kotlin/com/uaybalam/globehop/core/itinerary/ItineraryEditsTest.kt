package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.destination.DestinationFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/**
 * D39's edits on board 4b's SJD plan: Day 1 is the 9:50 landing, "Walk the old town" (afternoon) and "Dinner on the
 * plaza" (evening); Day 2 "Lunch at Flora Farms" (late morning) and "Art walk" (evening); Day 3 "See El Arco" (midday),
 * "Playa del Amor" (afternoon) and "Dinner by the marina" (evening); Day 4 "Swim at Playa Chileno" (morning) and
 * "Whale-watching tour" (afternoon); … Day 8 "Pack and check out" (morning) and the trip home.
 */
class ItineraryEditsTest {
    private val plan = ItineraryParser.parse(ItineraryFixtures.planText, ItineraryFixtures.facts(), "claude-opus-5-5", 3, nowEpochMs = 42)
    private val now = 1_800_000_000_000

    private fun titles(itinerary: Itinerary, day: Int) = itinerary.days[day].stops.map { it.title }

    private fun done(result: EditResult): EditResult.Done = result as? EditResult.Done ?: throw AssertionError(result.toString())

    private fun stop(time: TimeOfDay?, title: String = "x", kind: StopKind = StopKind.SUGGESTED) = ItineraryStop(kind, time, title)

    /** A one-day plan with [stops]. */
    private fun oneDay(vararg stops: ItineraryStop) =
        Itinerary("t", 1, "en", "m", null, listOf(ItineraryDay(1, LocalDate.of(2026, 12, 9), stops.toList())))

    private fun landing(hour: Int, minute: Int) = ItineraryStop.arrival(LocalTime.of(hour, minute), "SJD", "Tijuana", listOf("Volaris"))

    @Test
    fun theRangeStaysBetweenTheFlights() {
        // Day 1: after the landing, to the end; without its walk, one place fewer.
        assertEquals(1..3, ItineraryEdits.insertRange(plan.days[0]))
        assertEquals(1..2, ItineraryEdits.insertRange(plan.days[0], without = 1))
        // Day 2 has no flight; Day 8 ends with the trip home.
        assertEquals(0..2, ItineraryEdits.insertRange(plan.days[1]))
        assertEquals(0..1, ItineraryEdits.insertRange(plan.days[7]))
        assertEquals(0..0, ItineraryEdits.insertRange(oneDay().days[0]))
        assertEquals(0..0, ItineraryEdits.insertRange(oneDay(ItineraryStop.departure("SJD", "Tijuana")).days[0]))
        // A one-day trip: landing, then home.
        assertEquals(1..1, ItineraryEdits.insertRange(oneDay(landing(9, 50), ItineraryStop.departure("SJD", null)).days[0]))
    }

    @Test
    fun theTimeOfDayMovesOnlyAsFarAsItMust() {
        val midday = stop(TimeOfDay.MIDDAY)
        val evening = stop(TimeOfDay.EVENING)
        // Between its neighbours, a stop keeps its own.
        assertEquals(TimeOfDay.AFTERNOON, ItineraryEdits.slotBetween(TimeOfDay.AFTERNOON, midday, evening))
        // Below the stop before, it comes up to it; above the stop after, it comes down to it.
        assertEquals(TimeOfDay.MIDDAY, ItineraryEdits.slotBetween(TimeOfDay.MORNING, midday, evening))
        assertEquals(TimeOfDay.EVENING, ItineraryEdits.slotBetween(TimeOfDay.NIGHT, midday, evening))
        // Nothing before: from early morning; the trip home after, or nothing: until night.
        assertEquals(TimeOfDay.EARLY_MORNING, ItineraryEdits.slotBetween(TimeOfDay.EARLY_MORNING, null, evening))
        assertEquals(TimeOfDay.NIGHT, ItineraryEdits.slotBetween(TimeOfDay.NIGHT, midday, ItineraryStop.departure("SJD", null)))
        assertEquals(TimeOfDay.NIGHT, ItineraryEdits.slotBetween(TimeOfDay.NIGHT, midday, null))
        // Neighbours out of order (a file edited by hand): the one before wins.
        assertEquals(TimeOfDay.EVENING, ItineraryEdits.slotBetween(TimeOfDay.MORNING, evening, midday))
    }

    @Test
    fun boardFourBsMove() {
        // Whale-watching (Day 4, afternoon) to the top of Day 2, before the late-morning lunch: late morning.
        val result = done(ItineraryEdits.move(plan, StopRef(3, 1), toDay = 1, toIndex = 0, nowEpochMs = now))
        val moved = result.itinerary
        assertEquals(listOf("Whale-watching tour", "Lunch at Flora Farms", "Art walk"), titles(moved, 1))
        assertEquals(TimeOfDay.LATE_MORNING, moved.days[1].stops[0].timeOfDay)
        assertEquals(listOf("Swim at Playa Chileno"), titles(moved, 3))
        assertEquals(StopRef(1, 0), result.at)
        assertEquals(TimeOfDay.AFTERNOON, result.slotFrom)
        assertEquals(TimeOfDay.LATE_MORNING, result.stop.timeOfDay)
        // The place and the note travel with it; nothing else changes.
        assertEquals(plan.days[3].stops[1].copy(timeOfDay = TimeOfDay.LATE_MORNING), moved.days[1].stops[0])
        assertEquals(plan.stopCount, moved.stopCount)
        listOf(0, 2, 4, 5, 6, 7).forEach { assertSame(plan.days[it], moved.days[it]) }
        assertEquals(now, moved.editedAtEpochMs)
        assertNull(plan.editedAtEpochMs)
    }

    @Test
    fun movesWithinADay() {
        // Day 3's dinner (evening) to the top: midday, the slot of the stop now after it.
        val up = done(ItineraryEdits.move(plan, StopRef(2, 2), toDay = 2, toIndex = 0, nowEpochMs = now)).itinerary
        assertEquals(listOf("Dinner by the marina", "See El Arco", "Playa del Amor"), titles(up, 2))
        assertEquals(listOf(TimeOfDay.MIDDAY, TimeOfDay.MIDDAY, TimeOfDay.AFTERNOON), up.days[2].stops.map { it.timeOfDay })
        // El Arco (midday) to the end, after the dinner: evening.
        val down = done(ItineraryEdits.move(plan, StopRef(2, 0), toDay = 2, toIndex = 2, nowEpochMs = now)).itinerary
        assertEquals(listOf("Playa del Amor", "Dinner by the marina", "See El Arco"), titles(down, 2))
        assertEquals(TimeOfDay.EVENING, down.days[2].stops[2].timeOfDay)
        // Where it was: nothing to do.
        assertEquals(EditResult.Same, ItineraryEdits.move(plan, StopRef(2, 1), toDay = 2, toIndex = 1, nowEpochMs = now))
    }

    @Test
    fun aStopLandsAfterTheLanding() {
        // Day 5's breakfast (morning) right after the 9:50 landing (morning): it keeps morning, after the flight.
        val breakfast = done(ItineraryEdits.move(plan, StopRef(4, 0), toDay = 0, toIndex = 1, nowEpochMs = now)).itinerary
        assertEquals(listOf("", "Slow breakfast", "Walk the old town", "Dinner on the plaza"), titles(breakfast, 0))
        assertEquals(TimeOfDay.MORNING, breakfast.days[0].stops[1].timeOfDay)
        assertEquals(breakfast.days[0].stops, breakfast.days[0].stops.sortedWith(ItineraryStop.ORDER))
        // Day 3's dinner (evening) between the landing and the walk (afternoon): afternoon.
        val dinner = done(ItineraryEdits.move(plan, StopRef(2, 2), toDay = 0, toIndex = 1, nowEpochMs = now)).itinerary
        assertEquals(TimeOfDay.AFTERNOON, dinner.days[0].stops[1].timeOfDay)
        // Last on Day 8 is just before the trip home, which stays last.
        val packed = done(ItineraryEdits.move(plan, StopRef(6, 2), toDay = 7, toIndex = 1, nowEpochMs = now)).itinerary
        assertEquals(listOf("Pack and check out", "Farewell dinner at Flora Farms", ""), titles(packed, 7))
        assertEquals(StopKind.DEPARTURE, packed.days[7].stops.last().kind)
    }

    @Test
    fun theFlightsStayPut() {
        assertEquals(EditResult.Refused(EditRefusal.BEFORE_LANDING), ItineraryEdits.move(plan, StopRef(1, 0), toDay = 0, toIndex = 0, nowEpochMs = now))
        assertEquals(EditResult.Refused(EditRefusal.AFTER_HOME), ItineraryEdits.move(plan, StopRef(1, 0), toDay = 7, toIndex = 2, nowEpochMs = now))
        assertEquals(EditResult.Refused(EditRefusal.PINNED), ItineraryEdits.move(plan, StopRef(0, 0), toDay = 1, toIndex = 0, nowEpochMs = now))
        assertEquals(EditResult.Refused(EditRefusal.PINNED), ItineraryEdits.move(plan, StopRef(7, 1), toDay = 6, toIndex = 0, nowEpochMs = now))
        assertEquals(EditResult.Refused(EditRefusal.PINNED), ItineraryEdits.remove(plan, StopRef(0, 0), now))
        assertEquals(EditResult.Refused(EditRefusal.PINNED), ItineraryEdits.remove(plan, StopRef(7, 1), now))
    }

    @Test
    fun badReferencesChangeNothing() {
        val none = EditResult.Refused(EditRefusal.NO_STOP)
        assertEquals(none, ItineraryEdits.move(plan, StopRef(20, 0), toDay = 1, toIndex = 0, nowEpochMs = now))
        assertEquals(none, ItineraryEdits.move(plan, StopRef(1, 9), toDay = 1, toIndex = 0, nowEpochMs = now))
        assertEquals(none, ItineraryEdits.move(plan, StopRef(1, 0), toDay = 20, toIndex = 0, nowEpochMs = now))
        assertEquals(none, ItineraryEdits.move(plan, StopRef(1, 0), toDay = 2, toIndex = -1, nowEpochMs = now))
        assertEquals(none, ItineraryEdits.move(plan, StopRef(1, 0), toDay = 2, toIndex = 4, nowEpochMs = now))
        assertEquals(none, ItineraryEdits.remove(plan, StopRef(1, 5), now))
        assertEquals(none, ItineraryEdits.add(plan, 8, NewStop.Text("Dinner"), now))
    }

    @Test
    fun aRemoval() {
        val result = done(ItineraryEdits.remove(plan, StopRef(1, 1), now))
        assertEquals(listOf("Lunch at Flora Farms"), titles(result.itinerary, 1))
        assertEquals("Art walk", result.stop.title)
        assertEquals(StopRef(1, 1), result.at)
        assertEquals(TimeOfDay.EVENING, result.slotFrom)
        assertEquals(19, result.itinerary.stopCount)
        assertEquals(now, result.itinerary.editedAtEpochMs)
    }

    @Test
    fun anAddedStopEndsTheDay() {
        // After the landing alone: the slot after it. SJD's 9:50 is morning, SEA's 19:55 evening, CUN's 6:50 early.
        fun added(day: Itinerary) = done(ItineraryEdits.add(day, 0, NewStop.Text("Dinner"), now))
        assertEquals(TimeOfDay.LATE_MORNING, added(oneDay(landing(9, 50))).stop.timeOfDay)
        assertEquals(TimeOfDay.NIGHT, added(oneDay(landing(19, 55))).stop.timeOfDay)
        assertEquals(TimeOfDay.MORNING, added(oneDay(landing(6, 50))).stop.timeOfDay)
        assertEquals(TimeOfDay.NIGHT, added(oneDay(landing(22, 0))).stop.timeOfDay)
        // An empty day starts in the morning; so does one with only the trip home, before it.
        val empty = added(oneDay())
        assertEquals(TimeOfDay.MORNING, empty.stop.timeOfDay)
        assertEquals(StopRef(0, 0), empty.at)
        val home = added(oneDay(ItineraryStop.departure("SJD", "Tijuana")))
        assertEquals(listOf("Dinner", ""), home.itinerary.days[0].stops.map { it.title })
        assertEquals(TimeOfDay.MORNING, home.stop.timeOfDay)
        // Day 8: after the packing (morning), before the trip home.
        val last = done(ItineraryEdits.add(plan, 7, NewStop.Text("Coffee by the beach"), now))
        assertEquals(listOf("Pack and check out", "Coffee by the beach", ""), titles(last.itinerary, 7))
        assertEquals(TimeOfDay.LATE_MORNING, last.stop.timeOfDay)
        assertEquals(StopRef(7, 1), last.at)
        assertNull(last.slotFrom)
        assertEquals(StopKind.SUGGESTED, last.stop.kind)
        assertNull(last.stop.note)
        assertEquals(now, last.itinerary.editedAtEpochMs)
    }

    @Test
    fun anAddedPlaceKeepsItsSnapshot() {
        val flora = PlaceSnapshot.of(DestinationFixtures.places[4])
        val result = done(ItineraryEdits.add(plan, 1, NewStop.AtPlace(flora), now))
        assertEquals("Flora Farms", result.stop.title)
        assertEquals(flora, result.stop.place)
        assertNull(result.stop.note)
        // Day 2 ends with the art walk (evening), so the place comes at night.
        assertEquals(TimeOfDay.NIGHT, result.stop.timeOfDay)
    }

    @Test
    fun anAddedTitleIsOneShortLine() {
        assertEquals(EditResult.Refused(EditRefusal.BLANK), ItineraryEdits.add(plan, 1, NewStop.Text("  \n "), now))
        assertEquals("Dinner at home", done(ItineraryEdits.add(plan, 1, NewStop.Text(" Dinner\n  at  home "), now)).stop.title)
        val long = done(ItineraryEdits.add(plan, 1, NewStop.Text("x".repeat(70)), now)).stop.title
        assertEquals(ItineraryConfig.MAX_TITLE, long.codePointCount(0, long.length))
        assertTrue(long.endsWith("…"))
    }

    @Test
    fun everyMoveKeepsEveryDayInOrder() {
        val live = ItineraryParser.parse(ItineraryFixtures.stream("stream_live_sea.txt").result().text, LiveSeaFixtures.facts, "claude-sonnet-5-5", 3, nowEpochMs = 0)
        for (itinerary in listOf(plan, live)) {
            var moves = 0
            itinerary.days.forEachIndexed { day, from ->
                from.stops.forEachIndexed { index, stop ->
                    if (stop.pinned) return@forEachIndexed
                    itinerary.days.forEachIndexed { toDay, target ->
                        for (toIndex in ItineraryEdits.insertRange(target, index.takeIf { toDay == day })) {
                            val result = ItineraryEdits.move(itinerary, StopRef(day, index), toDay, toIndex, now)
                            if (result == EditResult.Same) continue
                            val moved = done(result).itinerary
                            moves++
                            assertEquals(itinerary.stopCount, moved.stopCount)
                            moved.days.forEach { assertEquals(it.stops, it.stops.sortedWith(ItineraryStop.ORDER)) }
                            assertEquals(StopKind.ARRIVAL, moved.days[0].stops.first().kind)
                            assertEquals(itinerary.days.map { d -> d.stops.count { it.pinned } }, moved.days.map { d -> d.stops.count { it.pinned } })
                        }
                    }
                }
            }
            assertTrue(moves > 100)
        }
    }

    @Test
    fun chupisIdeasLandAtTheirOwnTimeWithTheirNoteAndMeal() {
        // D58: Day 2 is [Lunch at Flora Farms (late morning), Art walk (evening)]: a lunch pick goes between them.
        val lunch = NewStop.FromGuide("Fish tacos at a beach stand", "Ask for the salsa bar", TimeOfDay.MIDDAY, Meal.LUNCH)
        val day2 = done(ItineraryEdits.add(plan, 1, lunch, now))
        assertEquals(StopRef(1, 1), day2.at)
        assertEquals(TimeOfDay.MIDDAY, day2.stop.timeOfDay)
        assertEquals("Ask for the salsa bar", day2.stop.note)
        assertEquals(Meal.LUNCH, day2.stop.shownMeal)
        // Day 1 lands at 9:50: a breakfast pick goes right after the landing, never before it.
        val breakfast = done(ItineraryEdits.add(plan, 0, NewStop.FromGuide("Chilaquiles at a fonda", null, TimeOfDay.MORNING, Meal.BREAKFAST), now))
        assertEquals(StopRef(0, 1), breakfast.at)
        assertEquals(TimeOfDay.MORNING, breakfast.stop.timeOfDay)
        // Day 8 ends with the trip home: a dinner pick goes before it, in the evening.
        val dinner = done(ItineraryEdits.add(plan, 7, NewStop.FromGuide("Seafood by the marina", null, TimeOfDay.EVENING, Meal.DINNER), now))
        assertEquals(StopRef(7, 1), dinner.at)
        assertEquals(StopKind.DEPARTURE, dinner.itinerary.days[7].stops.last().kind)
        assertEquals(TimeOfDay.EVENING, dinner.stop.timeOfDay)
        // Typed text still goes at the end of the day.
        assertEquals(StopRef(1, 2), done(ItineraryEdits.add(plan, 1, NewStop.Text("Beach day"), now)).at)
    }

    @Test
    fun aLunchAfterAnEveningLandingIsMovedToTheEveningAndShowsNoMeal() {
        val landing = ItineraryStop.arrival(LocalTime.of(19, 55), "SEA", "Tijuana", listOf("Aeromexico"))
        val night = ItineraryStop(StopKind.SUGGESTED, TimeOfDay.NIGHT, "Night views from the Space Needle")
        val day = ItineraryDay(1, LocalDate.of(2027, 1, 21), listOf(landing, night))
        val evening = plan.copy(days = listOf(day))
        val added = done(ItineraryEdits.add(evening, 0, NewStop.FromGuide("Seafood chowder", null, TimeOfDay.MIDDAY, Meal.LUNCH), now))
        assertEquals(StopRef(0, 1), added.at)
        assertEquals(TimeOfDay.EVENING, added.stop.timeOfDay)
        assertEquals(Meal.LUNCH, added.stop.meal)
        assertNull(added.stop.shownMeal)
    }

    @Test
    fun aMovedMealKeepsItsMealButShowsItOnlyInItsPartOfTheDay() {
        val lunch = done(ItineraryEdits.add(plan, 1, NewStop.FromGuide("Fish tacos", null, TimeOfDay.MIDDAY, Meal.LUNCH), now)).itinerary
        // After the evening's art walk it's an evening stop: the card says Evening, and the plan still knows it's lunch.
        val moved = done(ItineraryEdits.move(lunch, StopRef(1, 1), toDay = 1, toIndex = 2, nowEpochMs = now))
        assertEquals(TimeOfDay.EVENING, moved.stop.timeOfDay)
        assertEquals(Meal.LUNCH, moved.stop.meal)
        assertNull(moved.stop.shownMeal)
    }

    @Test
    fun anIdeaAddedAtAnyTimeKeepsEveryDayInOrder() {
        for ((day, target) in plan.days.withIndex()) {
            for (slot in TimeOfDay.entries) {
                val result = done(ItineraryEdits.add(plan, day, NewStop.FromGuide("Idea", null, slot, null), now))
                assertTrue(result.at.index in ItineraryEdits.insertRange(target))
                val stops = result.itinerary.days[day].stops
                assertEquals(stops, stops.sortedWith(ItineraryStop.ORDER))
                assertEquals(target.stops.count { it.pinned }, stops.count { it.pinned })
                assertEquals(target.stops.size + 1, stops.size)
            }
        }
    }
}
