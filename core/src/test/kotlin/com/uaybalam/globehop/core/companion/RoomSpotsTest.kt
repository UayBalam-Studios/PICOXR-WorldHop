package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.config.CompanionConfig
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** D50 C3: Chupi's spots and flights stay clear of the globe's silhouette, which draws over it. */
class RoomSpotsTest {
    /** C0's room: the head at the origin, 1.55 m up; the globe 2.03 m ahead and 0.37 m lower; the Globe level's 0.568 m sphere. */
    private val head = Vec3(0.0, 1.55, 0.0)
    private val globe = Vec3(0.02, 1.18, -2.03)
    private val free = RoomGeometry(head, globe, 0.568)
    private val busy = free.copy(rightBusy = true)

    @Test
    fun viewFrameRoundTripsPolarCoordinates() {
        val frame = ViewFrame(head, globe)
        for (clock in listOf(-20.0, 0.0, 45.0, 90.0, 138.0)) {
            val p = frame.point(Polar(clock, 25.0, 1.3))
            val back = frame.polar(p)
            assertEquals(clock, back.clockDeg, 1e-6)
            assertEquals(25.0, back.offDeg, 1e-6)
            assertEquals(1.3, back.distanceM, 1e-9)
        }
    }

    @Test
    fun aboveIsUpAndRightIsRight() {
        val frame = ViewFrame(head, globe)
        assertTrue(frame.point(Polar(90.0, 20.0, 1.0)).y > frame.point(Polar(-90.0, 20.0, 1.0)).y)
        assertTrue(frame.point(Polar(0.0, 20.0, 1.0)).x > frame.point(Polar(180.0, 20.0, 1.0)).x)
    }

    @Test
    fun everyHoverSpotClearsTheGlobe() {
        for (g in listOf(free, busy, free.copy(globeRadiusM = 0.933))) {
            for (kind in listOf(SpotKind.HOME, SpotKind.POINT, SpotKind.NEAR, SpotKind.AWAY)) {
                val place = RoomSpots.place(kind, g)!!
                val clear = RoomSpots.clearanceDeg(place.position, g)
                assertTrue("$kind clears by $clear°", clear >= CompanionConfig.CLEAR_DEG - 1e-6)
            }
        }
    }

    @Test
    fun homeIsRightOfTheGlobeUnlessAWindowHoldsThatSide() {
        assertTrue(RoomSpots.place(SpotKind.HOME, free)!!.position.x > globe.x)
        assertTrue(RoomSpots.place(SpotKind.HOME, busy)!!.position.x < globe.x)
        assertTrue(RoomSpots.place(SpotKind.HOME, busy)!!.position.y > globe.y)
    }

    @Test
    fun spotsStayInsideTheArc() {
        val frame = ViewFrame(head, globe)
        for (g in listOf(free, busy)) {
            for (kind in listOf(SpotKind.HOME, SpotKind.POINT, SpotKind.NEAR)) {
                val clock = frame.polar(RoomSpots.place(kind, g)!!.position).clockDeg
                assertTrue("$kind at $clock°", clock in RoomSpots.arc(g))
            }
        }
    }

    /** The perch window's hover by the 1.42 m globe's left, as PICO places a window left of it (Placement.left). */
    private val perchHover = Vec3(globe.x - 0.95, globe.y + 0.08, globe.z)

    @Test
    fun aPerchNeedsItsWindowClearOfTheGlobe() {
        assertNull(RoomSpots.place(SpotKind.PERCH, free))
        val perch = RoomSpots.place(SpotKind.PERCH, free.copy(perch = perchHover))
        assertNotNull(perch)
        assertTrue(perch!!.perched)
        assertEquals(0.0, (perch.position - perchHover).length(), 1e-12)
        // At Close-up the globe grows to 0.933 m: the window beside the 1.42 m globe is behind its silhouette now.
        assertNull(RoomSpots.place(SpotKind.PERCH, free.copy(globeRadiusM = 0.933, perch = perchHover)))
        // In front of the globe's middle it isn't a perch either: the globe would draw over Chupi.
        assertNull(RoomSpots.place(SpotKind.PERCH, free.copy(perch = Vec3(globe.x, globe.y, globe.z + 0.67))))
    }

    @Test
    fun flightsToAndFromThePerchGoOverTheGlobeNotUnderIt() {
        val frame = ViewFrame(head, globe)
        // Left of the globe a little low, at a clock just past -180°: still over the top, never past the dock below.
        for (hover in listOf(perchHover, perchHover + Vec3(0.0, -0.12, 0.0))) {
            val g = free.copy(perch = hover)
            val home = RoomSpots.place(SpotKind.HOME, g)!!.position
            for ((from, to) in listOf(home to hover, hover to home, RoomSpots.place(SpotKind.NEAR, g)!!.position to hover)) {
                val flight = Flight(from, to, g, startMs = 0L)
                for (i in 0..100) {
                    val clock = frame.polar(flight.position(i / 100.0)).clockDeg
                    assertTrue("at $i%: clock $clock° passes under the globe", clock !in -150.0..-30.0)
                }
                assertEquals(0.0, (flight.at(flight.durationMs).position - to).length(), 1e-9)
            }
        }
        assertEquals(182.0, Flight.overTheTop(12.0, -178.0), 1e-9)
        assertEquals(-348.0, Flight.overTheTop(-178.0, 12.0), 1e-9)
        assertEquals(40.0, Flight.overTheTop(120.0, 40.0), 1e-9)
    }

    @Test
    fun yawTurnsTheModelsFrontTowardTheTarget() {
        assertEquals(0.0, RoomSpots.yawToward(Vec3.ZERO, Vec3(0.0, 0.0, 1.0))!!, 1e-9)
        assertEquals(Math.PI / 2, RoomSpots.yawToward(Vec3.ZERO, Vec3(1.0, 0.0, 0.0))!!, 1e-9)
        assertEquals(Math.PI, abs(RoomSpots.yawToward(Vec3.ZERO, Vec3(0.0, 0.0, -1.0))!!), 1e-9)
        assertNull(RoomSpots.yawToward(Vec3.ZERO, Vec3(0.0, 1.0, 0.0)))
    }

    @Test
    fun flightsNeverCrossTheSilhouetteAndLandExactly() {
        val pairs = listOf(
            SpotKind.AWAY to SpotKind.HOME, SpotKind.HOME to SpotKind.NEAR, SpotKind.NEAR to SpotKind.HOME,
            SpotKind.HOME to SpotKind.POINT, SpotKind.HOME to SpotKind.AWAY,
        )
        for (g in listOf(free, busy)) {
            for ((a, b) in pairs) {
                val from = RoomSpots.place(a, g)!!.position
                val to = RoomSpots.place(b, g)!!.position
                val flight = Flight(from, to, g, startMs = 1_000L)
                for (i in 0..100) {
                    val p = flight.position(i / 100.0)
                    assertTrue("$a→$b at ${i}%", p.x.isFinite() && p.y.isFinite() && p.z.isFinite())
                    assertTrue("$a→$b at $i% clears by ${RoomSpots.clearanceDeg(p, g)}°", RoomSpots.clearanceDeg(p, g) >= CompanionConfig.CLEAR_DEG - 0.5)
                }
                val end = flight.at(1_000L + flight.durationMs)
                assertTrue(end.done)
                assertEquals(0.0, (end.position - to).length(), 1e-9)
                assertEquals(0.0, (flight.at(1_000L).position - from).length(), 1e-9)
            }
        }
    }

    @Test
    fun aFlightTakesItsLengthAtDartSpeedWithinBounds() {
        val home = RoomSpots.place(SpotKind.HOME, free)!!.position
        assertEquals(0L, Flight(home, home, free, 0L).durationMs)
        assertTrue(Flight(home, home, free, 0L).at(0L).done)
        val away = RoomSpots.place(SpotKind.AWAY, free)!!.position
        val long = Flight(away, home, free, 0L)
        assertTrue(long.dart)
        assertTrue(long.durationMs in CompanionConfig.MIN_FLIGHT_MS..CompanionConfig.MAX_FLIGHT_MS)
        assertTrue(!Flight(home, home + Vec3(0.1, 0.0, 0.0), free, 0L).dart)
    }

    @Test
    fun theHoverBobIsSmallAndStartsAtRest() {
        assertEquals(0.0, HoverMotion.offset(0L).length(), 1e-12)
        for (t in 0L..10_000L step 37L) assertTrue(HoverMotion.offset(t).length() < 0.03)
    }

    @Test
    fun turningTakesTheShortWayAtLimitedSpeed() {
        val step = Turn.toward(Math.toRadians(170.0), Math.toRadians(-170.0), 1.0 / 60)
        assertTrue("turned past 180° the short way", step > Math.toRadians(170.0))
        assertEquals(Math.toRadians(170.0) + Math.toRadians(CompanionConfig.TURN_DEG_PER_S) / 60, step, 1e-9)
        assertEquals(0.5, Turn.toward(0.4, 0.5, 1.0), 1e-12)
    }
}
