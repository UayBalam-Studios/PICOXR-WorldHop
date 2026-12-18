package com.uaybalam.worldhop.core.saved

import com.uaybalam.worldhop.core.saved.SavedTripFixtures.at
import com.uaybalam.worldhop.core.saved.SavedTripFixtures.today
import com.uaybalam.worldhop.core.saved.SavedTripFixtures.zone
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class PriceLineTest {
    private val oct28 = LocalDate.of(2026, 10, 28)
    private val noon = oct28.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
    private val fresh = SavedTripFixtures.pvr.copy(prices = listOf(PricePoint(0, 234)), lastCheck = null)

    private fun line(trip: SavedTrip, nowMs: Long = noon) = PriceLine.of(trip, nowMs, today, zone)

    @Test
    fun aTripSavedThirtySecondsAgo() {
        assertEquals(PriceLine.JustSaved, line(fresh.copy(savedAtEpochMs = noon - 30_000)))
    }

    @Test
    fun onePointSavedThisMorning() {
        val eight = oct28.atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
        assertEquals(PriceLine.SavedOn(oct28), line(fresh.copy(savedAtEpochMs = eight)))
    }

    @Test
    fun theSeeds() {
        assertEquals(PriceLine.Down(16, LocalDate.of(2026, 10, 20)), line(SavedTripFixtures.sjd))
        assertEquals(PriceLine.Up(22, LocalDate.of(2026, 10, 18)), line(SavedTripFixtures.pvr))
        assertEquals(PriceLine.Same(LocalDate.of(2026, 10, 22)), line(SavedTripFixtures.cun))
    }

    @Test
    fun aCheckThatDidNotFindTheFlight() {
        val check = PriceCheck(at(LocalDate.of(2026, 10, 27)), listed = false, cheapest = 190)
        assertEquals(PriceLine.NotListed(LocalDate.of(2026, 10, 27)), line(SavedTripFixtures.sjd.copy(lastCheck = check)))
    }

    @Test
    fun noPoints() {
        assertEquals(PriceLine.NoPrice, line(SavedTripFixtures.pvr.copy(prices = emptyList())))
    }

    @Test
    fun passedDatesComeFirst() {
        val passed = SavedTripFixtures.sjd.copy(query = SavedTripFixtures.query("SJD", LocalDate.of(2026, 10, 27), LocalDate.of(2026, 11, 3)))
        assertEquals(PriceLine.DatesPassed, line(passed))
        assertEquals(PriceLine.DatesPassed, line(passed.copy(prices = emptyList())))
        assertEquals(PriceLine.DatesPassed, line(passed.copy(lastCheck = PriceCheck(0, listed = false, cheapest = null))))
    }

    @Test
    fun aPlanShowsWhenItWasSaved() {
        val plan = SavedTrip.plan("p", SavedTripFixtures.pvr.query, noon - 30_000)
        assertEquals(PriceLine.JustSaved, line(plan))
        val eight = oct28.atTime(8, 0).atZone(zone).toInstant().toEpochMilli()
        assertEquals(PriceLine.SavedOn(oct28), line(plan.copy(savedAtEpochMs = eight)))
        val passed = plan.copy(query = SavedTripFixtures.query("PVR", LocalDate.of(2026, 10, 27), LocalDate.of(2026, 11, 3)))
        assertEquals(PriceLine.DatesPassed, line(passed))
    }
}
