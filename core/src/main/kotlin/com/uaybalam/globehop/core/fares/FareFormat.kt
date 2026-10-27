package com.uaybalam.globehop.core.fares

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Fares as text (D27). */
object FareFormat {
    /** [amount] whole units of [currency] written for [locale], without cents: "$142", "MX$2,345", "€99". */
    fun money(amount: Int, currency: String, locale: Locale): String {
        val format = NumberFormat.getCurrencyInstance(locale)
        runCatching { format.currency = Currency.getInstance(currency) }
        format.minimumFractionDigits = 0
        format.maximumFractionDigits = 0
        return format.format(amount)
    }
}
