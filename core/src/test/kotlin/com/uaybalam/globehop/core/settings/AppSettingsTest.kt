package com.uaybalam.globehop.core.settings

import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.math.DistanceUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppSettingsTest {
    @Test
    fun theDefaultsAreDataFives() {
        assertEquals(AppSettings(FlightProvider.GOOGLE_FLIGHTS, autoRotate = true, reduceMotion = false, LabelScale.NORMAL, units = null), AppSettings())
    }

    @Test
    fun aDisabledProviderFallsBackToGoogleFlights() {
        val kayak = AppSettings(provider = FlightProvider.KAYAK)
        assertEquals(FlightProvider.KAYAK, kayak.effectiveProvider())
        val kayakOff = mapOf(FlightProvider.GOOGLE_FLIGHTS to true, FlightProvider.KAYAK to false, FlightProvider.SKYSCANNER to true)
        assertEquals(FlightProvider.GOOGLE_FLIGHTS, kayak.effectiveProvider(kayakOff))
        assertEquals(listOf(FlightProvider.GOOGLE_FLIGHTS, FlightProvider.SKYSCANNER), FlightProvider.enabled(kayakOff))
        assertEquals(FlightProvider.entries, FlightProvider.enabled())
    }

    @Test
    fun labelScalesHaveTheirCodes() {
        assertEquals(listOf("1.0", "1.25", "1.5"), LabelScale.entries.map { it.code })
        assertEquals(listOf(100, 125, 150), LabelScale.entries.map { it.percent })
        assertEquals(LabelScale.LARGEST, LabelScale.parse("1.5"))
        assertEquals(LabelScale.LARGEST, LabelScale.parse(" 1.50 "))
        assertEquals(LabelScale.NORMAL, LabelScale.parse("1"))
        assertNull(LabelScale.parse("2.0"))
        assertNull(LabelScale.parse("big"))
        assertEquals(LabelScale.LARGE, LabelScale.of(1.25))
        assertEquals(LabelScale.NORMAL, LabelScale.of(1.3))
    }

    @Test
    fun unitsFollowTheLocaleUntilChosen() {
        assertEquals(DistanceUnit.MI, AppSettings().effectiveUnits("US"))
        assertEquals(DistanceUnit.KM, AppSettings().effectiveUnits("MX"))
        assertEquals(DistanceUnit.KM, AppSettings().effectiveUnits(null))
        assertEquals(DistanceUnit.MI, AppSettings(units = DistanceUnit.MI).effectiveUnits("MX"))
        assertEquals(DistanceUnit.KM, AppSettings(units = DistanceUnit.KM).effectiveUnits("US"))
    }

    @Test
    fun liveServicesAreOffUntilTurnedOn() {
        assertEquals(false, AppSettings().liveServices)
    }
}
