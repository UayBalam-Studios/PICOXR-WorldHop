package com.uaybalam.worldhop.ui.windows.search

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class RecentDatesTest {
    private val dec10 = LocalDate.of(2026, 12, 10)

    private fun format(returnDate: LocalDate?) = RecentDates.format(dec10, returnDate, Locale.US)

    @Test
    fun oneWayShowsTheDepartureOnly() {
        assertEquals("Dec 10", format(null))
    }

    @Test
    fun aRangeWithinAMonthSharesTheMonth() {
        assertEquals("Dec 10–17", format(LocalDate.of(2026, 12, 17)))
    }

    @Test
    fun aRangeAcrossMonthsOrYearsNamesBoth() {
        assertEquals("Dec 10 – Jan 3", format(LocalDate.of(2027, 1, 3)))
        assertEquals("Nov 20 – Dec 2", RecentDates.format(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 12, 2), Locale.US))
    }

    @Test
    fun aSameDayReturnShowsOneDate() {
        assertEquals("Dec 10", format(dec10))
    }
}
