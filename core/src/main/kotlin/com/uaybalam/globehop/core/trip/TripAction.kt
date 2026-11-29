package com.uaybalam.globehop.core.trip

import java.time.LocalDate

/** Where a selection came from (`airport_selected source=…`). */
enum class SelectSource(val code: String) {
    SEARCH("search"),
    GLOBE("globe"),
    LIST("list"),
    RECENT("recent"),
    RESTORE("restore"),

    /** A landmark preview's Set as destination (D43). */
    LANDMARK("landmark"),

    /** Chupi's trip finder: its From answer and Set up this trip (D56). */
    CHUPI("chupi"),
}

/** Changes to the trip draft (FR-03). */
sealed interface TripAction {
    /** Sets [field], or the active field when it's null. */
    data class SelectAirport(val iata: String, val field: Field?, val source: SelectSource) : TripAction

    data class SetActive(val field: Field) : TripAction

    data object Swap : TripAction

    data class Clear(val field: Field) : TripAction

    data class SetTripType(val tripType: TripType) : TripAction

    data class SetPassengers(val count: Int) : TripAction

    /** [returnDate] is ignored for a one-way trip. */
    data class SetDates(val departure: LocalDate, val returnDate: LocalDate?) : TripAction

    /**
     * Replaces the draft with a saved one that already went through [TripRules.sanitize] (FR-19): the launch restore
     * ([SelectSource.RESTORE]) or a recent search ([SelectSource.RECENT]).
     */
    data class Restore(val draft: TripDraft, val source: SelectSource) : TripAction

    /**
     * Chupi's Set up this trip (D56): From, To, round trip and the dates in one change, so the walk-through and the
     * globe's route see the finished trip, not the new From with the old To in between. The passengers stay.
     */
    data class SetUp(val from: String, val to: String, val departure: LocalDate, val returnDate: LocalDate, val source: SelectSource) : TripAction

    /**
     * A fresh search (D44, the first-flight tour's replay): From, To and the dates go, the trip type and passengers
     * stay, and From is active. [reason] goes in `trip_cleared`.
     */
    data class StartOver(val reason: String) : TripAction
}
