package com.uaybalam.worldhop.core.saved

import com.uaybalam.worldhop.core.config.SavedTripsConfig
import com.uaybalam.worldhop.core.saved.SavedTrips.AddResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class SavedTripsTest {
    private val sjd = SavedTripFixtures.sjd
    private val pvr = SavedTripFixtures.pvr
    private val cun = SavedTripFixtures.cun

    private fun added(result: AddResult): List<SavedTrip> = (result as AddResult.Added).items

    @Test
    fun newestFirst() {
        val items = added(SavedTrips.add(added(SavedTrips.add(emptyList(), pvr)), cun))
        assertEquals(listOf("seed-cun", "seed-pvr"), items.map { it.id })
    }

    @Test
    fun theSameSearchAndFlightsAreADuplicate() {
        val again = sjd.copy(id = "new", savedAtEpochMs = 9, note = "other")
        assertEquals(AddResult.Duplicate("seed-sjd"), SavedTrips.add(listOf(pvr, sjd), again))
    }

    @Test
    fun anotherFlightOnTheSameSearchIsAnotherTrip() {
        val other = sjd.copy(id = "new", fare = sjd.fare!!.copy(segments = listOf(sjd.fare!!.segments[0].copy(number = "944"))))
        assertEquals(listOf("new", "seed-sjd"), added(SavedTrips.add(listOf(sjd), other)).map { it.id })
    }

    @Test
    fun withoutFlightNumbersTheAirlinesAndTimesDecide() {
        val bare = sjd.fare!!.copy(segments = emptyList())
        assertTrue(SavedTrips.sameFare(bare, sjd.fare!!))
        assertTrue(!SavedTrips.sameFare(bare, sjd.fare!!.copy(departure = LocalDateTime.of(2027, 1, 13, 8, 0))))
    }

    @Test
    fun theFiftyFirstTripIsRefused() {
        // Fifty different searches for the same flight.
        val full =
            (1..SavedTripsConfig.MAX_SAVED_TRIPS).map { i ->
                val link = pvr.query.link.copy(departure = LocalDate.of(2026, 12, 1).plusDays(i.toLong()))
                pvr.copy(id = "t$i", query = pvr.query.copy(link = link))
            }
        assertEquals(AddResult.Full, SavedTrips.add(full, cun))
    }

    @Test
    fun removeThenRestoreKeepsTheIndex() {
        val items = SavedTripFixtures.seeds
        val removal = SavedTrips.remove(items, "seed-sjd")!!
        assertEquals(1, removal.index)
        assertEquals(listOf("seed-cun", "seed-pvr"), removal.items.map { it.id })
        assertEquals(items, SavedTrips.restore(removal.items, removal))
        assertNull(SavedTrips.remove(items, "nope"))
    }

    @Test
    fun restoringIntoAShorterListPutsTheTripAtTheEnd() {
        val removal = SavedTrips.remove(SavedTripFixtures.seeds, "seed-pvr")!!
        assertEquals(2, removal.index)
        assertEquals(listOf("seed-sjd", "seed-pvr"), SavedTrips.restore(listOf(sjd), removal).map { it.id })
    }

    @Test
    fun aNoteIsCappedButNotTrimmedAndMarksTheEdit() {
        val text = " " + "x".repeat(SavedTripsConfig.NOTE_MAX_CHARS + 10)
        val trip = SavedTrips.withNote(listOf(pvr, sjd), "seed-sjd", text, nowMs = 77)[1]
        assertEquals(SavedTripsConfig.NOTE_MAX_CHARS, trip.note.length)
        assertTrue(trip.note.startsWith(" x"))
        assertEquals(77L, trip.noteEditedEpochMs)
    }

    @Test
    fun aListedCheckAddsAPointAndThePointsAreCapped() {
        var items = listOf(pvr)
        for (i in 1..40) items = SavedTrips.withCheck(items, "seed-pvr", PriceCheck(1000L + i, listed = true, cheapest = 200), 200 + i)
        val trip = items.single()
        assertEquals(SavedTripsConfig.MAX_PRICE_POINTS, trip.prices.size)
        assertEquals(pvr.prices[0], trip.prices[0])
        assertEquals(PricePoint(1040, 240), trip.prices.last())
        assertEquals(PriceCheck(1040, listed = true, cheapest = 200), trip.lastCheck)
    }

    @Test
    fun anUnlistedCheckAddsNoPoint() {
        val trip = SavedTrips.withCheck(listOf(pvr), "seed-pvr", PriceCheck(5, listed = false, cheapest = 190), price = null).single()
        assertEquals(pvr.prices, trip.prices)
        assertEquals(PriceCheck(5, listed = false, cheapest = 190), trip.lastCheck)
    }

    @Test
    fun aPlanIsOnePerTripAndCanSitBesideASavedFlight() {
        val query = SavedTripFixtures.sjd.query
        val plan = SavedTrip.plan("plan", query, 1)
        val withPlan = (SavedTrips.add(SavedTripFixtures.seeds, plan) as SavedTrips.AddResult.Added).items
        assertEquals(plan, withPlan.first())
        assertEquals(SavedTrips.AddResult.Duplicate("plan"), SavedTrips.add(withPlan, SavedTrip.plan("again", query, 2)))
        assertEquals(plan, SavedTrips.findPlan(withPlan, query))
        // The saved flight for the same trip is still found by its fare, never the plan.
        assertEquals(SavedTripFixtures.sjd, SavedTrips.find(withPlan, query, SavedTripFixtures.sjd.fare!!))
        val otherDates = SavedTrip.plan("other", SavedTripFixtures.query("SJD", LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 8)), 3)
        assertTrue(SavedTrips.add(withPlan, otherDates) is SavedTrips.AddResult.Added)
    }
}
