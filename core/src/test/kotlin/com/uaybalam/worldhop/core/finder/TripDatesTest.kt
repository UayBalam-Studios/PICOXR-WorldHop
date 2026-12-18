package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.config.TripConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month

class TripDatesTest {
    /** A Saturday. */
    private val today = LocalDate.of(2026, 11, 28)

    private val anywhere = testPlace("anywhere", "SEA", months = List(12) { 3 })

    private fun suggest(place: GuidePlace = anywhere, answers: FinderAnswers = FinderAnswers(length = TripLength.WEEK)) =
        TripDates.suggest(place, answers, today)

    @Test
    fun aWeekRunsSaturdayToSaturdayAtLeastTwoWeeksAhead() {
        val options = suggest()
        assertEquals(LocalDate.of(2026, 12, 12), options[0].departure)
        assertEquals(LocalDate.of(2026, 12, 19), options[0].returnDate)
        assertEquals(LocalDate.of(2026, 12, 19), options[1].departure)
        options.forEach { assertEquals(DayOfWeek.SATURDAY, it.departure.dayOfWeek) }
    }

    @Test
    fun aLongWeekendRunsFridayToMonday() {
        val option = suggest(answers = FinderAnswers(length = TripLength.LONG_WEEKEND)).first()
        assertEquals(LocalDate.of(2026, 12, 18), option.departure)
        assertEquals(LocalDate.of(2026, 12, 21), option.returnDate)
    }

    @Test
    fun aPeakWinsWithinYourMonths() {
        val tokyo = testPlace("tokyo", "HND", great = setOf(3, 4), peaks = listOf(peak("03-25", "04-05", "cherry blossoms")))
        val options = suggest(tokyo, FinderAnswers(months = setOf(Month.MARCH, Month.APRIL), length = TripLength.WEEK))
        assertEquals(LocalDate.of(2027, 3, 27), options[0].departure)
        assertEquals(LocalDate.of(2027, 4, 3), options[0].returnDate)
        assertEquals("cherry blossoms", options[0].peak?.what)
        // Then the week after, which still catches the last days of bloom.
        assertEquals(LocalDate.of(2027, 4, 3), options[1].departure)
        assertFalse(options[0].outsideMonths)
    }

    @Test
    fun aPeakCanCrossTheNewYear() {
        val lights = testPlace("lights", "KEF", peaks = listOf(peak("12-20", "01-10", "holiday lights")))
        val options = suggest(lights, FinderAnswers(months = setOf(Month.DECEMBER, Month.JANUARY), length = TripLength.WEEK))
        // Dec 26 – Jan 2 and Jan 2 – 9 fall wholly in the lights; the earlier wins.
        assertEquals(LocalDate.of(2026, 12, 26), options[0].departure)
        assertEquals(LocalDate.of(2027, 1, 2), options[1].departure)
        assertEquals("holiday lights", options[0].peak?.what)
    }

    @Test
    fun theReturnStaysWithinTheLimit() {
        val last = today.plusDays(TripConfig.MAX_DAYS_AHEAD)
        val options = suggest(answers = FinderAnswers(months = setOf(Month.OCTOBER), length = TripLength.TWO_WEEKS))
        assertTrue(options.isNotEmpty())
        options.forEach { assertTrue("${it.returnDate} is past $last", !it.returnDate.isAfter(last)) }
        assertEquals(LocalDate.of(2027, 10, 2), options[0].departure)
    }

    @Test
    fun withNoBookableMonthTheBestOtherWeeksAreOffered() {
        // November 2026 is too soon and November 2027 too far.
        val options = suggest(answers = FinderAnswers(months = setOf(Month.NOVEMBER), length = TripLength.WEEK))
        assertEquals(2, options.size)
        assertTrue(options.all { it.outsideMonths })
    }

    @Test
    fun theTwoOptionsNeverOverlap() {
        val options = suggest(answers = FinderAnswers(length = TripLength.TWO_WEEKS))
        assertEquals(2, options.size)
        assertFalse(options[0].departure < options[1].returnDate && options[1].departure < options[0].returnDate)
    }

    @Test
    fun withoutAPeakTheBestMonthsComeFirst() {
        val summer = testPlace("summer", "SEA", great = setOf(7, 8))
        val option = suggest(summer, FinderAnswers(length = TripLength.WEEK)).first()
        assertEquals(Month.JULY, option.departure.month)
        assertNull(option.peak)
    }
}
