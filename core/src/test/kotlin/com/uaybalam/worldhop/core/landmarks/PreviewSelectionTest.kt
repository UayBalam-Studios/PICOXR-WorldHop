package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PreviewSelectionTest {
    private fun landmark(id: String) = Landmark(id, id, "models/$id.glb", 2.0, 0.01, Vec3(0.9, 0.0, -3.0), 0.0)

    private val la =
        ShelfCity(
            "los-angeles",
            "Los Angeles",
            "Los Angeles, California, USA",
            ShelfRegion.AMERICAS,
            listOf(CityAirport("LAX", "Los Angeles Intl"), CityAirport("BUR", "Burbank")),
            listOf(landmark("griffith-observatory"), landmark("walt-disney-concert-hall")),
        )
    private val seattle =
        ShelfCity("seattle", "Seattle", "Seattle, Washington, USA", ShelfRegion.AMERICAS, listOf(CityAirport("SEA", "")), listOf(landmark("space-needle")))
    private val catalog = ShelfCatalog(listOf(la, seattle), emptyMap())

    @Test
    fun aCardOpensItsLandmarkAtItsCitysFirstAirport() {
        assertEquals(PreviewSelection("los-angeles", "griffith-observatory", "LAX"), PreviewSelection.of(ShelfCard(la, la.lead)))
        // A search's card for the city's second landmark.
        assertEquals("walt-disney-concert-hall", PreviewSelection.of(ShelfCard(la, la.landmarks[1])).landmarkId)
    }

    @Test
    fun moreInTheCityAndFlyInto() {
        val griffith = PreviewSelection.of(ShelfCard(la, la.lead))
        val disney = griffith.withLandmark("walt-disney-concert-hall", catalog)
        assertEquals(PreviewSelection("los-angeles", "walt-disney-concert-hall", "LAX"), disney)
        assertEquals("BUR", disney?.withAirport("BUR", catalog)?.airport)
        // Only the city's own landmarks and airports.
        assertNull(griffith.withLandmark("space-needle", catalog))
        assertNull(griffith.withAirport("SEA", catalog))
    }
}
