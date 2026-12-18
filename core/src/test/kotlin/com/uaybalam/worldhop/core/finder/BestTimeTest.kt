package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.l10n.UiLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Month
import java.time.MonthDay
import java.util.Locale

class BestTimeTest {
    @Test
    fun greatMonthsBecomeRanges() {
        assertEquals("Mar – May, Oct – Nov", BestTime.text(listOf(1, 1, 3, 3, 3, 0, 0, 0, 1, 3, 3, 1), Locale.US))
        assertEquals("Jan", BestTime.text(listOf(3, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), Locale.US))
        assertEquals("Jan – Dec", BestTime.text(List(12) { 3 }, Locale.US))
    }

    @Test
    fun aRunAcrossTheYearsEndStaysWhole() {
        assertEquals("Dec – Feb", BestTime.text(listOf(3, 3, 1, 0, 0, 0, 0, 0, 0, 0, 1, 3), Locale.US))
        assertEquals("Jul, Dec – Feb", BestTime.text(listOf(3, 3, 1, 0, 0, 0, 3, 0, 0, 0, 1, 3), Locale.US))
    }

    @Test
    fun aPeaksPartOfTheMonth() {
        assertEquals(MonthPart.EARLY, MonthPart.of(MonthDay.of(4, 10)))
        assertEquals(MonthPart.MID, MonthPart.of(MonthDay.of(4, 11)))
        assertEquals(MonthPart.LATE, MonthPart.of(MonthDay.of(3, 25)))
    }

    @Test
    fun theSeasonDependsOnYourHemisphere() {
        assertEquals(Season.SPRING, Season.of(setOf(Month.MARCH, Month.APRIL), northern = true))
        assertEquals(Season.AUTUMN, Season.of(setOf(Month.MARCH, Month.APRIL), northern = false))
        assertEquals(Season.WINTER, Season.of(setOf(Month.DECEMBER, Month.JANUARY), northern = true))
        assertNull(Season.of(setOf(Month.FEBRUARY, Month.MARCH), northern = true))
        assertNull(Season.of(Month.entries.toSet(), northern = true))
    }

    @Test
    fun chineseWritesItsRangesItsOwnWay() {
        val zh = Locale.forLanguageTag("zh-Hans-US")
        assertEquals("3月–5月、10月–11月", BestTime.text(listOf(1, 1, 3, 3, 3, 0, 0, 0, 1, 3, 3, 1), zh, RangeStyle.ZH))
        assertEquals("12月–2月", BestTime.text(listOf(3, 3, 1, 0, 0, 0, 0, 0, 0, 0, 1, 3), zh, RangeStyle.of(UiLanguage.ZH_HANS)))
        assertEquals(RangeStyle.EN, RangeStyle.of(UiLanguage.EN))
    }
}
