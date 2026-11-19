package com.uaybalam.globehop.core.tour

/**
 * Whether the first-flight tour (D44) opens by itself, kept as `tour` in `globehop_prefs`. [PENDING] shows the welcome at
 * every launch until Skip ([SKIPPED]) or the last card ([DONE]); [EXISTING] marks an install that already had data when
 * the tour arrived, which gets it from Settings only.
 */
enum class TourRecord(val code: String) {
    PENDING("pending"),
    SKIPPED("skipped"),
    DONE("done"),
    EXISTING("existing"),
    ;

    companion object {
        /** The record a stored code names; null for a missing or unknown one, which is decided again. */
        fun of(code: String?): TourRecord? = entries.firstOrNull { it.code == code }

        /**
         * The record an install gets the first time it runs with the tour (the human's choice, 2026-11-18): only a fresh
         * install gets the tour by itself, one with no trip.json ([tripFile]), no recent searches and no saved trips.
         */
        fun firstSight(tripFile: Boolean, recents: Int, savedTrips: Int): TourRecord =
            if (!tripFile && recents == 0 && savedTrips == 0) PENDING else EXISTING
    }
}
