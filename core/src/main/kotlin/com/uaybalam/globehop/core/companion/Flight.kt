package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.config.CompanionConfig
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

/** Where a flight has Chupi now, the way it's heading (yaw about +y, null when still) and whether it has landed. */
data class FlightPoint(val position: Vec3, val headingYaw: Double?, val done: Boolean)

/**
 * A dart or glide from [from] to [to] (D50, C3), planned round the head: the clock angle, the angle off the line to
 * the globe and the distance each ease from one end to the other, bowing [CompanionConfig.FLIGHT_BOW_DEG] outward
 * mid-flight. In between, no point comes closer to the globe's silhouette than Chupi's spots do, so a flight never
 * crosses a window; the ends stay exact, a perch's tuck included. Pure.
 */
class Flight(
    val from: Vec3,
    val to: Vec3,
    private val geometry: RoomGeometry,
    val startMs: Long,
) {
    private val frame = ViewFrame(geometry.head, geometry.globeCenter)
    private val a = frame.polar(from)
    private val b = frame.polar(to)

    /** The end's clock angle, unwrapped so the flight goes over the globe, never under it past the dock. */
    private val bClock = overTheTop(a.clockDeg, b.clockDeg)

    /** The straight-line length, which sets the duration. */
    val lengthM: Double = (to - from).length()

    val durationMs: Long =
        if (lengthM < STILL_M) 0L
        else (lengthM / CompanionConfig.DART_SPEED_MPS * 1000.0).roundToLong()
            .coerceIn(CompanionConfig.MIN_FLIGHT_MS, CompanionConfig.MAX_FLIGHT_MS)

    /** A short hop keeps the hover clip; a longer one leans into the dart. */
    val dart: Boolean = lengthM > CompanionConfig.GLIDE_MAX_M

    fun at(nowMs: Long): FlightPoint {
        if (durationMs == 0L) return FlightPoint(to, null, true)
        val u = ((nowMs - startMs).toDouble() / durationMs).coerceIn(0.0, 1.0)
        val p = position(ease(u))
        val heading = RoomSpots.yawToward(position(ease((u - HEADING_DU).coerceAtLeast(0.0))), position(ease((u + HEADING_DU).coerceAtMost(1.0))))
        return FlightPoint(p, heading, u >= 1.0)
    }

    /** The path at eased progress [s] in 0..1. */
    fun position(s: Double): Vec3 {
        if (s <= 0.0) return from
        if (s >= 1.0) return to
        val clock = a.clockDeg + (bClock - a.clockDeg) * s
        val dist = a.distanceM + (b.distanceM - a.distanceM) * s
        val mid = sin(PI * s)
        var off = a.offDeg + (b.offDeg - a.offDeg) * s + CompanionConfig.FLIGHT_BOW_DEG * mid
        val need = RoomSpots.ringDeg(geometry, dist) - off
        if (need > 0.0) off += need * min(1.0, mid * PUSH_GAIN)
        return frame.point(Polar(clock, off, dist))
    }

    companion object {
        /** Closer than this, there's nothing to fly. */
        const val STILL_M = 0.01

        /** How far either side of now the heading looks along the path. */
        const val HEADING_DU = 0.02

        /** How fast the push off the silhouette comes in from either end (a full push by a third of the way). */
        const val PUSH_GAIN = 2.0

        /** The dock's clock angle: under the globe, where no flight passes. */
        const val DOCK_CLOCK_DEG = -90.0

        /**
         * [to] or a turn more or less, whichever the sweep from [from] reaches without passing the dock (the shortest
         * of those): the perch window sits left of the globe at a clock near ±180°, and a flight there from the right
         * goes over the top. Clock angles are in degrees (0° right, 90° above).
         */
        fun overTheTop(from: Double, to: Double): Double {
            val turns = listOf(to, to + 360.0, to - 360.0)
            val clear = turns.filter { c -> (-2..2).none { k -> (DOCK_CLOCK_DEG + 360.0 * k) in minOf(from, c)..maxOf(from, c) } }
            return clear.ifEmpty { turns }.minBy { abs(it - from) }
        }

        /** Ease in and out: slow off the spot, fast between, slow onto the next. */
        fun ease(u: Double): Double = u * u * (3.0 - 2.0 * u)
    }
}

/** The hover's slow bob and sway, from the uptime in ms; zero at t = 0. Pure. */
object HoverMotion {
    fun offset(tMs: Long): Vec3 {
        val t = tMs / 1000.0
        val y = CompanionConfig.BOB_M * sin(2 * PI * CompanionConfig.BOB_HZ * t) +
            CompanionConfig.BOB2_M * sin(2 * PI * CompanionConfig.BOB2_HZ * t)
        val x = CompanionConfig.SWAY_M * sin(2 * PI * CompanionConfig.SWAY_HZ * t)
        return Vec3(x, y, 0.0)
    }
}

/**
 * How far Chupi tips its nose down to look at a target (the user's eyes, the globe's front): the angle below the
 * horizontal from [from] to [to], a [share] of it (a bird turns its head more than its body), within the limits. Up is
 * negative. Pure.
 */
object Facing {
    fun noseDown(from: Vec3, to: Vec3, share: Double): Double {
        val d = to - from
        val horizontal = sqrt(d.x * d.x + d.z * d.z)
        if (horizontal < 1e-6 && abs(d.y) < 1e-6) return 0.0
        val below = -atan2(d.y, horizontal) * share
        return below.coerceIn(-Math.toRadians(CompanionConfig.FACE_UP_MAX_DEG), Math.toRadians(CompanionConfig.FACE_DOWN_MAX_DEG))
    }
}

/** Turning toward a yaw at a limited speed, the short way round. Pure. */
object Turn {
    /** The result stays within ±π, so a long run of turns one way never grows the angle. */
    fun toward(current: Double, target: Double, dtS: Double, degPerS: Double = CompanionConfig.TURN_DEG_PER_S): Double {
        val d = wrap(target - current)
        val max = Math.toRadians(degPerS) * dtS
        return wrap(current + d.coerceIn(-max, max))
    }

    /** Moves [current] toward [target] (radians, no wrapping) at most [degPerS] a second. */
    fun approach(current: Double, target: Double, dtS: Double, degPerS: Double = CompanionConfig.PITCH_DEG_PER_S): Double {
        val max = Math.toRadians(degPerS) * dtS
        return current + (target - current).coerceIn(-max, max)
    }

    private fun wrap(a: Double): Double {
        val r = (a + PI) % (2 * PI)
        return (if (r < 0) r + 2 * PI else r) - PI
    }
}
