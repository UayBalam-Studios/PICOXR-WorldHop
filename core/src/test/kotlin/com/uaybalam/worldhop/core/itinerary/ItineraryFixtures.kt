package com.uaybalam.worldhop.core.itinerary

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.destination.DestinationFixtures
import com.uaybalam.worldhop.core.destination.Place
import com.uaybalam.worldhop.core.fares.FareDestination
import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.core.saved.SavedTripFixtures
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Board 4b's trip (D38): TIJ → SJD, Wed Dec 9 – Wed Dec 16 2026, on Volaris landing at 9:50, with the debug build's six
 * SJD places. The streams under resources/claude are hand-made in the Messages API's shape until the live capture.
 */
internal object ItineraryFixtures {
    val trip: SavedTrip =
        SavedTrip(
            id = "trip-sjd",
            query = SavedTripFixtures.query("SJD", LocalDate.of(2026, 12, 9), LocalDate.of(2026, 12, 16)),
            fare =
                SavedTripFixtures.nonstop(
                    214, "Volaris", "Y4 942", "TIJ", "SJD", LocalDateTime.of(2026, 12, 9, 7, 0), LocalDateTime.of(2026, 12, 9, 9, 50), 110,
                ),
            savedAtEpochMs = 0,
            prices = emptyList(),
            lastCheck = null,
            note = "",
            noteEditedEpochMs = null,
            destination = FareDestination("San José del Cabo", "Mexico", "MX", imageUrl = null),
        )

    fun facts(days: Int = 8, places: List<Place> = DestinationFixtures.places, trip: SavedTrip = this.trip): PlanFacts =
        PlanFacts.of(trip, TestData.airport("TIJ"), TestData.airport("SJD"), places, days, "en-US")

    fun resource(path: String): String = checkNotNull(javaClass.getResource(path)) { path }.readText()

    /** The fixture stream [name] read through ClaudeStream. */
    fun stream(name: String): ClaudeStream = ClaudeStream().apply { resource("/claude/$name").lines().forEach(::onLine) }

    /** The plan the SJD stream carries. */
    val planText: String get() = resource("/claude/itinerary_sjd.json").trim()
}

/**
 * The first live plan (D38, 2026-11-06): the human's TIJ → SEA trip (Thu Jan 21 – Tue Jan 26 2027, 2 travellers, on
 * Aeromexico via Mexico City, landing at 19:55), the 12 places the app sent (resources/destination/SEA_en.json, the
 * saved destination file), and Claude Sonnet 5.5's stream (resources/claude/stream_live_sea.txt, message id and
 * signatures replaced). The trip's id is made up.
 */
internal object LiveSeaFixtures {
    val trip: SavedTrip =
        SavedTrip(
            id = "trip-sea",
            query =
                com.uaybalam.worldhop.core.fares.FareQuery(
                    com.uaybalam.worldhop.core.links.LinkQuery(
                        "TIJ",
                        "SEA",
                        com.uaybalam.worldhop.core.trip.TripType.ROUND_TRIP,
                        LocalDate.of(2027, 1, 21),
                        LocalDate.of(2027, 1, 26),
                        2,
                    ),
                    currency = "USD",
                    language = "en",
                    country = "us",
                ),
            fare =
                com.uaybalam.worldhop.core.fares.FareOption(
                    price = 1807,
                    minutes = 852,
                    stops = 1,
                    airlines = listOf("Aeromexico"),
                    departure = LocalDateTime.of(2027, 1, 21, 5, 43),
                    arrival = LocalDateTime.of(2027, 1, 21, 19, 55),
                    segments =
                        listOf(
                            com.uaybalam.worldhop.core.fares.FareSegment("TIJ", "MEX", LocalDateTime.of(2027, 1, 21, 5, 43), "AM", "173"),
                            com.uaybalam.worldhop.core.fares.FareSegment("MEX", "SEA", LocalDateTime.of(2027, 1, 21, 15, 50), "AM", "494"),
                        ),
                ),
            savedAtEpochMs = 0,
            prices = emptyList(),
            lastCheck = null,
            note = "",
            noteEditedEpochMs = null,
            destination = FareDestination("Seattle", "United States", "US", imageUrl = null),
        )

    val places: List<Place> by lazy {
        val decoded = com.uaybalam.worldhop.core.destination.DestinationCodec.decode(ItineraryFixtures.resource("/destination/SEA_en.json"))
        (decoded as com.uaybalam.worldhop.core.trip.Decoded.Ok).value.places
    }

    val facts: PlanFacts get() = PlanFacts.of(trip, TestData.airport("TIJ"), TestData.airport("SEA"), places, 6, "en-US")
}
