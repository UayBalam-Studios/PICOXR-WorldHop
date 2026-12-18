package com.uaybalam.worldhop.core.config

/**
 * The landmark shelf (V2 round 2, D43): the cities, place lines, regions, airport labels and facts the shelf and the
 * preview show, from `assets/landmarks/shelf.json` beside `landmarks.json`. Its rules are mirrored in
 * `tools/landmark_editor`, so a change goes in both.
 */
object ShelfConfig {
    const val FILE = "shelf.json"

    /** The shelf's Simplified Chinese, laid over it when the UI is Chinese (D59). */
    const val ZH_FILE = "shelf.zh-Hans.json"
    const val VERSION = 1

    /** A city id is a lowercase slug, like a landmark's (LandmarkConfig.ID). */
    val CITY_ID = LandmarkConfig.ID

    /** A city's airports (the first is its card's) and landmarks (the first is its card's), in the file's order. */
    const val MAX_AIRPORTS = 8
    const val MAX_LANDMARKS = LandmarkConfig.MAX_PER_DESTINATION

    /** Lengths in code points: the card's city line, the preview's place line, a Fly-into label and a fact line. */
    const val MAX_NAME = 32
    const val MAX_PLACE = 48
    const val MAX_LABEL = 24
    const val MAX_FACT = 60

    /**
     * The shelf's pictures, one per model beside it (`landmarks/thumbs/SpaceNeedle.png` for `models/SpaceNeedle.glb`),
     * drawn by `tools/landmark_editor`'s thumbs command; and how many stay decoded in memory.
     */
    const val THUMB_DIR = "thumbs"
    const val THUMB_MEMORY_ENTRIES = 32

    /** The start screen (board 21) opens the shelf this long after the globe shows, once the globe can anchor it. */
    const val LAUNCH_DELAY_MS = 300L

    /** A search logs `shelf_search` once typing pauses this long. */
    const val SEARCH_LOG_DELAY_MS = 500L
}
