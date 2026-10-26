package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PanTest {
    private val reducer = GlobeReducer(GlobePicker(TestData.index, GlobeGeometry.REFERENCE), GlobeGeometry.REFERENCE)
    private val region = GlobeViewState(level = 1, focus = LatLon(0.0, 0.0))

    private fun pan(dx: Double, dy: Double, from: GlobeViewState = region): GlobeResult {
        val dragging = reducer.reduce(from, GlobeAction.DragStart(nowMs = 1)).state
        return reducer.reduce(dragging, GlobeAction.DragEnd(dx, dy, nowMs = 2))
    }

    private fun assertSameFocus(expected: LatLon, actual: LatLon) {
        assertEquals(expected.lat, actual.lat, 1e-9)
        assertEquals(expected.lon, actual.lon, 1e-9)
    }

    @Test
    fun aRightwardDragBringsTheWestToTheCenter() {
        // The point at x = −0.10 m on Region's 0.60 m sphere: asin(0.10 / 0.60) = 9.594° west.
        val panned = pan(0.10, 0.0)
        assertEquals(0.0, panned.state.focus.lat, 1e-9)
        assertEquals(-9.594, panned.state.focus.lon, 5e-4)
        assertEquals(GlobeEffect.Rebuild(1, panned.state.focus, instant = false), panned.effects.filterIsInstance<GlobeEffect.Rebuild>().single())
    }

    @Test
    fun anUpwardDragBringsTheSouthToTheCenter() {
        val focus = pan(0.0, 0.10).state.focus
        assertEquals(-9.594, focus.lat, 5e-4)
        assertEquals(0.0, focus.lon, 1e-9)
    }

    @Test
    fun longDragsAreClampedTo27Centimeters() {
        // PAN_MAX_FRAC 0.9 × 0.30 m.
        assertSameFocus(pan(0.27, 0.0).state.focus, pan(0.50, 0.0).state.focus)
        assertNotEquals(pan(0.26, 0.0).state.focus, pan(0.27, 0.0).state.focus)
        // Along the drag: (0.40, 0.30) is 0.50 m long, so it pans as (0.216, 0.162).
        assertSameFocus(pan(0.216, 0.162).state.focus, pan(0.40, 0.30).state.focus)
    }

    @Test
    fun aPanLogsItsFocusWhenItLands() {
        val panned = pan(0.10, 0.0)
        assertTrue(panned.effects.none { it is GlobeEffect.Emit })
        val landed = reducer.reduce(panned.state, GlobeAction.TransitionDone(1, panned.state.focus))
        assertEquals(
            listOf("EVT globe_focus lat=0.000 lon=-9.594 reason=pan"),
            landed.effects.filterIsInstance<GlobeEffect.Emit>().map { it.evt.format() },
        )
    }

    @Test
    fun panningClampsTheLatitude() {
        // Dragging down at 58° N brings about 84.7° N to the center; Region stops at 59°.
        assertEquals(59.0, pan(0.0, -0.27, region.copy(focus = LatLon(58.0, 0.0))).state.focus.lat, 1e-9)
    }

    @Test
    fun panningCrossesTheDateLine() {
        // A leftward drag brings the east to the center: 175° + 9.594° wraps to −175.406°.
        assertEquals(-175.406, pan(-0.10, 0.0, region.copy(focus = LatLon(0.0, 175.0))).state.focus.lon, 5e-4)
    }

    @Test
    fun theSameDragMovesLessAtCloseUp() {
        // Close-up's sphere is 4.914 m: asin(0.10 / 4.914) = 1.166°.
        assertEquals(-1.166, pan(0.10, 0.0, GlobeViewState(level = 3, focus = LatLon(0.0, 0.0))).state.focus.lon, 5e-4)
    }
}
