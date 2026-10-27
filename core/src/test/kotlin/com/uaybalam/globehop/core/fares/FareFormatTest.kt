package com.uaybalam.globehop.core.fares

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FareFormatTest {
    @Test
    fun moneyHasNoCents() {
        assertEquals("$142", FareFormat.money(142, "USD", Locale.US))
        assertEquals("$1,034", FareFormat.money(1034, "USD", Locale.US))
    }

    @Test
    fun otherCurrenciesKeepTheirSymbol() {
        assertEquals("MX$2,345", FareFormat.money(2345, "MXN", Locale.US))
        assertEquals("€99", FareFormat.money(99, "EUR", Locale.US))
    }
}
