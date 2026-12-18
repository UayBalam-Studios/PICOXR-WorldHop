package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.trip.SelectSource

/** What one pinch resolves to (FR-10). */
sealed interface PickResult {
    data class Select(val iata: String, val source: SelectSource) : PickResult

    data class ShowList(val list: CandidateList) : PickResult

    /** Nothing here at L0–L2: zoom in one level, centered on the pinch. */
    data object Zoom : PickResult

    /** Nothing here at L3: the "No airports here" snack. */
    data object None : PickResult
}

/**
 * FR-10's rules at [level]: one candidate selects it, several open a list of the nearest LIST_MAX (with "Zoom in
 * here" below L3), none zooms in on the spot, or at L3 shows a message.
 */
object PickResolver {
    fun resolve(hit: LatLon, candidates: List<Airport>, level: Int): PickResult {
        val zoomable = level < LevelSpecs.MAX_LEVEL
        return when (candidates.size) {
            0 -> if (zoomable) PickResult.Zoom else PickResult.None
            1 -> PickResult.Select(candidates.single().iata, SelectSource.GLOBE)
            else -> PickResult.ShowList(CandidateList(hit, candidates.take(GlobeConfig.LIST_MAX), candidates.size, zoomable))
        }
    }
}
