package com.uaybalam.globehop.core.landmarks

import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LandmarkPlanTest {
    private val needle = Landmark("space-needle", "Space Needle", "models/SpaceNeedle.glb", 2.0, 0.010846, Vec3(0.9, 0.0, -3.0), 0.0)
    private val catalog = LandmarkCatalog(mapOf("SEA" to listOf(needle)))

    @Test
    fun aTripToSeattleShowsTheSpaceNeedle() {
        val decision = LandmarkPlan.decide(catalog, switchOn = true, tripsOpen = true, destination = "SEA")
        assertEquals(ShownLandmarks("SEA", listOf(needle), ShownLandmarks.Source.TRIP), decision.shown)
        assertNull(decision.hidden)
    }

    @Test
    fun whyNothingShows() {
        assertEquals(LandmarksHidden.NO_CATALOG, LandmarkPlan.decide(null, true, true, "SEA").hidden)
        assertEquals(LandmarksHidden.SWITCH, LandmarkPlan.decide(catalog, false, true, "SEA").hidden)
        assertEquals(LandmarksHidden.WINDOW, LandmarkPlan.decide(catalog, true, false, "SEA").hidden)
        assertEquals(LandmarksHidden.NO_TRIP, LandmarkPlan.decide(catalog, true, true, null).hidden)
        assertEquals(LandmarksHidden.NO_LANDMARKS, LandmarkPlan.decide(catalog, true, true, "TGZ").hidden)
        assertNull(LandmarkPlan.decide(catalog, true, true, "TGZ").shown)
    }

    @Test
    fun aDebugDestinationStandsInForTheTrips() {
        val decision = LandmarkPlan.decide(catalog, true, true, destination = "TGZ", debugDestination = "SEA")
        assertEquals(ShownLandmarks("SEA", listOf(needle), ShownLandmarks.Source.DEBUG), decision.shown)
        // The window and the switch still decide.
        assertEquals(LandmarksHidden.WINDOW, LandmarkPlan.decide(catalog, true, false, null, debugDestination = "SEA").hidden)
        assertEquals(LandmarksHidden.SWITCH, LandmarkPlan.decide(catalog, false, true, null, debugDestination = "SEA").hidden)
    }
}
