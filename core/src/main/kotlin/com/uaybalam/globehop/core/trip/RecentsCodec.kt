package com.uaybalam.globehop.core.trip

import com.uaybalam.globehop.core.config.TripConfig
import com.uaybalam.globehop.core.links.FlightProvider
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

/**
 * recents.json (DATA-04, pure): `{"version":1,"items":[{"from","to","tripType","passengers","departure","return",
 * "provider","searchedAtEpochMs"}]}`, newest first. Unknown fields are ignored; anything else that doesn't parse is
 * the corrupt signal (DATA-06). At most MAX_RECENTS items are read.
 */
object RecentsCodec {
    fun encode(items: List<RecentSearch>): String =
        StoreJson.format.encodeToString(RecentsRecord.serializer(), RecentsRecord(items = items.map(RecentRecord::of)))

    fun decode(text: String): Decoded<List<RecentSearch>> =
        StoreJson.decode(text, RecentsRecord.serializer()) { record ->
            record.items.take(TripConfig.MAX_RECENTS).map(RecentRecord::toRecent)
        }
}

@Serializable
private data class RecentsRecord(val version: Int = StoreJson.VERSION, val items: List<RecentRecord> = emptyList())

/** One DATA-04 item; dates are ISO `yyyy-MM-dd`. */
@Serializable
private data class RecentRecord(
    val from: String,
    val to: String,
    val tripType: TripType,
    val passengers: Int,
    val departure: String,
    @SerialName("return") val returnDate: String? = null,
    val provider: FlightProvider,
    val searchedAtEpochMs: Long,
) {
    fun toRecent() =
        RecentSearch(
            from = from,
            to = to,
            tripType = tripType,
            passengers = passengers.coerceIn(TripConfig.MIN_PASSENGERS, TripConfig.MAX_PASSENGERS),
            departure = LocalDate.parse(departure),
            returnDate = returnDate?.let(LocalDate::parse),
            provider = provider,
            searchedAtEpochMs = searchedAtEpochMs,
        )

    companion object {
        fun of(recent: RecentSearch) =
            RecentRecord(
                from = recent.from,
                to = recent.to,
                tripType = recent.tripType,
                passengers = recent.passengers,
                departure = recent.departure.toString(),
                returnDate = recent.returnDate?.toString(),
                provider = recent.provider,
                searchedAtEpochMs = recent.searchedAtEpochMs,
            )
    }
}
