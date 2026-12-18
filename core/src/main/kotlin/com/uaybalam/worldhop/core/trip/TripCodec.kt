package com.uaybalam.worldhop.core.trip

import com.uaybalam.worldhop.core.config.TripConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.LocalDate

/**
 * trip.json (DATA-03, pure), e.g. `{"version":1,"from":"TIJ","to":"CUN","tripType":"ROUND_TRIP","passengers":2,
 * "departure":"2026-12-10","return":"2026-12-17","active":"TO"}`, with nulls for what isn't set. Unknown fields are
 * ignored; anything else that doesn't parse is the corrupt signal (DATA-06). Passengers clamp to 1–9.
 */
object TripCodec {
    fun encode(draft: TripDraft): String = StoreJson.format.encodeToString(TripRecord.serializer(), TripRecord.of(draft))

    fun decode(text: String): Decoded<TripDraft> = StoreJson.decode(text, TripRecord.serializer(), TripRecord::toDraft)
}

/** DATA-03's fields in its order; dates are ISO `yyyy-MM-dd`. */
@Serializable
private data class TripRecord(
    val version: Int = StoreJson.VERSION,
    val from: String? = null,
    val to: String? = null,
    val tripType: TripType = TripType.ROUND_TRIP,
    val passengers: Int = TripConfig.MIN_PASSENGERS,
    val departure: String? = null,
    @SerialName("return") val returnDate: String? = null,
    val active: Field = Field.FROM,
) {
    fun toDraft() =
        TripDraft(
            from = from,
            to = to,
            tripType = tripType,
            passengers = passengers.coerceIn(TripConfig.MIN_PASSENGERS, TripConfig.MAX_PASSENGERS),
            departure = departure?.let(LocalDate::parse),
            returnDate = returnDate?.let(LocalDate::parse),
            active = active,
        )

    companion object {
        fun of(draft: TripDraft) =
            TripRecord(
                from = draft.from,
                to = draft.to,
                tripType = draft.tripType,
                passengers = draft.passengers,
                departure = draft.departure?.toString(),
                returnDate = draft.returnDate?.toString(),
                active = draft.active,
            )
    }
}
