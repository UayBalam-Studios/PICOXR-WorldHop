package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.trip.SelectSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobeReducerTest {
    private val reducer = GlobeReducer(GlobePicker(TestData.index, GlobeGeometry.REFERENCE), GlobeGeometry.REFERENCE)
    private val tij = TestData.airport("TIJ").latLon

    private fun GlobeResult.eventNames() = effects.filterIsInstance<GlobeEffect.Emit>().map { it.evt.name }

    @Test
    fun anIsolatedPinchSelects() {
        val anc = TestData.airport("ANC").latLon
        val result = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.TapAt(anc, nowMs = 1))
        assertEquals(listOf("globe_pick"), result.eventNames())
        assertEquals("select", result.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["result"])
        assertEquals(GlobeEffect.SelectAirport("ANC", SelectSource.GLOBE), result.effects.last())
    }

    @Test
    fun aBusyPinchListsAndAChoiceSelects() {
        val jfk = TestData.airport("JFK").latLon
        val listed = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.TapAt(jfk, nowMs = 1))
        assertEquals(listOf("globe_pick", "candidate_list_shown"), listed.eventNames())
        assertEquals(14, listed.effects.filterIsInstance<GlobeEffect.Emit>().first().evt["candidates"])
        assertEquals(5, listed.state.candidates?.airports?.size)

        val chosen = reducer.reduce(listed.state, GlobeAction.ChooseCandidate(index = 0, nowMs = 2))
        assertNull(chosen.state.candidates)
        assertEquals(1, chosen.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["index"])
        assertEquals(GlobeEffect.SelectAirport("JFK", SelectSource.LIST), chosen.effects.last())
    }

    @Test
    fun anEmptyPinchAtCloseUpShowsTheMessage() {
        val ocean = LatLon(0.0, -150.0)
        val result = reducer.reduce(GlobeViewState(level = 3, focus = ocean), GlobeAction.TapAt(ocean, nowMs = 1))
        assertEquals("none", result.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["result"])
        assertEquals(GlobeEffect.ShowMessage(GlobeMessage.NO_AIRPORTS_HERE), result.effects.last())
        assertEquals(3, result.state.level)
    }

    @Test
    fun dragsFollowTheHand() {
        val start = GlobeViewState(focus = tij)
        val dragging = reducer.reduce(start, GlobeAction.DragStart(nowMs = 1)).state
        val moved = reducer.reduce(dragging, GlobeAction.DragUpdate(dx = 0.05, dy = 0.0)).state
        // deg(0.05 / 0.28) = 10.23°: moving right turns the focus west.
        assertEquals(tij.lon - 10.23, moved.focus.lon, 0.01)
        val ended = reducer.reduce(moved, GlobeAction.DragEnd(dx = 0.05, dy = 0.0, nowMs = 2))
        assertEquals(tij.lon - 10.23, ended.state.focus.lon, 0.01)
        assertEquals(listOf("globe_focus"), ended.eventNames())
        assertEquals("drag", ended.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["reason"])
        assertNull(ended.state.dragStart)
    }

    @Test
    fun dragsClampTheLatitude() {
        val dragging = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.DragStart(nowMs = 1)).state
        val result = reducer.reduce(dragging, GlobeAction.DragEnd(dx = 0.0, dy = -1.0, nowMs = 2))
        assertEquals(70.0, result.state.focus.lat, 1e-9)
    }

    @Test
    fun aFlyToAnimatesAndLandsOnTheTarget() {
        val cun = TestData.airport("CUN").latLon
        val flying = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.FlyTo(cun, FocusReason.SEARCH, nowMs = 1))
        val animate = flying.effects.single() as GlobeEffect.Animate
        assertEquals(tij, animate.from)
        assertEquals(OrientationAnimator.durationMs(tij, cun), animate.durationMs)
        assertTrue(flying.state.animating)
        assertEquals(tij, flying.state.focus)

        val landed = reducer.reduce(flying.state, GlobeAction.AnimationDone)
        assertEquals(cun, landed.state.focus)
        assertEquals("search", landed.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["reason"])
    }

    @Test
    fun anInteractionStopsAFlight() {
        val cun = TestData.airport("CUN").latLon
        val flying = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.FlyTo(cun, FocusReason.SEARCH, nowMs = 1)).state
        val dragging = reducer.reduce(flying, GlobeAction.DragStart(nowMs = 1))
        assertEquals(GlobeEffect.StopAnimation, dragging.effects.single())
        assertNull(dragging.state.flight)
    }

    @Test
    fun reduceMotionMakesFlyTosInstant() {
        val cun = TestData.airport("CUN").latLon
        val still = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.SetReduceMotion(on = true, nowMs = 1)).state
        val flown = reducer.reduce(still, GlobeAction.FlyTo(cun, FocusReason.SEARCH, nowMs = 1))
        assertEquals(cun, flown.state.focus)
        assertEquals(false, flown.state.animating)
        assertTrue(flown.effects.none { it is GlobeEffect.Animate })
        assertEquals("search", flown.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["reason"])

        val reset = reducer.reduce(flown.state, GlobeAction.Reset(tij, nowMs = 1))
        assertEquals(tij.lat, reset.state.focus.lat, DEGREE_TOLERANCE)
        assertEquals(tij.lon, reset.state.focus.lon, DEGREE_TOLERANCE)
        assertEquals("reset", reset.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["reason"])
    }

    @Test
    fun turningReduceMotionOnLandsARunningFlight() {
        val cun = TestData.airport("CUN").latLon
        val flying = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.FlyTo(cun, FocusReason.SEARCH, nowMs = 1)).state
        val landed = reducer.reduce(flying, GlobeAction.SetReduceMotion(on = true, nowMs = 1))
        assertEquals(cun, landed.state.focus)
        assertNull(landed.state.flight)
        assertTrue(landed.state.reduceMotion)
        assertEquals(GlobeEffect.StopAnimation, landed.effects.first())
        assertEquals("search", landed.effects.filterIsInstance<GlobeEffect.Emit>().single().evt["reason"])

        // Turning it off leaves the view alone.
        val off = reducer.reduce(landed.state, GlobeAction.SetReduceMotion(on = false, nowMs = 2))
        assertEquals(landed.state.copy(reduceMotion = false), off.state)
        assertTrue(off.effects.isEmpty())
    }

    private companion object {
        const val DEGREE_TOLERANCE = 1e-9
    }
}
