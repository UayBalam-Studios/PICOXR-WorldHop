package com.uaybalam.globehop.core.finder

import java.time.LocalDate
import java.time.Month
import java.time.MonthDay

/**
 * What Chupi's guide says about a stay's weather (D57: When you land, offline): the typical daily highs over the months
 * it touches, and what peaks during it.
 */
object GuideWeather {
    /** The lowest and the highest of [place]'s typical highs (°C) over the months from [start] to [end]. */
    fun highs(place: GuidePlace, start: LocalDate, end: LocalDate): ClosedFloatingPointRange<Double> {
        val values = months(start, end).map { place.highs[it.ordinal] }
        return values.min()..values.max()
    }

    /** [place]'s peaks with a day from [start] to [end]. */
    fun peaks(place: GuidePlace, start: LocalDate, end: LocalDate): List<Peak> =
        place.peaks.filter { peak -> days(start, end).any { peak.contains(MonthDay.from(it)) } }

    private fun months(start: LocalDate, end: LocalDate): List<Month> =
        generateSequence(start.withDayOfMonth(1)) { it.plusMonths(1) }.takeWhile { !it.isAfter(end) }.map { it.month }.toList()

    private fun days(start: LocalDate, end: LocalDate): Sequence<LocalDate> =
        generateSequence(start) { it.plusDays(1) }.takeWhile { !it.isAfter(end) }
}
