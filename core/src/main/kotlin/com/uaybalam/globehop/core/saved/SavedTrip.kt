package com.uaybalam.globehop.core.saved

import com.uaybalam.globehop.core.fares.FareDestination
import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.fares.FareQuery

/**
 * A saved trip (D30, FR-30): a snapshot of one fare row. [query] is the search it came from (the trip, the currency,
 * `hl` and `gl`), and [fare] is the row as saved, with its segments, local times, price and logo. [prices] starts with
 * the price at save, empty when the row had none, and gains a point each time Refresh price finds the flight; prices
 * compare only within [query]'s currency. [lastCheck] is the latest Refresh price. [destination] is the city, country
 * and image the search returned (D31, FR-40), kept for About; trips saved before it have none.
 *
 * A plan (D57, offline mode's Save plan) has no [fare]: the trip was saved with no flight picked, so it has no price,
 * no check and no destination, and Book opens Google Flights' search for its dates.
 */
data class SavedTrip(
    val id: String,
    val query: FareQuery,
    val fare: FareOption?,
    val savedAtEpochMs: Long,
    val prices: List<PricePoint>,
    val lastCheck: PriceCheck?,
    val note: String,
    val noteEditedEpochMs: Long?,
    val destination: FareDestination? = null,
) {
    /** The price shown for the trip: the last point, or null when it has none. */
    val price: Int? get() = prices.lastOrNull()?.price

    /** A plan (D57): saved with no flight picked. */
    val isPlan: Boolean get() = fare == null

    companion object {
        /** A trip saved from [fare] at [nowMs], with the row's price as its first point. */
        fun of(id: String, query: FareQuery, fare: FareOption, nowMs: Long, destination: FareDestination? = null) =
            SavedTrip(
                id = id,
                query = query,
                fare = fare,
                savedAtEpochMs = nowMs,
                prices = listOfNotNull(fare.price?.let { PricePoint(nowMs, it) }),
                lastCheck = null,
                note = "",
                noteEditedEpochMs = null,
                destination = destination,
            )

        /** A plan (D57) for [query]'s trip, saved at [nowMs]: no fare, no price. */
        fun plan(id: String, query: FareQuery, nowMs: Long) =
            SavedTrip(
                id = id,
                query = query,
                fare = null,
                savedAtEpochMs = nowMs,
                prices = emptyList(),
                lastCheck = null,
                note = "",
                noteEditedEpochMs = null,
            )
    }
}

/** One price seen for a saved trip, at [epochMs]. */
data class PricePoint(val epochMs: Long, val price: Int)

/** A Refresh price (FR-38): whether the saved flight was [listed] with a price, and that search's [cheapest] fare. */
data class PriceCheck(val epochMs: Long, val listed: Boolean, val cheapest: Int?)
