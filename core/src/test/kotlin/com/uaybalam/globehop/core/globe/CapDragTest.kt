package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Drags at caps turn the grown globe live, like L0 (zoom-3d). */
class CapDragTest {
    private val reducer = GlobeReducer(GlobePicker(TestData.index, GlobeGeometry.REFERENCE), GlobeGeometry.REFERENCE)
    private val region = GlobeViewState(level = 1, focus = LatLon(0.0, 0.0))

    private fun drag(dx: Double, dy: Double, from: GlobeViewState = region): GlobeResult {
        val dragging = reducer.reduce(from, GlobeAction.DragStart(nowMs = 1)).state
        val moved = reducer.reduce(dragging, GlobeAction.DragUpdate(dx, dy)).state
        return reducer.reduce(moved, GlobeAction.DragEnd(dx, dy, nowMs = 2))
    }

    @Test
    fun aCapTurnsLiveUnderTheHand() {
        // Region's sphere is 0.33 m (reference, D41): 0.10 m of hand turns it 0.10 / 0.33 rad = 17.362°, west for a rightward drag.
        val dragging = reducer.reduce(region, GlobeAction.DragStart(nowMs = 1)).state
        val moved = reducer.reduce(dragging, GlobeAction.DragUpdate(0.10, 0.0))
        assertEquals(0.0, moved.state.focus.lat, 1e-9)
        assertEquals(-17.362, moved.state.focus.lon, 5e-4)
        assertTrue(moved.effects.isEmpty())
    }

    @Test
    fun theDragEndLogsItsFocusAndRefreshesTheDetail() {
        val ended = drag(0.10, 0.0)
        val focus = ended.state.focus
        assertFalse(ended.state.transitioning)
        assertNull(ended.state.dragStart)
        assertEquals(
            listOf("EVT globe_focus lat=0.000 lon=-17.362 reason=drag"),
            ended.effects.filterIsInstance<GlobeEffect.Emit>().map { it.evt.format() },
        )
        assertEquals(GlobeEffect.RefreshDetail(1, focus), ended.effects.filterIsInstance<GlobeEffect.RefreshDetail>().single())
        assertTrue(ended.effects.none { it is GlobeEffect.Rebuild })
    }

    @Test
    fun anUpwardDragTurnsTheSouthToTheCenter() {
        val focus = drag(0.0, 0.10).state.focus
        assertEquals(-17.362, focus.lat, 5e-4)
        assertEquals(0.0, focus.lon, 1e-9)
    }

    @Test
    fun longDragsKeepTurning() {
        // There's no pan limit any more: 0.50 m turns 0.50 / 0.33 rad = 86.812°.
        assertEquals(-86.812, drag(0.50, 0.0).state.focus.lon, 5e-4)
    }

    @Test
    fun dragsClampTheLatitudePerLevel() {
        // Dragging down 0.10 m at 58° N would bring 75.362° N to the center; Region stops at 59°.
        assertEquals(59.0, drag(0.0, -0.10, region.copy(focus = LatLon(58.0, 0.0))).state.focus.lat, 1e-9)
    }

    @Test
    fun dragsCrossTheDateLine() {
        // A leftward drag turns the east to the center: 175° + 17.362° wraps to −167.638°.
        assertEquals(-167.638, drag(-0.10, 0.0, region.copy(focus = LatLon(0.0, 175.0))).state.focus.lon, 5e-4)
    }

    @Test
    fun theSameDragTurnsLessAtCloseUp() {
        // Close-up's sphere is 0.46 m: 0.10 / 0.46 rad = 12.456°.
        assertEquals(-12.456, drag(0.10, 0.0, GlobeViewState(level = 3, focus = LatLon(0.0, 0.0))).state.focus.lon, 5e-4)
    }

    @Test
    fun theGlobeLevelHasNoDetailToRefresh() {
        // L0's 0.28 m sphere: 0.10 / 0.28 rad = 20.463°.
        val ended = drag(0.10, 0.0, GlobeViewState(focus = LatLon(0.0, 0.0)))
        assertEquals(-20.463, ended.state.focus.lon, 5e-4)
        assertTrue(ended.effects.none { it is GlobeEffect.RefreshDetail })
    }
}
