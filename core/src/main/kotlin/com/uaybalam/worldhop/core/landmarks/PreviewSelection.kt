package com.uaybalam.worldhop.core.landmarks

/**
 * What the landmark preview shows (D43, boards 22–23): [landmarkId] of the city [cityId], whose "Fly into" has
 * [airport] chosen. A card opens its landmark flying into its city's first airport; "More in …" and "Fly into" change
 * one of them within the city.
 */
data class PreviewSelection(val cityId: String, val landmarkId: String, val airport: String) {
    /** Another of the city's landmarks; null when [id] isn't one. The airport stays. */
    fun withLandmark(id: String, catalog: ShelfCatalog): PreviewSelection? =
        catalog.city(cityId)?.takeIf { city -> city.landmarks.any { it.id == id } }?.let { copy(landmarkId = id) }

    /** Another of the city's airports; null when [iata] isn't one. */
    fun withAirport(iata: String, catalog: ShelfCatalog): PreviewSelection? =
        catalog.city(cityId)?.takeIf { it.hasAirport(iata) }?.let { copy(airport = iata) }

    companion object {
        fun of(card: ShelfCard) = PreviewSelection(card.city.id, card.landmark.id, card.city.primary.iata)
    }
}
