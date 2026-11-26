package com.uaybalam.globehop.core.landmarks

import com.uaybalam.globehop.core.airports.TextNorm

/**
 * One card of the shelf's grid (board 39): [landmark] in [city]. A pinch opens it in the preview. Its foot reads "SEA",
 * or "LAX +4" with [moreAirports], beside small pictures of the city's [others].
 */
data class ShelfCard(val city: ShelfCity, val landmark: Landmark) {
    val moreAirports: Int get() = city.airports.size - 1

    /**
     * The city's landmarks but this card's own, in the file's order. A search gives a card per matching landmark, so
     * the card's own isn't always the city's lead.
     */
    val others: List<Landmark> = city.landmarks.filter { it.id != landmark.id }
}

/**
 * The shelf's grid, pure (D43). Without a search there's a card per city, its first landmark, in the file's order,
 * for the chosen [ShelfRegion] (null is All). A search looks at every region and gives a card per landmark whose name,
 * city, place line or airports match: every word typed must start a word of them, accents and case aside (TextNorm,
 * the airport search's), so "alcala" finds the Puerta de Alcalá and "sea" the Space Needle.
 */
object LandmarkShelf {
    /** The regions that have cities, in the filter's order. */
    fun regions(catalog: ShelfCatalog): List<ShelfRegion> {
        val present = catalog.cities.map { it.region }.toSet()
        return ShelfRegion.entries.filter { it in present }
    }

    fun cards(catalog: ShelfCatalog, region: ShelfRegion?, query: String): List<ShelfCard> {
        val words = TextNorm.normalize(query).split(' ').filter { it.isNotEmpty() }
        if (words.isEmpty()) {
            return catalog.cities.filter { region == null || it.region == region }.map { ShelfCard(it, it.lead) }
        }
        return catalog.cities.flatMap { city ->
            city.landmarks.filter { matches(words, city, it) }.map { ShelfCard(city, it) }
        }
    }

    private fun matches(words: List<String>, city: ShelfCity, landmark: Landmark): Boolean {
        val haystack =
            TextNorm.normalize(
                listOf(landmark.name, city.name, city.place)
                    .plus(city.airports.flatMap { listOf(it.iata, it.label) })
                    .joinToString(" "),
            ).split(' ')
        return words.all { word -> haystack.any { it.startsWith(word) } }
    }
}
