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

        /** The query for a [draft] that passed TripRules.check, in [locale]'s language, and its country's currency. */
        fun of(draft: TripDraft, locale: Locale): FareQuery = of(draft, locale.language, locale.country)

        /**
         * The query for a [draft] that passed TripRules.check, in the UI's [language] ("en", "zh") and the headset's
         * [region]'s currency (USD without one). D59 keeps the two apart: 简体中文 on a US headset still pays in USD.
         */
        fun of(draft: TripDraft, language: String, region: String?): FareQuery {
            val country = region?.uppercase(Locale.ROOT)?.takeIf { it.length == REGION_LENGTH && it.all { c -> c in 'A'..'Z' } }
            val currency =
                country?.let { runCatching { Currency.getInstance(Locale.Builder().setRegion(it).build())?.currencyCode }.getOrNull() }
                    ?: FareConfig.FALLBACK_CURRENCY
            return FareQuery(
                link = LinkQuery.of(draft),
                currency = currency,
                language = language.ifEmpty { FareConfig.FALLBACK_LANGUAGE },
                country = country?.lowercase(Locale.ROOT).orEmpty(),
            )
        }

        private const val REGION_LENGTH = 2
    }
}
