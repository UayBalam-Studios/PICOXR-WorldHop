package com.uaybalam.globehop.core.fares

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Fares as text (D27). */
object FareFormat {
    private const val NO_BREAK_SPACE = ' '

    /**
     * [amount] whole units of [currency] written for [locale], without cents, then the currency's code, so a bare "$"
     * can't be taken for another dollar or the peso: "$142 USD", "MX$2,345 MXN", "€99 EUR". A locale that already
     * writes the code ("CHF99") doesn't get it twice. A no-break space keeps the code with the number.
     */
    fun money(amount: Int, currency: String, locale: Locale): String {
        val format = NumberFormat.getCurrencyInstance(locale)
        runCatching { format.currency = Currency.getInstance(currency) }
        format.minimumFractionDigits = 0
        format.maximumFractionDigits = 0
        val text = format.format(amount)
        return if (text.contains(currency)) text else "$text$NO_BREAK_SPACE$currency"
    }
}
