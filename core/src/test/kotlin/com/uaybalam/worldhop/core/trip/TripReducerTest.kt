package com.uaybalam.worldhop.core.trip

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class TripReducerTest {
    private fun TripDraft.then(action: TripAction) = TripReducer.reduce(this, action)

    private fun select(iata: String, field: Field? = null) = TripAction.SelectAirport(iata, field, SelectSource.GLOBE)

    @Test
    fun fromThenToAdvancesTheActiveField() {
        val first = TripDraft().then(select("TIJ"))
        assertEquals("TIJ", first.draft.from)
        assertEquals(Field.TO, first.draft.active)
        assertEquals(listOf("airport_selected", "field_active"), first.events.map { it.name })
        assertEquals("auto", first.events[1]["reason"])

        val second = first.draft.then(select("CUN"))
        assertEquals("CUN", second.draft.to)
        assertEquals(Field.TO, second.draft.active)
        assertEquals(listOf("airport_selected"), second.events.map { it.name })
        assertEquals(Field.TO, second.events[0]["field"])
        assertEquals("globe", second.events[0]["source"])
    }

    @Test
    fun selectingFromWhileToIsSetKeepsTheActiveField() {
        val result = TripDraft(to = "CUN", active = Field.FROM).then(select("TIJ"))
        assertEquals(TripDraft(from = "TIJ", to = "CUN", active = Field.FROM), result.draft)
        assertEquals(listOf("airport_selected"), result.events.map { it.name })
    }

    @Test
    fun selectingToWhileFromIsEmptyMovesToFrom() {
        val result = TripDraft(active = Field.TO).then(select("CUN"))
        assertEquals(Field.FROM, result.draft.active)
    }

    @Test
    fun aLandmarkDestinationLeavesFromActive() {
        // Set as destination (D43) with To active: From becomes active by itself, so the next pinch on the globe fills it.
        val result = TripDraft(active = Field.TO).then(TripAction.SelectAirport("SEA", Field.TO, SelectSource.LANDMARK))
        assertEquals(TripDraft(to = "SEA", active = Field.FROM), result.draft)
        assertEquals(listOf("airport_selected", "field_active"), result.events.map { it.name })
        assertEquals("landmark", result.events[0]["source"])
        assertEquals("auto", result.events[1]["reason"])
        // From already active: it stays so, with no second event.
        val fromActive = TripDraft().then(TripAction.SelectAirport("SEA", Field.TO, SelectSource.LANDMARK))
        assertEquals(Field.FROM, fromActive.draft.active)
        assertEquals(listOf("airport_selected"), fromActive.events.map { it.name })
    }

    @Test
    fun startOverKeepsOnlyTheTripTypeAndPassengers() {
        // D44: the tour's replay starts a fresh search; From is active again.
        val full =
            TripDraft(
                from = "TIJ",
                to = "CUN",
                tripType = TripType.ONE_WAY,
                passengers = 3,
                departure = LocalDate.of(2026, 12, 10),
                active = Field.TO,
            )
        val result = full.then(TripAction.StartOver(reason = "tour"))
        assertEquals(TripDraft(tripType = TripType.ONE_WAY, passengers = 3, active = Field.FROM), result.draft)
        assertEquals(listOf("EVT trip_cleared reason=tour"), result.events.map { it.format() })
    }

    @Test
    fun chupisSetUpFillsTheWholeTripInOneChange() {
        // D56: a one-way trip with other airports becomes Chupi's round trip; the passengers stay.
        val before = TripDraft(from = "LAX", to = "CUN", tripType = TripType.ONE_WAY, passengers = 2, departure = LocalDate.of(2026, 12, 10))
        val dep = LocalDate.of(2027, 3, 27)
        val ret = LocalDate.of(2027, 4, 3)
        val result = before.then(TripAction.SetUp("TIJ", "HND", dep, ret, SelectSource.CHUPI))
        assertEquals(
            before.copy(from = "TIJ", to = "HND", tripType = TripType.ROUND_TRIP, departure = dep, returnDate = ret),
            result.draft,
        )
        assertEquals(
            listOf(
                "EVT airport_selected field=FROM iata=TIJ source=chupi",
                "EVT airport_selected field=TO iata=HND source=chupi",
                "EVT trip_type value=ROUND_TRIP",
                "EVT dates_set dep=2027-03-27 ret=2027-04-03",
            ),
            result.events.map { it.format() },
        )
    }

    @Test
    fun swapExchangesTheAirportsAndKeepsTheActiveField() {
        val result = TripDraft(from = "TIJ", to = "CUN", active = Field.TO).then(TripAction.Swap)
        assertEquals(TripDraft(from = "CUN", to = "TIJ", active = Field.TO), result.draft)
        assertEquals("swapped", result.events.single().name)
    }

    @Test
    fun clearEmptiesTheFieldAndMakesItActive() {
        val result = TripDraft(from = "TIJ", to = "CUN", active = Field.TO).then(TripAction.Clear(Field.FROM))
        assertNull(result.draft.from)
        assertEquals(Field.FROM, result.draft.active)
        assertEquals(listOf("field_cleared", "field_active"), result.events.map { it.name })
    }

    @Test
    fun oneWayClearsTheReturn() {
        val dates = TripDraft(departure = LocalDate.of(2026, 12, 10), returnDate = LocalDate.of(2026, 12, 17))
        val oneWay = dates.then(TripAction.SetTripType(TripType.ONE_WAY)).draft
        assertNull(oneWay.returnDate)
        // One way ignores a return date.
        val set = oneWay.then(TripAction.SetDates(LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 18))).draft
        assertEquals(LocalDate.of(2026, 12, 11), set.departure)
        assertNull(set.returnDate)
    }

    @Test
    fun passengersClampToOneAndNine() {
        assertEquals(1, TripDraft().then(TripAction.SetPassengers(0)).draft.passengers)
        assertEquals(9, TripDraft().then(TripAction.SetPassengers(12)).draft.passengers)
        assertEquals(3, TripDraft().then(TripAction.SetPassengers(3)).draft.passengers)
    }

    @Test
    fun restoreReplacesTheDraftAndReportsEachAirport() {
        val saved = TripDraft(from = "TIJ", to = "CUN", passengers = 2, departure = LocalDate.of(2026, 12, 10), active = Field.TO)
        val result = TripDraft(from = "MEX").then(TripAction.Restore(saved, SelectSource.RESTORE))
        assertEquals(saved, result.draft)
        assertEquals(listOf("airport_selected", "airport_selected"), result.events.map { it.name })
        assertEquals(listOf(Field.FROM, Field.TO), result.events.map { it["field"] })
        assertEquals(listOf("TIJ", "CUN"), result.events.map { it["iata"] })
        assertEquals(listOf("restore", "restore"), result.events.map { it["source"] })
    }

    @Test
    fun restoringARecentWithOneAirportReportsOnlyIt() {
        val result = TripDraft().then(TripAction.Restore(TripDraft(to = "CUN"), SelectSource.RECENT))
        assertEquals("CUN", result.events.single()["iata"])
        assertEquals("recent", result.events.single()["source"])
    }
}
