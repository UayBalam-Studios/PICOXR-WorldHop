package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.config.FinderConfig
import java.time.DayOfWeek
import java.time.Month

/** How far you'd fly (board 3): under 4 h, 4 to 8 h, or anywhere. */
enum class Reach(val code: String) {
    SHORT("under_4h"),
    MID("4_to_8h"),
    ANYWHERE("anywhere"),
    ;

    companion object {
        fun of(code: String?): Reach? = entries.firstOrNull { it.code == code }
    }
}

/** The weather you like (board 4); ANY leaves it out. */
enum class WeatherWish(val code: String, val climate: Climate?) {
    WARM("warm", Climate.WARM),
    MILD("mild", Climate.MILD),
    COOL("cool", Climate.COOL),
    ANY("any", null),
    ;

    companion object {
        fun of(code: String?): WeatherWish? = entries.firstOrNull { it.code == code }
    }
}

/** How long (board 5): its nights, from a Friday for a long weekend and a Saturday for a week or two. */
enum class TripLength(val code: String, val nights: Int, val startsOn: DayOfWeek) {
    LONG_WEEKEND("long_weekend", 3, DayOfWeek.FRIDAY),
    WEEK("week", 7, DayOfWeek.SATURDAY),
    TWO_WEEKS("two_weeks", 14, DayOfWeek.SATURDAY),
    ;

    companion object {
        fun of(code: String?): TripLength? = entries.firstOrNull { it.code == code }
    }
}

/**
 * The questionnaire's answers (D56): From's airport; who's coming and how far; the styles and the weather; the months
 * (or any time) and the length. Unanswered parts are null or empty, and count as neutral in the score.
 */
data class FinderAnswers(
    val from: String? = null,
    val company: Company? = null,
    val reach: Reach? = null,
    val styles: Set<TripStyle> = emptySet(),
    val weather: WeatherWish? = null,
    val months: Set<Month> = emptySet(),
    val anyTime: Boolean = false,
    val length: TripLength? = null,
) {
    /** The months the picks are for: every month for any time, or when none is chosen. */
    val chosenMonths: Set<Month> get() = if (anyTime || months.isEmpty()) Month.entries.toSet() else months

    val snow: Boolean get() = TripStyle.SNOW in styles
}

/** Flight time from the great-circle distance: a cruise speed plus time to climb and land (FinderConfig). */
object FlightTime {
    fun hours(km: Double): Double = km / FinderConfig.CRUISE_KMH + FinderConfig.GROUND_HOURS
}
