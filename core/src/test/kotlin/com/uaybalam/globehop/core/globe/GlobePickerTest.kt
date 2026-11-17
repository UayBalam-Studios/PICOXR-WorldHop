package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class GlobePickerTest {
    private val picker = GlobePicker(TestData.index, GlobeGeometry.REFERENCE)

    /** The candidates for a pinch exactly on [iata], with the globe facing it (L0, R0 0.28). */
    private fun onAirport(iata: String): List<String> {
        val at = TestData.airport(iata).latLon
        return picker.candidates(at, focus = at).map { it.iata }
    }

    @Test
    fun isolatedAirportsAreAlone() {
        assertEquals(listOf("ANC"), onAirport("ANC"))
        assertEquals(listOf("AKL"), onAirport("AKL"))
    }

    @Test
    fun honolulu() {
        assertEquals(listOf("HNL", "OGG", "LIH", "KOA"), onAirport("HNL"))
    }

    @Test
    fun tijuana() {
        val candidates = onAirport("TIJ")
        assertEquals(10, candidates.size)
        assertEquals(listOf("TIJ", "SAN", "PSP", "SNA", "SBD"), candidates.take(5))
    }

    @Test
    fun newYork() {
        val candidates = onAirport("JFK")
        assertEquals(14, candidates.size)
        assertEquals("JFK", candidates.first())
    }

    @Test
    fun openOcean() {
        val at = LatLon(0.0, -150.0)
        assertTrue(picker.candidates(at, focus = at).isEmpty())
    }

    @Test
    fun latLonAtRoundTripsTheSurfacePoint() {
        val target = LatLon(51.47, -0.46)
        // Foci 0°, 36° and 48° away, all within the Globe level's pick limit (60.3°, D42).
        for (focus in listOf(target, LatLon(30.0, -40.0), LatLon(10.0, 30.0))) {
            val point = checkNotNull(picker.surfacePoint(target, focus)) { "visible from $focus" }
            val back = picker.latLonAt(point, focus)
            assertEquals(target.lat, back.lat, 1e-4)
            assertEquals(0.0, abs(GlobeMath.wrap180(target.lon - back.lon)), 1e-4)
        }
    }

    @Test
    fun theFarSideHasNoSurfacePoint() {
        assertNull(picker.surfacePoint(LatLon(0.0, 180.0), focus = LatLon(0.0, 0.0)))
    }

    @Test
    fun airportsFacingAwayAreNotCandidates() {
        val jfk = TestData.airport("JFK").latLon
        val facing = picker.candidates(jfk, focus = jfk)
        // With the focus 90° from JFK, JFK sits on the limb and some of its neighbors face away.
        val onTheLimb = picker.candidates(jfk, focus = LatLon(0.0, jfk.lon + 90.0))
        assertTrue(onTheLimb.size < facing.size)
        // With the focus on JFK's antipode, every airport near it faces away.
        assertTrue(picker.candidates(jfk, focus = LatLon(-jfk.lat, jfk.lon + 180.0)).isEmpty())
    }
}
