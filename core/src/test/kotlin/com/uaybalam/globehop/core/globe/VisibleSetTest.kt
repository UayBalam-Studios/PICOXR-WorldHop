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
    fun picksLandWhereTheMarkerIsAtLeastHalfVisible() {
        // D42: a pinch picks where MarkerFade's opacity is ≥ 0.5: within 60.3° of the focus at the Globe level, 57.2° at
        // Region, 53.3° at Area and 48.7° at Close-up (about 98% of the visible disc's radius at every level).
        val orientation = GlobeMath.orientation(jfk)
        fun pickable(level: Int, iata: String) = VisibleSet.pickable(level, orientation, GlobeMath.unit(TestData.airport(iata).latLon))
        assertTrue(pickable(0, "LGA"))
        assertFalse(pickable(0, "SYD"))
        assertTrue(pickable(3, "LGA"))
        // From JFK: DUB is 45.9°, LHR 49.8°, CDG 52.5°, FRA 55.7°, FCO 61.8° and GRU 68.9°.
        assertTrue(pickable(0, "FRA"))
        assertFalse(pickable(0, "GRU"))
        assertTrue(pickable(1, "CDG"))
        assertFalse(pickable(1, "FCO"))
        assertTrue(pickable(2, "LHR"))
        assertFalse(pickable(2, "FRA"))
        assertTrue(pickable(3, "DUB"))
        assertFalse(pickable(3, "CDG"))
    }

    @Test
    fun theFacingRimIsntPickableAtTheGlobeLevel() {
        // 70° from the focus along the equator: facing the user, but under half visible.
        val rim = GlobeMath.toView(LatLon(0.0, 0.0), GlobeMath.unit(LatLon(0.0, 70.0)))
        assertTrue(rim.z > 0)
        assertFalse(VisibleSet.pickable(0, rim))
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            val half = Math.toDegrees(acos(MarkerFade.pickCos(level)))
            val inside = GlobeMath.toView(LatLon(0.0, 0.0), GlobeMath.unit(LatLon(0.0, half - 0.1)))
            val outside = GlobeMath.toView(LatLon(0.0, 0.0), GlobeMath.unit(LatLon(0.0, half + 0.1)))
            assertTrue("L$level at ${half - 0.1}°", VisibleSet.pickable(level, inside))
            assertFalse("L$level at ${half + 0.1}°", VisibleSet.pickable(level, outside))
        }
    }

    @Test
    fun angleHelperAgrees() {
        assertEquals(23.47, angleDeg(jfk, TestData.airport("DEN").latLon), 0.01)
    }
}
