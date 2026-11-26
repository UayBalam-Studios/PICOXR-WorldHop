package com.uaybalam.globehop.core.config

/** The first-flight tour (V2 round 3, D44): boards 25–29 and 20 in docs/ui. Where the cards sit is in GlobeLayoutConfig. */
object TourConfig {
    /** How long after the globe's first build the welcome shows, so it follows the globe in. */
    const val LAUNCH_DELAY_MS = 600L

    /** How long after the dates step starts the date panel opens by itself, so the route's fly-to shows first. */
    const val DATES_DELAY_MS = 900L

    /**
     * How long a card waits for Chupi to land on its perch and show it in its box (D51) before it shows beside the globe
     * instead: Chupi flies in, greets, then crosses to its perch, which opens only once it's asked for.
     */
    const val CHUPI_WAIT_MS = 12_000L
}
