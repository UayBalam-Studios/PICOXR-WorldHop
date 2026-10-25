package com.uaybalam.globehop.core.links

import com.uaybalam.globehop.core.config.LinkConfig
import com.uaybalam.globehop.core.trip.TripType
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.format.DateTimeFormatter

/**
 * Results links (FR-06, pure). Providers don't document these formats (OQ-01); the human checks each on the headset.
 * Dates are ISO `yyyy-MM-dd`.
 */
object FlightLinkBuilder {
    private val ISO = DateTimeFormatter.ISO_LOCAL_DATE

    fun build(provider: FlightProvider, query: LinkQuery): String =
        when (provider) {
            FlightProvider.GOOGLE_FLIGHTS -> googleFlights(query)
        }

    /** The link's host, for `link_built host`. */
    fun host(url: String): String? = runCatching { URI(url).host }.getOrNull()

    /**
     * `Flights from {FROM} to {TO} on {DEP}`, then ` returning {RET}` or ` one way`, then ` {N} adults` from two
     * passengers, URL-encoded with spaces as `+`.
     */
    private fun googleFlights(q: LinkQuery): String {
        val text = StringBuilder("Flights from ${q.from} to ${q.to} on ${ISO.format(q.departure)}")
        if (q.tripType == TripType.ROUND_TRIP) {
            text.append(" returning ").append(ISO.format(checkNotNull(q.returnDate)))
        } else {
            text.append(" one way")
        }
        if (q.passengers >= 2) text.append(" ${q.passengers} adults")
        return LinkConfig.GOOGLE_FLIGHTS_BASE + URLEncoder.encode(text.toString(), StandardCharsets.UTF_8)
    }
}
