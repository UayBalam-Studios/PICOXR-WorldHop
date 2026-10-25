package com.uaybalam.globehop.ui.windows.search

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.util.TimeZone

class DateMillisTest {
    @Test
    fun datesAreUtcMidnights() {
        assertEquals(1_796_860_800_000L, DateMillis.of(LocalDate.of(2026, 12, 10)))
        assertEquals(LocalDate.of(2026, 12, 10), DateMillis.toDate(1_796_860_800_000L))
    }

    @Test
    fun noTimeZoneShiftsADay() {
        val saved = TimeZone.getDefault()
        try {
            for (zone in listOf("America/Tijuana", "Pacific/Honolulu", "Asia/Tokyo", "Pacific/Kiritimati")) {
                TimeZone.setDefault(TimeZone.getTimeZone(zone))
                val date = LocalDate.of(2026, 12, 17)
                assertEquals(zone, date, DateMillis.toDate(DateMillis.of(date)))
            }
        } finally {
            TimeZone.setDefault(saved)
        }
    }
}
