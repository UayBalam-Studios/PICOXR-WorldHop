package com.uaybalam.worldhop.core.landmarks

/**
 * The ring on the globe (D43, boards 22–23): the landmark preview's airport, with what its chip names: the shelf city
 * and how many airports it has, so the chip reads "Seattle · SEA" or "Los Angeles · 5 airports".
 */
data class GlobeRing(val iata: String, val city: String, val airports: Int) {
    companion object {
        /**
         * The ring for the preview's [selection], or none: without a preview, without the shelf city, or when its
         * airport is the trip's [from] or [to], whose pin marks it already (board 24).
         */
        fun of(selection: PreviewSelection?, catalog: ShelfCatalog?, from: String?, to: String?): GlobeRing? {
            val shown = selection ?: return null
            if (shown.airport == from || shown.airport == to) return null
            val city = catalog?.city(shown.cityId) ?: return null
            return GlobeRing(shown.airport, city.shownName, city.airports.size)
        }
    }
}
