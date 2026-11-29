package com.uaybalam.globehop.core.finder

import java.time.MonthDay

/** A guide place for tests: every style and company 1 unless given, months 1 with [great] months 3, mild highs. */
internal fun testPlace(
    id: String,
    iata: String,
    styles: Map<TripStyle, Int> = emptyMap(),
    company: Map<Company, Int> = emptyMap(),
    great: Set<Int> = setOf(4),
    months: List<Int>? = null,
    snowMonths: List<Int>? = null,
    highs: List<Double> = List(12) { 20.0 },
    peaks: List<Peak> = emptyList(),
    shelf: String? = null,
): GuidePlace =
    GuidePlace(
        id = id,
        name = id.replaceFirstChar(Char::uppercase),
        country = "Somewhere",
        iata = iata,
        shelf = shelf,
        styles = TripStyle.entries.associateWith { styles[it] ?: 1 },
        company = Company.entries.associateWith { company[it] ?: 1 },
        months = months ?: List(12) { if (it + 1 in great) 3 else 1 },
        snowMonths = snowMonths,
        highs = highs,
        peaks = peaks,
        pitch = "A pitch.",
    )

internal fun peak(from: String, to: String, what: String) = Peak(monthDay(from)!!, monthDay(to)!!, what)
