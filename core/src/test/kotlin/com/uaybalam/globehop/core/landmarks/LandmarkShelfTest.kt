package com.uaybalam.globehop.core.landmarks

import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Test

class LandmarkShelfTest {
    private fun landmark(id: String, name: String) = Landmark(id, name, "models/$id.glb", 2.0, 0.01, Vec3(0.9, 0.0, -3.0), 0.0)

    private val seattle =
        ShelfCity("seattle", "Seattle", "Seattle, Washington, USA", ShelfRegion.AMERICAS, listOf(CityAirport("SEA", "Seattle–Tacoma")), listOf(landmark("space-needle", "Space Needle")))
    private val la =
        ShelfCity(
            "los-angeles",
            "Los Angeles",
            "Los Angeles, California, USA",
            ShelfRegion.AMERICAS,
            listOf("LAX", "BUR", "LGB", "SNA", "ONT").map { CityAirport(it, "") },
            listOf(landmark("griffith-observatory", "Griffith Observatory"), landmark("walt-disney-concert-hall", "Walt Disney Concert Hall")),
        )
    private val madrid =
        ShelfCity(
            "madrid",
            "Madrid",
            "Madrid, Spain",
            ShelfRegion.EUROPE,
            listOf(CityAirport("MAD", "Barajas")),
            listOf(landmark("royal-palace-of-madrid", "Royal Palace of Madrid"), landmark("puerta-de-alcala", "Puerta de Alcalá")),
        )
    private val dubai =
        ShelfCity("dubai", "Dubai", "Dubai, United Arab Emirates", ShelfRegion.MIDDLE_EAST, listOf(CityAirport("DXB", "Dubai Intl")), listOf(landmark("burj-khalifa", "Burj Khalifa")))
    private val catalog = ShelfCatalog(listOf(seattle, la, madrid, dubai), emptyMap())

    private fun names(cards: List<ShelfCard>) = cards.map { it.landmark.name }

    @Test
    fun aCardPerCityInTheShelfsOrder() {
        val cards = LandmarkShelf.cards(catalog, region = null, query = "")
        assertEquals(listOf("Space Needle", "Griffith Observatory", "Royal Palace of Madrid", "Burj Khalifa"), names(cards))
        val los = cards[1]
        assertEquals(4, los.moreAirports)
        assertEquals(1, los.moreLandmarks)
        assertEquals(0, cards[0].moreAirports)
        assertEquals(0, cards[0].moreLandmarks)
    }

    @Test
    fun aModelsPicture() {
        assertEquals("thumbs/SpaceNeedle.png", thumbFor("models/SpaceNeedle.glb"))
        assertEquals("thumbs/Arch_Copy.png", thumbFor("Arch_Copy.glb"))
    }

    @Test
    fun aRegionKeepsItsCities() {
        assertEquals(listOf("Space Needle", "Griffith Observatory"), names(LandmarkShelf.cards(catalog, ShelfRegion.AMERICAS, "")))
        assertEquals(listOf("Burj Khalifa"), names(LandmarkShelf.cards(catalog, ShelfRegion.MIDDLE_EAST, "")))
        assertEquals(emptyList<String>(), names(LandmarkShelf.cards(catalog, ShelfRegion.OCEANIA, "")))
    }

    @Test
    fun theRegionsPresentInTheFiltersOrder() {
        assertEquals(listOf(ShelfRegion.AMERICAS, ShelfRegion.EUROPE, ShelfRegion.MIDDLE_EAST), LandmarkShelf.regions(catalog))
        assertEquals(emptyList<ShelfRegion>(), LandmarkShelf.regions(ShelfCatalog.EMPTY))
    }

    @Test
    fun aSearchGivesACardPerLandmarkInEveryRegion() {
        // Accents and case aside, each word starts a word of the landmark, its city, place or airports.
        assertEquals(listOf("Puerta de Alcalá"), names(LandmarkShelf.cards(catalog, ShelfRegion.AMERICAS, "alcala")))
        assertEquals(listOf("Griffith Observatory", "Walt Disney Concert Hall"), names(LandmarkShelf.cards(catalog, null, "Los Ang")))
        assertEquals(listOf("Griffith Observatory", "Walt Disney Concert Hall"), names(LandmarkShelf.cards(catalog, null, "sna")))
        assertEquals(listOf("Space Needle"), names(LandmarkShelf.cards(catalog, null, "sea")))
        assertEquals(listOf("Royal Palace of Madrid", "Puerta de Alcalá"), names(LandmarkShelf.cards(catalog, null, "spain")))
        assertEquals(listOf("Burj Khalifa"), names(LandmarkShelf.cards(catalog, null, "  BURJ  dubai ")))
        assertEquals(emptyList<String>(), names(LandmarkShelf.cards(catalog, null, "needle tokyo")))
        // A word inside a word doesn't match: "ard" isn't the start of a word in "Griffith Observatory".
        assertEquals(emptyList<String>(), names(LandmarkShelf.cards(catalog, null, "ard")))
        // The card of a matched landmark keeps its city's counts.
        assertEquals(1, LandmarkShelf.cards(catalog, null, "disney").single().moreLandmarks)
    }
}
