package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** A drag let go with the hand still moving coasts on, like a desk globe, until friction or a pinch stops it (2026-11-26). */
class GlobeReducerCoastTest {
    private val reducer = GlobeReducer(GlobePicker(TestData.index, GlobeGeometry.REFERENCE), GlobeGeometry.REFERENCE)
    private val tij = TestData.airport("TIJ").latLon

    private fun GlobeResult.events() = effects.filterIsInstance<GlobeEffect.Emit>().map { it.evt }

    /** A drag right by 5 cm let go at [speedX] m/s, at 2,000 ms. */
    private fun flick(speedX: Double, start: GlobeViewState = GlobeViewState(focus = tij)): GlobeResult {
        val dragging = reducer.reduce(start, GlobeAction.DragStart(nowMs = 1_000)).state
        assertTrue(dragging.turning)
        val moved = reducer.reduce(dragging, GlobeAction.DragUpdate(dx = 0.05, dy = 0.0)).state
        return reducer.reduce(moved, GlobeAction.DragEnd(dx = 0.05, dy = 0.0, nowMs = 2_000, speedX = speedX))
    }

    @Test
    fun aFlickCoastsOnFromWhereItWasLetGo() {
        val result = flick(speedX = 0.5)
        val coast = checkNotNull(result.state.coast)
        assertEquals(listOf("globe_focus", "globe_coast"), result.events().map { it.name })
        assertEquals("on", result.events()[1]["state"])
        assertEquals(coast.durationMs, result.events()[1]["ms"])
        val letGo = tij.lon - 10.23
        assertEquals(letGo, result.state.focus.lon, 0.01)
        assertTrue(result.state.turning)
        assertTrue(result.state.coasting)
        // The focus stays where it was let go; the drawn one turns on west.
        val drawn = AutoSpin.focusAt(result.state, 3_000)
        assertEquals(GlobeMath.wrap180(result.state.focus.lon + coast.turnedDeg(3_000)), drawn.lon, 1e-9)
        assertTrue(coast.turnedDeg(3_000) < -50)
        assertEquals(result.state.focus.lat, drawn.lat, 0.0)
    }

    @Test
    fun aGentleReleaseRests() {
        val result = flick(speedX = 0.03)
        assertNull(result.state.coast)
        assertFalse(result.state.turning)
        assertEquals(listOf("globe_focus"), result.events().map { it.name })
    }

    @Test
    fun reduceMotionLetsNoneStart() {
        val result = flick(speedX = 2.0, start = GlobeViewState(focus = tij, reduceMotion = true))
        assertNull(result.state.coast)
    }

    @Test
    fun aDragEndWithoutItsStartDoesNotCoast() {
        val result = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.DragEnd(0.0, 0.0, nowMs = 10, speedX = 2.0))
        assertNull(result.state.coast)
    }

    @Test
    fun itComesToRestWhereFrictionStopsIt() {
        val coasting = flick(speedX = 0.5).state
        val coast = checkNotNull(coasting.coast)
        val early = reducer.reduce(coasting, GlobeAction.CoastDone(coast.endMs - 1))
        assertSame(coasting, early.state)
        val done = reducer.reduce(coasting, GlobeAction.CoastDone(coast.endMs + 16))
        assertNull(done.state.coast)
        assertFalse(done.state.turning)
        assertEquals(coast.lonAt(coasting.focus.lon, coast.endMs), done.state.focus.lon, 1e-9)
        assertEquals(coast.endMs + 16, done.state.lastInteractionMs)
        assertEquals(listOf("globe_coast", "globe_focus"), done.events().map { it.name })
        assertEquals("done", done.events()[0]["reason"])
        assertEquals("coast", done.events()[1]["reason"])
    }

    @Test
    fun grabbingTheGlobeStopsItWhereItIsDrawn() {
        val coasting = flick(speedX = 0.5).state
        val drawn = AutoSpin.focusAt(coasting, 2_600)
        val grabbed = reducer.reduce(coasting, GlobeAction.DragStart(nowMs = 2_600))
        assertNull(grabbed.state.coast)
        assertEquals(drawn, grabbed.state.focus)
        assertEquals(drawn, grabbed.state.dragStart)
        assertEquals("interaction", grabbed.events().single { it.name == "globe_coast" }["reason"])

        val pinched = reducer.reduce(coasting, GlobeAction.TapAt(LatLon(0.0, -150.0), nowMs = 2_600))
        assertNull(pinched.state.coast)
        assertEquals("interaction", pinched.events().single { it.name == "globe_coast" }["reason"])
    }

    @Test
    fun aLevelChangeOrTheBackgroundStopsIt() {
        val coasting = flick(speedX = 0.5).state
        val zoomed = reducer.reduce(coasting, GlobeAction.SetLevel(1, LevelReason.DEBUG, nowMs = 2_500))
        assertNull(zoomed.state.coast)
        assertEquals("level", zoomed.events().first { it.name == "globe_coast" }["reason"])
        val paused = reducer.reduce(coasting, GlobeAction.Pause(nowMs = 2_500))
        assertNull(paused.state.coast)
        assertEquals(AutoSpin.focusAt(coasting, 2_500), paused.state.focus)
        val still = reducer.reduce(coasting, GlobeAction.SetReduceMotion(on = true, nowMs = 2_500))
        assertNull(still.state.coast)
    }

    @Test
    fun aFocusSetElsewhereEndsIt() {
        val coasting = flick(speedX = 0.5).state
        val target = LatLon(10.0, 20.0)
        val result = reducer.reduce(coasting, GlobeAction.SetFocus(target, FocusReason.DEBUG))
        assertNull(result.state.coast)
        assertEquals(target, result.state.focus)
    }

    @Test
    fun theIdleSpinWaitsForTheCoast() {
        val coasting = flick(speedX = 0.5).state
        assertFalse(AutoSpin.eligible(coasting))
        val coast = checkNotNull(coasting.coast)
        val ticked = reducer.reduce(coasting, GlobeAction.Tick(coast.endMs - 1))
        assertNull(ticked.state.spinStartMs)
        val rested = reducer.reduce(coasting, GlobeAction.CoastDone(coast.endMs)).state
        assertEquals(coast.endMs + GlobeConfig.IDLE_BEFORE_SPIN_MS, AutoSpin.startAtMs(rested, 0))
    }

    @Test
    fun itCoastsAtEveryLevel() {
        val result = flick(speedX = 0.5, start = GlobeViewState(level = 3, focus = tij))
        checkNotNull(result.state.coast)
    }
}
