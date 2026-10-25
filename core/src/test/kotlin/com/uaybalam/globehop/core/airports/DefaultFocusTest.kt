package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultFocusTest {
    private fun assertFocus(expected: LatLon, actual: LatLon, tolerance: Double = 0.05) {
        assertEquals(expected.lat, actual.lat, tolerance)
        assertEquals(expected.lon, actual.lon, tolerance)
    }

    @Test
    fun mexico() = assertFocus(LatLon(22.01, -100.51), DefaultFocus.forCountry(TestData.index, "MX"))

    @Test
    fun unitedStates() = assertFocus(LatLon(38.11, -95.95), DefaultFocus.forCountry(TestData.index, "US"))

    @Test
    fun aCountryWithoutAirportsFallsBack() {
        assertFocus(LatLon(20.0, 0.0), DefaultFocus.forCountry(TestData.index, "AQ"), tolerance = 0.0)
        assertFocus(LatLon(20.0, 0.0), DefaultFocus.forCountry(TestData.index, null), tolerance = 0.0)
    }
}
