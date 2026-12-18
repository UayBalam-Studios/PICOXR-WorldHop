package com.uaybalam.worldhop.data.destination

import com.uaybalam.worldhop.core.destination.About
import com.uaybalam.worldhop.core.destination.Place
import com.uaybalam.worldhop.core.math.LatLon

/** Why a destination part didn't load (FR-44); [code] goes in `destination_failed … reason`. */
enum class DestinationFailure(val code: String) {
    UNAUTHORIZED("http_401"),
    RATE_LIMITED("http_429"),
    HTTP("http"),
    TIMEOUT("timeout"),
    OFFLINE("offline"),
    PARSE("parse"),
    API("api_error"),
    REDIRECT("redirect"),
}

/** A destination part's answer: what was found (About may be none), or why nothing came. */
sealed interface DestinationResponse<out T> {
    data class Ok<T>(val value: T) : DestinationResponse<T>

    data class Failed(val failure: DestinationFailure, val detail: String? = null) : DestinationResponse<Nothing>
}

/**
 * Where a destination's About and places come from (D31): Wikivoyage and SerpApi's Google Maps engine, or a fake in
 * debug builds (DATA-22). Both calls block, so they run on Dispatchers.IO.
 */
interface DestinationSource {
    /** `destination_loaded source`: `network`, or `fake`. */
    val name: String

    /** Whether its answers are kept on disk; the fake's aren't, so switching back to the network finds none. */
    val cached: Boolean

    /** Whether it can find places at all: the network's needs the user's SerpApi key (D60). */
    val placesOn: Boolean get() = true

    /** About [iata]'s city: the first of [titles] with a standard Wikivoyage article in [language], or `Ok(null)`. */
    fun about(iata: String, language: String, titles: List<String>): DestinationResponse<About?>

    /** The places search around [iata]'s [airport] for [query] in [language], in the API's order, unfiltered. */
    fun places(iata: String, airport: LatLon, query: String, language: String): DestinationResponse<List<Place>>
}
