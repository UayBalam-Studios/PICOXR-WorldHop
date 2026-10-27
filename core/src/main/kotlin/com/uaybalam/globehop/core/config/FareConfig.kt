package com.uaybalam.globehop.core.config

/** Fares from SerpApi's Google Flights API (D27). */
object FareConfig {
    const val ENDPOINT = "https://serpapi.com/search.json"
    const val ENGINE = "google_flights"

    /** Used when the device locale has no currency or language of its own. */
    const val FALLBACK_CURRENCY = "USD"
    const val FALLBACK_LANGUAGE = "en"

    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 30_000

    /** Results are reused this long, matching SerpApi's own cache, where a repeat is free too. */
    const val CACHE_TTL_MS = 3_600_000L
    const val CACHE_MAX_ENTRIES = 16

    /** Itineraries kept from a response: the best flights first, then the others. */
    const val MAX_OPTIONS = 8

    /** Airline logos (D28): only Google's logo images are fetched, at most this many bytes each. */
    const val LOGO_URL_PREFIX = "https://www.gstatic.com/flights/airline_logos/"
    const val LOGO_MAX_BYTES = 65_536

    /** Decoded logos kept in memory; the files stay in this folder under the app's cache directory. */
    const val LOGO_MEMORY_ENTRIES = 32
    const val LOGO_DIR = "airline_logos"
}
