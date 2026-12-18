package com.uaybalam.worldhop.core.log

import org.junit.Assert.assertEquals
import org.junit.Test

class EvtFormatTest {
    @Test
    fun formatsNumbers() {
        assertEquals(
            "EVT globe_ready ms=812 x=0.30",
            EvtFormat.format("globe_ready", "ms" to 812L, "x" to 0.3f),
        )
    }

    @Test
    fun formatsLatLon() {
        assertEquals(
            "EVT globe_focus lat=32.541",
            EvtFormat.format("globe_focus", "lat" to LatLonValue(32.541043)),
        )
    }

    @Test
    fun zeroHasNoSign() {
        assertEquals(
            "EVT globe_pick lat=0.000 lon=-150.000 x=0.00 y=-0.01",
            EvtFormat.format("globe_pick", "lat" to LatLonValue(-1e-17), "lon" to LatLonValue(-150.0), "x" to -0.001, "y" to -0.006),
        )
    }

    @Test
    fun nullRendersDash() {
        assertEquals(
            "EVT airport_selected iata=-",
            EvtFormat.format("airport_selected", "iata" to null),
        )
    }

    @Test
    fun quotesSpaces() {
        assertEquals(
            "EVT search_blocked reason=\"no from\"",
            EvtFormat.format("search_blocked", "reason" to "no from"),
        )
    }
}
