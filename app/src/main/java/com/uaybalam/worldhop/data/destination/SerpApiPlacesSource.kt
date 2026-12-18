package com.uaybalam.worldhop.data.destination

import com.uaybalam.worldhop.core.destination.Place
import com.uaybalam.worldhop.core.destination.SerpApiPlaces
import com.uaybalam.worldhop.core.math.LatLon
import java.net.HttpURLConnection
import java.net.URL

/**
 * Places from SerpApi's Google Maps engine (D31, FR-43): one search per request. The URL carries [apiKey], so it's
 * never logged; SerpApiPlaces.redacted gives a loggable copy. "No results" counts as an empty answer, not a failure.
 */
class SerpApiPlacesSource(private val apiKey: String) {
    /** The search around [airport] for [query] in [language], in the API's order. Blocking. */
    fun places(airport: LatLon, query: String, language: String): DestinationResponse<List<Place>> =
        DestinationHttp.guarded {
            val reply = DestinationHttp.get(URL(SerpApiPlaces.url(airport, query, language, apiKey)), userAgent = null)
            when (reply.code) {
                HttpURLConnection.HTTP_UNAUTHORIZED -> DestinationResponse.Failed(DestinationFailure.UNAUTHORIZED)
                DestinationHttp.TOO_MANY_REQUESTS -> DestinationResponse.Failed(DestinationFailure.RATE_LIMITED)
                !in DestinationHttp.OK_RANGE -> DestinationResponse.Failed(DestinationFailure.HTTP, reply.code.toString())
                else -> {
                    val result = SerpApiPlaces.parse(reply.body)
                    val error = result.error
                    when {
                        error == null || result.places.isNotEmpty() -> DestinationResponse.Ok(result.places)
                        error.contains(NO_RESULTS) -> DestinationResponse.Ok(emptyList())
                        else -> DestinationResponse.Failed(DestinationFailure.API, error)
                    }
                }
            }
        }

    private companion object {
        /** SerpApi's answer when Google found nothing: `Google hasn't returned any results for this query.` */
        const val NO_RESULTS = "hasn't returned any results"
    }
}
