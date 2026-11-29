package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.trip.Decoded
import com.uaybalam.globehop.core.trip.StoreJson
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

/**
 * `filesDir/itineraries/<tripId>.json` (D38, pure): `{"version":1,"tripId","createdAtEpochMs","language","model",
 * "promptVersion","editedAtEpochMs","days":[{"number","date","stops":[{"kind","timeOfDay","title","note","place",
 * "flight"}]}]}`. Unknown fields are ignored and missing ones take their defaults (a plan saved before D39 has no
 * `editedAtEpochMs`); anything else that doesn't parse, an unknown stop kind or time of day included, is the corrupt
 * signal (DATA-06). A day's stop count isn't checked: the human's edits (D39) can go past the AI's MAX_STOPS_PER_DAY.
 */
object ItineraryCodec {
    private val SAFE_ID = Regex("[A-Za-z0-9_-]{1,64}")

    fun encode(itinerary: Itinerary): String =
        StoreJson.format.encodeToString(ItineraryRecord.serializer(), ItineraryRecord.of(itinerary))

    fun decode(text: String): Decoded<Itinerary> =
        StoreJson.decode(text, ItineraryRecord.serializer(), ItineraryRecord::toItinerary)

    /** The file for [tripId], or null for an id that isn't safe as a file name (saved trips use UUIDs). */
    fun fileName(tripId: String): String? = tripId.takeIf { SAFE_ID.matches(it) }?.let { it + JSON_EXTENSION }

    /** The trip id a file [name] holds, or null for another file (a `.tmp`, a `.corrupt-<ms>`). */
    fun tripId(name: String): String? = name.removeSuffix(JSON_EXTENSION).takeIf { it != name && SAFE_ID.matches(it) }

    private const val JSON_EXTENSION = ".json"
}

@Serializable
private data class ItineraryRecord(
    val version: Int = StoreJson.VERSION,
    val tripId: String,
    val createdAtEpochMs: Long,
    val language: String,
    val model: String,
    val promptVersion: Int? = null,
    val editedAtEpochMs: Long? = null,
    val days: List<DayRecord> = emptyList(),
) {
    fun toItinerary() = Itinerary(tripId, createdAtEpochMs, language, model, promptVersion, days.map(DayRecord::toDay), editedAtEpochMs)

    companion object {
        fun of(itinerary: Itinerary) =
            with(itinerary) {
                ItineraryRecord(
                    tripId = tripId,
                    createdAtEpochMs = createdAtEpochMs,
                    language = language,
                    model = model,
                    promptVersion = promptVersion,
                    editedAtEpochMs = editedAtEpochMs,
                    days = days.map(DayRecord::of),
                )
            }
    }
}

@Serializable
private data class DayRecord(val number: Int, val date: String, val stops: List<StopRecord> = emptyList()) {
    fun toDay() = ItineraryDay(number, LocalDate.parse(date), stops.map(StopRecord::toStop))

    companion object {
        fun of(day: ItineraryDay) = DayRecord(day.number, day.date.toString(), day.stops.map(StopRecord::of))
    }
}

@Serializable
private data class StopRecord(
    val kind: String,
    val timeOfDay: String? = null,
    val title: String = "",
    val note: String? = null,
    val place: SnapshotRecord? = null,
    val flight: FlightRecord? = null,
    // D58: Chupi's meal picks; absent before D58, and an unknown code reads as no meal, never a corrupt file.
    val meal: String? = null,
) {
    fun toStop() =
        ItineraryStop(
            kind = StopKind.of(kind),
            timeOfDay = timeOfDay?.let { TimeOfDay.of(it) ?: throw IllegalArgumentException(it) },
            title = title,
            note = note,
            place = place?.toSnapshot(),
            flight = flight?.toFlight(),
            meal = Meal.of(meal),
        )

    companion object {
        fun of(stop: ItineraryStop) =
            StopRecord(
                stop.kind.code,
                stop.timeOfDay?.code,
                stop.title,
                stop.note,
                stop.place?.let(SnapshotRecord::of),
                stop.flight?.let(FlightRecord::of),
                stop.meal?.code,
            )
    }
}

@Serializable
private data class SnapshotRecord(
    val title: String,
    val type: String? = null,
    val placeId: String? = null,
    val photoUrl: String? = null,
    val lat: Double? = null,
    val lon: Double? = null,
) {
    fun toSnapshot() = PlaceSnapshot(title, type, placeId, photoUrl, lat, lon)

    companion object {
        fun of(place: PlaceSnapshot) = with(place) { SnapshotRecord(title, type, placeId, photoUrl, lat, lon) }
    }
}

@Serializable
private data class FlightRecord(
    val time: String? = null,
    val airport: String,
    val otherCity: String? = null,
    val airlines: List<String> = emptyList(),
) {
    fun toFlight() = FlightFacts(time?.let(LocalTime::parse), airport, otherCity, airlines)

    companion object {
        fun of(flight: FlightFacts) = with(flight) { FlightRecord(time?.toString(), airport, otherCity, airlines) }
    }
}
