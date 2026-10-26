package com.uaybalam.globehop.core.config

/** Trip rules and search limits (FR-03, FR-04, FR-07, FR-19, D-20). */
object TripConfig {
    const val MIN_PASSENGERS = 1
    const val MAX_PASSENGERS = 9

    /** Dates may be at most this many days after today. */
    const val MAX_DAYS_AHEAD = 330L

    /** A second Search flights within this many ms of a started search is ignored. */
    const val SEARCH_REPEAT_MS = 1500L

    /** recents.json keeps this many searches (FR-19). */
    const val MAX_RECENTS = 8

    /** trip.json is written this long after the draft's last change (FR-19). */
    const val SAVE_DELAY_MS = 500L
}
