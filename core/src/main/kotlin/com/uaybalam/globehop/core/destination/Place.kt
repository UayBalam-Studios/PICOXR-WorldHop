package com.uaybalam.globehop.core.destination

import com.uaybalam.globehop.core.config.DestinationConfig
import com.uaybalam.globehop.core.math.LatLon

/**
 * A place near the destination airport (FR-43): its [title], its kind as Google names it ([type]), its [typeIds],
 * where it is, its rating and how many reviews that has, and a [photoUrl] on an allowed host, if it has one.
 */
data class Place(
    val title: String,
    val type: String?,
    val typeIds: List<String>,
    val lat: Double?,
    val lon: Double?,
    val rating: Double?,
    val reviews: Int?,
    val placeId: String?,
    val photoUrl: String?,
) {
    val category: PlaceCategory get() = PlaceCategory.of(typeIds)

    val location: LatLon? get() = if (lat != null && lon != null) LatLon(lat, lon) else null
}

/** What a place is, for Things to do's filters (FR-43). */
enum class PlaceCategory {
    BEACH,
    FOOD,
    TOUR,
    SIGHT,
    ;

    companion object {
        /** The first rule in DestinationConfig that one of [typeIds] matches: beach, food, tour, else a sight. */
        fun of(typeIds: List<String>): PlaceCategory =
            when {
                typeIds.any { id -> DestinationConfig.BEACH_IDS.any(id::contains) } -> BEACH
                typeIds.any(::isFood) -> FOOD
                typeIds.any { id -> DestinationConfig.TOUR_IDS.any(id::contains) } -> TOUR
                else -> SIGHT
            }

        private fun isFood(id: String): Boolean =
            DestinationConfig.FOOD_IDS.any(id::contains) || id.split('_').any { it in DestinationConfig.FOOD_TOKENS }
    }
}

/** Things to do's filters (UI-40): every place, or one category. [code] goes in `places_filter value`. */
enum class PlaceFilter(val code: String, private val category: PlaceCategory?) {
    ALL("all", null),
    BEACHES("beaches", PlaceCategory.BEACH),
    FOOD("food", PlaceCategory.FOOD),
    TOURS("tours", PlaceCategory.TOUR),
    ;

    fun matches(place: Place): Boolean = category == null || place.category == category

    fun apply(places: List<Place>): List<Place> = places.filter(::matches)

    companion object {
        /** The filter with [code] (DBG `places_filter`), or null. */
        fun of(code: String?): PlaceFilter? = entries.firstOrNull { it.code == code }
    }
}
