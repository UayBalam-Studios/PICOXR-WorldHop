package com.uaybalam.globehop.core.links

import com.uaybalam.globehop.core.config.LinkConfig
import com.uaybalam.globehop.core.destination.Place
import java.net.URLEncoder
import java.util.Locale

/** What a Things to do place's Google Maps link finds it by ([GoogleMapsPlace.kind]); [code] goes in `place_opened link`. */
enum class MapsLink(val code: String) {
    PLACE("place"),
    LOCATION("location"),
    NAME("name"),
}

/**
 * A Things to do place on Google Maps (D36, pure): Google's Maps URLs search action, which opens in the browser and
 * needs no key. It's a link out, like the Google Flights ones; the app requests and draws nothing from Google Maps.
 * A place with Google's place id (every live one has it) opens that place, its name as the query the id goes with; one
 * without (the debug fake's) opens at its coordinates, else a search for its name.
 */
object GoogleMapsPlace {
    fun kind(place: Place): MapsLink =
        when {
            place.placeId != null -> MapsLink.PLACE
            place.location != null -> MapsLink.LOCATION
            else -> MapsLink.NAME
        }

    fun url(place: Place): String {
        val location = place.location
        val params =
            when (kind(place)) {
                MapsLink.PLACE -> listOf("query" to place.title, "query_place_id" to checkNotNull(place.placeId))
                MapsLink.LOCATION ->
                    listOf("query" to String.format(Locale.ROOT, COORDINATES, checkNotNull(location).lat, location.lon))
                MapsLink.NAME -> listOf("query" to place.title)
            }
        return LinkConfig.GOOGLE_MAPS_SEARCH_BASE +
            params.joinToString("") { (name, value) -> "&" + name + "=" + URLEncoder.encode(value, Charsets.UTF_8) }
    }

    private const val COORDINATES = "%.6f,%.6f"
}
