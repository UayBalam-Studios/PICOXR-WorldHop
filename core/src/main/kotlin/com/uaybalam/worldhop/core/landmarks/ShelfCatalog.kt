package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.config.ShelfConfig

/**
 * A region of the shelf's filter (D43), in the filter's order: the board's Americas, Europe, Asia and Middle East, then
 * the two its cities don't reach yet. The filter shows only the regions that have cities.
 */
enum class ShelfRegion(val code: String) {
    AMERICAS("americas"),
    EUROPE("europe"),
    ASIA("asia"),
    MIDDLE_EAST("middle_east"),
    AFRICA("africa"),
    OCEANIA("oceania"),
    ;

    companion object {
        fun of(code: String?): ShelfRegion? = entries.firstOrNull { it.code == code }
    }
}

/** [model]'s picture on the shelf, relative to the manifest's folder: `models/SpaceNeedle.glb` is `thumbs/SpaceNeedle.png`. */
fun thumbFor(model: String): String = ShelfConfig.THUMB_DIR + "/" + model.substringAfterLast('/').removeSuffix(".glb") + ".png"

/** One of a city's airports: its code and its short name for "Fly into" ([label]; blank means the airport's own name). */
data class CityAirport(val iata: String, val label: String, val labelZh: String? = null) {
    /** The label as the UI shows it: Chinese when the shelf's Chinese is loaded (D59, the UI in Chinese). */
    val shownLabel: String get() = labelZh ?: label
}

/**
 * A landmark city (D43): its display [name] (the airport data's cities aren't display names: KUL is "Sepang"), the
 * preview's [place] line, its [region], its [airports] (the first is its card's, as "Los Angeles · LAX +4") and its
 * [landmarks] (the first is its card's), resolved from `landmarks.json`.
 */
data class ShelfCity(
    val id: String,
    val name: String,
    val place: String,
    val region: ShelfRegion,
    val airports: List<CityAirport>,
    val landmarks: List<Landmark>,
    val nameZh: String? = null,
    val placeZh: String? = null,
) {
    /** The name and place line as the UI shows them: Chinese when the shelf's Chinese is loaded (D59). */
    val shownName: String get() = nameZh ?: name
    val shownPlace: String get() = placeZh ?: place

    val primary: CityAirport get() = airports.first()
    val lead: Landmark get() = landmarks.first()

    fun hasAirport(iata: String?): Boolean = airports.any { it.iata == iata }
}

/** The shelf's cities in the file's order (the shelf's), and each landmark's fact line by id. */
data class ShelfCatalog(val cities: List<ShelfCity>, val facts: Map<String, String>) {
    val landmarkCount: Int get() = cities.sumOf { it.landmarks.size }

    /** The city [iata] belongs to; null for an airport without landmarks. */
    fun cityOf(iata: String?): ShelfCity? = iata?.let { code -> cities.firstOrNull { it.hasAirport(code) } }

    fun city(id: String?): ShelfCity? = cities.firstOrNull { it.id == id }

    /** The city whose landmarks include [id]. */
    fun cityOfLandmark(id: String?): ShelfCity? = cities.firstOrNull { city -> city.landmarks.any { it.id == id } }

    fun landmark(id: String?): Landmark? = cityOfLandmark(id)?.landmarks?.firstOrNull { it.id == id }

    /** [id]'s fact line; null when it has none. */
    fun fact(id: String?): String? = id?.let(facts::get)

    companion object {
        val EMPTY = ShelfCatalog(emptyList(), emptyMap())
    }
}
