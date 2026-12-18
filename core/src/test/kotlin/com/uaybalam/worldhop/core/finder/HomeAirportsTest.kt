package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.landmarks.CityAirport
import com.uaybalam.worldhop.core.landmarks.Landmark
import com.uaybalam.worldhop.core.landmarks.ShelfCatalog
import com.uaybalam.worldhop.core.landmarks.ShelfCity
import com.uaybalam.worldhop.core.landmarks.ShelfRegion
import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeAirportsTest {
    private val index = TestData.index

    private fun codes(hints: HomeHints, shelf: ShelfCatalog? = null) = HomeAirports.suggest(index, hints, shelf).map { it.iata }

    @Test
    fun theTripsFromComesFirstThenTheNearestLargeAirport() {
        assertEquals(listOf("TIJ", "SAN"), codes(HomeHints(tripFrom = "TIJ")))
    }

    @Test
    fun recentSearchesFollowTheTrip() {
        assertEquals(listOf("TIJ", "MEX"), codes(HomeHints(tripFrom = "TIJ", recentFroms = listOf("TIJ", "MEX", "SEA"))))
    }

    @Test
    fun yourTimeZonesCityFindsItsAirport() {
        assertEquals(listOf("TIJ", "SAN"), codes(HomeHints(zoneCity = "Tijuana")))
        assertEquals("MEX", codes(HomeHints(zoneCity = "Mexico City")).first())
    }

    @Test
    fun aLandmarkCityGivesItsFirstAirport() {
        val london =
            ShelfCity(
                id = "london",
                name = "London",
                place = "London, England",
                region = ShelfRegion.EUROPE,
                airports = listOf(CityAirport("LHR", "")),
                landmarks = listOf(Landmark("tower-bridge", "Tower Bridge", "models/TowerBridge.glb", 2.0, 0.01, Vec3(0.0, 0.0, -3.0), 0.0)),
            )
        assertEquals("LHR", codes(HomeHints(zoneCity = "London"), ShelfCatalog(listOf(london), emptyMap())).first())
    }

    @Test
    fun yourCountryIsTheLastResort() {
        val suggested = HomeAirports.suggest(index, HomeHints(zoneCity = "Nowhere", country = "mx"))
        assertTrue(suggested.isNotEmpty())
        assertEquals("MX", suggested.first().countryCode)
        assertTrue(HomeAirports.suggest(index, HomeHints()).isEmpty())
    }

    @Test
    fun aTimeZonesCityIsItsLastPart() {
        assertEquals("Los Angeles", HomeAirports.zoneCity("America/Los_Angeles"))
        assertEquals("Buenos Aires", HomeAirports.zoneCity("America/Argentina/Buenos_Aires"))
        assertEquals("Tijuana", HomeAirports.zoneCity("America/Tijuana"))
        assertNull(HomeAirports.zoneCity("Etc/GMT+8"))
        assertNull(HomeAirports.zoneCity("UTC"))
    }
}
