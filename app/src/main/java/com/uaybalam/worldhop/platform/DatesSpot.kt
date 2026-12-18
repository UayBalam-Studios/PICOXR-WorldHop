package com.uaybalam.worldhop.platform

/**
 * Where the date panel shows (the human, 2026-11-29: "the calendar view should appear on the right, overlaying on top of
 * the landmark window"): over the window on the globe's right, the landmark windows first while two swap, or beside the
 * globe when there's none (null). Pure.
 */
object DatesSpot {
    private val ORDER = listOf(RightSpot.PREVIEW, RightSpot.SHELF, RightSpot.PICKS, RightSpot.FARES, RightSpot.TRIPS)

    fun over(open: Set<RightSpot>): RightSpot? = ORDER.firstOrNull { it in open }
}
