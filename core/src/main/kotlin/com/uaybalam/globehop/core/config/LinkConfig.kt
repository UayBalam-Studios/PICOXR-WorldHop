package com.uaybalam.globehop.core.config

import com.uaybalam.globehop.core.links.FlightProvider

/** Results links (FR-06, D-06, OQ-01). */
object LinkConfig {
    const val GOOGLE_FLIGHTS_BASE = "https://www.google.com/travel/flights?q="

    /** Set from the human's device checks; a provider set to false disappears from Settings (Phase 3). */
    val ENABLED: Map<FlightProvider, Boolean> = mapOf(FlightProvider.GOOGLE_FLIGHTS to true)

    val DEFAULT_PROVIDER = FlightProvider.GOOGLE_FLIGHTS
}
