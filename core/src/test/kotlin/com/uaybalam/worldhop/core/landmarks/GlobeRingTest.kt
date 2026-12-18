package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GlobeRingTest {
    private fun landmark(id: String) = Landmark(id, id, "models/$id.glb", 2.0, 0.01, Vec3(0.9, 0.0, -3.0), 0.0)

    private val la =
        ShelfCity(
            "los-angeles",
            "Los Angeles",
            "Los Angeles, California, USA",
            ShelfRegion.AMERICAS,
            listOf(CityAirport("LAX", "Los Angeles Intl"), CityAirport("BUR", "Burbank")),
            listOf(landmark("griffith-observatory")),
        )
    private val seattle =
        ShelfCity("seattle", "Seattle", "Seattle, Washington, USA", ShelfRegion.AMERICAS, listOf(CityAirport("SEA", "")), listOf(landmark("space-needle")))
    private val catalog = ShelfCatalog(listOf(la, seattle), emptyMap())
    private val needle = PreviewSelection("seattle", "space-needle", "SEA")

    @Test
    fun thePreviewsAirportIsRinged() {
        assertEquals(GlobeRing("SEA", "Seattle", 1), GlobeRing.of(needle, catalog, null, null))
        // Fly into moves it; the chip still counts the city's airports.
        assertEquals(GlobeRing("BUR", "Los Angeles", 2), GlobeRing.of(PreviewSelection("los-angeles", "griffith-observatory", "BUR"), catalog, "MEX", null))
    }

    @Test
    fun noRingWithoutAPreviewOrOnAPin() {
        assertNull(GlobeRing.of(null, catalog, null, null))
        assertNull(GlobeRing.of(needle, null, null, null))
        assertNull(GlobeRing.of(PreviewSelection("chicago", "willis-tower", "ORD"), catalog, null, null))
        // Board 24: once Seattle is the To, its pin marks it; the same for a From.
        assertNull(GlobeRing.of(needle, catalog, null, "SEA"))
        assertNull(GlobeRing.of(needle, catalog, "SEA", null))
    }
}
