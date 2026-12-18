package com.uaybalam.worldhop.core.fares

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FareFormatTest {
    @Test
    fun moneyHasNoCentsAndNamesItsCurrency() {
        assertEquals("$142 USD", FareFormat.money(142, "USD", Locale.US))
        assertEquals("$1,034 USD", FareFormat.money(1034, "USD", Locale.US))
    }

    @Test
    fun otherCurrenciesKeepTheirSymbolAndAddTheirCode() {
        assertEquals("MX$2,345 MXN", FareFormat.money(2345, "MXN", Locale.US))
        assertEquals("€99 EUR", FareFormat.money(99, "EUR", Locale.US))
    }

    @Test
    fun aBareDollarSignAlwaysGetsItsCode() {
        // Mexico writes the peso with a bare "$", as the US writes the dollar.
        assertEquals("$2,345 MXN", FareFormat.money(2345, "MXN", Locale.forLanguageTag("es-MX")))
    }

    @Test
    fun aCodeTheLocaleAlreadyWritesIsntRepeated() {
        assertEquals(1, Regex("CHF").findAll(FareFormat.money(99, "CHF", Locale.US)).count())
        assertEquals(1, Regex("USD").findAll(FareFormat.money(99, "USD", Locale.forLanguageTag("es-MX"))).count())
    }
}
