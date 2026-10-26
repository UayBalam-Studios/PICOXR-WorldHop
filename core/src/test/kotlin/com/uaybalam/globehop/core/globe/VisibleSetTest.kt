package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.acos

class VisibleSetTest {
    private val jfk = TestData.airport("JFK").latLon

    private fun angleDeg(a: LatLon, b: LatLon): Double =
        Math.toDegrees(acos((GlobeMath.unit(a) dot GlobeMath.unit(b)).coerceIn(-1.0, 1.0)))

    @Test
    fun regionShowsLargeAndMediumAirports() {
        assertTrue(VisibleSet.shows(1, Tier.T1))
        assertTrue(VisibleSet.shows(1, Tier.T2))
        assertFalse(VisibleSet.shows(1, Tier.T3))
        assertFalse(VisibleSet.shows(0, Tier.T2))
    }

    @Test
    fun areaAndCloseUpShowEveryTier() {
        for (level in 2..3) {
            for (tier in Tier.entries) assertTrue("L$level $tier", VisibleSet.shows(level, tier))
        }
    }

    @Test
    fun capsShowEveryAirportOfTheirTiersClearOfTheEdge() {
        val foci = listOf(jfk, LatLon(0.0, 0.0), TestData.airport("SYD").latLon, LatLon(0.0, 179.0))
        for (level in 1..3) {
            val theta = checkNotNull(LevelSpecs[level].thetaDeg)
            for (focus in foci) {
                val shown = VisibleSet.shownOnCap(TestData.index, level, focus).map { it.iata }.toSet()
                for (airport in TestData.index.airports) {
                    val angle = angleDeg(focus, airport.latLon)
                    val what = "L$level at $focus: ${airport.iata} ${airport.tier} at $angle°"
                    if (!VisibleSet.shows(level, airport.tier)) {
                        assertFalse(what, airport.iata in shown)
                        continue
                    }
                    if (airport.iata in shown) assertTrue(what, angle <= theta - 0.3 + 1e-9)
                    if (angle <= theta - 0.4) assertTrue(what, airport.iata in shown)
                }
            }
        }
    }

    @Test
    fun closeUpOnJfkShowsAbout250Airports() {
        // zoom-3d: Close-up's patch reaches 14° from the focus (it was 3.5°, about 48 airports).
        assertEquals(248.0, VisibleSet.shownOnCap(TestData.index, 3, jfk).size.toDouble(), 5.0)
    }

    @Test
    fun picksLandOnTheLensAndOnTheFacingSide() {
        val orientation = GlobeMath.orientation(jfk)
        val lga = GlobeMath.unit(TestData.airport("LGA").latLon)
        val syd = GlobeMath.unit(TestData.airport("SYD").latLon)
        assertTrue(VisibleSet.pickable(0, orientation, lga))
        assertFalse(VisibleSet.pickable(0, orientation, syd))
        assertTrue(VisibleSet.pickable(3, orientation, lga))
        // DEN is about 23.5° from JFK: on Region's 30° patch, off Area's 20°. MIA, about 15.8°, is off Close-up's 14°.
        val den = GlobeMath.unit(TestData.airport("DEN").latLon)
        assertTrue(VisibleSet.pickable(1, orientation, den))
        assertFalse(VisibleSet.pickable(2, orientation, den))
        val mia = GlobeMath.unit(TestData.airport("MIA").latLon)
        assertTrue(VisibleSet.pickable(2, orientation, mia))
        assertFalse(VisibleSet.pickable(3, orientation, mia))
    }
}
