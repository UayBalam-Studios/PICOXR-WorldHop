package com.uaybalam.globehop.core.landmarks

import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShelfCodecTest {
    private fun landmark(id: String, name: String = id) = Landmark(id, name, "models/$id.glb", 2.0, 0.01, Vec3(0.9, 0.0, -3.0), 0.0)

    /** LA's two landmarks at five airports, Seattle's one at SEA, as `landmarks.json` copies them. */
    private val manifest =
        LandmarkCatalog(
            mapOf(
                "BUR" to listOf(landmark("griffith"), landmark("disney-hall")),
                "LAX" to listOf(landmark("griffith"), landmark("disney-hall")),
                "SEA" to listOf(landmark("space-needle", "Space Needle")),
            ),
        )

    private fun city(
        id: String = "los-angeles",
        name: String = "Los Angeles",
        place: String = "Los Angeles, California, USA",
        region: String = "americas",
        airports: String = """{"iata":"LAX","label":"Los Angeles Intl"},{"iata":"BUR","label":"Burbank"}""",
        landmarks: String = """"disney-hall","griffith"""",
    ) = """{"id":"$id","name":"$name","place":"$place","region":"$region","airports":[$airports],"landmarks":[$landmarks]}"""

    private val seattle =
        city("seattle", "Seattle", "Seattle, Washington, USA", airports = """{"iata":"SEA","label":""}""", landmarks = """"space-needle"""")

    private fun shelf(vararg cities: String = arrayOf(city(), seattle), facts: String = """"griffith":"Opened in 1935"""", version: Int = 1) =
        """{"version":$version,"cities":[${cities.joinToString(",")}],"facts":{$facts}}"""

    private fun errors(text: String): List<String> = (ShelfCodec.decode(text, manifest) as ShelfManifest.Invalid).errors

    @Test
    fun citiesResolveTheirLandmarksInTheShelfsOrder() {
        val catalog = (ShelfCodec.decode(shelf(), manifest) as ShelfManifest.Ok).catalog
        val la = catalog.cities.first()
        assertEquals(listOf("los-angeles", "seattle"), catalog.cities.map { it.id })
        assertEquals(listOf("disney-hall", "griffith"), la.landmarks.map { it.id })
        assertEquals("disney-hall", la.lead.id)
        assertEquals(CityAirport("LAX", "Los Angeles Intl"), la.primary)
        assertEquals(ShelfRegion.AMERICAS, la.region)
        assertEquals(3, catalog.landmarkCount)
        assertEquals(la, catalog.cityOf("BUR"))
        assertEquals(la, catalog.cityOfLandmark("griffith"))
        assertEquals("Space Needle", catalog.landmark("space-needle")?.name)
        assertEquals("Opened in 1935", catalog.fact("griffith"))
        assertNull(catalog.fact("space-needle"))
        assertNull(catalog.cityOf("JFK"))
        assertEquals("", catalog.city("seattle")?.primary?.label)
    }

    @Test
    fun eachRuleHasItsError() {
        assertEquals(listOf("version: must be 1"), errors(shelf(version = 2)))
        assertEquals(listOf("cities[0].id: not a lowercase slug"), errors(shelf(city(id = "Los Angeles"), seattle)))
        assertEquals(listOf("cities[1].id: used twice"), errors(shelf(city(), seattle.replace("\"seattle\"", "\"los-angeles\""))))
        assertEquals(listOf("cities[0].name: blank"), errors(shelf(city(name = " "), seattle)))
        assertEquals(listOf("cities[0].place: blank"), errors(shelf(city(place = ""), seattle)))
        assertEquals(
            listOf("cities[0].region: not one of americas, europe, asia, middle_east, africa, oceania"),
            errors(shelf(city(region = "north_america"), seattle)),
        )
        assertEquals(listOf("cities[0].airports[0].iata: not an IATA code"), errors(shelf(city(airports = """{"iata":"lax"}"""), seattle)).take(1))
        assertEquals(
            listOf("cities[0].airports[1].label: longer than 24"),
            errors(shelf(city(airports = """{"iata":"LAX"},{"iata":"BUR","label":"Hollywood Burbank Bob Hope"}"""), seattle)),
        )
    }

    @Test
    fun lengthsCountCodePoints() {
        val long = "x".repeat(60)
        assertEquals(emptyList<String>(), (ShelfCodec.decode(shelf(facts = """"griffith":"$long""""), manifest) as? ShelfManifest.Invalid)?.errors.orEmpty())
        assertEquals(listOf("facts.griffith: longer than 60"), errors(shelf(facts = """"griffith":"${long}y"""")))
        // Sixty characters made of surrogate pairs are still sixty.
        val emoji = "🗼".repeat(60)
        assertEquals(emptyList<String>(), (ShelfCodec.decode(shelf(facts = """"griffith":"$emoji""""), manifest) as? ShelfManifest.Invalid)?.errors.orEmpty())
        assertEquals(listOf("cities[0].name: longer than 32"), errors(shelf(city(name = "L".repeat(33)), seattle)))
        assertEquals(listOf("cities[0].place: longer than 48"), errors(shelf(city(place = "P".repeat(49)), seattle)))
    }

    @Test
    fun theShelfMustMatchTheManifest() {
        // An airport of a city, missing one of the city's landmarks in landmarks.json.
        assertEquals(
            listOf("cities[0].airports[0]: LAX's landmarks in landmarks.json aren't the city's", "cities[0].airports[1]: BUR's landmarks in landmarks.json aren't the city's"),
            errors(shelf(city(landmarks = """"griffith""""), seattle)),
        )
        // An airport without landmarks, and a destination in no city.
        assertEquals(listOf("cities[0].airports[0]: JFK has no landmarks in landmarks.json"), errors(shelf(city(airports = """{"iata":"JFK"}"""), city(id = "la-2"), seattle)).take(1))
        assertEquals(listOf("cities: SEA (landmarks.json) is in no city"), errors(shelf(city())))
        // An airport in two cities.
        assertEquals(
            listOf("cities[1].airports[0]: LAX is in los-angeles too", "cities[1].landmarks[0]: disney-hall is in los-angeles too", "cities[1].landmarks[1]: griffith is in los-angeles too"),
            errors(shelf(city(), city(id = "la-copy", airports = """{"iata":"LAX"}"""), seattle)),
        )
        assertEquals(listOf("cities[0].landmarks[1]: griffith used twice", "cities[0].airports[0]: LAX's landmarks in landmarks.json aren't the city's").sorted(), errors(shelf(city(landmarks = """"griffith","griffith"""", airports = """{"iata":"LAX"}"""), seattle)).filterNot { it.contains("BUR") }.sorted())
    }

    @Test
    fun countsAndFacts() {
        assertEquals(listOf("cities[0].airports: not 1–8 airports"), errors(shelf(city(airports = ""), seattle)).take(1))
        assertEquals(listOf("facts.big-ben: not a landmark of any city"), errors(shelf(facts = """"big-ben":"1859"""")))
        assertEquals(listOf("facts.griffith: blank"), errors(shelf(facts = """"griffith":" """")))
    }

    @Test
    fun anEmptyShelfFitsAnEmptyManifest() {
        val catalog = (ShelfCodec.decode("""{"version":1,"cities":[],"facts":{}}""", LandmarkCatalog.EMPTY) as ShelfManifest.Ok).catalog
        assertEquals(ShelfCatalog.EMPTY, catalog)
    }

    @Test
    fun notJsonIsCorrupt() {
        assertEquals(listOf("json"), errors("{not json"))
    }
}
