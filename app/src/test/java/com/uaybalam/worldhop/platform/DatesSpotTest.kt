package com.uaybalam.worldhop.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** 2026-11-29: the calendar shows over the window on the globe's right. */
class DatesSpotTest {
    @Test
    fun itShowsOverWhicheverWindowIsOnTheRight() {
        for (spot in RightSpot.entries) assertEquals(spot, DatesSpot.over(setOf(spot)))
    }

    @Test
    fun withNoneThereItShowsBesideTheGlobe() {
        assertNull(DatesSpot.over(emptySet()))
    }

    @Test
    fun whileTwoSwapALandmarkWindowComesFirst() {
        assertEquals(RightSpot.SHELF, DatesSpot.over(setOf(RightSpot.FARES, RightSpot.SHELF)))
        assertEquals(RightSpot.PREVIEW, DatesSpot.over(setOf(RightSpot.SHELF, RightSpot.PREVIEW)))
        assertEquals(RightSpot.FARES, DatesSpot.over(setOf(RightSpot.TRIPS, RightSpot.FARES)))
    }
}
