package com.uaybalam.globehop.core.links

import com.uaybalam.globehop.core.config.LinkConfig
import com.uaybalam.globehop.core.trip.TripType
import java.net.URI
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Results links (FR-06, pure). Providers don't document these formats (OQ-01); the human checks each on the headset.
 * Dates are ISO `yyyy-MM-dd`, except Skyscanner's `yyMMdd`.
 */
object FlightLinkBuilder {
    private val ISO = DateTimeFormatter.ISO_LOCAL_DATE
    private val SKYSCANNER_DATE = DateTimeFormatter.ofPattern("yyMMdd", Locale.ROOT)

    fun build(provider: FlightProvider, query: LinkQuery): String =
        when (provider) {
            FlightProvider.GOOGLE_FLIGHTS -> googleFlights(query)
            FlightProvider.KAYAK -> kayak(query)
            FlightProvider.SKYSCANNER -> skyscanner(query)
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

    /** `{FROM}-{TO}/{DEP}`, then `/{RET}` for a round trip and `/{N}adults` from two passengers. */
    private fun kayak(q: LinkQuery): String {
        val url = StringBuilder(LinkConfig.KAYAK_BASE).append(q.from).append('-').append(q.to).append('/').append(ISO.format(q.departure))
        if (q.tripType == TripType.ROUND_TRIP) url.append('/').append(ISO.format(checkNotNull(q.returnDate)))
        if (q.passengers >= 2) url.append('/').append(q.passengers).append("adults")
        return url.toString()
    }

    /** `{from}/{to}/{yyMMdd}/` with lowercase codes, then `{yyMMdd}/` for a round trip, then `?adultsv2={N}`. */
    private fun skyscanner(q: LinkQuery): String {
        val url =
            StringBuilder(LinkConfig.SKYSCANNER_BASE)
                .append(q.from.lowercase(Locale.ROOT)).append('/')
                .append(q.to.lowercase(Locale.ROOT)).append('/')
                .append(SKYSCANNER_DATE.format(q.departure)).append('/')
        if (q.tripType == TripType.ROUND_TRIP) url.append(SKYSCANNER_DATE.format(checkNotNull(q.returnDate))).append('/')
        return url.append("?adultsv2=").append(q.passengers).toString()
    }
}
