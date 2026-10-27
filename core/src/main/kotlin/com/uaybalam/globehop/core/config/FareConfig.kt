package com.uaybalam.globehop.core.config

/** Fares from SerpApi's Google Flights API (D27). */
object FareConfig {
    const val ENDPOINT = "https://serpapi.com/search.json"
    const val ENGINE = "google_flights"

    /** Used when the device locale has no currency or language of its own. */
    const val FALLBACK_CURRENCY = "USD"
    const val FALLBACK_LANGUAGE = "en"

    /** The trip must stay ready and unchanged this long before a search is spent (the free plan has 250 a month). */
    const val FETCH_DEBOUNCE_MS = 1000L

    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 30_000

    /** Results are reused this long, matching SerpApi's own cache, where a repeat is free too. */
    const val CACHE_TTL_MS = 3_600_000L
    const val CACHE_MAX_ENTRIES = 16

    /** Itineraries kept from a response: the best flights first, then the others. */
    const val MAX_OPTIONS = 8
}
