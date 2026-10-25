package com.uaybalam.globehop.core.trip

import com.uaybalam.globehop.core.config.TripConfig
import java.time.LocalDate

/** The trip being built (FR-03). Airports are IATA codes; [active] is the field the globe fills (D-13). */
data class TripDraft(
    val from: String? = null,
    val to: String? = null,
    val tripType: TripType = TripType.ROUND_TRIP,
    val passengers: Int = TripConfig.MIN_PASSENGERS,
    val departure: LocalDate? = null,
    val returnDate: LocalDate? = null,
    val active: Field = Field.FROM,
) {
    fun airport(field: Field): String? = if (field == Field.FROM) from else to

    fun withAirport(field: Field, iata: String?): TripDraft = if (field == Field.FROM) copy(from = iata) else copy(to = iata)
}
