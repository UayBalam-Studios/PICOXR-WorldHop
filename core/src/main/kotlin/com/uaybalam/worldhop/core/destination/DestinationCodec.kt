package com.uaybalam.worldhop.core.destination

import com.uaybalam.worldhop.core.trip.Decoded
import com.uaybalam.worldhop.core.trip.StoreJson
import kotlinx.serialization.Serializable

/**
 * `filesDir/destinations/<IATA>_<lang>.json` (FR-44, pure):
 * `{"version":1,"iata","lang","about","aboutFetchedAtEpochMs","places","placesFetchedAtEpochMs"}`. Unknown fields are
 * ignored and missing ones take their defaults; anything else that doesn't parse is the corrupt signal (DATA-06).
 */
object DestinationCodec {
    fun encode(destination: Destination): String =
        StoreJson.format.encodeToString(DestinationRecord.serializer(), DestinationRecord.of(destination))

    fun decode(text: String): Decoded<Destination> =
        StoreJson.decode(text, DestinationRecord.serializer(), DestinationRecord::toDestination)

    /** The file name for [iata] in [language]. */
    fun fileName(iata: String, language: String): String = iata + "_" + language + JSON_EXTENSION

    private const val JSON_EXTENSION = ".json"
}

@Serializable
private data class DestinationRecord(
    val version: Int = StoreJson.VERSION,
    val iata: String,
    val lang: String,
    val about: AboutRecord? = null,
    val aboutFetchedAtEpochMs: Long? = null,
    val places: List<PlaceRecord> = emptyList(),
    val placesFetchedAtEpochMs: Long? = null,
) {
    fun toDestination() =
        Destination(
            iata = iata,
            language = lang,
            about = about?.toAbout(),
            aboutFetchedAtEpochMs = aboutFetchedAtEpochMs,
            places = places.map(PlaceRecord::toPlace),
            placesFetchedAtEpochMs = placesFetchedAtEpochMs,
        )

    companion object {
        fun of(destination: Destination) =
            DestinationRecord(
                iata = destination.iata,
                lang = destination.language,
                about = destination.about?.let(AboutRecord::of),
                aboutFetchedAtEpochMs = destination.aboutFetchedAtEpochMs,
                places = destination.places.map(PlaceRecord::of),
                placesFetchedAtEpochMs = destination.placesFetchedAtEpochMs,
            )
    }
}

@Serializable
private data class AboutRecord(
    val title: String,
    val extract: String,
    val lat: Double? = null,
    val lon: Double? = null,
    val pageUrl: String? = null,
    val attribution: String? = null,
) {
    fun toAbout() = About(title, extract, lat, lon, pageUrl, attribution)

    companion object {
        fun of(about: About) = AboutRecord(about.title, about.extract, about.lat, about.lon, about.pageUrl, about.attribution)
    }
}

@Serializable
private data class PlaceRecord(
    val title: String,
    val type: String? = null,
    val typeIds: List<String> = emptyList(),
    val lat: Double? = null,
    val lon: Double? = null,
    val rating: Double? = null,
    val reviews: Int? = null,
    val placeId: String? = null,
    val photoUrl: String? = null,
) {
    fun toPlace() = Place(title, type, typeIds, lat, lon, rating, reviews, placeId, photoUrl)

    companion object {
        fun of(place: Place) =
            with(place) { PlaceRecord(title, type, typeIds, lat, lon, rating, reviews, placeId, photoUrl) }
    }
}
