package com.uaybalam.globehop.core.config

/** The first-flight tour (V2 round 3, D44): boards 25–29 and 20 in docs/ui. Where the cards sit is in GlobeLayoutConfig. */
object TourConfig {
    /** How long after the globe's first build the welcome shows, so it follows the globe in. */
    const val LAUNCH_DELAY_MS = 600L

    /** How long after step 3 starts the date panel opens by itself, so the route's fly-to shows first. */
    const val DATES_DELAY_MS = 900L
}
