package com.uaybalam.globehop.core.fares

import java.time.LocalDateTime

/** Google's verdict on the trip's current prices (`price_insights.price_level`). */
enum class PriceLevel { LOW, TYPICAL, HIGH }

/**
 * One flight of an itinerary (D28): its airports, its local departure time, and its [carrier] and [number] ("MU" and
 * "586"). A response can leave any of them out.
 */
data class FareSegment(
    val from: String?,
    val to: String?,
    val departure: LocalDateTime?,
    val carrier: String?,
    val number: String?,
)

/**
 * One itinerary (D27): a round trip's outbound flights, priced for the whole trip, or a one-way trip's flights.
 * [departure] and [arrival] are local times at each airport; [price] is null when Google shows none. [logoUrl] is
 * Google's logo for its airline, or for mixed airlines (D28).
 */
data class FareOption(
    val price: Int?,
    val minutes: Int,
    val stops: Int,
    val airlines: List<String>,
    val departure: LocalDateTime?,
    val arrival: LocalDateTime?,
    val segments: List<FareSegment>,
    val logoUrl: String? = null,
) {
    /** "MU 586" for each segment with a carrier and a number. */
    val flightNumbers: List<String>
        get() = segments.mapNotNull { segment -> segment.carrier?.let { carrier -> segment.number?.let { "$carrier $it" } } }
}

/**
 * The destination as the fares search returns it (D31, FR-40): the arrival airport's [city], [country] and
 * [countryCode], and Google's [imageUrl] of the city, which About's banner shows. Any of them can be missing.
 */
data class FareDestination(val city: String?, val country: String?, val countryCode: String?, val imageUrl: String?)

/**
 * A fare search's answer: Google's price summary and the itineraries, best first, or SerpApi's [error]. [destination]
 * comes with the search at no extra cost (D31).
 */
data class FareResult(
    val lowestPrice: Int?,
    val priceLevel: PriceLevel?,
    val typicalRange: IntRange?,
    val options: List<FareOption>,
    val error: String? = null,
    val destination: FareDestination? = null,
) {
    /** The cheapest fare: Google's lowest price, else the cheapest itinerary's. */
    val cheapest: Int? get() = lowestPrice ?: options.mapNotNull { it.price }.minOrNull()
}
