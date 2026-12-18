package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.math.Vec3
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

    @JvmName("landmarkNames")
    private fun names(landmarks: List<Landmark>) = landmarks.map { it.name }

    @Test
    fun aCardPerCityInTheShelfsOrder() {
        val cards = LandmarkShelf.cards(catalog, region = null, query = "")
        assertEquals(listOf("Space Needle", "Griffith Observatory", "Royal Palace of Madrid", "Burj Khalifa"), names(cards))
        val los = cards[1]
        assertEquals(4, los.moreAirports)
        assertEquals(listOf("Walt Disney Concert Hall"), names(los.others))
        assertEquals(0, cards[0].moreAirports)
        assertEquals(emptyList<String>(), names(cards[0].others))
    }

    @Test
    fun aCardsOthersAreTheRestOfItsCityInTheFilesOrder() {
        val paris =
            ShelfCity(
                "paris",
                "Paris",
                "Paris, France",
                ShelfRegion.EUROPE,
                listOf(CityAirport("CDG", "Charles de Gaulle"), CityAirport("ORY", "Orly")),
                listOf(landmark("eiffel-tower", "Eiffel Tower"), landmark("arc-de-triomphe", "Arc de Triomphe"), landmark("notre-dame", "Notre Dame")),
            )
        val withParis = ShelfCatalog(listOf(seattle, paris), emptyMap())
        // The All grid: the lead's card shows the rest.
        val lead = LandmarkShelf.cards(withParis, null, "").single { it.city == paris }
        assertEquals(listOf("Arc de Triomphe", "Notre Dame"), names(lead.others))
        // A search's card can be any landmark: the others skip it and keep the file's order.
        assertEquals(listOf("Eiffel Tower", "Notre Dame"), names(LandmarkShelf.cards(withParis, null, "arc").single().others))
        assertEquals(listOf("Eiffel Tower", "Arc de Triomphe"), names(LandmarkShelf.cards(withParis, null, "notre").single().others))
        assertEquals(
            listOf(listOf("Arc de Triomphe", "Notre Dame"), listOf("Eiffel Tower", "Notre Dame"), listOf("Eiffel Tower", "Arc de Triomphe")),
            LandmarkShelf.cards(withParis, null, "paris").map { names(it.others) },
        )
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
        // The card of a matched landmark shows the rest of its city, its lead included.
        assertEquals(listOf("Griffith Observatory"), names(LandmarkShelf.cards(catalog, null, "disney").single().others))
    }

    @Test
    fun aChineseQueryIsFoundInTheChineseNames() {
        // D59: with the shelf's Chinese loaded, a Han query looks inside the Chinese names and place lines.
        val zhSeattle =
            seattle.copy(
                nameZh = "西雅图",
                placeZh = "美国华盛顿州西雅图",
                landmarks = listOf(seattle.lead.copy(nameZh = "太空针塔")),
            )
        val zhMadrid = madrid.copy(nameZh = "马德里", landmarks = madrid.landmarks.map { it.copy(nameZh = if (it.id == "puerta-de-alcala") "阿尔卡拉门" else "马德里王宫") })
        val zh = ShelfCatalog(listOf(zhSeattle, la, zhMadrid, dubai), emptyMap())
        assertEquals(listOf("Space Needle"), names(LandmarkShelf.cards(zh, null, "西雅图")))
        assertEquals(listOf("Space Needle"), names(LandmarkShelf.cards(zh, null, "针塔")))
        assertEquals(listOf("Royal Palace of Madrid", "Puerta de Alcalá"), names(LandmarkShelf.cards(zh, null, "马德里")))
        assertEquals(listOf("Puerta de Alcalá"), names(LandmarkShelf.cards(zh, null, "阿尔卡拉 门")))
        assertEquals("太空针塔", zhSeattle.lead.shownName)
        assertEquals("西雅图", zhSeattle.shownName)
        // English still finds by the English names; without Chinese, a Han query finds nothing.
        assertEquals(listOf("Space Needle"), names(LandmarkShelf.cards(zh, null, "needle")))
        assertEquals(emptyList<String>(), names(LandmarkShelf.cards(catalog, null, "西雅图")))
    }
}
