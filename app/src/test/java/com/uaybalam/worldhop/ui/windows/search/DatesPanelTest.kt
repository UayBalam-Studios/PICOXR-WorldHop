package com.uaybalam.worldhop.ui.windows.search

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class DatesPanelTest {
    private val format = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)
    private val dec10 = LocalDate.of(2026, 12, 10)
    private val dec17 = LocalDate.of(2026, 12, 17)

    private fun label(start: LocalDate?, end: LocalDate?, oneWay: Boolean = false) =
        rangeLabel(start, end, oneWay, format, departure = "Departure", returnLabel = "Return", rangeTemplate = "%1\$s – %2\$s")

    @Test
    fun aRoundTripShowsBothDates() {
        assertEquals("Thu, Dec 10 – Thu, Dec 17", label(dec10, dec17))
    }

    @Test
    fun anEndNotPickedYetShowsItsName() {
        assertEquals("Thu, Dec 10 – Return", label(dec10, null))
        assertEquals("Departure – Return", label(null, null))
    }

    @Test
    fun oneWayShowsOneDate() {
        assertEquals("Thu, Dec 10", label(dec10, dec17, oneWay = true))
        assertEquals("Departure", label(null, null, oneWay = true))
    }
}
