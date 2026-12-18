package com.uaybalam.worldhop.core.itinerary

import com.uaybalam.worldhop.core.destination.DestinationFixtures
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanFactsTest {
    @Test
    fun theVariablesForBoardFourB() {
        val variables = ItineraryFixtures.facts().variables()
        assertEquals(
            listOf("destination", "airport", "start_date", "end_date", "days", "travellers", "arrival_time", "last_day_note", "language", "places"),
            variables.keys.toList(),
        )
        assertEquals("San José del Cabo, Mexico", variables["destination"])
        assertEquals("SJD (Los Cabos International Airport)", variables["airport"])
        assertEquals("2026-12-09", variables["start_date"])
        assertEquals("2026-12-16", variables["end_date"])
        assertEquals("8", variables["days"])
        assertEquals("1", variables["travellers"])
        assertEquals("09:50", variables["arrival_time"])
        assertEquals("en-US", variables["language"])
        val note = variables.getValue("last_day_note")
        assertTrue(note, note.startsWith("Day 8 (2026-12-16) is the day you fly home from SJD."))
    }

    @Test
    fun thePlacesGoWithIdsDistancesAndCategories() {
        val places = Json.parseToJsonElement(ItineraryFixtures.facts().variables().getValue("places")).jsonArray
        assertEquals(DestinationFixtures.places.size, places.size)
        val arch = places[0].jsonObject
        assertEquals("p1", arch["id"]!!.jsonPrimitive.content)
        assertEquals("El Arco de Cabo San Lucas", arch["name"]!!.jsonPrimitive.content)
        assertEquals("Landmark", arch["type"]!!.jsonPrimitive.content)
        assertEquals(listOf("landmarks"), arch["categories"]!!.jsonArray.map { it.jsonPrimitive.content })
        // Board 4b: "Cabo San Lucas · 36 km", "Farm restaurant · 10 km".
        assertEquals(36, arch["km"]!!.jsonPrimitive.int)
        assertEquals(10, places[4].jsonObject["km"]!!.jsonPrimitive.int)
        assertEquals(listOf("food", "shopping"), places[4].jsonObject["categories"]!!.jsonArray.map { it.jsonPrimitive.content })
        assertEquals(4.8, arch["rating"]!!.jsonPrimitive.content.toDouble(), 0.0)
        assertEquals(listOf("p1", "p2", "p3", "p4", "p5", "p6"), ItineraryFixtures.facts().placeIds.keys.toList())
    }

    @Test
    fun aPlaceWithoutCoordinatesHasNoDistance() {
        val place = DestinationFixtures.places[0].copy(lat = null, rating = null, type = null)
        val sent = ItineraryFixtures.facts(places = listOf(place)).placesJson()[0].jsonObject
        assertFalse(sent.containsKey("km"))
        assertFalse(sent.containsKey("rating"))
        assertFalse(sent.containsKey("type"))
    }

    @Test
    fun withoutPlacesTheListIsEmpty() {
        assertEquals("[]", ItineraryFixtures.facts(places = emptyList()).variables()["places"])
    }

    @Test
    fun aPlanThatEndsBeforeTheTripHomeHasNoLastDayNote() {
        val facts = ItineraryFixtures.facts(days = 5)
        assertNull(facts.departureDay)
        assertEquals("", facts.variables()["last_day_note"])
        assertEquals(8, ItineraryFixtures.facts().departureDay)
    }

    @Test
    fun anUnknownLandingTimeSaysSo() {
        val trip = ItineraryFixtures.trip.copy(fare = ItineraryFixtures.trip.fare!!.copy(arrival = null))
        assertEquals("unknown", ItineraryFixtures.facts(trip = trip).variables()["arrival_time"])
        assertNull(ItineraryFixtures.facts(trip = trip).landing)
    }

    @Test
    fun theLandingsTimeOfDay() {
        // D58: the SJD fare lands at 9:50, the live SEA one at 19:55; a plan saved without a flight has none.
        assertEquals(TimeOfDay.MORNING, ItineraryFixtures.facts().landing)
        assertEquals(TimeOfDay.EVENING, LiveSeaFixtures.facts.landing)
        val plan = ItineraryFixtures.trip.copy(fare = null)
        assertNull(ItineraryFixtures.facts(trip = plan).landing)
    }

    @Test
    fun theFactsJsonTypesItsNumbers() {
        val facts = Json.parseToJsonElement(ItineraryFixtures.facts().factsJson()) as JsonObject
        assertEquals(8, facts["days"]!!.jsonPrimitive.int)
        assertFalse((facts["days"] as JsonPrimitive).isString)
        assertEquals(1, facts["travellers"]!!.jsonPrimitive.int)
        assertTrue(facts["places"] is JsonArray)
        assertEquals("San José del Cabo, Mexico", facts["destination"]!!.jsonPrimitive.content)
    }

    @Test
    fun theDestinationFallsBackToTheAirportsCity() {
        val trip = ItineraryFixtures.trip.copy(destination = null)
        val facts = ItineraryFixtures.facts(trip = trip)
        assertEquals("San José del Cabo", facts.destination)
        assertEquals("Mexico", facts.country)
        assertEquals("Tijuana", facts.fromCity)
    }
}
