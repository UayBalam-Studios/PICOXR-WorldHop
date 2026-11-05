package com.uaybalam.globehop.core.destination

import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.math.Geo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class PlaceCategoryTest {
    /** The categories of a place Google types as [types] (display names, as the live answers send them). */
    private fun of(vararg types: String): Set<PlaceCategory> = PlaceCategory.of(types.map(SerpApiPlaces::typeId))

    @Test
    fun oneGoogleTypePerCategory() {
        assertEquals(setOf(PlaceCategory.FOOD), of("Seafood restaurant"))
        assertEquals(setOf(PlaceCategory.MUSEUMS), of("Art museum"))
        assertEquals(setOf(PlaceCategory.LANDMARKS), of("Historical landmark"))
        assertEquals(setOf(PlaceCategory.PARKS), of("National park"))
        assertEquals(setOf(PlaceCategory.BEACHES), of("Public beach"))
        assertEquals(setOf(PlaceCategory.TOURS), of("Sightseeing tour agency"))
        assertEquals(setOf(PlaceCategory.SHOPPING), of("Shopping mall"))
        assertEquals(setOf(PlaceCategory.NIGHTLIFE), of("Night club"))
        assertEquals(setOf(PlaceCategory.ENTERTAINMENT), of("Amusement park"))
        assertEquals(setOf(PlaceCategory.HOTELS), of("Resort hotel"))
        assertEquals(setOf(PlaceCategory.TRANSIT), of("Ferry terminal"))
    }

    @Test
    fun moreGoogleTypes() {
        assertEquals(setOf(PlaceCategory.FOOD), of("Coffee shop"))
        assertEquals(setOf(PlaceCategory.FOOD, PlaceCategory.NIGHTLIFE), of("Bar & grill"))
        assertEquals(setOf(PlaceCategory.MUSEUMS), of("Art gallery"))
        assertEquals(setOf(PlaceCategory.LANDMARKS), of("Catholic cathedral"))
        assertEquals(setOf(PlaceCategory.LANDMARKS), of("Town square"))
        assertEquals(setOf(PlaceCategory.LANDMARKS), of("Observation deck"))
        assertEquals(setOf(PlaceCategory.LANDMARKS), of("Convent"))
        assertEquals(setOf(PlaceCategory.PARKS), of("Botanical garden"))
        assertEquals(setOf(PlaceCategory.PARKS), of("Hiking area"))
        assertEquals(setOf(PlaceCategory.PARKS), of("Nature preserve"))
        assertEquals(setOf(PlaceCategory.SHOPPING), of("Flea market"))
        assertEquals(setOf(PlaceCategory.SHOPPING), of("Souvenir store"))
        assertEquals(setOf(PlaceCategory.NIGHTLIFE), of("Wine bar"))
        assertEquals(setOf(PlaceCategory.ENTERTAINMENT), of("Aquarium"))
        assertEquals(setOf(PlaceCategory.ENTERTAINMENT), of("Performing arts theater"))
        assertEquals(setOf(PlaceCategory.HOTELS), of("Inn"))
        assertEquals(setOf(PlaceCategory.TRANSIT), of("Train station"))
        assertEquals(setOf(PlaceCategory.TRANSIT), of("Tram stop"))
    }

    @Test
    fun theTraps() {
        // A word inside another id doesn't count, nor does an id a rule excludes.
        assertEquals(setOf(PlaceCategory.ENTERTAINMENT), of("Water park"))
        assertEquals(emptySet<PlaceCategory>(), of("Parking lot"))
        assertEquals(emptySet<PlaceCategory>(), of("Park and ride"))
        assertEquals(emptySet<PlaceCategory>(), of("Barbershop"))
        assertEquals(emptySet<PlaceCategory>(), of("Golf club"))
        assertEquals(emptySet<PlaceCategory>(), of("Convention center"))
        assertEquals(emptySet<PlaceCategory>(), of("Marketing agency"))
        assertEquals(emptySet<PlaceCategory>(), of("Small engine repair service"))
        assertEquals(emptySet<PlaceCategory>(), of("Tourist information center"))
        assertEquals(emptySet<PlaceCategory>(), of("Tourist attraction"))
        assertEquals(emptySet<PlaceCategory>(), of("Gas station"))
        assertEquals(setOf(PlaceCategory.FOOD), of("Juice bar"))
        assertEquals(setOf(PlaceCategory.NIGHTLIFE), of("Beer garden"))
        assertEquals(setOf(PlaceCategory.HOTELS), of("Boutique hotel"))
        assertEquals(setOf(PlaceCategory.MUSEUMS), of("History museum"))
        assertEquals(setOf(PlaceCategory.MUSEUMS), of("Archaeological museum"))
        assertEquals(emptySet<PlaceCategory>(), PlaceCategory.of(emptyList()))
    }

    @Test
    fun aPlaceIsInEachCategoryItMatches() {
        // Baja Brewing and Pelican Rock, from the live answer (2026-10-28).
        assertEquals(
            setOf(PlaceCategory.FOOD, PlaceCategory.NIGHTLIFE),
            of("Brewery", "Breakfast restaurant", "Brewpub", "Live music venue", "Pizza restaurant", "Restaurant"),
        )
        assertEquals(setOf(PlaceCategory.TOURS), of("Tourist attraction", "Sport tour agency", "Tour operator", "Tourist information center"))
        assertEquals(setOf(PlaceCategory.FOOD, PlaceCategory.SHOPPING), DestinationFixtures.places[4].categories)
        assertEquals(setOf(PlaceCategory.PARKS, PlaceCategory.ENTERTAINMENT), of("Amusement park", "Park", "Theme park"))
    }

    @Test
    fun amenitiesCountOnlyWithoutAnotherCategory() {
        // Edinburgh's Dynamic Earth and Tuxtla's jade museum (live, 2026-10-29): museums with a cafe or a shop.
        assertEquals(
            setOf(PlaceCategory.MUSEUMS),
            PlaceCategory.of(listOf("tourist_attraction", "cafe", "conference_center", "gift_shop", "museum", "parking_garage", "science_museum")),
        )
        assertEquals(
            setOf(PlaceCategory.MUSEUMS),
            PlaceCategory.of(listOf("archaeological_museum", "costume_jewelry_shop", "handicraft", "jewelry_store", "museum")),
        )
        // A dinner show is entertainment; a pier's seafood market, with nothing else, is food and shopping.
        assertEquals(setOf(PlaceCategory.ENTERTAINMENT), PlaceCategory.of(listOf("family_restaurant", "performing_arts_theater", "dinner_theater")))
        assertEquals(setOf(PlaceCategory.FOOD, PlaceCategory.SHOPPING), PlaceCategory.of(listOf("tourist_attraction", "fishing_pier", "seafood_market")))
        // A shark dive's "amusement_ride_supplier" isn't entertainment.
        assertEquals(setOf(PlaceCategory.TOURS), PlaceCategory.of(listOf("tour_operator", "amusement_ride_supplier", "scuba_tour_agency")))
        assertEquals("boat_tour_agency", SerpApiPlaces.typeId("Boat tour agency"))
        assertEquals("scuba_tour_agency", SerpApiPlaces.typeId("SCUBA tour agency"))
    }

    @Test
    fun codesAreUniqueAndFindTheirCategory() {
        assertEquals(PlaceCategory.entries.size, PlaceCategory.entries.map { it.code }.toSet().size)
        PlaceCategory.entries.forEach { assertEquals(it, PlaceCategory.fromCode(it.code)) }
        assertNull(PlaceCategory.fromCode("sights"))
    }
}

class PlaceFilterTest {
    private val places = DestinationFixtures.places

    @Test
    fun theFakesSixPlaces() {
        assertEquals(6, PlaceFilter.ALL.apply(places).size)
        assertEquals(listOf("Playa del Amor", "Playa Chileno"), PlaceFilter(PlaceCategory.BEACHES).apply(places).map { it.title })
        assertEquals(listOf("Flora Farms"), PlaceFilter(PlaceCategory.FOOD).apply(places).map { it.title })
        assertEquals(listOf("Flora Farms"), PlaceFilter(PlaceCategory.SHOPPING).apply(places).map { it.title })
        assertEquals(listOf("Art District, San José del Cabo"), PlaceFilter(PlaceCategory.MUSEUMS).apply(places).map { it.title })
        assertEquals(emptyList<Place>(), PlaceFilter(PlaceCategory.HOTELS).apply(places))
    }

    @Test
    fun theFakeRanksBeachesFirstThenTheCatalogsOrder() {
        assertEquals(
            listOf(
                RankedCategory(PlaceCategory.BEACHES, 2),
                RankedCategory(PlaceCategory.FOOD, 1),
                RankedCategory(PlaceCategory.MUSEUMS, 1),
                RankedCategory(PlaceCategory.LANDMARKS, 1),
                RankedCategory(PlaceCategory.TOURS, 1),
                RankedCategory(PlaceCategory.SHOPPING, 1),
            ),
            PlaceCategory.ranked(places),
        )
        assertEquals(emptyList<RankedCategory>(), PlaceCategory.ranked(emptyList()))
    }

    @Test
    fun codes() {
        assertEquals(PlaceFilter.ALL, PlaceFilter.of("all"))
        assertEquals("all", PlaceFilter.ALL.code)
        PlaceCategory.entries.forEach { assertEquals(PlaceFilter(it), PlaceFilter.of(it.code)) }
        assertEquals("museums", PlaceFilter(PlaceCategory.MUSEUMS).code)
        assertNull(PlaceFilter.of("sights"))
        assertNull(PlaceFilter.of(null))
    }

    @Test
    fun theirDistancesFromSjd() {
        val km = places.map { Geo.distanceKm(DestinationFixtures.sjd, it.location!!) }
        assertEquals(listOf(35.77, 35.53, 24.45, 35.83, 10.10, 10.21), km.map { Math.round(it * 100) / 100.0 })
        assertEquals(listOf("36", "36", "24", "36", "10", "10"), km.map { Geo.formatNumber(it, DistanceUnit.KM, Locale.US) })
        assertEquals(listOf("22", "22", "15", "22", "6", "6"), km.map { Geo.formatNumber(it, DistanceUnit.MI, Locale.US) })
    }
}

/** The categories of the places cached from live answers (2026-10-28 to 2026-11-03), by their stored type ids. */
class LiveCategoriesTest {
    private fun places(vararg ids: List<String>) =
        ids.mapIndexed { i, typeIds -> Place("Place $i", null, typeIds, null, null, null, null, null, null) }

    @Test
    fun tuxtlaIsParksAndMuseums() {
        val tgz =
            places(
                listOf("tourist_attraction", "event_venue", "jewelry_store", "museum"),
                listOf("tourist_attraction", "park", "city_park"),
                listOf("tourist_attraction", "museum"),
                listOf("tourist_attraction", "archaeological_museum", "costume_jewelry_shop", "handicraft", "jewelry_store", "museum"),
                listOf("tourist_attraction", "nature_preserve", "park", "ecological_park"),
                listOf("tourist_attraction", "hiking_area", "park"),
                listOf("tourist_attraction", "park", "city_park"),
                listOf("tourist_attraction", "museum"),
                listOf("tourist_attraction", "wildlife_refuge"),
                listOf("tourist_attraction", "museum"),
                listOf("tourist_attraction", "national_park"),
                listOf("tourist_attraction"),
            )
        assertEquals(listOf(RankedCategory(PlaceCategory.PARKS, 6), RankedCategory(PlaceCategory.MUSEUMS, 5)), PlaceCategory.ranked(tgz))
    }

    @Test
    fun edinburghTiesMuseumsAndParksInTheCatalogsOrder() {
        val edi =
            places(
                listOf("tourist_attraction"),
                listOf("tourist_attraction", "cafe", "charity", "conference_center", "gift_shop", "learning_center", "museum", "parking_garage"),
                listOf("tourist_attraction", "historical_landmark", "castle"),
                listOf("tourist_attraction", "park"),
                listOf("tourist_attraction", "museum"),
                listOf("tourist_attraction", "museum", "open_air_museum"),
                listOf("tourist_attraction", "museum", "national_museum"),
                listOf("tourist_attraction", "museum", "local_history_museum"),
                listOf("tourist_attraction", "heritage_building", "historical_landmark"),
                listOf("tourist_attraction", "park", "country_park"),
                listOf("tourist_attraction", "park"),
                listOf("tourist_attraction", "park"),
            )
        assertEquals(
            listOf(RankedCategory(PlaceCategory.MUSEUMS, 5), RankedCategory(PlaceCategory.PARKS, 4), RankedCategory(PlaceCategory.LANDMARKS, 2)),
            PlaceCategory.ranked(edi),
        )
    }

    @Test
    fun losAngelesLeadsWithEntertainment() {
        val lax =
            places(
                listOf("tourist_attraction", "recreation_center", "park"),
                listOf("tourist_attraction", "aquarium"),
                listOf("tourist_attraction", "learning_center", "museum", "science_museum", "museum_of_space_history"),
                listOf("tourist_attraction", "family_restaurant", "performing_arts_theater", "restaurant", "dinner_theater"),
                listOf("tourist_attraction"),
                listOf("tourist_attraction", "amusement_center", "amusement_park"),
                listOf("tourist_attraction", "amusement_center", "miniature_golf_course"),
                listOf("tourist_attraction", "park"),
                listOf("amusement_park", "park", "theme_park"),
                listOf("tourist_attraction", "park"),
                listOf("tourist_attraction", "fishing_pier", "seafood_market"),
                listOf("modern_art_museum", "art_museum", "museum", "non_profit_organization"),
            )
        assertEquals(
            listOf(
                RankedCategory(PlaceCategory.ENTERTAINMENT, 5),
                RankedCategory(PlaceCategory.PARKS, 4),
                RankedCategory(PlaceCategory.MUSEUMS, 2),
                RankedCategory(PlaceCategory.FOOD, 1),
                RankedCategory(PlaceCategory.SHOPPING, 1),
            ),
            PlaceCategory.ranked(lax),
        )
    }

    @Test
    fun losCabosIsMostlyTours() {
        val sjd =
            places(
                listOf("tourist_attraction", "landmark"),
                listOf("tourist_attraction", "sport_tour_agency", "tour_operator", "tourist_information_center"),
                listOf("tourist_attraction"),
                listOf("tour_operator", "adventure_sports_center", "airport_shuttle_service", "boat_tour_agency", "scuba_tour_agency"),
                listOf("outdoor_activity_organiser", "tour_agency", "tourist_information_center"),
                listOf("boat_tour_agency", "tour_operator", "tourist_attraction", "travel_agency", "whale_watching_tour_agency"),
                listOf("tourist_attraction", "hiking_area"),
                listOf("tourist_attraction", "art_gallery"),
                listOf("tourist_attraction"),
                listOf("tour_operator", "amusement_ride_supplier", "diving_center", "scuba_tour_agency", "tourist_attraction"),
                listOf("park", "fairground", "horseback_riding_service", "sport_tour_agency", "tour_agency", "tour_operator"),
                listOf("tourist_attraction", "catholic_church"),
            )
        assertEquals(
            listOf(
                RankedCategory(PlaceCategory.TOURS, 6),
                RankedCategory(PlaceCategory.LANDMARKS, 2),
                RankedCategory(PlaceCategory.PARKS, 2),
                RankedCategory(PlaceCategory.MUSEUMS, 1),
            ),
            PlaceCategory.ranked(sjd),
        )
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
