package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.config.LandmarkConfig
import com.uaybalam.worldhop.core.config.ShelfConfig
import com.uaybalam.worldhop.core.trip.Decoded
import com.uaybalam.worldhop.core.trip.StoreJson
import kotlinx.serialization.Serializable

/** A shelf file that decoded against the manifest, or every rule it breaks, each with its path ("cities[2].airports: …"). */
sealed interface ShelfManifest {
    data class Ok(val catalog: ShelfCatalog) : ShelfManifest

    data class Invalid(val errors: List<String>) : ShelfManifest
}

/**
 * `assets/landmarks/shelf.json` (D43, pure), beside `landmarks.json`, which it doesn't change:
 * `{"version":1,"cities":[{"id","name","place","region","airports":[{"iata","label"}],"landmarks":[ids]}],
 * "facts":{id: line}}`. Unknown fields are ignored. Its rules (ShelfConfig) are mirrored in `tools/landmark_editor`:
 * - every destination of the manifest belongs to exactly one city, and each of a city's airports has exactly the
 *   city's landmarks (in any order; the city's order is the shelf's);
 * - a city has a unique slug id, a name and a place line, a known region, 1–MAX_AIRPORTS airports and
 *   1–MAX_LANDMARKS landmarks, each landmark in one city only;
 * - lengths are in code points; a blank label means the airport's own name;
 * - a fact belongs to a known landmark.
 */
object ShelfCodec {
    fun decode(text: String, manifest: LandmarkCatalog): ShelfManifest =
        when (val decoded = StoreJson.decode(text, ShelfRecord.serializer()) { it }) {
            is Decoded.Corrupt -> ShelfManifest.Invalid(listOf(decoded.reason))
            is Decoded.Ok -> validate(decoded.value, manifest)
        }

    private fun validate(shelf: ShelfRecord, manifest: LandmarkCatalog): ShelfManifest {
        val errors = mutableListOf<String>()
        if (shelf.version != ShelfConfig.VERSION) errors += "version: must be ${ShelfConfig.VERSION}"
        val cityIds = mutableSetOf<String>()
        val airportCity = mutableMapOf<String, String>()
        val landmarkCity = mutableMapOf<String, String>()
        shelf.cities.forEachIndexed { i, city ->
            val at = "cities[$i]"
            errors += city.problems(at, cityIds)
            city.airports.forEachIndexed { j, airport ->
                val where = "$at.airports[$j]"
                errors += airport.problems(where)
                val other = airportCity.put(airport.iata, city.id)
                if (other != null) errors += "$where: ${airport.iata} is in $other too"
                val listed = manifest.destinations[airport.iata]
                when {
                    listed == null -> errors += "$where: ${airport.iata} has no landmarks in landmarks.json"
                    listed.map { it.id }.toSet() != city.landmarks.toSet() ->
                        errors += "$where: ${airport.iata}'s landmarks in landmarks.json aren't the city's"
                }
            }
            val seen = mutableSetOf<String>()
            city.landmarks.forEachIndexed { j, id ->
                val where = "$at.landmarks[$j]"
                if (!seen.add(id)) errors += "$where: $id used twice"
                val other = landmarkCity.put(id, city.id)
                if (other != null && other != city.id) errors += "$where: $id is in $other too"
            }
        }
        for (iata in manifest.destinations.keys) {
            if (iata !in airportCity) errors += "cities: $iata (landmarks.json) is in no city"
        }
        for ((id, fact) in shelf.facts) {
            val at = "facts.$id"
            if (id !in landmarkCity) errors += "$at: not a landmark of any city"
            if (fact.isBlank()) errors += "$at: blank"
            if (fact.codePointLength() > ShelfConfig.MAX_FACT) errors += "$at: longer than ${ShelfConfig.MAX_FACT}"
        }
        if (errors.isNotEmpty()) return ShelfManifest.Invalid(errors)
        val cities =
            shelf.cities.map { city ->
                val listed = manifest.forDestination(city.airports.first().iata).associateBy { it.id }
                ShelfCity(
                    id = city.id,
                    name = city.name,
                    place = city.place,
                    region = ShelfRegion.of(city.region)!!,
                    airports = city.airports.map { CityAirport(it.iata, it.label.trim()) },
                    landmarks = city.landmarks.map { listed.getValue(it) },
                )
            }
        return ShelfManifest.Ok(ShelfCatalog(cities, shelf.facts))
    }
}

/** Code points, not chars, so "Sensō-ji" and emoji count as people read them. */
internal fun String.codePointLength(): Int = codePointCount(0, length)

@Serializable
private data class ShelfRecord(
    val version: Int = 0,
    val cities: List<CityRecord> = emptyList(),
    val facts: Map<String, String> = emptyMap(),
)

@Serializable
private data class CityRecord(
    val id: String = "",
    val name: String = "",
    val place: String = "",
    val region: String = "",
    val airports: List<AirportRecord> = emptyList(),
    val landmarks: List<String> = emptyList(),
) {
    fun problems(at: String, ids: MutableSet<String>): List<String> =
        buildList {
            if (!ShelfConfig.CITY_ID.matches(id)) add("$at.id: not a lowercase slug")
            if (!ids.add(id)) add("$at.id: used twice")
            if (name.isBlank()) add("$at.name: blank")
            if (name.codePointLength() > ShelfConfig.MAX_NAME) add("$at.name: longer than ${ShelfConfig.MAX_NAME}")
            if (place.isBlank()) add("$at.place: blank")
            if (place.codePointLength() > ShelfConfig.MAX_PLACE) add("$at.place: longer than ${ShelfConfig.MAX_PLACE}")
            if (ShelfRegion.of(region) == null) add("$at.region: not one of ${ShelfRegion.entries.joinToString { it.code }}")
            if (airports.size !in 1..ShelfConfig.MAX_AIRPORTS) add("$at.airports: not 1–${ShelfConfig.MAX_AIRPORTS} airports")
            if (landmarks.size !in 1..ShelfConfig.MAX_LANDMARKS) add("$at.landmarks: not 1–${ShelfConfig.MAX_LANDMARKS} landmarks")
        }
}

@Serializable
private data class AirportRecord(val iata: String = "", val label: String = "") {
    fun problems(at: String): List<String> =
        buildList {
            if (!LandmarkConfig.IATA.matches(iata)) add("$at.iata: not an IATA code")
            if (label.codePointLength() > ShelfConfig.MAX_LABEL) add("$at.label: longer than ${ShelfConfig.MAX_LABEL}")
        }
}
