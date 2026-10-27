package com.uaybalam.globehop.core.fares

import java.time.LocalDateTime

/** Google's verdict on the trip's current prices (`price_insights.price_level`). */
enum class PriceLevel { LOW, TYPICAL, HIGH }

/**
 * One itinerary (D27): a round trip's outbound flights, priced for the whole trip, or a one-way trip's flights.
 * [departure] and [arrival] are local times at each airport; [price] is null when Google shows none.
 */
data class FareOption(
    val price: Int?,
    val minutes: Int,
    val stops: Int,
    val airlines: List<String>,
    val departure: LocalDateTime?,
    val arrival: LocalDateTime?,
    val flightNumbers: List<String>,
)

/** A fare search's answer: Google's price summary and the itineraries, best first, or SerpApi's [error]. */
data class FareResult(
    val lowestPrice: Int?,
    val priceLevel: PriceLevel?,
    val typicalRange: IntRange?,
    val options: List<FareOption>,
    val error: String? = null,
) {
    /** The cheapest fare: Google's lowest price, else the cheapest itinerary's. */
    val cheapest: Int? get() = lowestPrice ?: options.mapNotNull { it.price }.minOrNull()
}
