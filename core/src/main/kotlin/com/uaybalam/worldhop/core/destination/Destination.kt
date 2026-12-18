package com.uaybalam.worldhop.core.destination

import com.uaybalam.worldhop.core.config.DestinationConfig
import com.uaybalam.worldhop.core.math.Geo
import com.uaybalam.worldhop.core.math.LatLon
import java.util.concurrent.TimeUnit

/**
 * What's kept for a destination (FR-44), per To airport and language: its [about] and its [places], each with when it
 * was fetched. A part fetched with nothing found keeps its time, so it isn't asked again until it goes stale; a part
 * never fetched has no time.
 */
data class Destination(
    val iata: String,
    val language: String,
    val about: About? = null,
    val aboutFetchedAtEpochMs: Long? = null,
    val places: List<Place> = emptyList(),
    val placesFetchedAtEpochMs: Long? = null,
)

/** FR-44: a part is fresh for DESTINATION_TTL_DAYS after it was fetched. */
object DestinationFreshness {
    private val TTL_MS = TimeUnit.DAYS.toMillis(DestinationConfig.DESTINATION_TTL_DAYS)

    fun isFresh(fetchedAtEpochMs: Long?, nowEpochMs: Long): Boolean =
        fetchedAtEpochMs != null && nowEpochMs - fetchedAtEpochMs <= TTL_MS
}

/** "From the airport" (FR-42): how far the article's place is from the To airport. */
object FromAirport {
    /** The distance in km, or null when the article has no coordinates or the place is less than 1 km away. */
    fun km(airport: LatLon, about: About): Double? {
        val lat = about.lat ?: return null
        val lon = about.lon ?: return null
        return Geo.distanceKm(airport, LatLon(lat, lon)).takeIf { it >= MIN_KM }
    }

    private const val MIN_KM = 1.0
}
