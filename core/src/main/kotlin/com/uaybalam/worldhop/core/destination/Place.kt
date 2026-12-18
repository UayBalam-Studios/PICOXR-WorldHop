package com.uaybalam.worldhop.core.destination

import com.uaybalam.worldhop.core.config.DestinationConfig
import com.uaybalam.worldhop.core.math.LatLon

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
    /** Its categories ([PlaceCategory.of]); none for a place that's only a tourist attraction. */
    val categories: Set<PlaceCategory> by lazy { PlaceCategory.of(typeIds) }

    val location: LatLon? get() = if (lat != null && lon != null) LatLon(lat, lon) else null
}

/**
 * Which type ids are in a category: an id that contains one of [ids], or has one of [tokens] as a whole `_`-separated
 * word, and contains none of [excludes] ("amusement_park" has the word "park" but isn't a park).
 */
data class CategoryRule(val ids: List<String>, val tokens: List<String> = emptyList(), val excludes: List<String> = emptyList()) {
    fun matches(typeId: String): Boolean {
        if (excludes.any(typeId::contains)) return false
        return ids.any(typeId::contains) || (tokens.isNotEmpty() && typeId.split('_').any { it in tokens })
    }
}

/**
 * Things to do's categories (FR-43; the human's set, 2026-11-04), in the catalog's order, each with its rule in
 * DestinationConfig. [code] goes in DBG `places_filter` and the `places_*` EVTs.
 *
 * An [amenity] (Food, Shopping, Nightlife) counts only for a place in no other category: Google lists a museum's cafe
 * and gift shop among its types ("Dynamic Earth" in Edinburgh is a science museum, a cafe and a gift shop), and those
 * don't make it a place to eat or shop. A brewery with live music stays Food and Nightlife.
 */
enum class PlaceCategory(val code: String, private val rule: CategoryRule, private val amenity: Boolean = false) {
    FOOD("food", DestinationConfig.FOOD, amenity = true),
    MUSEUMS("museums", DestinationConfig.MUSEUMS),
    LANDMARKS("landmarks", DestinationConfig.LANDMARKS),
    PARKS("parks", DestinationConfig.PARKS),
    BEACHES("beaches", DestinationConfig.BEACHES),
    TOURS("tours", DestinationConfig.TOURS),
    SHOPPING("shopping", DestinationConfig.SHOPPING, amenity = true),
    NIGHTLIFE("nightlife", DestinationConfig.NIGHTLIFE, amenity = true),
    ENTERTAINMENT("entertainment", DestinationConfig.ENTERTAINMENT),
    HOTELS("hotels", DestinationConfig.HOTELS),
    TRANSIT("transit", DestinationConfig.TRANSIT),
    ;

    fun matches(typeIds: List<String>): Boolean = typeIds.any(rule::matches)

    companion object {
        /** The categories one of [typeIds] matches, in the catalog's order, without the amenities when there are others. */
        fun of(typeIds: List<String>): Set<PlaceCategory> {
            val matched = entries.filter { it.matches(typeIds) }
            val main = matched.filterNot { it.amenity }
            return LinkedHashSet(main.ifEmpty { matched })
        }

        /** The category with [code], or null. */
        fun fromCode(code: String?): PlaceCategory? = entries.firstOrNull { it.code == code }

        /**
         * The categories [places] are in, with how many of them each has: the most first, ties in the catalog's order.
         * A category none of them is in isn't listed, so Things to do never offers an empty filter.
         */
        fun ranked(places: List<Place>): List<RankedCategory> =
            entries
                .map { category -> RankedCategory(category, places.count { category in it.categories }) }
                .filter { it.count > 0 }
                .sortedByDescending { it.count }
    }
}

/** A category and how many of a trip's places are in it. */
data class RankedCategory(val category: PlaceCategory, val count: Int)

/** Things to do's filter (UI-40): every place ([category] null), or one category's. [code] goes in `places_filter value`. */
data class PlaceFilter(val category: PlaceCategory?) {
    val code: String get() = category?.code ?: ALL_CODE

    fun matches(place: Place): Boolean = category == null || category in place.categories

    fun apply(places: List<Place>): List<Place> = if (category == null) places else places.filter(::matches)

    companion object {
        private const val ALL_CODE = "all"

        val ALL = PlaceFilter(null)

        /** The filter with [code] (DBG `places_filter`): `all` or a category's code, else null. */
        fun of(code: String?): PlaceFilter? = if (code == ALL_CODE) ALL else PlaceCategory.fromCode(code)?.let(::PlaceFilter)
    }
}
