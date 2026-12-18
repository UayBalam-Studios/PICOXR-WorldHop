package com.uaybalam.worldhop.core.config

import com.uaybalam.worldhop.core.destination.CategoryRule

/**
 * Destination details (D31, FR-40 to FR-45): Wikivoyage's summary for About, and places near the destination airport
 * from SerpApi's Google Maps engine for Things to do, each cached on the device. Requests use FareConfig's timeouts.
 */
object DestinationConfig {
    const val PLACES_ENGINE = "google_maps"
    const val PLACES_SEARCH_TYPE = "search"

    /** The map zoom of the places search around the airport. */
    const val PLACES_ZOOM = 11

    /**
     * Things to do's search, always in English (D59, the human's choice): PlaceCategory reads Google's English place
     * types, so a Chinese UI still searches "Things to do" with `hl=en`, and the places keep their English names.
     */
    const val PLACES_QUERY = "Things to do"
    const val PLACES_LANGUAGE = "en"

    /** Places kept, in the API's order, after those without coordinates or beyond PLACES_MAX_KM are dropped. */
    const val PLACES_MAX = 12
    const val PLACES_MAX_KM = 60.0

    /** A destination's About and its places are each fresh this long; then they load again. */
    const val DESTINATION_TTL_DAYS = 30L
    const val DESTINATION_DIR = "destinations"

    /** Wikivoyage editions asked in the device's language; any other language asks English. */
    val WIKIVOYAGE_LANGUAGES = setOf("en", "es", "de", "fr", "it", "pt", "nl", "pl", "ru", "zh", "ja", "sv", "fi")
    const val WIKIVOYAGE_FALLBACK = "en"

    /**
     * The script or region an edition is asked to write in (D59): Chinese Wikivoyage converts to the mainland's
     * Simplified Chinese for `Accept-Language: zh-cn`.
     */
    val WIKIVOYAGE_VARIANTS = mapOf("zh" to "zh-cn")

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

    /*
     * PlaceCategory's rules (FR-43; the human's set, 2026-11-04), matched on a place's type ids. The live answers had
     * `type_ids` on 1 place in 20 and `types` ("Boat tour agency") on all, so ids also come from the types. A place is
     * in each category one of its ids matches, but for the amenities (below). Ids match by substring, tokens as a whole `_`-separated word, and an
     * exclude vetoes the id. Where a substring would catch the wrong ids, the word is a token instead: "convent" is in
     * "convention_center", "market" in "marketing_agency" and "mall" in "small_engine_repair". Tours match agencies and
     * operators only, and "tourist_attraction" is in no category, so a place that's only an attraction shows under All.
     * Food, Shopping and Nightlife are amenities: PlaceCategory counts them only for a place in no other category.
     */
    val FOOD =
        CategoryRule(
            ids =
                listOf(
                    "restaurant", "cafe", "coffee", "bakery", "brewery", "brewpub", "winery", "food", "pizza", "taqueria",
                    "bistro", "ice_cream", "dessert", "chocolate", "juice", "tea_house", "farmers_market",
                ),
            tokens = listOf("grill", "deli", "diner"),
        )
    val MUSEUMS = CategoryRule(ids = listOf("museum", "gallery", "planetarium", "exhibit"))
    val LANDMARKS =
        CategoryRule(
            ids =
                listOf(
                    "landmark", "monument", "memorial", "historic", "heritage", "castle", "fortress", "palace", "ruins",
                    "archaeolog", "church", "cathedral", "basilica", "chapel", "temple", "mosque", "synagogue", "shrine",
                    "monastery", "abbey", "plaza", "observation_deck", "scenic", "vista", "lookout", "viewpoint",
                    "lighthouse", "statue", "obelisk",
                ),
            tokens = listOf("fort", "tower", "bridge", "mission", "square", "convent"),
            // An "archaeological_museum" or a "heritage_museum" is a museum.
            excludes = listOf("museum"),
        )
    val PARKS =
        CategoryRule(
            ids =
                listOf(
                    "nature", "hiking", "botanical", "arboretum", "wildlife", "forest", "waterfall", "canyon", "volcano",
                    "lagoon", "cave", "preserve", "reserve",
                ),
            tokens = listOf("park", "garden", "lake", "trail", "mountain"),
            excludes =
                listOf(
                    "amusement", "theme_park", "water_park", "car_park", "rv_park", "business_park", "industrial", "skate",
                    "trailer", "park_and_ride", "beer_garden", "garden_center",
                ),
        )
    val BEACHES = CategoryRule(ids = listOf("beach"))
    val TOURS = CategoryRule(ids = listOf("tour_agency", "tour_operator", "excursion"))
    val SHOPPING =
        CategoryRule(
            ids = listOf("shopping", "supermarket", "souvenir", "gift_shop", "boutique", "store", "outlet", "handicraft", "bazaar"),
            tokens = listOf("market", "mall"),
            excludes = listOf("hotel"),
        )
    val NIGHTLIFE =
        CategoryRule(
            ids =
                listOf(
                    "night_club", "nightclub", "live_music", "cocktail", "karaoke", "casino", "jazz_club", "comedy_club",
                    "dance_club", "beer_garden", "beer_hall",
                ),
            tokens = listOf("bar", "pub", "lounge", "tavern", "cantina"),
            excludes = listOf("juice", "snack", "salad", "sushi", "coffee", "espresso"),
        )
    val ENTERTAINMENT =
        CategoryRule(
            ids =
                listOf(
                    "zoo", "aquarium", "amusement", "theme_park", "water_park", "theater", "theatre", "cinema", "stadium",
                    "arena", "bowling", "escape_room", "go_kart", "mini_golf", "miniature_golf",
                ),
            // A shark dive's "amusement_ride_supplier" sells rides; it isn't one.
            excludes = listOf("supplier"),
        )
    val HOTELS =
        CategoryRule(
            ids = listOf("hotel", "resort", "hostel", "motel", "bed_and_breakfast", "guest_house", "lodging"),
            tokens = listOf("inn", "lodge"),
        )
    val TRANSIT =
        CategoryRule(
            ids =
                listOf(
                    "train_station", "railway_station", "bus_station", "bus_terminal", "transit_station", "subway_station",
                    "metro_station", "light_rail", "tramway", "ferry", "cable_car", "funicular",
                ),
            tokens = listOf("tram"),
        )
}
