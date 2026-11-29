package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.config.SearchConfig
import java.util.Locale

/** One suggestion and the FR-02 score that ranked it: 0 is an exact IATA match. */
data class Suggestion(val airport: Airport, val score: Int)

/**
 * Airport search (FR-02, pure). Each airport's normalized city, name, name words and country are computed once,
 * when the search is built for an index.
 */
class AirportSearch(index: AirportIndex) {
    private class Entry(
        val airport: Airport,
        val city: String,
        val name: String,
        val nameWords: List<String>,
        val country: String,
    )

    private val entries =
        index.airports.map { airport ->
            val name = TextNorm.normalize(airport.name)
            Entry(
                airport = airport,
                city = TextNorm.normalize(airport.city),
                name = name,
                nameWords = name.split(' ').filter { it.isNotEmpty() },
                country = TextNorm.normalize(airport.countryName),
            )
        }

    /** Up to [max] airports by (score, tier, normalized city, IATA). A blank query returns nothing. */
    fun search(raw: String, max: Int = SearchConfig.MAX_SUGGESTIONS): List<Suggestion> {
        val qn = TextNorm.normalize(raw)
        val qu = raw.trim().uppercase(Locale.ROOT)
        if (qn.isEmpty() && qu.isEmpty()) return emptyList()
        val letters = qu.all { it in 'A'..'Z' }
        val query =
            Query(
                qn = qn,
                qu = qu,
                exactIata = letters && qu.length == IATA_LENGTH,
                iataPrefix = letters && qu.length in 1 until IATA_LENGTH,
            )
        val scored = ArrayList<Pair<Entry, Int>>()
        for (entry in entries) {
            score(entry, query)?.let { scored += entry to it }
        }
        return scored
            .sortedWith(RANKING)
            .take(max)
            .map { (entry, score) -> Suggestion(entry.airport, score) }
    }

    private class Query(val qn: String, val qu: String, val exactIata: Boolean, val iataPrefix: Boolean)

    /** The lowest FR-02 score that applies, or null. */
    private fun score(e: Entry, q: Query): Int? =
        when {
            q.exactIata && e.airport.iata == q.qu -> SCORE_IATA
            q.iataPrefix && e.airport.iata.startsWith(q.qu) -> SCORE_IATA_PREFIX
            q.qn.length >= 2 && e.city.startsWith(q.qn) -> SCORE_CITY
            q.qn.length >= 2 && (e.name.startsWith(q.qn) || e.nameWords.any { it.startsWith(q.qn) }) -> SCORE_NAME
            q.qn.length >= MIN_COUNTRY_CHARS && e.country.startsWith(q.qn) -> SCORE_COUNTRY
            q.qn.length >= MIN_COUNTRY_CHARS && (e.name.contains(q.qn) || e.city.contains(q.qn)) -> SCORE_SUBSTRING
            else -> null
        }

    companion object {
        /**
         * What the keyboard's search key picks from [found] (UI-02): the top airport when its code was typed exactly, or the
         * only one; else none, so the matches stay to pinch. The dock's fields and Chupi's Somewhere else (D56) share it.
         */
        fun keyPick(found: List<Suggestion>): Airport? {
            val top = found.firstOrNull() ?: return null
            return top.airport.takeIf { top.score == SCORE_IATA || found.size == 1 }
        }

        /** FR-02's order: score, tier, normalized city, IATA. */
        private val RANKING: Comparator<Pair<Entry, Int>> =
            compareBy({ it.second }, { it.first.airport.tier.number }, { it.first.city }, { it.first.airport.iata })

        const val SCORE_IATA = 0
        const val SCORE_IATA_PREFIX = 1
        const val SCORE_CITY = 2
        const val SCORE_NAME = 3
        const val SCORE_COUNTRY = 4
        const val SCORE_SUBSTRING = 5
        private const val IATA_LENGTH = 3
        private const val MIN_COUNTRY_CHARS = 3
    }
}
