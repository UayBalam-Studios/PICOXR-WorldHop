package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.DestinationConfig
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.math.Geo
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.saved.SavedTrip
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

/**
 * What a plan is made from (D38): the trip's destination and dates, the travellers, the local landing time, and the
 * Things to do places, which the AI cites by id ("p1" is the first). [variables] fill the prompt's template
 * (BundledPlanPrompt since D60), and [factsJson] is the user message when it has none. Nothing here names the traveller.
 */
data class PlanFacts(
    val tripId: String,
    val destination: String,
    val country: String?,
    val airport: String,
    val airportName: String?,
    val airportLocation: LatLon?,
    val fromCity: String,
    val airlines: List<String>,
    val start: LocalDate,
    val days: Int,
    val returnDate: LocalDate?,
    val travellers: Int,
    val arrival: LocalDateTime?,
    val language: String,
    val places: List<Place>,
) {
    /** The plan's last day. */
    val end: LocalDate get() = start.plusDays(days - 1L)

    /** The places by the ids the prompt gives them, in order. */
    val placeIds: Map<String, Place>
        get() = places.withIndex().associate { (index, place) -> PLACE_ID_PREFIX + (index + 1) to place }

    /** The landing's time of day on Day 1, for a trip saved with a flight; the parser and Chupi's planner (D58) share it. */
    val landing: TimeOfDay? get() = arrival?.toLocalTime()?.let(TimeOfDay::at)

    /** The plan day the trip home leaves on, when that's inside the plan. */
    val departureDay: Int?
        get() = returnDate?.let { ChronoUnit.DAYS.between(start, it).toInt() + 1 }?.takeIf { it in 1..days }

    /** The template's variables (docs/prompts/plan_my_trip_prompt.md), as text. */
    fun variables(): Map<String, String> =
        linkedMapOf(
            DESTINATION to destinationLabel(),
            AIRPORT to airportLabel(),
            START_DATE to start.toString(),
            END_DATE to end.toString(),
            DAYS to days.toString(),
            TRAVELLERS to travellers.toString(),
            ARRIVAL_TIME to arrivalTime(),
            LAST_DAY_NOTE to lastDayNote(),
            LANGUAGE to language,
            PLACES to placesJson().toString(),
        )

    /** The same facts as one JSON object, numbers and the places list typed. */
    fun factsJson(): String =
        buildJsonObject {
            put(DESTINATION, destinationLabel())
            put(AIRPORT, airportLabel())
            put(START_DATE, start.toString())
            put(END_DATE, end.toString())
            put(DAYS, days)
            put(TRAVELLERS, travellers)
            put(ARRIVAL_TIME, arrivalTime())
            put(LAST_DAY_NOTE, lastDayNote())
            put(LANGUAGE, language)
            put(PLACES, placesJson())
        }.toString()

    /** `[{"id":"p1","name","type","categories","km","rating"}…]`; a missing field is left out. */
    fun placesJson(): JsonArray =
        buildJsonArray {
            placeIds.forEach { (id, place) ->
                addJsonObject {
                    put(PLACE_ID, id)
                    put(PLACE_NAME, place.title)
                    place.type?.let { put(PLACE_TYPE, it) }
                    putJsonArray(PLACE_CATEGORIES) { place.categories.sortedBy { it.ordinal }.forEach { add(it.code) } }
                    km(place)?.let { put(PLACE_KM, it) }
                    place.rating?.let { put(PLACE_RATING, it) }
                }
            }
        }

    private fun destinationLabel(): String =
        country?.takeIf { it.isNotBlank() && !it.equals(destination, ignoreCase = true) }?.let { "$destination, $it" } ?: destination

    private fun airportLabel(): String = airportName?.takeIf { it.isNotBlank() }?.let { "$airport ($it)" } ?: airport

    private fun arrivalTime(): String = arrival?.toLocalTime()?.format(TIME) ?: UNKNOWN

    private fun lastDayNote(): String {
        val day = departureDay ?: return ""
        return String.format(Locale.ROOT, LAST_DAY_TEXT, day, start.plusDays(day - 1L), airport)
    }

    private fun km(place: Place): Int? {
        val from = airportLocation ?: return null
        val to = place.location ?: return null
        return Geo.distanceKm(from, to).roundToInt()
    }

    companion object {
        // The variables, the template's contract (docs/prompts/plan_my_trip_prompt.md).
        const val DESTINATION = "destination"
        const val AIRPORT = "airport"
        const val START_DATE = "start_date"
        const val END_DATE = "end_date"
        const val DAYS = "days"
        const val TRAVELLERS = "travellers"
        const val ARRIVAL_TIME = "arrival_time"
        const val LAST_DAY_NOTE = "last_day_note"
        const val LANGUAGE = "language"
        const val PLACES = "places"

        /** The id prefix of the places sent: "p1", "p2"… */
        const val PLACE_ID_PREFIX = "p"

        private const val PLACE_ID = "id"
        private const val PLACE_NAME = "name"
        private const val PLACE_TYPE = "type"
        private const val PLACE_CATEGORIES = "categories"
        private const val PLACE_KM = "km"
        private const val PLACE_RATING = "rating"

        private const val UNKNOWN = "unknown"
        private const val LAST_DAY_TEXT =
            "Day %d (%s) is the day you fly home from %s. The return flight's time isn't known, so keep that day light."
        private val TIME = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)

        /**
         * The facts for planning [days] days of [trip] in [language]: [to] and [from] are its airports (null when the
         * data lacks them), and [places] Things to do's, of which the first PLACES_MAX go.
         */
        fun of(trip: SavedTrip, from: Airport?, to: Airport?, places: List<Place>, days: Int, language: String): PlanFacts {
            val link = trip.query.link
            return PlanFacts(
                tripId = trip.id,
                destination = trip.destination?.city?.takeIf { it.isNotBlank() } ?: to?.displayCity ?: link.to,
                country = trip.destination?.country?.takeIf { it.isNotBlank() } ?: to?.countryName,
                airport = link.to,
                airportName = to?.name,
                airportLocation = to?.latLon,
                fromCity = from?.displayCity ?: link.from,
                airlines = trip.fare?.airlines.orEmpty(),
                start = PlanDays.start(trip),
                days = PlanDays.clamp(days),
                returnDate = PlanDays.returnDate(trip),
                travellers = link.passengers,
                arrival = trip.fare?.arrival,
                language = language,
                places = places.take(DestinationConfig.PLACES_MAX),
            )
        }
    }
}
