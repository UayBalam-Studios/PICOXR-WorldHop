package com.uaybalam.globehop.core.fares

import com.uaybalam.globehop.core.config.FareConfig
import com.uaybalam.globehop.core.links.LinkQuery
import com.uaybalam.globehop.core.trip.TripDraft
import java.util.Currency
import java.util.Locale

/**
 * One fare search (D27): the trip's [link], plus the [currency] prices come in and the [language] and [country]
 * (`hl`, `gl`) Google answers for. [country] is empty when the locale has none.
 */
data class FareQuery(val link: LinkQuery, val currency: String, val language: String, val country: String) {
    /** Two queries with the same key get the same results; FareCache keys on it. */
    val cacheKey: String
        get() =
            listOf(link.from, link.to, link.tripType, link.departure, link.returnDate, link.passengers)
                .plus(listOf(currency, language, country))
                .joinToString(KEY_SEPARATOR)

    companion object {
        private const val KEY_SEPARATOR = "|"

        /** The query for a [draft] that passed TripRules.check, in [locale]'s currency (USD when it has none). */
        fun of(draft: TripDraft, locale: Locale): FareQuery {
            val currency = runCatching { Currency.getInstance(locale)?.currencyCode }.getOrNull() ?: FareConfig.FALLBACK_CURRENCY
            return FareQuery(
                link = LinkQuery.of(draft),
                currency = currency,
                language = locale.language.ifEmpty { FareConfig.FALLBACK_LANGUAGE },
                country = locale.country.lowercase(Locale.ROOT),
            )
        }
    }
}
