package com.uaybalam.worldhop.core.itinerary

import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.core.trip.TripType
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** A plan's days (D38): where Day 1 falls, and how many days the Number of days stepper starts at. */
object PlanDays {
    /**
     * Day 1 is the day the flight lands, local time, else the departure date (an overnight flight lands the next day; a
     * plan, D57, has no flight).
     */
    fun start(trip: SavedTrip): LocalDate = trip.fare?.arrival?.toLocalDate() ?: trip.query.link.departure

    /** A round trip's return date; null for one way. */
    fun returnDate(trip: SavedTrip): LocalDate? = trip.query.link.takeIf { it.tripType == TripType.ROUND_TRIP }?.returnDate

    /**
     * A round trip's days from Day 1 through the return date ("Dec 9–16" is 8); a one-way trip's DEFAULT_ONE_WAY_DAYS.
     * Kept within the stepper's range.
     */
    fun default(trip: SavedTrip): Int {
        val returnDate = returnDate(trip) ?: return ItineraryConfig.DEFAULT_ONE_WAY_DAYS
        return clamp(ChronoUnit.DAYS.between(start(trip), returnDate).toInt() + 1)
    }

    /** [days] within MIN_PLAN_DAYS..MAX_PLAN_DAYS. */
    fun clamp(days: Int): Int = days.coerceIn(ItineraryConfig.MIN_PLAN_DAYS, ItineraryConfig.MAX_PLAN_DAYS)
}
