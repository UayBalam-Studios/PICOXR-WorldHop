package com.uaybalam.globehop.core.saved

import com.uaybalam.globehop.core.config.SavedTripsConfig
import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.fares.FareQuery

/**
 * The saved trips (FR-31, pure): newest first, one trip per flight and search, and one plan per trip (D57), at most
 * MAX_SAVED_TRIPS. A plan and a saved flight for the same trip can both be kept.
 */
object SavedTrips {
    /** What [add] did. */
    sealed interface AddResult {
        /** The trip was saved; [items] has it first. */
        data class Added(val items: List<SavedTrip>) : AddResult

        /** The same flight, or for a plan the same trip's plan, is already saved, as [existingId]. */
        data class Duplicate(val existingId: String) : AddResult

        /** The list already holds the most trips it may. */
        data object Full : AddResult
    }

    /** A trip [remove] took out of the list at [index], and the list without it, so [restore] can put it back. */
    data class Removal(val items: List<SavedTrip>, val trip: SavedTrip, val index: Int)

    /**
     * Two rows are the same flight when their flight numbers are equal and not empty. When either row has none, their
     * airlines and local departure and arrival times decide.
     */
    fun sameFare(a: FareOption, b: FareOption): Boolean {
        val numbers = a.flightNumbers
        val others = b.flightNumbers
        return if (numbers.isNotEmpty() && others.isNotEmpty()) {
            numbers == others
        } else {
            a.airlines == b.airlines && a.departure == b.departure && a.arrival == b.arrival
        }
    }

    /** The saved trip for [fare] in [query]'s search, if any: the same trip and the same flight. */
    fun find(items: List<SavedTrip>, query: FareQuery, fare: FareOption): SavedTrip? =
        items.firstOrNull { trip -> trip.query.link == query.link && trip.fare?.let { sameFare(it, fare) } == true }

    /** The plan (D57) for [query]'s trip, if one is saved. */
    fun findPlan(items: List<SavedTrip>, query: FareQuery): SavedTrip? = items.firstOrNull { it.isPlan && it.query.link == query.link }

    /** [trip] goes first, unless the same flight (or, for a plan, the same trip's plan) is already saved or the list is full. */
    fun add(items: List<SavedTrip>, trip: SavedTrip, max: Int = SavedTripsConfig.MAX_SAVED_TRIPS): AddResult {
        val existing = trip.fare?.let { find(items, trip.query, it) } ?: if (trip.isPlan) findPlan(items, trip.query) else null
        existing?.let { return AddResult.Duplicate(it.id) }
        if (items.size >= max) return AddResult.Full
        return AddResult.Added(listOf(trip) + items)
    }

    /** The list without trip [id], or null when there's no such trip. */
    fun remove(items: List<SavedTrip>, id: String): Removal? {
        val index = items.indexOfFirst { it.id == id }
        if (index < 0) return null
        return Removal(items.take(index) + items.drop(index + 1), items[index], index)
    }

    /** The removed trip back at its index, or at the end when the list has since grown shorter. */
    fun restore(items: List<SavedTrip>, removal: Removal): List<SavedTrip> {
        val index = removal.index.coerceAtMost(items.size)
        return items.take(index) + removal.trip + items.drop(index)
    }

    /** Trip [id]'s note set to [text], cut to NOTE_MAX_CHARS but not trimmed, and marked edited at [nowMs]. */
    fun withNote(items: List<SavedTrip>, id: String, text: String, nowMs: Long): List<SavedTrip> =
        items.map { trip ->
            if (trip.id != id) trip else trip.copy(note = text.take(SavedTripsConfig.NOTE_MAX_CHARS), noteEditedEpochMs = nowMs)
        }

    /**
     * Trip [id]'s latest Refresh price. When it found the flight with a [price], that price becomes a point. A trip
     * keeps its first point, the price at save, and the newest MAX_PRICE_POINTS - 1 after it.
     */
    fun withCheck(items: List<SavedTrip>, id: String, check: PriceCheck, price: Int?): List<SavedTrip> =
        items.map { trip ->
            if (trip.id != id) {
                trip
            } else {
                val prices = if (check.listed && price != null) capped(trip.prices + PricePoint(check.epochMs, price)) else trip.prices
                trip.copy(prices = prices, lastCheck = check)
            }
        }

    private fun capped(prices: List<PricePoint>): List<PricePoint> =
        if (prices.size <= SavedTripsConfig.MAX_PRICE_POINTS) {
            prices
        } else {
            listOf(prices.first()) + prices.takeLast(SavedTripsConfig.MAX_PRICE_POINTS - 1)
        }
}
