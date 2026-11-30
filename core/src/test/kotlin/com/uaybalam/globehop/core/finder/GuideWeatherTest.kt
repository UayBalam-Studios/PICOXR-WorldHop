package com.uaybalam.globehop.core.finder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class GuideWeatherTest {
    private val tokyo =
        testPlace(
            "tokyo",
            "HND",
            highs = listOf(10.0, 10.0, 14.0, 19.0, 23.0, 26.0, 30.0, 31.0, 27.0, 22.0, 17.0, 12.0),
            peaks = listOf(peak("03-25", "04-05", "cherry blossoms"), peak("11-20", "12-05", "autumn leaves")),
        )

    @Test
    fun aStayAcrossTwoMonthsSpansBothHighsAndCatchesItsPeak() {
        val start = LocalDate.of(2027, 3, 27)
        val end = LocalDate.of(2027, 4, 3)
        assertEquals(14.0..19.0, GuideWeather.highs(tokyo, start, end))
        assertEquals(listOf("cherry blossoms"), GuideWeather.peaks(tokyo, start, end).map { it.what })
    }

    @Test
    fun aSummerWeekHasOneMonthsHighAndNoPeak() {
        val start = LocalDate.of(2027, 7, 3)
        assertEquals(30.0..30.0, GuideWeather.highs(tokyo, start, start.plusDays(7)))
        assertEquals(emptyList<String>(), GuideWeather.peaks(tokyo, start, start.plusDays(7)).map { it.what })
    }

    @Test
    fun aPeakThatWrapsTheYearStillCounts() {
        val winter = testPlace("winter", "WIN", peaks = listOf(peak("12-20", "01-10", "festival lights")))
        assertEquals(listOf("festival lights"), GuideWeather.peaks(winter, LocalDate.of(2027, 1, 2), LocalDate.of(2027, 1, 5)).map { it.what })
    }
}
