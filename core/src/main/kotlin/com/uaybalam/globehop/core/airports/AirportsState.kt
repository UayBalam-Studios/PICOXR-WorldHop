package com.uaybalam.globehop.core.airports

/** Why the airport data couldn't be loaded (F6). */
enum class AirportsFailure { MISSING_FILE, READ_ERROR, BAD_HEADER, TOO_FEW_ROWS }

/** What the airport repository exposes (FR-01). */
sealed interface AirportsState {
    data object Loading : AirportsState

    class Ready(val index: AirportIndex, val skipped: Int) : AirportsState

    data class Failed(val reason: AirportsFailure) : AirportsState
}
