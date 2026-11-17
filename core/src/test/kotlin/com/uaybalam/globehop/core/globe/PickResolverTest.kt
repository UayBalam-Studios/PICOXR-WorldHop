package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.trip.SelectSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PickResolverTest {
    private val picker = GlobePicker(TestData.index, GlobeGeometry.REFERENCE)
    private val jfk = TestData.airport("JFK").latLon
    private val nearJfk = picker.candidates(jfk, focus = jfk)

    /** A pinch exactly on JFK with the view centered on it, at [level]. */
    private fun onJfk(level: Int): PickResult = PickResolver.resolve(jfk, picker.candidates(jfk, jfk, level), level)

    @Test
    fun oneCandidateIsSelectedFromTheGlobe() {
        assertEquals(PickResult.Select("JFK", SelectSource.GLOBE), PickResolver.resolve(jfk, nearJfk.take(1), level = 0))
    }

    @Test
    fun sevenCandidatesListTheFiveNearest() {
        val result = PickResolver.resolve(jfk, nearJfk.take(7), level = 0) as PickResult.ShowList
        assertEquals(nearJfk.take(5), result.list.airports)
        assertEquals(7, result.list.total)
        assertEquals(jfk, result.list.hit)
        assertTrue(result.list.zoomable)
    }

    @Test
    fun noCandidatesZoomInBelowCloseUp() {
        for (level in 0..2) assertEquals(PickResult.Zoom, PickResolver.resolve(jfk, emptyList(), level))
    }

    @Test
    fun noCandidatesAtCloseUpShowTheMessage() {
        assertEquals(PickResult.None, PickResolver.resolve(jfk, emptyList(), level = 3))
    }

    @Test
    fun newYorkAtRegion() {
        // zoom-3d, D41: Region's 0.33 m (reference) sphere makes the 2 cm pick radius 386 km of ground.
        val list = (onJfk(1) as PickResult.ShowList).list
        assertEquals(45, list.total)
        assertEquals("JFK", list.airports.first().iata)
        assertTrue(list.zoomable)
    }

    @Test
    fun newYorkAtArea() {
        // Area's 0.39 m sphere: 327 km.
        val list = (onJfk(2) as PickResult.ShowList).list
        assertEquals(42, list.total)
        assertTrue(list.zoomable)
    }

    @Test
    fun newYorkAtCloseUpHasNoZoomInHere() {
        // Close-up's 0.46 m sphere: 277 km, so New York's cluster lists from the candidate list (the zoom-3d trade-off).
        val list = (onJfk(3) as PickResult.ShowList).list
        assertEquals(31, list.total)
        assertEquals(listOf("JFK", "LGA", "NYS", "TSS", "JRA"), list.airports.map { it.iata })
        assertFalse(list.zoomable)
    }
}
