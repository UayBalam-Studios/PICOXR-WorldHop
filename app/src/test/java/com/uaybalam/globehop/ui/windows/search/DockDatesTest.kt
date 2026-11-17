package com.uaybalam.globehop.ui.windows.search

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** D41: the dock's dates button, docs/ui/mockups/V2Dock ("Add dates", "Dec 9 – Dec 16"). */
class DockDatesTest {
    private val format = DateTimeFormatter.ofPattern(DOCK_DATE_PATTERN, Locale.US)
    private val dec9 = LocalDate.of(2026, 12, 9)
    private val dec16 = LocalDate.of(2026, 12, 16)

    private fun value(departure: LocalDate?, returnDate: LocalDate?, oneWay: Boolean = false) =
        dockDatesValue(departure, returnDate, oneWay, format, addDates = "Add dates", returnLabel = "Return", rangeTemplate = "%1\$s – %2\$s")

    @Test
    fun noDepartureAsksForDates() {
        assertEquals("Add dates", value(null, null))
        assertEquals("Add dates", value(null, dec16))
        assertEquals("Add dates", value(null, null, oneWay = true))
    }

    @Test
    fun aRoundTripShowsBothDatesAsTheBoardDoes() {
        assertEquals("Dec 9 – Dec 16", value(dec9, dec16))
    }

    @Test
    fun aReturnNotPickedYetShowsItsName() {
        assertEquals("Dec 9 – Return", value(dec9, null))
    }

    @Test
    fun oneWayShowsTheDeparture() {
        assertEquals("Dec 9", value(dec9, dec16, oneWay = true))
    }
}
