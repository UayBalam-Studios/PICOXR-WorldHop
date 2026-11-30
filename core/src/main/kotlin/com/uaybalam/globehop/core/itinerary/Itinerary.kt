package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.destination.Place
import java.time.LocalDate
import java.time.LocalTime

/**
 * A trip's day-by-day plan (D38, board 4b): one [ItineraryDay] per day from the arrival date, written by [model] from
 * prompt version [promptVersion] (PromptLayer's until D60, BundledPlanPrompt's since), in [language] (a BCP 47 tag).
 * [editedAtEpochMs] is the human's last edit (D39), or null while the plan is the AI's as it came.
 */
data class Itinerary(
    val tripId: String,
    val createdAtEpochMs: Long,
    val language: String,
    val model: String,
    val promptVersion: Int?,
    val days: List<ItineraryDay>,
    val editedAtEpochMs: Long? = null,
) {
    /** Every stop, the pinned flight stops included ("8 days · 20 stops"). */
    val stopCount: Int get() = days.sumOf { it.stops.size }
}

/** Day [number] (1-based) of a plan, on [date], with its stops in [ItineraryStop.ORDER]. */
data class ItineraryDay(val number: Int, val date: LocalDate, val stops: List<ItineraryStop>)

/**
 * One stop of a day. A [StopKind.SUGGESTED] stop is the AI's: [title], an optional short [note], and the Things to do
 * [place] it is, if any. The pinned flight stops are the app's: they have no title, and their text comes from [flight]
 * at display time. [timeOfDay] is null only for the trip home, whose time isn't known. A [meal] is one of Chupi's meal
 * picks in an offline plan (D58); AI plans have none.
 */
data class ItineraryStop(
    val kind: StopKind,
    val timeOfDay: TimeOfDay?,
    val title: String,
    val note: String? = null,
    val place: PlaceSnapshot? = null,
    val flight: FlightFacts? = null,
    val meal: Meal? = null,
) {
    /** The flight stops stay put ("stays put", the lock). */
    val pinned: Boolean get() = kind != StopKind.SUGGESTED

    /**
     * The meal the card names in place of the time of day ("Lunch"), while the stop is still in its meal's part of the
     * day: a lunch moved to the evening reads "Evening" (the move gives it the evening's slot), and Undo brings "Lunch"
     * back.
     */
    val shownMeal: Meal? get() = meal?.takeIf { it.fits(timeOfDay) }

    companion object {
        /** A day's order: by time of day, the landing first in its slot, and the trip home, with no time, last. */
        val ORDER: Comparator<ItineraryStop> =
            compareBy<ItineraryStop> { it.timeOfDay?.ordinal ?: Int.MAX_VALUE }.thenBy { if (it.kind == StopKind.ARRIVAL) 0 else 1 }

        /** Landing at [airport] at [time], local, on [airlines] from [fromCity]. */
        fun arrival(time: LocalTime, airport: String, fromCity: String?, airlines: List<String>) =
            ItineraryStop(StopKind.ARRIVAL, TimeOfDay.at(time), title = "", flight = FlightFacts(time, airport, fromCity, airlines))

        /** Flying home from [airport] to [toCity]; the return flight isn't picked, so it has no time or airline. */
        fun departure(airport: String, toCity: String?) =
            ItineraryStop(StopKind.DEPARTURE, timeOfDay = null, title = "", flight = FlightFacts(null, airport, toCity, emptyList()))
    }
}

enum class StopKind(val code: String) {
    /** Landing on Day 1: "9:50 AM · Your flight / Land at SJD / Volaris from Tijuana", locked. */
    ARRIVAL("arrival"),

    /** The return date's day, when it's inside the plan: "Fly home from SJD", with no time. */
    DEPARTURE("departure"),
    SUGGESTED("suggested"),
    ;

    companion object {
        /** @throws IllegalArgumentException for an unknown code. */
        fun of(code: String): StopKind = entries.firstOrNull { it.code == code } ?: throw IllegalArgumentException(code)
    }
}

/**
 * A meal in an offline plan (D58): each has one [slot] Chupi plans it at, and is still that meal anywhere in [shownIn].
 * [code] is the plan file's and the planner's JSON `meal`.
 */
enum class Meal(val code: String, val slot: TimeOfDay, private val shownIn: ClosedRange<TimeOfDay>) {
    BREAKFAST("breakfast", TimeOfDay.MORNING, TimeOfDay.EARLY_MORNING..TimeOfDay.LATE_MORNING),
    LUNCH("lunch", TimeOfDay.MIDDAY, TimeOfDay.MIDDAY..TimeOfDay.AFTERNOON),
    DINNER("dinner", TimeOfDay.EVENING, TimeOfDay.EVENING..TimeOfDay.NIGHT),
    ;

    /** Whether a stop at [time] is still this meal. */
    fun fits(time: TimeOfDay?): Boolean = time != null && time in shownIn

    companion object {
        /** Null for an unknown or absent code: a label never costs a plan. */
        fun of(code: String?): Meal? = entries.firstOrNull { it.code == code }
    }
}

/**
 * When in the day a stop happens, the schema's `time_of_day`, in order. [fromHour] is the local hour the slot starts at,
 * which puts the landing in its slot.
 */
enum class TimeOfDay(val code: String, val fromHour: Int) {
    EARLY_MORNING("early_morning", ItineraryConfig.EARLY_MORNING_FROM_HOUR),
    MORNING("morning", ItineraryConfig.MORNING_FROM_HOUR),
    LATE_MORNING("late_morning", ItineraryConfig.LATE_MORNING_FROM_HOUR),
    MIDDAY("midday", ItineraryConfig.MIDDAY_FROM_HOUR),
    AFTERNOON("afternoon", ItineraryConfig.AFTERNOON_FROM_HOUR),
    EVENING("evening", ItineraryConfig.EVENING_FROM_HOUR),
    NIGHT("night", ItineraryConfig.NIGHT_FROM_HOUR),
    ;

    companion object {
        fun of(code: String?): TimeOfDay? = entries.firstOrNull { it.code == code }

        /** The slot [time] falls in. */
        fun at(time: LocalTime): TimeOfDay = entries.last { time.hour >= it.fromHour }
    }
}

/**
 * A flight stop's facts, kept with the plan: the local [time] when known, the trip's destination [airport] (IATA), the
 * [otherCity] (where the landing flew from, or where the trip home goes) and the outbound's [airlines].
 */
data class FlightFacts(val time: LocalTime?, val airport: String, val otherCity: String?, val airlines: List<String>)

/**
 * The Things to do place a stop is, kept with the plan: Things to do's places are fetched again after 30 days, so a
 * reference into that list could later point at another place.
 */
data class PlaceSnapshot(
    val title: String,
    val type: String?,
    val placeId: String?,
    val photoUrl: String?,
    val lat: Double?,
    val lon: Double?,
) {
    /** The place again, for Google Maps (D36) and the distance line; it has no categories or rating. */
    fun toPlace(): Place =
        Place(title = title, type = type, typeIds = emptyList(), lat = lat, lon = lon, rating = null, reviews = null, placeId = placeId, photoUrl = photoUrl)

    companion object {
        fun of(place: Place) = PlaceSnapshot(place.title, place.type, place.placeId, place.photoUrl, place.lat, place.lon)
    }
}
