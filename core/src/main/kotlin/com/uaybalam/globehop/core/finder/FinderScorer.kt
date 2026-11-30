package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.math.Geo
import java.time.Month
import kotlin.math.abs

/** A place for these answers: its airport, how far (km and flight hours), its score (0–1) and its best chosen month. */
data class Scored(val place: GuidePlace, val airport: Airport, val km: Double, val hours: Double, val score: Double, val bestMonth: Month)

/**
 * The places best first, inside the reach Chupi used: [limitH] hours (null for anywhere), [relaxed] when it had to look
 * farther than you asked because fewer than FinderConfig.PICKS places were inside.
 */
data class Ranking(val places: List<Scored>, val limitH: Double?, val relaxed: Boolean) {
    /** The [n]th set of picks: the first is the picks, the next ones "Show me others". */
    fun page(n: Int): List<Scored> = places.drop(n * FinderConfig.PICKS).take(FinderConfig.PICKS)

    val pages: Int get() = (places.size + FinderConfig.PICKS - 1) / FinderConfig.PICKS

    companion object {
        val EMPTY = Ranking(emptyList(), null, false)
    }
}

/**
 * Chupi's picks (D56, pure). A place closer than MIN_TRIP_KM to From is left out, then the reach decides which places
 * count, looking farther when fewer than PICKS are inside. Each place is scored for each chosen month, and keeps its best:
 * - style (WEIGHT_STYLE): the chosen styles' scores, blending the best one and the mean; snow counts only in its season;
 * - season (WEIGHT_SEASON): the month's best-time score, or its snow season's when snow is chosen and that's higher;
 * - weather (WEIGHT_WEATHER): the month's high in the band you like, a little for the next band;
 * - who's coming (WEIGHT_COMPANY), and the length's fit with the flight time (WEIGHT_LENGTH).
 * Ties go by distance, then id.
 */
object FinderScorer {
    fun rank(guide: Guide, airports: AirportIndex, answers: FinderAnswers): Ranking {
        val from = answers.from?.let(airports::get) ?: return Ranking.EMPTY
        val trips =
            guide.places.mapNotNull { place ->
                val airport = airports[place.iata] ?: return@mapNotNull null
                val km = Geo.distanceKm(from.latLon, airport.latLon)
                if (km < FinderConfig.MIN_TRIP_KM) null else Trip(place, airport, km, FlightTime.hours(km))
            }
        val reach = within(trips, answers.reach ?: Reach.ANYWHERE)
        val scored = reach.trips.map { score(it, answers) }.sortedWith(ORDER)
        return Ranking(scored, reach.limitH, reach.relaxed)
    }

    /**
     * "Somewhere closer": places nearer than every one [shown] so far, scoring at least CLOSER_SHARE of the best, nearest
     * first. Empty when there's none, and the button then goes.
     */
    fun closer(ranking: Ranking, shown: Collection<Scored>): List<Scored> {
        val best = ranking.places.firstOrNull()?.score ?: return emptyList()
        val nearest = shown.minOfOrNull { it.km } ?: return emptyList()
        val ids = shown.map { it.place.id }.toSet()
        return ranking.places
            .filter { it.place.id !in ids && it.km < nearest && it.score >= best * FinderConfig.CLOSER_SHARE }
            .sortedWith(compareBy<Scored> { it.km }.thenByDescending { it.score })
            .take(FinderConfig.PICKS)
    }

    private val ORDER = compareByDescending<Scored> { it.score }.thenBy { it.km }.thenBy { it.place.id }

    private data class Trip(val place: GuidePlace, val airport: Airport, val km: Double, val hours: Double)

    private class Inside(val trips: List<Trip>, val limitH: Double?, val relaxed: Boolean)

    /** Each step is (at least, at most) hours, null for no limit; the first step with PICKS places wins. */
    private fun within(trips: List<Trip>, reach: Reach): Inside {
        val steps: List<Pair<Double, Double?>> =
            when (reach) {
                Reach.SHORT ->
                    listOf(
                        0.0 to FinderConfig.SHORT_HOURS,
                        0.0 to FinderConfig.SHORT_HOURS + FinderConfig.RELAX_STEP_H,
                        0.0 to FinderConfig.MID_HOURS,
                        0.0 to null,
                    )
                Reach.MID ->
                    listOf(
                        FinderConfig.SHORT_HOURS to FinderConfig.MID_HOURS,
                        0.0 to FinderConfig.MID_HOURS,
                        0.0 to FinderConfig.WIDE_HOURS,
                        0.0 to null,
                    )
                Reach.ANYWHERE -> listOf(0.0 to null)
            }
        steps.forEachIndexed { i, (least, most) ->
            val inside = trips.filter { it.hours >= least && (most == null || it.hours <= most) }
            if (inside.size >= FinderConfig.PICKS || i == steps.lastIndex) return Inside(inside, most, i > 0)
        }
        error("no reach steps")
    }

    private fun score(trip: Trip, answers: FinderAnswers): Scored {
        val place = trip.place
        val company = answers.company?.let { place.company(it).toDouble() / FinderConfig.MAX_SCORE } ?: FinderConfig.NEUTRAL_SHARE
        val length = lengthFit(trip.hours, answers.length)
        var best = -1.0
        var bestMonth = Month.JANUARY
        // In calendar order, so a tie keeps the earliest month.
        for (month in Month.entries) {
            if (month !in answers.chosenMonths) continue
            val total =
                FinderConfig.WEIGHT_STYLE * style(place, answers, month) +
                    FinderConfig.WEIGHT_SEASON * season(place, answers, month) +
                    FinderConfig.WEIGHT_WEATHER * weather(place, answers, month) +
                    FinderConfig.WEIGHT_COMPANY * company +
                    FinderConfig.WEIGHT_LENGTH * length
            if (total > best) {
                best = total
                bestMonth = month
            }
        }
        return Scored(place, trip.airport, trip.km, trip.hours, best, bestMonth)
    }

    private fun style(place: GuidePlace, answers: FinderAnswers, month: Month): Double {
        if (answers.styles.isEmpty()) return FinderConfig.NEUTRAL_SHARE
        val values = answers.styles.map { (if (it == TripStyle.SNOW) snow(place, month) else place.style(it)).toDouble() / FinderConfig.MAX_SCORE }
        return FinderConfig.STYLE_BEST_SHARE * values.max() + (1 - FinderConfig.STYLE_BEST_SHARE) * values.average()
    }

    /** Snow counts only in its season: the snow score, capped by the month's snow-season score. */
    private fun snow(place: GuidePlace, month: Month): Int =
        place.snowMonths?.let { minOf(place.style(TripStyle.SNOW), it[month.ordinal]) } ?: place.style(TripStyle.SNOW)

    private fun season(place: GuidePlace, answers: FinderAnswers, month: Month): Double {
        val snowSeason = if (answers.snow) place.snowMonths?.get(month.ordinal) ?: 0 else 0
        return maxOf(place.season(month), snowSeason).toDouble() / FinderConfig.MAX_SCORE
    }

    private fun weather(place: GuidePlace, answers: FinderAnswers, month: Month): Double {
        val wish = answers.weather?.climate ?: return 1.0
        return when (abs(place.climate(month).ordinal - wish.ordinal)) {
            0 -> 1.0
            1 -> FinderConfig.WEATHER_NEAR_SHARE
            else -> 0.0
        }
    }

    private fun lengthFit(hours: Double, length: TripLength?): Double =
        when (length) {
            TripLength.LONG_WEEKEND -> ramp(hours, FinderConfig.LONG_WEEKEND_FULL_H, FinderConfig.LONG_WEEKEND_NONE_H)
            TripLength.WEEK -> ramp(hours, FinderConfig.WEEK_FULL_H, FinderConfig.WEEK_NONE_H)
            TripLength.TWO_WEEKS, null -> 1.0
        }

    private fun ramp(hours: Double, full: Double, none: Double): Double = ((none - hours) / (none - full)).coerceIn(0.0, 1.0)
}
