package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.config.SearchConfig
import com.uaybalam.globehop.core.l10n.CountryNames
import com.uaybalam.globehop.core.l10n.TextColumns
import java.text.Normalizer
import java.util.Locale

/** One suggestion and the FR-02 score that ranked it: 0 is an exact IATA match. */
data class Suggestion(val airport: Airport, val score: Int)

/**
 * Airport search (FR-02, pure). Each airport's normalized city, name, name words and country are computed once,
 * when the search is built for an index, and since D59 its Chinese city, aliases, name and country without spaces.
 *
 * A query with a Han character is Chinese (D59), in either UI language: the airport's Chinese city exactly, then one
 * of its aliases (Narita's 东京), then a city or alias starting with the query, then its Chinese name starting with
 * it, then its country's, then the query inside its Chinese name or city (from MIN_HAN_SUBSTRING characters), by
 * (score, tier, the Chinese city's length, IATA). Any other query is FR-02's, its code read after NFKC (ＳＥＡ is SEA).
 */
class AirportSearch(index: AirportIndex) {
    private class Entry(
        val airport: Airport,
        val city: String,
        val name: String,
        val nameWords: List<String>,
        val country: String,
        val zhCity: String?,
        val zhAliases: List<String>,
        val zhName: String?,
        val zhCountry: String?,
    )

    private val entries =
        index.airports.map { airport ->
            val name = TextNorm.normalize(airport.name)
            val local = airport.local
            Entry(
                airport = airport,
                city = TextNorm.normalize(airport.city),
                name = name,
                nameWords = name.split(' ').filter { it.isNotEmpty() },
                country = TextNorm.normalize(airport.countryName),
                zhCity = local?.displayCity?.let(TextNorm::compact)?.takeIf { it.isNotEmpty() },
                zhAliases = local?.aliases.orEmpty().map(TextNorm::compact).filter { it.isNotEmpty() },
                zhName = local?.name?.let(TextNorm::compact)?.takeIf { it.isNotEmpty() },
                zhCountry = CountryNames.zh(airport.countryCode)?.let(TextNorm::compact),
            )
        }

    /** Up to [max] airports by (score, tier, normalized city, IATA). A blank query returns nothing. */
    fun search(raw: String, max: Int = SearchConfig.MAX_SUGGESTIONS): List<Suggestion> {
        if (TextColumns.hasHan(raw)) return searchHan(raw, max)
        val qn = TextNorm.normalize(raw)
        val qu = Normalizer.normalize(raw, Normalizer.Form.NFKC).trim().uppercase(Locale.ROOT)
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

    private fun searchHan(raw: String, max: Int): List<Suggestion> {
        val q = TextNorm.compact(raw)
        if (q.isEmpty()) return emptyList()
        val scored = ArrayList<Pair<Entry, Int>>()
        for (entry in entries) {
            hanScore(entry, q)?.let { scored += entry to it }
        }
        return scored
            .sortedWith(HAN_RANKING)
            .take(max)
            .map { (entry, score) -> Suggestion(entry.airport, score) }
    }

    /** The lowest Chinese score that applies, or null. */
    private fun hanScore(e: Entry, q: String): Int? =
        when {
            e.zhCity == q -> SCORE_HAN_CITY
            q in e.zhAliases -> SCORE_HAN_ALIAS
            e.zhCity?.startsWith(q) == true || e.zhAliases.any { it.startsWith(q) } -> SCORE_HAN_CITY_PREFIX
            e.zhName?.startsWith(q) == true -> SCORE_HAN_NAME
            e.zhCountry?.startsWith(q) == true -> SCORE_HAN_COUNTRY
            q.length >= SearchConfig.MIN_HAN_SUBSTRING && (e.zhName?.contains(q) == true || e.zhCity?.contains(q) == true) -> SCORE_HAN_SUBSTRING
            else -> null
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

        /** A Chinese query's order (D59): score, tier, the Chinese city's length (the plainest name first), IATA. */
        private val HAN_RANKING: Comparator<Pair<Entry, Int>> =
            compareBy(
                { it.second },
                { it.first.airport.tier.number },
                { it.first.zhCity?.length ?: Int.MAX_VALUE },
                { it.first.airport.iata },
            )

        const val SCORE_IATA = 0
        const val SCORE_IATA_PREFIX = 1
        const val SCORE_CITY = 2
        const val SCORE_NAME = 3
        const val SCORE_COUNTRY = 4
        const val SCORE_SUBSTRING = 5

        /** A Chinese query's scores (D59): city, then alias exactly, starting either, name, country, inside the name or city. */
        const val SCORE_HAN_CITY = 2
        const val SCORE_HAN_ALIAS = 3
        const val SCORE_HAN_CITY_PREFIX = 4
        const val SCORE_HAN_NAME = 5
        const val SCORE_HAN_COUNTRY = 6
        const val SCORE_HAN_SUBSTRING = 7
        private const val IATA_LENGTH = 3
        private const val MIN_COUNTRY_CHARS = 3
    }
}
