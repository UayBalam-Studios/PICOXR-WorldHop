package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.trip.BlockReason
import com.uaybalam.globehop.core.trip.TripCheck

/** What the status line says (UI-05), in its priority order: loading, data failure, the trip check. */
sealed interface SearchStatus {
    data object Loading : SearchStatus

    data object DataFailed : SearchStatus

    data class Blocked(val reason: BlockReason) : SearchStatus

    /** NO_DEPARTURE right after a recent search whose dates had passed (FR-19). */
    data object DatesPassed : SearchStatus

    data object Ready : SearchStatus

    /** For `state status=…` (debug). */
    val code: String
        get() =
            when (this) {
                Loading -> "LOADING"
                DataFailed -> "DATA_FAILED"
                is Blocked -> reason.name
                DatesPassed -> "DATES_PASSED"
                Ready -> "READY"
            }

    companion object {
        fun of(airports: AirportsState, check: TripCheck, datesPassed: Boolean = false): SearchStatus =
            when {
                airports is AirportsState.Loading -> Loading
                airports is AirportsState.Failed -> DataFailed
                check is TripCheck.Blocked && check.reason == BlockReason.NO_DEPARTURE && datesPassed -> DatesPassed
                check is TripCheck.Blocked -> Blocked(check.reason)
                else -> Ready
            }
    }
}
