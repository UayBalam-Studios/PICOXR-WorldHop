package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.saved.SavedTripFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class PlanDaysTest {
    @Test
    fun boardFourBIsEightDays() {
        // Wed Dec 9 – Wed Dec 16, landing the day it leaves.
        assertEquals(LocalDate.of(2026, 12, 9), PlanDays.start(ItineraryFixtures.trip))
        assertEquals(8, PlanDays.default(ItineraryFixtures.trip))
    }

    @Test
    fun anOvernightFlightStartsTheDayItLands() {
        // TIJ → CUN leaves Dec 10 at 23:30 and lands Dec 11 at 6:50; the return is Dec 17.
        val trip = SavedTripFixtures.cun
        assertEquals(LocalDate.of(2026, 12, 11), PlanDays.start(trip))
        assertEquals(7, PlanDays.default(trip))
    }

    @Test
    fun aOneWayTripStartsAtThreeDays() {
        assertNull(PlanDays.returnDate(SavedTripFixtures.oneWay))
        assertEquals(ItineraryConfig.DEFAULT_ONE_WAY_DAYS, PlanDays.default(SavedTripFixtures.oneWay))
    }

    @Test
    fun aLongTripIsCappedAndAnUnknownLandingUsesTheDepartureDate() {
        val base = ItineraryFixtures.trip
        val long = base.copy(query = base.query.copy(link = base.query.link.copy(returnDate = LocalDate.of(2027, 1, 2))))
        assertEquals(ItineraryConfig.MAX_PLAN_DAYS, PlanDays.default(long))
        val noTimes = base.copy(fare = base.fare!!.copy(arrival = null))
        assertEquals(LocalDate.of(2026, 12, 9), PlanDays.start(noTimes))
    }

    @Test
    fun theStepperStaysInRange() {
        assertEquals(ItineraryConfig.MIN_PLAN_DAYS, PlanDays.clamp(0))
        assertEquals(ItineraryConfig.MAX_PLAN_DAYS, PlanDays.clamp(99))
        assertEquals(5, PlanDays.clamp(5))
    }
}
