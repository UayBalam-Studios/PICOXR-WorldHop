package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.log.Evt
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobeReducerZoomTest {
    private val reducer = GlobeReducer(GlobePicker(TestData.index, GlobeGeometry.REFERENCE), GlobeGeometry.REFERENCE)
    private val jfk = TestData.airport("JFK").latLon
    private val tij = TestData.airport("TIJ").latLon

    private fun GlobeResult.events(): List<Evt> = effects.filterIsInstance<GlobeEffect.Emit>().map { it.evt }

    private fun GlobeResult.lines(): List<String> = events().map { it.format() }

    private fun GlobeResult.rebuild(): GlobeEffect.Rebuild? = effects.filterIsInstance<GlobeEffect.Rebuild>().singleOrNull()

    private fun Evt.level(): List<Any?> = listOf(this["from"], this["to"], this["reason"])

    @Test
    fun zoomInAtCloseUpAndZoomOutAtTheGlobeDoNothing() {
        val zoomedIn = reducer.reduce(GlobeViewState(level = 3, focus = jfk), GlobeAction.ZoomIn(nowMs = 1))
        assertEquals(3, zoomedIn.state.level)
        assertTrue(zoomedIn.effects.isEmpty())

        val zoomedOut = reducer.reduce(GlobeViewState(focus = jfk), GlobeAction.ZoomOut(nowMs = 1))
        assertEquals(0, zoomedOut.state.level)
        assertTrue(zoomedOut.effects.isEmpty())
    }

    @Test
    fun theButtonsStepOneLevelAndKeepTheFocus() {
        val zoomedIn = reducer.reduce(GlobeViewState(focus = jfk), GlobeAction.ZoomIn(nowMs = 1))
        assertEquals(listOf(0, 1, "button"), zoomedIn.events().single().level())
        assertEquals(GlobeEffect.Rebuild(1, jfk, instant = false), zoomedIn.rebuild())
        assertEquals(1, zoomedIn.state.level)
        assertEquals(jfk, zoomedIn.state.focus)
        assertTrue(zoomedIn.state.transitioning)

        val landed = reducer.reduce(zoomedIn.state, GlobeAction.TransitionDone(1, jfk)).state
        val zoomedOut = reducer.reduce(landed, GlobeAction.ZoomOut(nowMs = 2))
        assertEquals(listOf(1, 0, "button"), zoomedOut.events().single().level())
        assertEquals(GlobeEffect.Rebuild(0, jfk, instant = false), zoomedOut.rebuild())
    }

    @Test
    fun anEmptyPinchAtTheGlobeLevelZoomsInOnIt() {
        val ocean = LatLon(0.0, -150.0)
        val result = reducer.reduce(GlobeViewState(focus = ocean), GlobeAction.TapAt(ocean, nowMs = 1))
        assertEquals(
            listOf(
                "EVT globe_pick lat=0.000 lon=-150.000 level=0 candidates=0 result=zoom",
                "EVT globe_level from=0 to=1 lat=0.000 lon=-150.000 reason=tap",
            ),
            result.lines(),
        )
        assertEquals(GlobeEffect.Rebuild(1, ocean, instant = false), result.rebuild())
        assertEquals(1, result.state.level)
        assertTrue(result.effects.none { it is GlobeEffect.ShowMessage })
    }

    @Test
    fun theScaleGestureZoomsPastItsThresholds() {
        val region = GlobeViewState(level = 1, focus = jfk)
        val bigger = reducer.reduce(region, GlobeAction.ScaleEnd(1.4, nowMs = 1))
        assertEquals(2, bigger.state.level)
        assertEquals(listOf(1, 2, "gesture"), bigger.events().single().level())
        assertEquals(0, reducer.reduce(region, GlobeAction.ScaleEnd(0.7, nowMs = 1)).state.level)

        val unchanged = reducer.reduce(region, GlobeAction.ScaleEnd(1.1, nowMs = 1))
        assertEquals(1, unchanged.state.level)
        assertTrue(unchanged.effects.isEmpty())

        // The thresholds themselves zoom (f ≥ 1.30, f ≤ 0.77).
        assertEquals(2, reducer.reduce(region, GlobeAction.ScaleEnd(GlobeConfig.SCALE_ZOOM_IN, nowMs = 1)).state.level)
        assertEquals(0, reducer.reduce(region, GlobeAction.ScaleEnd(GlobeConfig.SCALE_ZOOM_OUT, nowMs = 1)).state.level)
    }

    @Test
    fun resetReturnsToTheGlobeFacingFrom() {
        val reset = reducer.reduce(GlobeViewState(level = 2, focus = jfk), GlobeAction.Reset(tij, nowMs = 1))
        assertEquals(listOf(2, 0, "reset"), reset.events().single().level())
        assertEquals(GlobeEffect.Rebuild(0, tij, instant = false), reset.rebuild())
        assertEquals(0, reset.state.level)
        assertEquals(tij, reset.state.focus)

        val landed = reducer.reduce(reset.state, GlobeAction.TransitionDone(0, tij))
        assertNull(landed.state.transition)
        assertEquals("globe_focus", landed.events().single().name)
        assertEquals("reset", landed.events().single()["reason"])
    }

    @Test
    fun zoomingClampsTheFocusLatitude() {
        // Area at 75° N zooms out to Region, whose limit is 90° − 30° − 1° = 59°.
        val zoomedOut = reducer.reduce(GlobeViewState(level = 2, focus = LatLon(75.0, 10.0)), GlobeAction.ZoomOut(nowMs = 1))
        assertEquals(LatLon(59.0, 10.0), zoomedOut.state.focus)

        // An empty pinch at 75° N on the Globe level zooms to Region at 59° N.
        val tapped = reducer.reduce(GlobeViewState(focus = LatLon(70.0, -40.0)), GlobeAction.TapAt(LatLon(75.0, -40.0), nowMs = 1))
        assertEquals("zoom", tapped.events().first()["result"])
        assertEquals(GlobeEffect.Rebuild(1, LatLon(59.0, -40.0), instant = false), tapped.rebuild())
        assertEquals(LatLon(59.0, -40.0), tapped.state.focus)
    }

    @Test
    fun aTransitionIsBusyUntilItLands() {
        val zooming = reducer.reduce(GlobeViewState(focus = jfk), GlobeAction.ZoomIn(nowMs = 1)).state
        val list = CandidateList(jfk, listOf(TestData.airport("JFK"), TestData.airport("LGA")), total = 2, zoomable = true)
        val busy = zooming.copy(candidates = list)
        val ignored =
            listOf(
                GlobeAction.ZoomIn(nowMs = 2),
                GlobeAction.ZoomOut(nowMs = 2),
                GlobeAction.ZoomInHere(nowMs = 2),
                GlobeAction.ScaleEnd(1.4, nowMs = 2),
                GlobeAction.ScaleEnd(0.7, nowMs = 2),
                GlobeAction.DragEnd(0.1, 0.0, nowMs = 2),
            )
        for (action in ignored) {
            val result = reducer.reduce(busy, action)
            assertTrue("$action", result.effects.isEmpty())
            assertEquals("$action", busy.copy(lastInteractionMs = 2), result.state)
        }
        val tap = reducer.reduce(busy, GlobeAction.TapAt(jfk, nowMs = 2))
        assertEquals(listOf("busy"), tap.events().map { it["result"] })
        assertEquals(busy.copy(lastInteractionMs = 2), tap.state)

        // A confirmation for another target doesn't land it; the matching one does, and zooming works again.
        assertTrue(reducer.reduce(busy, GlobeAction.TransitionDone(1, tij)).state.transitioning)
        val landed = reducer.reduce(busy, GlobeAction.TransitionDone(1, jfk))
        assertFalse(landed.state.transitioning)
        assertTrue(landed.effects.isEmpty())
        val zoomed = reducer.reduce(landed.state, GlobeAction.ZoomIn(nowMs = 3))
        assertEquals(2, zoomed.state.level)
        assertTrue(zoomed.state.transitioning)
    }

    @Test
    fun aBusyCapDragStillEnds() {
        val panning = GlobeViewState(level = 1, focus = jfk, transition = Transition(1, jfk, null), dragStart = jfk)
        val ended = reducer.reduce(panning, GlobeAction.DragEnd(0.1, 0.0, nowMs = 2))
        assertNull(ended.state.dragStart)
        assertEquals(jfk, ended.state.focus)
        assertNull(ended.rebuild())
    }

    @Test
    fun aNewerTargetReplacesTheTransition() {
        val first = reducer.reduce(GlobeViewState(focus = jfk), GlobeAction.SetLevel(1, LevelReason.DEBUG, nowMs = 1)).state
        val second = reducer.reduce(first, GlobeAction.SetLevel(2, LevelReason.DEBUG, nowMs = 2))
        assertEquals(listOf(1, 2, "debug"), second.events().single().level())
        // The first build's confirmation is stale; the second's lands it.
        assertTrue(reducer.reduce(second.state, GlobeAction.TransitionDone(1, jfk)).state.transitioning)
        assertFalse(reducer.reduce(second.state, GlobeAction.TransitionDone(2, jfk)).state.transitioning)
    }

    @Test
    fun aLevelChangeDismissesTheList() {
        val listed = reducer.reduce(GlobeViewState(focus = jfk), GlobeAction.TapAt(jfk, nowMs = 1)).state
        assertNotNull(listed.candidates)
        val zoomed = reducer.reduce(listed, GlobeAction.ZoomIn(nowMs = 2))
        assertNull(zoomed.state.candidates)
        assertEquals(listOf("candidate_list_dismissed", "globe_level"), zoomed.events().map { it.name })
        assertEquals("level", zoomed.events().first()["reason"])
    }

    @Test
    fun zoomInHereZoomsOnThePinch() {
        val listed = reducer.reduce(GlobeViewState(focus = tij), GlobeAction.TapAt(jfk, nowMs = 1)).state
        assertEquals(true, listed.candidates?.zoomable)
        val zoomed = reducer.reduce(listed, GlobeAction.ZoomInHere(nowMs = 2))
        assertEquals(listOf(0, 1, "list"), zoomed.events().last().level())
        assertEquals(GlobeEffect.Rebuild(1, jfk, instant = false), zoomed.rebuild())
        assertNull(zoomed.state.candidates)
    }

    @Test
    fun theCloseUpListHasNoZoomInHere() {
        val listed = reducer.reduce(GlobeViewState(level = 3, focus = jfk), GlobeAction.TapAt(jfk, nowMs = 1)).state
        assertEquals(false, listed.candidates?.zoomable)
        val pressed = reducer.reduce(listed, GlobeAction.ZoomInHere(nowMs = 2))
        assertEquals(3, pressed.state.level)
        assertTrue(pressed.effects.isEmpty())
    }

    @Test
    fun capFlyTosAnimateThenRefreshTheDetail() {
        val cun = TestData.airport("CUN").latLon
        val flown = reducer.reduce(GlobeViewState(level = 1, focus = jfk), GlobeAction.FlyTo(cun, FocusReason.SEARCH, nowMs = 1))
        assertNull(flown.rebuild())
        assertFalse(flown.state.transitioning)
        assertEquals(cun, flown.effects.filterIsInstance<GlobeEffect.Animate>().single().to)
        assertTrue(flown.events().isEmpty())

        val landed = reducer.reduce(flown.state, GlobeAction.AnimationDone)
        assertEquals("globe_focus", landed.events().single().name)
        assertEquals("search", landed.events().single()["reason"])
        assertEquals(GlobeEffect.RefreshDetail(1, cun), landed.effects.filterIsInstance<GlobeEffect.RefreshDetail>().single())
    }

    @Test
    fun aDebugFocusTurnsACapAtOnce() {
        val set = reducer.reduce(GlobeViewState(level = 2, focus = jfk), GlobeAction.SetFocus(tij, FocusReason.DEBUG))
        assertNull(set.rebuild())
        assertEquals(tij, set.state.focus)
        assertEquals("debug", set.events().single()["reason"])
        assertEquals(GlobeEffect.RefreshDetail(2, tij), set.effects.filterIsInstance<GlobeEffect.RefreshDetail>().single())
        // The view is already there: nothing to refresh.
        val again = reducer.reduce(GlobeViewState(level = 2, focus = tij), GlobeAction.SetFocus(tij, FocusReason.DEBUG))
        assertTrue(again.effects.none { it is GlobeEffect.RefreshDetail })
        assertEquals("debug", again.events().single()["reason"])
    }

    @Test
    fun reduceMotionMakesTheCrossfadeInstant() {
        val result = reducer.reduce(GlobeViewState(focus = jfk, reduceMotion = true), GlobeAction.ZoomIn(nowMs = 1))
        assertEquals(GlobeEffect.Rebuild(1, jfk, instant = true), result.rebuild())
    }

    @Test
    fun theDebugLevelCommandJumpsLevels() {
        val jumped = reducer.reduce(GlobeViewState(focus = jfk), GlobeAction.SetLevel(3, LevelReason.DEBUG, nowMs = 1))
        assertEquals(listOf(0, 3, "debug"), jumped.events().single().level())
        assertEquals(3, jumped.state.level)

        val same = reducer.reduce(jumped.state, GlobeAction.SetLevel(3, LevelReason.DEBUG, nowMs = 2))
        assertEquals(jumped.state, same.state)
        assertTrue(same.effects.isEmpty())
    }

    @Test
    fun capDragsTurnLive() {
        val dragging = reducer.reduce(GlobeViewState(level = 1, focus = jfk), GlobeAction.DragStart(nowMs = 1)).state
        assertNotEquals(jfk, reducer.reduce(dragging, GlobeAction.DragUpdate(0.1, 0.0)).state.focus)
    }
}
