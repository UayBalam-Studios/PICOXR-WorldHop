package com.uaybalam.worldhop.core.math

import com.uaybalam.worldhop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class GeoTest {
    private fun km(from: String, to: String) = Geo.distanceKm(TestData.airport(from).latLon, TestData.airport(to).latLon)

    @Test
    fun distancesBetweenBundledAirports() {
        assertEquals(3_234.8, km("TIJ", "CUN"), 0.5)
        assertEquals(5_539.8, km("JFK", "LHR"), 0.5)
        assertEquals(7_296.2, km("HNL", "CUN"), 0.5)
    }

    @Test
    fun formatting() {
        val tijCun = km("TIJ", "CUN")
        assertEquals("3,235 km", Geo.format(tijCun, DistanceUnit.KM, Locale.US))
        assertEquals("2,010 mi", Geo.format(tijCun, DistanceUnit.MI, Locale.US))
    }

    @Test
    fun milesWhereTheLocaleUsesThem() {
        assertEquals(DistanceUnit.MI, DistanceUnit.forCountry("US"))
        assertEquals(DistanceUnit.MI, DistanceUnit.forCountry("gb"))
        assertEquals(DistanceUnit.KM, DistanceUnit.forCountry("MX"))
        assertEquals(DistanceUnit.KM, DistanceUnit.forCountry(null))
    }
}
