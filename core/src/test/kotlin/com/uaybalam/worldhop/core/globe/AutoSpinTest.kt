package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoSpinTest {
    private val reducer = GlobeReducer(GlobePicker(TestData.index, GlobeGeometry.REFERENCE), GlobeGeometry.REFERENCE)
    private val idle = GlobeViewState(focus = LatLon(20.0, 0.0), lastInteractionMs = 1_000)
    private val spinning = idle.copy(spinStartMs = 9_000)

    private fun GlobeResult.lines(): List<String> = effects.filterIsInstance<GlobeEffect.Emit>().map { it.evt.format() }

    @Test
    fun noSpinBeforeEightSecondsIdle() {
        val early = reducer.reduce(idle, GlobeAction.Tick(nowMs = 8_999))
        assertFalse(early.state.spinning)
        assertTrue(early.effects.isEmpty())

        val started = reducer.reduce(idle, GlobeAction.Tick(nowMs = 9_000))
        assertEquals(9_000L, started.state.spinStartMs)
        assertEquals(listOf("EVT spin state=on reason=idle"), started.lines())
        // A second check while it spins changes nothing.
        assertEquals(started.state, reducer.reduce(started.state, GlobeAction.Tick(nowMs = 9_500)).state)
    }

    @Test
    fun itTurnsEastAtFourDegreesASecond() {
        assertEquals(LatLon(20.0, 40.0), AutoSpin.focusAt(spinning, nowMs = 19_000))
        assertEquals(-170.0, AutoSpin.lonAt(170.0, startMs = 0, nowMs = 5_000), 1e-9)
        assertEquals(idle.focus, AutoSpin.focusAt(idle, nowMs = 19_000))
    }

    @Test
    fun anInteractionStopsItWhereItIsDrawn() {
        val dragging = reducer.reduce(spinning, GlobeAction.DragStart(nowMs = 14_000))
        assertEquals(listOf("EVT spin state=off reason=interaction"), dragging.lines())
        assertFalse(dragging.state.spinning)
        assertEquals(LatLon(20.0, 20.0), dragging.state.focus)
        assertEquals(LatLon(20.0, 20.0), dragging.state.dragStart)

        // The idle timer starts over from the interaction.
        val released = reducer.reduce(dragging.state, GlobeAction.DragEnd(0.0, 0.0, nowMs = 14_000)).state
        assertEquals(22_000L, AutoSpin.startAtMs(released, sinceMs = 0))
    }

    @Test
    fun neverWithReduceMotionTheSettingOffARouteAListOpenOrAtACap() {
        val list = CandidateList(idle.focus, listOf(TestData.airport("JFK"), TestData.airport("LGA")), total = 2, zoomable = true)
        val route = Route.between(TestData.airport("TIJ"), TestData.airport("CUN"))
        val blocked =
            listOf(
                idle.copy(reduceMotion = true),
                idle.copy(route = route),
                idle.copy(autoRotate = false),
                idle.copy(candidates = list),
                idle.copy(level = 1),
                idle.copy(flight = FlyTarget(LatLon(0.0, 0.0), FocusReason.SEARCH)),
                idle.copy(transition = Transition(0, idle.focus, FocusReason.RESET)),
                idle.copy(dragStart = idle.focus),
            )
        for (state in blocked) {
            assertFalse("$state", AutoSpin.eligible(state))
            assertNull("$state", AutoSpin.startAtMs(state, sinceMs = 0))
            assertFalse("$state", reducer.reduce(state, GlobeAction.Tick(nowMs = 60_000)).state.spinning)
        }
    }

    @Test
    fun theSettingsStopIt() {
        val off = reducer.reduce(spinning, GlobeAction.SetAutoRotate(on = false, nowMs = 11_000))
        assertEquals(listOf("EVT spin state=off reason=setting"), off.lines())
        assertEquals(LatLon(20.0, 8.0), off.state.focus)
        assertFalse(off.state.autoRotate)

        val still = reducer.reduce(spinning, GlobeAction.SetReduceMotion(on = true, nowMs = 11_000))
        assertEquals(listOf("EVT spin state=off reason=setting"), still.lines())
        assertEquals(LatLon(20.0, 8.0), still.state.focus)

        // Turning Auto-rotate back on waits for the next idle check.
        val on = reducer.reduce(off.state, GlobeAction.SetAutoRotate(on = true, nowMs = 12_000))
        assertFalse(on.state.spinning)
        assertTrue(on.effects.isEmpty())
    }

    @Test
    fun theDebugLevelCommandStopsItWithReasonLevel() {
        val zoomed = reducer.reduce(spinning, GlobeAction.SetLevel(1, LevelReason.DEBUG, nowMs = 11_000))
        assertEquals(
            listOf("EVT spin state=off reason=level", "EVT globe_level from=0 to=1 lat=20.000 lon=8.000 reason=debug"),
            zoomed.lines(),
        )
    }

    @Test
    fun closingTheGlobeStopsIt() {
        val paused = reducer.reduce(spinning, GlobeAction.Pause(nowMs = 11_000))
        assertEquals(listOf("EVT spin state=off reason=interaction"), paused.lines())
        assertEquals(LatLon(20.0, 8.0), paused.state.focus)
    }

    @Test
    fun aTourCardHoldsItStill() {
        // D44: a card showing stops a running spin where it's drawn, and none starts while it's held.
        val held = reducer.reduce(spinning, GlobeAction.HoldSpin(held = true, nowMs = 11_000))
        assertEquals(listOf("EVT spin state=off reason=tour"), held.lines())
        assertEquals(LatLon(20.0, 8.0), held.state.focus)
        assertTrue(held.state.spinHeld)
        assertFalse(reducer.reduce(held.state, GlobeAction.Tick(nowMs = 60_000)).state.spinning)
        assertNull(AutoSpin.startAtMs(held.state, sinceMs = 0))
        // Holding again changes nothing; released, the idle timer starts over.
        assertEquals(held.state, reducer.reduce(held.state, GlobeAction.HoldSpin(held = true, nowMs = 12_000)).state)
        val released = reducer.reduce(held.state, GlobeAction.HoldSpin(held = false, nowMs = 30_000))
        assertTrue(released.effects.isEmpty())
        assertEquals(38_000L, AutoSpin.startAtMs(released.state, sinceMs = 0))
        // A hold while it isn't spinning logs nothing.
        assertTrue(reducer.reduce(idle, GlobeAction.HoldSpin(held = true, nowMs = 2_000)).effects.isEmpty())
    }

    @Test
    fun theIdleCheckWaitsForTheVolumeToOpen() {
        assertEquals(9_000L, AutoSpin.startAtMs(idle, sinceMs = 0))
        assertEquals(13_000L, AutoSpin.startAtMs(idle, sinceMs = 5_000))
        assertNull(AutoSpin.startAtMs(spinning, sinceMs = 0))
    }
}
