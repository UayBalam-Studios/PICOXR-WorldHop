package com.uaybalam.worldhop.core.fares

import com.uaybalam.worldhop.core.trip.TripDraft
import com.uaybalam.worldhop.core.trip.TripType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class FareQueryTest {
    private val trip =
        TripDraft(from = "TIJ", to = "CUN", departure = LocalDate.of(2026, 12, 10), returnDate = LocalDate.of(2026, 12, 17))

    @Test
    fun theLocaleSetsTheCurrencyLanguageAndCountry() {
        val us = FareQuery.of(trip, Locale.US)
        assertEquals(listOf("USD", "en", "us"), listOf(us.currency, us.language, us.country))
        val mexico = FareQuery.of(trip, Locale.forLanguageTag("es-MX"))
        assertEquals(listOf("MXN", "es", "mx"), listOf(mexico.currency, mexico.language, mexico.country))
    }

    @Test
    fun aLocaleWithoutACountryPaysInDollars() {
        val query = FareQuery.of(trip, Locale.ENGLISH)
        assertEquals("USD", query.currency)
        assertEquals("", query.country)
    }

    @Test
    fun aOneWayTripHasNoReturnDate() {
        assertNull(FareQuery.of(trip.copy(tripType = TripType.ONE_WAY), Locale.US).link.returnDate)
    }

    @Test
    fun everyFieldChangesTheCacheKey() {
        val base = FareQuery.of(trip, Locale.US)
        assertEquals(base.cacheKey, FareQuery.of(trip, Locale.US).cacheKey)
        for (other in listOf(
            trip.copy(returnDate = LocalDate.of(2026, 12, 18)),
            trip.copy(passengers = 2),
            trip.copy(to = "MEX"),
            trip.copy(tripType = TripType.ONE_WAY),
        )) {
            assertNotEquals(other.toString(), base.cacheKey, FareQuery.of(other, Locale.US).cacheKey)
        }
        assertNotEquals(base.cacheKey, FareQuery.of(trip, Locale.forLanguageTag("es-MX")).cacheKey)
    }

    @Test
    fun theUisLanguageAndTheHeadsetsRegionAreApart() {
        // 简体中文 on a US headset still pays in dollars, for Google in the US (D59).
        val chinese = FareQuery.of(trip, "zh", "US")
        assertEquals(listOf("USD", "zh", "us"), listOf(chinese.currency, chinese.language, chinese.country))
        val china = FareQuery.of(trip, "zh", "cn")
        assertEquals(listOf("CNY", "zh", "cn"), listOf(china.currency, china.language, china.country))
        val nowhere = FareQuery.of(trip, "en", null)
        assertEquals(listOf("USD", "en", ""), listOf(nowhere.currency, nowhere.language, nowhere.country))
        assertEquals("", FareQuery.of(trip, "en", "419").country)
        assertNotEquals(FareQuery.of(trip, "en", "US").cacheKey, chinese.cacheKey)
        assertEquals(FareQuery.of(trip, Locale.US).cacheKey, FareQuery.of(trip, "en", "US").cacheKey)
    }
}
