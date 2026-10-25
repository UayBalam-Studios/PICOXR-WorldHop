package com.uaybalam.globehop.core.trip

/** Why Search flights is disabled, in the order [TripRules.check] tests them (FR-04). Each has a UI-05 line. */
enum class BlockReason {
    NO_FROM,
    NO_TO,
    SAME_AIRPORT,
    NO_DEPARTURE,
    DEPARTURE_PAST,
    TOO_FAR_AHEAD,
    NO_RETURN,
    RETURN_BEFORE_DEPARTURE,
}
