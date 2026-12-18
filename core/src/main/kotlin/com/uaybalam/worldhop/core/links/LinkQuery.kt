package com.uaybalam.worldhop.core.links

import com.uaybalam.worldhop.core.trip.TripDraft
import com.uaybalam.worldhop.core.trip.TripType
import java.time.LocalDate

/** What a results link carries (FR-06). [returnDate] is null for a one-way trip. */
data class LinkQuery(
    val from: String,
    val to: String,
    val tripType: TripType,
    val departure: LocalDate,
    val returnDate: LocalDate?,
    val passengers: Int,
) {
    companion object {
        /** The query for a draft that passed [com.uaybalam.worldhop.core.trip.TripRules.check]. */
        fun of(draft: TripDraft): LinkQuery =
            LinkQuery(
                from = checkNotNull(draft.from),
                to = checkNotNull(draft.to),
                tripType = draft.tripType,
                departure = checkNotNull(draft.departure),
                returnDate = if (draft.tripType == TripType.ROUND_TRIP) draft.returnDate else null,
                passengers = draft.passengers,
            )
    }
}
