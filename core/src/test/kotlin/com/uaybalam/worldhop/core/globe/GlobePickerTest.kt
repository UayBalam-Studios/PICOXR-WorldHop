package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.terrain.GlobeHeights
import com.uaybalam.worldhop.core.terrain.TerrainLift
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

    /** D46: a picker whose markers stand on the terrain globe, at the app's geometry (Close-up R_k 0.93 m). */
    private val raised by lazy {
        val geometry = GlobeGeometry()
        val heights = GlobeHeights(TestData.terrainWorld)
        GlobePicker(TestData.index, geometry).apply {
            lift = { at, level -> TerrainLift.liftM(TerrainLift.heightM(heights, at, TerrainLift.dotFootprintDeg(level, geometry)), level, geometry) }
        }
    }

    @Test
    fun aPinchOnARaisedDotPicksItsAirport() {
        // High airports at every level, the globe facing them, then turned so they sit well out from the center: a
        // pinch where the raised dot appears lands on R_k behind it, and the airport is still the nearest candidate.
        val geometry = GlobeGeometry()
        for (iata in listOf("LPB", "CUZ", "UIO", "KTM", "LXA")) {
            val at = TestData.airport(iata).latLon
            for (level in LevelSpecs.ALL.indices) {
                for (away in listOf(0.0, 20.0, 35.0)) {
                    val focus = LatLon(at.lat, at.lon - away)
                    val point = raised.surfacePoint(at, focus, level) ?: continue
                    val hit = raised.latLonAt(point, focus)
                    val found = raised.candidates(hit, focus, level).map { it.iata }
                    assertTrue("$iata L$level $away° out: $found", found.firstOrNull() == iata)
                }
            }
            assertTrue(TerrainLift.liftM(1.0, 3, geometry) > 0)
        }
    }

    @Test
    fun withoutTheLiftAPinchBehindARaisedDotMissesIt() {
        // The same pinch, measured from the airports' feet: 35° out at Close-up, La Paz's raised dot appears so far
        // from its foot that the plain picker finds other airports or none (why picking accounts for the lift).
        val at = TestData.airport("LPB").latLon
        val focus = LatLon(at.lat, at.lon - 35.0)
        val point = checkNotNull(raised.surfacePoint(at, focus, 3))
        val hit = raised.latLonAt(point, focus)
        val plain = GlobePicker(TestData.index, GlobeGeometry())
        assertTrue(plain.candidates(hit, focus, 3).firstOrNull()?.iata != "LPB")
    }
}
