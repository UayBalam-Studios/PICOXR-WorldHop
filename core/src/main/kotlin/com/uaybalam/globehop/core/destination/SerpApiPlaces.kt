package com.uaybalam.globehop.core.destination

import com.uaybalam.globehop.core.config.DestinationConfig
import com.uaybalam.globehop.core.config.FareConfig
import com.uaybalam.globehop.core.math.Geo
import com.uaybalam.globehop.core.math.LatLon
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import java.net.URLEncoder
import java.util.Locale

/** A places search's answer: the places in the API's order, or SerpApi's [error]. */
data class PlacesResult(val places: List<Place>, val error: String? = null)

/**
 * SerpApi's Google Maps engine (D31, FR-43; serpapi.com/google-maps-api): the search for things to do around the
 * destination airport, and its `local_results` read into [Place]s. A place's ids are its `type_ids`, else its `types`
 * turned into ids ("Boat tour agency" → `boat_tour_agency`); its photo is `serpapi_thumbnail` when that host is
 * allowed, else `thumbnail` when that one is.
 */
object SerpApiPlaces {
    private val json = Json { ignoreUnknownKeys = true }
    private val KEY_PARAM = Regex("([?&])api_key=[^&]*")
    private val NOT_ID = Regex("[^a-z0-9]+")

    /**
     * The search URL around [airport]: `ll` holds its coordinates to 4 decimals and the zoom. [apiKey] comes last; see
     * [redacted].
     */
    fun url(airport: LatLon, query: String, language: String, apiKey: String): String {
        val zoom = DestinationConfig.PLACES_ZOOM
        val center = String.format(Locale.ROOT, "@%.4f,%.4f,%dz", airport.lat, airport.lon, zoom)
        val params =
            listOf(
                "engine" to DestinationConfig.PLACES_ENGINE,
                "type" to DestinationConfig.PLACES_SEARCH_TYPE,
                "q" to query,
                "ll" to center,
                "hl" to language,
                "api_key" to apiKey,
            )
        val encoded = params.joinToString("&") { (name, value) -> name + "=" + URLEncoder.encode(value, Charsets.UTF_8) }
        return FareConfig.ENDPOINT + "?" + encoded
    }

    /** [url] with its key masked, for logs. */
    fun redacted(url: String): String = url.replace(KEY_PARAM, "$1api_key=REDACTED")

    /**
     * The response [body]'s places, in the API's order; missing fields read as absent, and SerpApi's `error` goes to
     * [PlacesResult.error].
     *
     * @throws IllegalArgumentException when [body] isn't a JSON object.
     */
    fun parse(body: String): PlacesResult {
        val root =
            runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull()
                ?: throw IllegalArgumentException("not a JSON object")
        return PlacesResult(places = root.array("local_results").mapNotNull(::place), error = root.string("error"))
    }

    /**
     * The places Things to do shows (FR-43): those with coordinates within PLACES_MAX_KM of [airport], in the API's
     * order, at most PLACES_MAX.
     */
    fun nearby(places: List<Place>, airport: LatLon): List<Place> =
        places
            .filter { place ->
                val location = place.location
                location != null && Geo.distanceKm(airport, location) <= DestinationConfig.PLACES_MAX_KM
            }.take(DestinationConfig.PLACES_MAX)

    /** "Boat tour agency" → `boat_tour_agency`. */
    fun typeId(type: String): String = type.lowercase(Locale.ROOT).replace(NOT_ID, "_").trim('_')

    private fun place(element: JsonElement): Place? {
        val result = element as? JsonObject ?: return null
        val title = result.string("title")?.takeIf { it.isNotBlank() } ?: return null
        val coordinates = result.obj("gps_coordinates")
        val ids = result.strings("type_ids").ifEmpty { result.strings("types").map(::typeId) }
        val photos = listOfNotNull(result.string("serpapi_thumbnail"), result.string("thumbnail"))
        return Place(
            title = title,
            type = result.string("type"),
            typeIds = ids,
            lat = coordinates?.double("latitude"),
            lon = coordinates?.double("longitude"),
            rating = result.double("rating"),
            reviews = result.int("reviews"),
            placeId = result.string("place_id"),
            photoUrl = photos.firstOrNull(PhotoUrls::allowed),
        )
    }
}
