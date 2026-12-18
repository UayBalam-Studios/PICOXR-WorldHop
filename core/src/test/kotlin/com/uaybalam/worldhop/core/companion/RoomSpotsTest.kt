package com.uaybalam.worldhop.core.companion

import com.uaybalam.worldhop.core.config.CompanionConfig
import com.uaybalam.worldhop.core.config.GlobeLayoutConfig
import com.uaybalam.worldhop.core.globe.TourLayout
import com.uaybalam.worldhop.core.globe.ZoomGeometry
import com.uaybalam.worldhop.core.math.Vec3
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.atan2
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
    fun itComesInFromItsHomesSideNeverAcrossTheGlobe() {
        val frame = ViewFrame(head, globe)
        for (g in listOf(free, busy)) {
            val home = frame.polar(RoomSpots.place(SpotKind.HOME, g)!!.position).clockDeg
            val away = frame.polar(RoomSpots.place(SpotKind.AWAY, g)!!.position).clockDeg
            assertTrue("home at $home°, away at $away°", (home < 90.0) == (away < 90.0))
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
        // At Close-up the globe grows to 0.933 m: a window moved next to the 1.42 m globe is behind its silhouette now.
        assertNull(RoomSpots.place(SpotKind.PERCH, free.copy(nowRadiusM = 0.933, perch = perchHover)))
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

    /** The room as the app plans it: the deepest level's sphere and the column at every level, the volume unturned (its meters are the room's). */
    private val plan = CompanionPlan()
    private fun inRoom(p: Vec3) = globe + p
    private val planned =
        RoomGeometry(head, globe, plan.radiusM(), panels = plan.columns().map { c -> Panel(c.map { inRoom(it) }) })

    @Test
    fun spotsAndFlightsKeepClearOfTheControlsColumnAtEveryLevel() {
        for (g in listOf(planned, planned.copy(rightBusy = true), planned.copy(leftBusy = true), planned.copy(rightBusy = true, leftBusy = true))) {
            val spots = listOf(SpotKind.HOME, SpotKind.POINT, SpotKind.NEAR, SpotKind.AWAY).map { RoomSpots.place(it, g)!!.position }
            for (p in spots) {
                for ((level, corners) in plan.columns().withIndex()) {
                    val outline = RoomSpots.outline(g.frame, Panel(corners.map { inRoom(it) }))
                    val polar = g.frame.polar(p)
                    val body = RoomSpots.bodyDeg(polar.distanceM)
                    val edge = outline.edgeAt(polar.clockDeg, body)
                    assertTrue("level $level: a spot at ${polar.offDeg}° overlaps the column out to $edge°", edge == null || polar.offDeg - body >= edge)
                }
                assertTrue(RoomSpots.clearanceDeg(p, g) >= CompanionConfig.CLEAR_DEG - 1e-6)
            }
            for (a in spots) for (b in spots) {
                val f = Flight(a, b, g, 0L)
                for (i in 0..100) assertTrue("a flight clears by ${RoomSpots.clearanceDeg(f.position(i / 100.0), g)}°", RoomSpots.clearanceDeg(f.position(i / 100.0), g) >= CompanionConfig.CLEAR_DEG - 0.5)
            }
        }
    }

    @Test
    fun aSpotDoesntDependOnTheLevelShown() {
        // The planned geometry doesn't change with the level: only the globe as it is now does, which spots ignore.
        for (now in listOf(0.568, 0.67, 0.79, 0.933)) {
            assertEquals(RoomSpots.place(SpotKind.HOME, planned)!!.position, RoomSpots.place(SpotKind.HOME, planned.copy(nowRadiusM = now))!!.position)
        }
    }

    /** Degrees right of straight ahead and up from the head's level, as you see [p]. */
    private fun seen(p: Vec3): Pair<Double, Double> {
        val v = p - head
        val right = Math.toDegrees(atan2(v.x, -v.z))
        val up = Math.toDegrees(atan2(v.y, kotlin.math.sqrt(v.x * v.x + v.z * v.z)))
        return right to up
    }

    @Test
    fun withATourCardShowingItWaitsBesideTheCardNotOverIt() {
        // The welcome at the Globe level: 0.50 × 0.41 m as the headset measured it, right of the globe at its middle.
        val welcome = CardFootprint(TourLayout().beside(0, 0.50), 0.50, 0.41)
        val card = Panel(plan.card(welcome).map { inRoom(it) })
        val g = planned.copy(card = card)
        val (rightBefore, _) = seen(RoomSpots.place(SpotKind.HOME, planned)!!.position)
        val home = RoomSpots.place(SpotKind.HOME, g)!!.position
        val (right, up) = seen(home)
        // A bit further right, and still within PICO's ±42° for content you look at.
        assertTrue("home at $right° right, was $rightBefore°", right > rightBefore + 3.0 && right < 42.0)
        assertTrue("home at $up° up", up > -5.0)
        val spots = listOf(SpotKind.HOME, SpotKind.POINT, SpotKind.NEAR, SpotKind.AWAY).map { RoomSpots.place(it, g)!!.position }
        for (p in spots) {
            val polar = g.frame.polar(p)
            val body = RoomSpots.bodyDeg(polar.distanceM)
            val edge = RoomSpots.outline(g.frame, card).edgeAt(polar.clockDeg, body)
            assertTrue("a spot at ${polar.offDeg}° overlaps the card out to $edge°", edge == null || polar.offDeg - body >= edge + CompanionConfig.CLEAR_DEG - 1e-6)
        }
        for (a in spots) for (b in spots) {
            val f = Flight(a, b, g, 0L)
            for (i in 0..100) assertTrue(RoomSpots.clearanceDeg(f.position(i / 100.0), g) >= CompanionConfig.CLEAR_DEG - 0.5)
        }
        // With a window on the right, the card doesn't matter: Chupi waits upper left as before.
        assertEquals(RoomSpots.place(SpotKind.HOME, planned.copy(rightBusy = true))!!.position, RoomSpots.place(SpotKind.HOME, g.copy(rightBusy = true))!!.position)
    }

    @Test
    fun aCardsCornersFollowItsAnchor() {
        val beside = TourLayout().beside(0, 0.50)
        val c = plan.card(CardFootprint(beside, 0.50, 0.40))
        assertEquals(beside.point.x, c.minOf { it.x }, 1e-9)
        assertEquals(beside.point.x + 0.50, c.maxOf { it.x }, 1e-9)
        assertEquals(0.20, c.maxOf { it.y }, 1e-9)
        assertEquals(-0.20, c.minOf { it.y }, 1e-9)
    }

    @Test
    fun withWindowsOnBothSidesItWaitsAboveTheGlobe() {
        val frame = ViewFrame(head, globe)
        assertTrue(frame.polar(RoomSpots.place(SpotKind.HOME, planned.copy(leftBusy = true))!!.position).clockDeg < 90.0)
        val both = planned.copy(rightBusy = true, leftBusy = true)
        assertEquals(90.0, frame.polar(RoomSpots.place(SpotKind.HOME, both)!!.position).clockDeg, 1e-6)
        assertTrue(frame.polar(RoomSpots.place(SpotKind.NEAR, planned.copy(leftBusy = true))!!.position).clockDeg < 90.0)
    }

    @Test
    fun thePerchWindowOpensClearOfTheDeepestLevel() {
        // Seen from where PICO opens windows (1.75 m in front of the globe's center), at the globe's depth, Chupi on the
        // twig clears the Close-up globe and its column.
        val view = Vec3(globe.x, globe.y, globe.z + GlobeLayoutConfig.VIEW_DISTANCE_M)
        val closeUp = RoomGeometry(view, globe, plan.radiusM(), nowPanels = listOf(Panel(plan.column(plan.level).map { inRoom(it) })))
        val hover = inRoom(Vec3(-plan.perchCenterXM(), 0.0, 0.0))
        assertNotNull(RoomSpots.place(SpotKind.PERCH, closeUp.copy(perch = hover)))
        // Halfway there it would be behind the column.
        assertNull(RoomSpots.place(SpotKind.PERCH, closeUp.copy(perch = inRoom(Vec3(-plan.perchCenterXM() * 0.55, 0.0, 0.0)))))
        // Beside the Globe level's 1.42 m volume the perch is planned for the Globe level (2026-11-26: planned for
        // Close-up, Chupi on it looked far from the globe), about 8° nearer the globe's center.
        assertEquals(0, plan.levelFor(1.42))
        assertEquals(plan.level, plan.levelFor(2.15))
        assertEquals(plan.perchCenterXM(0) - 0.71 - CompanionConfig.PERCH_VOLUME_W_M / 2.0, plan.perchGapM(1.42), 1e-9)
        val distance = GlobeLayoutConfig.VIEW_DISTANCE_M
        assertEquals(31.8, Math.toDegrees(atan(plan.perchCenterXM(0) / distance)), 0.2)
        assertEquals(39.8, Math.toDegrees(atan(plan.perchCenterXM() / distance)), 0.2)
    }

    @Test
    fun atEachLevelThePerchClearsThatLevelsGlobeAndColumn() {
        val view = Vec3(globe.x, globe.y, globe.z + GlobeLayoutConfig.VIEW_DISTANCE_M)
        for (level in 0..plan.level) {
            val g = RoomGeometry(view, globe, ZoomGeometry().radiusM(level), nowPanels = listOf(Panel(plan.column(level).map { inRoom(it) })))
            assertNotNull("L$level", RoomSpots.place(SpotKind.PERCH, g.copy(perch = inRoom(Vec3(-plan.perchCenterXM(level), 0.0, 0.0)))))
        }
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
