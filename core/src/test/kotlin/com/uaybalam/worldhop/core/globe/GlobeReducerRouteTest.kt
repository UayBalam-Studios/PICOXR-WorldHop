package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.log.Evt
import com.uaybalam.worldhop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobeReducerRouteTest {
    private val reducer = GlobeReducer(GlobePicker(TestData.index, GlobeGeometry.REFERENCE), GlobeGeometry.REFERENCE)
    private val tij = TestData.airport("TIJ")
    private val cun = TestData.airport("CUN")
    private val globe = GlobeViewState(focus = tij.latLon)

    private fun GlobeResult.events(): List<Evt> = effects.filterIsInstance<GlobeEffect.Emit>().map { it.evt }

    private fun GlobeResult.lines(): List<String> = events().map { it.format() }

    private fun routed(from: GlobeViewState = globe): GlobeResult = reducer.reduce(from, GlobeAction.SetRoute(tij, cun, nowMs = 1))

    @Test
    fun aPairAtTheGlobeLevelShowsTheRouteAndFliesToItsMiddle() {
        val result = routed()
        assertEquals(listOf("EVT route_shown from=TIJ to=CUN km=3234.77"), result.lines())
        val animate = result.effects.filterIsInstance<GlobeEffect.Animate>().single()
        assertEquals(tij.latLon, animate.from)
        assertTrue(result.state.routeShown)
        assertEquals(1L, result.state.lastInteractionMs)

        val landed = reducer.reduce(result.state, GlobeAction.AnimationDone)
        assertEquals(listOf("EVT globe_focus lat=27.601 lon=-101.139 reason=route"), landed.lines())
    }

    @Test
    fun aPairAtACapReturnsToTheGlobeLevel() {
        val result = routed(GlobeViewState(level = 2, focus = TestData.airport("LHR").latLon))
        assertEquals(listOf("globe_level", "route_shown"), result.events().map { it.name })
        assertEquals(listOf(2, 0, "route"), result.events().first().let { listOf(it["from"], it["to"], it["reason"]) })
        val rebuild = result.effects.filterIsInstance<GlobeEffect.Rebuild>().single()
        assertEquals(0, rebuild.level)

        val landed = reducer.reduce(result.state, GlobeAction.TransitionDone(0, rebuild.focus))
        assertEquals("route", landed.events().single()["reason"])
    }

    @Test
    fun theRouteStaysShownAtEveryLevel() {
        // zoom-3d: the plane flies at every level, so zooming neither hides nor shows the route.
        val shown = reducer.reduce(routed().state, GlobeAction.AnimationDone).state
        val zoomedIn = reducer.reduce(shown, GlobeAction.ZoomIn(nowMs = 2))
        assertEquals(listOf("globe_level"), zoomedIn.events().map { it.name })
        assertTrue(zoomedIn.state.routeShown)

        val landed = reducer.reduce(zoomedIn.state, GlobeAction.TransitionDone(1, zoomedIn.state.focus)).state
        val zoomedOut = reducer.reduce(landed, GlobeAction.ZoomOut(nowMs = 3))
        assertEquals(listOf("globe_level"), zoomedOut.events().map { it.name })
        assertTrue(zoomedOut.state.routeShown)
    }

    @Test
    fun clearingAFieldRemovesTheRoute() {
        val shown = routed().state
        val cleared = reducer.reduce(shown, GlobeAction.SetRoute(tij, null, nowMs = 2))
        assertEquals(listOf("EVT route_hidden reason=cleared"), cleared.lines())
        assertNull(cleared.state.route)

        // The route shows at caps too (zoom-3d), so clearing it there logs the same.
        val atCap = shown.copy(level = 1)
        val clearedAtCap = reducer.reduce(atCap, GlobeAction.SetRoute(null, cun, nowMs = 2))
        assertEquals(listOf("EVT route_hidden reason=cleared"), clearedAtCap.lines())
        assertNull(clearedAtCap.state.route)
    }

    @Test
    fun theSamePairChangesNothing() {
        val shown = routed().state
        val again = reducer.reduce(shown, GlobeAction.SetRoute(tij, cun, nowMs = 9))
        assertEquals(shown, again.state)
        assertTrue(again.effects.isEmpty())
        assertTrue(reducer.reduce(globe, GlobeAction.SetRoute(null, null, nowMs = 1)).effects.isEmpty())
    }

    @Test
    fun aSwapIsANewRoute() {
        val swapped = reducer.reduce(routed().state, GlobeAction.SetRoute(cun, tij, nowMs = 2))
        assertEquals("EVT route_shown from=CUN to=TIJ km=3234.77", swapped.lines().single())
    }

    @Test
    fun oneAirportInBothFieldsIsNoRoute() {
        val result = reducer.reduce(globe, GlobeAction.SetRoute(tij, tij, nowMs = 1))
        assertNull(result.state.route)
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun aRouteStopsTheSpinAndKeepsItOff() {
        val spinning = globe.copy(lastInteractionMs = 1_000, spinStartMs = 9_000)
        val result = reducer.reduce(spinning, GlobeAction.SetRoute(tij, cun, nowMs = 11_000))
        assertEquals("EVT spin state=off reason=route", result.lines().first())
        assertFalse(result.state.spinning)
        val landed = reducer.reduce(result.state, GlobeAction.AnimationDone).state
        assertFalse(AutoSpin.eligible(landed))
        assertFalse(reducer.reduce(landed, GlobeAction.Tick(nowMs = 60_000)).state.spinning)
    }

    @Test
    fun reduceMotionTurnsTheGlobeAtOnce() {
        val result = routed(globe.copy(reduceMotion = true))
        assertEquals(
            listOf("EVT route_shown from=TIJ to=CUN km=3234.77", "EVT globe_focus lat=27.601 lon=-101.139 reason=route"),
            result.lines(),
        )
        assertTrue(result.effects.none { it is GlobeEffect.Animate })
    }

    @Test
    fun aMidpointNearThePoleIsClampedTo60() {
        val route = checkNotNull(Route.between(TestData.airport("ANC"), TestData.airport("OSL")))
        assertTrue(route.midpoint.lat > 80)
        assertEquals(LatLon(60.0, route.midpoint.lon), route.flyTarget)
    }
}
