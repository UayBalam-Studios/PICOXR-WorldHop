package com.uaybalam.globehop.core.config

/**
 * Destination details (D31, FR-40 to FR-45): Wikivoyage's summary for About, and places near the destination airport
 * from SerpApi's Google Maps engine for Things to do, each cached on the device. Requests use FareConfig's timeouts.
 */
object DestinationConfig {
    const val PLACES_ENGINE = "google_maps"
    const val PLACES_SEARCH_TYPE = "search"

    /** The map zoom of the places search around the airport. */
    const val PLACES_ZOOM = 11

    /** Places kept, in the API's order, after those without coordinates or beyond PLACES_MAX_KM are dropped. */
    const val PLACES_MAX = 12
    const val PLACES_MAX_KM = 60.0

    /** A destination's About and its places are each fresh this long; then they load again. */
    const val DESTINATION_TTL_DAYS = 30L
    const val DESTINATION_DIR = "destinations"

    /** About's summary shows at most this many lines. */
    const val ABOUT_MAX_LINES = 4

    /** Wikivoyage editions asked in the device's language; any other language asks English. */
    val WIKIVOYAGE_LANGUAGES = setOf("en", "es", "de", "fr", "it", "pt", "nl", "pl", "ru", "zh", "ja", "sv", "fi")
    const val WIKIVOYAGE_FALLBACK = "en"

    /**
     * Wikivoyage's REST page summary, `https://<lang>.wikivoyage.org/api/rest_v1/page/summary/<title>`, which answered
     * on 2026-10-28 (§4.2), so the Action API isn't needed.
     */
    const val WIKIVOYAGE_HOST_SUFFIX = ".wikivoyage.org"
    const val WIKIVOYAGE_SUMMARY_PATH = "/api/rest_v1/page/summary/"

    /** Wikimedia asks API clients to identify themselves; `%s` is the app's version name. */
    const val USER_AGENT_FORMAT = "GlobeHop/%s (+https://github.com/UayBalam-Studios)"

    /**
     * The only hosts photos come from (FR-45), as the live responses used them on 2026-10-28: SerpApi's copy of a
     * place's photo (`serpapi_thumbnail`), Google's original (`thumbnail`), and the city images Google Flights returns
     * with a fares search (`airports[0].arrival[0].image`), served from encrypted-tbn0 to encrypted-tbn3.
     */
    val PHOTO_HOSTS =
        setOf(
            "serpapi.com",
            "lh3.googleusercontent.com",
            "encrypted-tbn0.gstatic.com",
            "encrypted-tbn1.gstatic.com",
            "encrypted-tbn2.gstatic.com",
            "encrypted-tbn3.gstatic.com",
        )

    /**
     * A photo's largest download. Both live photo fields served 1000×1000 JPEGs of 125 KB to 2.3 MB (SJD, 2026-10-28):
     * the prompt's 256 KB fit 8 of SJD's 12 places, and this fits 11; the 2.3 MB one shows the blank fill.
     */
    const val PHOTO_MAX_BYTES = 524_288

    /** Photos are decoded so their long side is at most this many pixels. */
    const val PHOTO_MAX_PX = 480
    const val PHOTO_MEMORY_ENTRIES = 24
    const val PHOTO_DIR = "place_photos"

    /**
     * PlaceCategory's rules (FR-43), tried in this order on a place's type ids: a beach, then food, then a tour, else a
     * sight. Ids match by substring, except FOOD_TOKENS, which must be a whole `_`-separated word. The live answers had
     * `type_ids` on 1 place in 20 and `types` ("Boat tour agency") on all, so ids also come from the types. Tours match
     * agencies and operators only: "tourist_attraction" is a sight.
     */
    val BEACH_IDS = listOf("beach")
    val FOOD_IDS = listOf("restaurant", "cafe", "coffee", "bakery", "brewery", "brewpub", "winery", "food", "market")
    val FOOD_TOKENS = listOf("bar")
    val TOUR_IDS = listOf("tour_agency", "tour_operator")
}
