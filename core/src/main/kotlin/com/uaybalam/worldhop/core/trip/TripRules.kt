package com.uaybalam.worldhop.core.trip

import com.uaybalam.worldhop.core.config.TripConfig
import java.time.LocalDate

/** The result of [TripRules.check]. */
sealed interface TripCheck {
    data object Ready : TripCheck

    data class Blocked(val reason: BlockReason) : TripCheck
}

/**
 * Trip rules (FR-04, D-20, pure): departure ≥ today, every date ≤ today + MAX_DAYS_AHEAD, return ≥ departure
 * (a same-day return is fine). `today` is the device's local date, passed in.
 */
object TripRules {
    fun check(draft: TripDraft, today: LocalDate): TripCheck {
        val last = today.plusDays(TripConfig.MAX_DAYS_AHEAD)
        val departure = draft.departure
        val returnDate = draft.returnDate
        val reason =
            when {
                draft.from == null -> BlockReason.NO_FROM
                draft.to == null -> BlockReason.NO_TO
                draft.from == draft.to -> BlockReason.SAME_AIRPORT
                departure == null -> BlockReason.NO_DEPARTURE
                departure < today -> BlockReason.DEPARTURE_PAST
                departure > last || (returnDate != null && returnDate > last) -> BlockReason.TOO_FAR_AHEAD
                draft.tripType == TripType.ROUND_TRIP && returnDate == null -> BlockReason.NO_RETURN
                returnDate != null && returnDate < departure -> BlockReason.RETURN_BEFORE_DEPARTURE
                else -> return TripCheck.Ready
            }
        return TripCheck.Blocked(reason)
    }

    /**
     * Phase 3 restore: a departure in the past or beyond the window clears both dates; a return before the
     * departure or beyond the window clears the return.
     */
    fun sanitize(draft: TripDraft, today: LocalDate): TripDraft {
        val last = today.plusDays(TripConfig.MAX_DAYS_AHEAD)
        val departure = draft.departure ?: return draft.copy(returnDate = null)
        if (departure < today || departure > last) return draft.copy(departure = null, returnDate = null)
        val returnDate = draft.returnDate ?: return draft
        return if (returnDate < departure || returnDate > last) draft.copy(returnDate = null) else draft
    }
}
