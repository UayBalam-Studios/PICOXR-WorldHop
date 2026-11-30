package com.uaybalam.globehop.core.trip

import com.uaybalam.globehop.core.config.TripConfig
import com.uaybalam.globehop.core.log.Evt
import com.uaybalam.globehop.core.log.evt

/** A new draft and the events the change emits. */
data class TripResult(val draft: TripDraft, val events: List<Evt>)

/** The trip draft's rules for each [TripAction] (FR-03, pure). */
object TripReducer {
    fun reduce(draft: TripDraft, action: TripAction): TripResult =
        when (action) {
            is TripAction.SelectAirport -> select(draft, action)
            is TripAction.SetActive ->
                TripResult(draft.copy(active = action.field), listOf(evt("field_active", "field" to action.field, "reason" to "user")))
            TripAction.Swap -> {
                val next = draft.copy(from = draft.to, to = draft.from)
                TripResult(next, listOf(evt("swapped", "from" to next.from, "to" to next.to)))
            }
            is TripAction.Clear -> {
                val next = draft.withAirport(action.field, null).copy(active = action.field)
                val events = mutableListOf(evt("field_cleared", "field" to action.field))
                if (draft.active != action.field) events += evt("field_active", "field" to action.field, "reason" to "user")
                TripResult(next, events)
            }
            is TripAction.SetTripType -> {
                val returnDate = if (action.tripType == TripType.ONE_WAY) null else draft.returnDate
                TripResult(
                    draft.copy(tripType = action.tripType, returnDate = returnDate),
                    listOf(evt("trip_type", "value" to action.tripType)),
                )
            }
            is TripAction.SetPassengers -> {
                val count = action.count.coerceIn(TripConfig.MIN_PASSENGERS, TripConfig.MAX_PASSENGERS)
                TripResult(draft.copy(passengers = count), listOf(evt("passengers", "count" to count)))
            }
            is TripAction.SetDates -> {
                val returnDate = if (draft.tripType == TripType.ONE_WAY) null else action.returnDate
                TripResult(
                    draft.copy(departure = action.departure, returnDate = returnDate),
                    listOf(evt("dates_set", "dep" to action.departure, "ret" to returnDate)),
                )
            }
            is TripAction.Restore -> {
                val events =
                    Field.entries.mapNotNull { field ->
                        action.draft.airport(field)?.let { iata ->
                            evt("airport_selected", "field" to field, "iata" to iata, "source" to action.source.code)
                        }
                    }
                TripResult(action.draft, events)
            }
            is TripAction.StartOver ->
                TripResult(
                    TripDraft(tripType = draft.tripType, passengers = draft.passengers),
                    listOf(evt("trip_cleared", "reason" to action.reason)),
                )
            is TripAction.SetUp -> {
                val next =
                    draft.copy(
                        from = action.from,
                        to = action.to,
                        tripType = TripType.ROUND_TRIP,
                        departure = action.departure,
                        returnDate = action.returnDate,
                    )
                val source = action.source.code
                TripResult(
                    next,
                    listOf(
                        evt("airport_selected", "field" to Field.FROM, "iata" to action.from, "source" to source),
                        evt("airport_selected", "field" to Field.TO, "iata" to action.to, "source" to source),
                        evt("trip_type", "value" to TripType.ROUND_TRIP),
                        evt("dates_set", "dep" to action.departure, "ret" to action.returnDate),
                    ),
                )
            }
        }

    /**
     * Sets the field. Setting FROM while TO is empty moves the active field to TO, and setting TO while FROM is empty
     * moves it to FROM; otherwise the active field stays. Picking the airport already in the other field is allowed
     * (TripRules blocks the search).
     */
    private fun select(draft: TripDraft, action: TripAction.SelectAirport): TripResult {
        val field = action.field ?: draft.active
        val set = draft.withAirport(field, action.iata)
        val active =
            when {
                field == Field.FROM && set.to == null -> Field.TO
                field == Field.TO && set.from == null -> Field.FROM
                else -> draft.active
            }
        val events = mutableListOf(evt("airport_selected", "field" to field, "iata" to action.iata, "source" to action.source.code))
        if (active != draft.active) events += evt("field_active", "field" to active, "reason" to "auto")
        return TripResult(set.copy(active = active), events)
    }
}
