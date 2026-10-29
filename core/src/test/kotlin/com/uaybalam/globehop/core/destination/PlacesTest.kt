package com.uaybalam.globehop.core.destination

import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.math.Geo
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class PlaceCategoryTest {
    @Test
    fun theFakesIds() {
        assertEquals(PlaceCategory.BEACH, PlaceCategory.of(listOf("beach")))
        assertEquals(PlaceCategory.FOOD, PlaceCategory.of(listOf("farm_restaurant")))
        assertEquals(PlaceCategory.TOUR, PlaceCategory.of(listOf("boat_tour_agency")))
        assertEquals(PlaceCategory.SIGHT, PlaceCategory.of(listOf("landmark")))
        assertEquals(PlaceCategory.SIGHT, PlaceCategory.of(listOf("art_gallery")))
    }

    @Test
    fun theIdsRecordedLive() {
        // The live answer's types (2026-10-28), turned into ids. A tourist attraction is a sight, not a tour.
        assertEquals(PlaceCategory.SIGHT, PlaceCategory.of(listOf("tourist_attraction", "landmark")))
        assertEquals(PlaceCategory.SIGHT, PlaceCategory.of(listOf("tourist_attraction", "catholic_church")))
        assertEquals(PlaceCategory.SIGHT, PlaceCategory.of(listOf("tourist_attraction", "hiking_area")))
        assertEquals(PlaceCategory.TOUR, PlaceCategory.of(listOf("tourist_attraction", "sport_tour_agency", "tour_operator")))
        assertEquals(PlaceCategory.TOUR, PlaceCategory.of(listOf("whale_watching_tour_agency")))
        assertEquals(PlaceCategory.FOOD, PlaceCategory.of(listOf("brewery", "live_music_venue", "seafood_restaurant")))
        assertEquals(PlaceCategory.FOOD, PlaceCategory.of(listOf("wine_bar")))
        assertEquals(PlaceCategory.SIGHT, PlaceCategory.of(listOf("barbershop")))
        assertEquals(PlaceCategory.SIGHT, PlaceCategory.of(emptyList()))
        assertEquals("boat_tour_agency", SerpApiPlaces.typeId("Boat tour agency"))
        assertEquals("scuba_tour_agency", SerpApiPlaces.typeId("SCUBA tour agency"))
    }
}

class PlaceFilterTest {
    private val places = DestinationFixtures.places

    @Test
    fun theFakesSixPlaces() {
        assertEquals(6, PlaceFilter.ALL.apply(places).size)
        assertEquals(listOf("Playa del Amor", "Playa Chileno"), PlaceFilter.BEACHES.apply(places).map { it.title })
        assertEquals(listOf("Flora Farms"), PlaceFilter.FOOD.apply(places).map { it.title })
        assertEquals(listOf("Cabo San Lucas Marina"), PlaceFilter.TOURS.apply(places).map { it.title })
    }

    @Test
    fun theirDistancesFromSjd() {
        val km = places.map { Geo.distanceKm(DestinationFixtures.sjd, it.location!!) }
        assertEquals(listOf(35.77, 35.53, 24.45, 35.83, 10.10, 10.21), km.map { Math.round(it * 100) / 100.0 })
        assertEquals(listOf("36", "36", "24", "36", "10", "10"), km.map { Geo.formatNumber(it, DistanceUnit.KM, Locale.US) })
        assertEquals(listOf("22", "22", "15", "22", "6", "6"), km.map { Geo.formatNumber(it, DistanceUnit.MI, Locale.US) })
    }
}

class FromAirportTest {
    @Test
    fun losCabosFromSjd() {
        val km = FromAirport.km(DestinationFixtures.sjd, DestinationFixtures.about)!!
        assertEquals(10.11, km, 0.005)
        assertEquals("10 km", Geo.format(km, DistanceUnit.KM, Locale.US))
        assertEquals("6 mi", Geo.format(km, DistanceUnit.MI, Locale.US))
    }

    @Test
    fun nothingWithoutCoordinatesOrUnderAKilometer() {
        assertEquals(null, FromAirport.km(DestinationFixtures.sjd, DestinationFixtures.about.copy(lat = null)))
        val atTheAirport = DestinationFixtures.about.copy(lat = 23.15192, lon = -109.7180)
        assertEquals(null, FromAirport.km(DestinationFixtures.sjd, atTheAirport))
    }
}
