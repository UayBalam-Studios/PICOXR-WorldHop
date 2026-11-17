package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.trip.BlockReason
import com.uaybalam.globehop.core.trip.TripCheck

/**
 * What the status line says (UI-05), in its priority order: loading, data failure, the trip check. Two of the trip's
 * NO_FROM states have their own sentence (D43): with To chosen, [DestinationSet] names it; with neither airport and the
 * landmark shelf showing, [ShelfPrompt] points at the shelf (board 21).
 */
sealed interface SearchStatus {
    data object Loading : SearchStatus

    data object DataFailed : SearchStatus

    data class Blocked(val reason: BlockReason) : SearchStatus

    /** NO_DEPARTURE right after a recent search whose dates had passed (FR-19). */
    data object DatesPassed : SearchStatus

    data object Ready : SearchStatus

    /** From and To are empty and the landmark shelf shows (board 21): pick a landmark, or an airport on the globe. */
    data object ShelfPrompt : SearchStatus

    /** To is chosen and From isn't (board 24): "[to] is your destination", now From. */
    data class DestinationSet(val to: String) : SearchStatus

    /** For `state status=…` (debug). */
    val code: String
        get() =
            when (this) {
                Loading -> "LOADING"
                DataFailed -> "DATA_FAILED"
                is Blocked -> reason.name
                DatesPassed -> "DATES_PASSED"
                Ready -> "READY"
                ShelfPrompt -> "SHELF_PROMPT"
                is DestinationSet -> "DESTINATION_SET"
            }

    companion object {
        /** [to] is the trip's To; [shelfShowing] whether the landmark shelf's window shows (not its preview). */
        fun of(
            airports: AirportsState,
            check: TripCheck,
            datesPassed: Boolean = false,
            to: String? = null,
            shelfShowing: Boolean = false,
        ): SearchStatus =
            when {
                airports is AirportsState.Loading -> Loading
                airports is AirportsState.Failed -> DataFailed
                check is TripCheck.Blocked && check.reason == BlockReason.NO_DEPARTURE && datesPassed -> DatesPassed
                check is TripCheck.Blocked && check.reason == BlockReason.NO_FROM && to != null -> DestinationSet(to)
                check is TripCheck.Blocked && check.reason == BlockReason.NO_FROM && shelfShowing -> ShelfPrompt
                check is TripCheck.Blocked -> Blocked(check.reason)
                else -> Ready
            }
    }
}
