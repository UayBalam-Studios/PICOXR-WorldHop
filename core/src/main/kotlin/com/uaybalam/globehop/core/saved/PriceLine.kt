package com.uaybalam.globehop.core.saved

import com.uaybalam.globehop.core.config.SavedTripsConfig
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** The line under a saved trip's price (FR-34, UI-33). Dates are days in the device's zone. */
sealed interface PriceLine {
    /** "Dates passed". */
    data object DatesPassed : PriceLine

    /** "No price": the row had none and no check found one. */
    data object NoPrice : PriceLine

    /** "Not listed {MMM d}": the latest Refresh price didn't find the flight. */
    data class NotListed(val checkDate: LocalDate) : PriceLine

    /** "Saved just now". */
    data object JustSaved : PriceLine

    /** "Saved today", or "Saved {MMM d}". */
    data class SavedOn(val saveDate: LocalDate) : PriceLine

    /** "↓ {money} since {MMM d}": the price fell by [amount] since the trip was saved. */
    data class Down(val amount: Int, val since: LocalDate) : PriceLine

    /** "↑ {money} since {MMM d}". */
    data class Up(val amount: Int, val since: LocalDate) : PriceLine

    /** "Same since {MMM d}". */
    data class Same(val since: LocalDate) : PriceLine

    companion object {
        /** The first case that applies to [trip] at [nowMs], when the date is [today] in [zone]. */
        fun of(trip: SavedTrip, nowMs: Long, today: LocalDate, zone: ZoneId): PriceLine {
            if (trip.query.link.departure < today) return DatesPassed
            val saveDate = dateOf(trip.savedAtEpochMs, zone)
            val justSaved = nowMs - trip.savedAtEpochMs < SavedTripsConfig.JUST_SAVED_MS
            // A plan (D57) has no price to follow: when it was saved is its line.
            if (trip.isPlan) return if (justSaved) JustSaved else SavedOn(saveDate)
            val prices = trip.prices
            if (prices.isEmpty()) return NoPrice
            val check = trip.lastCheck
            if (check != null && !check.listed) return NotListed(dateOf(check.epochMs, zone))
            if (prices.size == 1) return if (justSaved) JustSaved else SavedOn(saveDate)
            val first = prices.first().price
            val last = prices.last().price
            return when {
                last < first -> Down(first - last, saveDate)
                last > first -> Up(last - first, saveDate)
                else -> Same(saveDate)
            }
        }

        private fun dateOf(epochMs: Long, zone: ZoneId): LocalDate = Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate()
    }
}
