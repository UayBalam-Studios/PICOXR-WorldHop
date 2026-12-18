package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.l10n.UiLanguage
import java.time.Month
import java.time.MonthDay
import java.time.format.TextStyle
import java.util.Locale

/** The words around a place's best months (D56, boards 6–7), pure. */
object BestTime {
    /** The runs of months scoring [level] (great by default), wrapping the year's end: Dec–Feb is one run. */
    fun runs(months: List<Int>, level: Int = FinderConfig.MAX_SCORE): List<Pair<Month, Month>> {
        val great = Month.entries.filter { months.getOrNull(it.ordinal) == level }
        if (great.isEmpty()) return emptyList()
        if (great.size == Month.entries.size) return listOf(Month.JANUARY to Month.DECEMBER)
        // Start each run after a month that isn't in it, so a run across December and January stays whole.
        val start = Month.entries.first { it in great && it.minus(1) !in great }
        val runs = mutableListOf<Pair<Month, Month>>()
        var month = start
        repeat(Month.entries.size) {
            if (month in great && month.minus(1) !in great) {
                var end = month
                while (end.plus(1) in great) end = end.plus(1)
                runs += month to end
            }
            month = month.plus(1)
        }
        return runs.sortedBy { it.first }
    }

    /** "Mar – May, Oct – Nov", with [locale]'s short month names, or "3月–5月、10月–11月" in Chinese's [style] (D59). */
    fun text(months: List<Int>, locale: Locale, style: RangeStyle = RangeStyle.EN): String =
        runs(months).joinToString(style.gap) { (from, to) ->
            if (from == to) short(from, locale) else short(from, locale) + style.range + short(to, locale)
        }

    private fun short(month: Month, locale: Locale): String = month.getDisplayName(TextStyle.SHORT, locale)
}

/** How a run of months and a list of runs are written: English's "Mar – May, Oct – Nov", Chinese's "3月–5月、10月–11月". */
data class RangeStyle(val range: String, val gap: String) {
    companion object {
        val EN = RangeStyle(" – ", ", ")
        val ZH = RangeStyle("–", "、")

        fun of(language: UiLanguage): RangeStyle = if (language.cjk) ZH else EN
    }
}

/** When in its month something peaks: early (days 1–10), mid (11–20) or late (21 on). */
enum class MonthPart {
    EARLY,
    MID,
    LATE,
    ;

    companion object {
        fun of(day: MonthDay): MonthPart =
            when {
                day.dayOfMonth <= EARLY_LAST_DAY -> EARLY
                day.dayOfMonth <= MID_LAST_DAY -> MID
                else -> LATE
            }

        private const val EARLY_LAST_DAY = 10
        private const val MID_LAST_DAY = 20
    }
}

/** The season all the chosen months fall in, in the hemisphere you fly from; null when they span more than one. */
enum class Season {
    SPRING,
    SUMMER,
    AUTUMN,
    WINTER,
    ;

    companion object {
        fun of(months: Set<Month>, northern: Boolean): Season? {
            if (months.isEmpty() || months.size == Month.entries.size) return null
            val seasons = months.map { northernSeason(it) }.toSet()
            val season = seasons.singleOrNull() ?: return null
            return if (northern) season else season.opposite()
        }

        private fun northernSeason(month: Month): Season =
            when (month) {
                Month.MARCH, Month.APRIL, Month.MAY -> SPRING
                Month.JUNE, Month.JULY, Month.AUGUST -> SUMMER
                Month.SEPTEMBER, Month.OCTOBER, Month.NOVEMBER -> AUTUMN
                Month.DECEMBER, Month.JANUARY, Month.FEBRUARY -> WINTER
            }
    }

    fun opposite(): Season =
        when (this) {
            SPRING -> AUTUMN
            SUMMER -> WINTER
            AUTUMN -> SPRING
            WINTER -> SUMMER
        }
}
