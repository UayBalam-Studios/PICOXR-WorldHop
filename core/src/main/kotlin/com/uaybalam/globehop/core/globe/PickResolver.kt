package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.trip.SelectSource

/** What one pinch resolves to (FR-10). */
sealed interface PickResult {
    data class Select(val iata: String, val source: SelectSource) : PickResult

    data class ShowList(val list: CandidateList) : PickResult

    /** Phase 2: the "No airports here" snack at every level (zooming in on the spot arrives in Phase 4). */
    data object None : PickResult
}

/** FR-10's rules: one candidate selects it, several open a list of the nearest LIST_MAX, none shows a message. */
object PickResolver {
    fun resolve(hit: LatLon, candidates: List<Airport>): PickResult =
        when (candidates.size) {
            0 -> PickResult.None
            1 -> PickResult.Select(candidates.single().iata, SelectSource.GLOBE)
            else -> PickResult.ShowList(CandidateList(hit, candidates.take(GlobeConfig.LIST_MAX), candidates.size))
        }
}
