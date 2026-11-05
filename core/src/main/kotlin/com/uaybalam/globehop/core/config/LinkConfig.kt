package com.uaybalam.globehop.core.config

import com.uaybalam.globehop.core.links.FlightProvider

/** Results links (FR-06, D-06, OQ-01). */
object LinkConfig {
    const val GOOGLE_FLIGHTS_BASE = "https://www.google.com/travel/flights?q="

    /** One itinerary on Google Flights (D28): its `tfs` state follows (GoogleFlightsItinerary). */
    const val GOOGLE_FLIGHTS_ITINERARY_BASE = "https://www.google.com/travel/flights/search?tfs="
    /** A Things to do place on Google Maps (D36): Maps URLs' search action; `query` and `query_place_id` follow. */
    const val GOOGLE_MAPS_SEARCH_BASE = "https://www.google.com/maps/search/?api=1"
    const val KAYAK_BASE = "https://www.kayak.com/flights/"
    const val SKYSCANNER_BASE = "https://www.skyscanner.com/transport/flights/"

    /**
     * Set from the human's device checks (Phases 2–3): a provider set to false disappears from Settings, and a stored
     * choice of it falls back to [DEFAULT_PROVIDER].
     */
    val ENABLED: Map<FlightProvider, Boolean> =
        mapOf(
            FlightProvider.GOOGLE_FLIGHTS to true,
            FlightProvider.KAYAK to true,
            FlightProvider.SKYSCANNER to true,
        )

    val DEFAULT_PROVIDER = FlightProvider.GOOGLE_FLIGHTS
}
