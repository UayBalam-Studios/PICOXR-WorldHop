package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.config.CompanionConfig
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * What Chupi needs to know about the room, in the Stage's floor frame (meters; the origin on the floor under the
 * headset when the Stage opened, +y up, −z ahead): the user's head, the globe's sphere, the hover over its perch (in
 * the perch window, once that shows) and whether a window holds the globe's right side.
 */
data class RoomGeometry(
    val head: Vec3,
    val globeCenter: Vec3,
    val globeRadiusM: Double,
    val perch: Vec3? = null,
    val rightBusy: Boolean = false,
)

/** A direction seen from the head round the line to the globe's center: its clock angle (0° right, 90° above) and how far off that line. */
data class Polar(val clockDeg: Double, val offDeg: Double, val distanceM: Double)

/** Directions seen from the head, built round the line to the globe's center. */
class ViewFrame(val head: Vec3, globeCenter: Vec3) {
    val forward: Vec3 = (globeCenter - head).normalized()
    val right: Vec3 = (forward cross Vec3.UP).normalized().let { if (it.length() == 0.0) Vec3(1.0, 0.0, 0.0) else it }
    val up: Vec3 = right cross forward

    fun direction(clockDeg: Double, offDeg: Double): Vec3 {
        val c = Math.toRadians(clockDeg)
        val o = Math.toRadians(offDeg)
        return forward * cos(o) + (right * cos(c) + up * sin(c)) * sin(o)
    }

    fun point(polar: Polar): Vec3 = head + direction(polar.clockDeg, polar.offDeg) * polar.distanceM

    fun polar(p: Vec3): Polar {
        val v = p - head
        val d = v.length()
        if (d == 0.0) return Polar(0.0, 0.0, 0.0)
        val n = v * (1.0 / d)
        val along = (n dot forward).coerceIn(-1.0, 1.0)
        val off = Math.toDegrees(kotlin.math.acos(along))
        val clock = Math.toDegrees(atan2(n dot up, n dot right))
        return Polar(clock, off, d)
    }
}

/** Where Chupi can be. */
enum class SpotKind { HOME, POINT, NEAR, PERCH, AWAY }

/** A spot in the room: where Chupi's body is, and whether it sits there (wings folded). */
data class Place(val position: Vec3, val perched: Boolean)

/**
 * Chupi's spots round the globe (D50, C3). Windows draw over Stage content, so a spot keeps Chupi's whole body
 * [CompanionConfig.CLEAR_DEG] outside the globe's silhouette, at clock angles clear of the controls column (left) and
 * the dock (below), and right of the globe only while no window holds that side. Pure.
 */
object RoomSpots {
    /** The globe's angular radius from the head. */
    fun globeDeg(g: RoomGeometry): Double {
        val d = (g.globeCenter - g.head).length()
        return if (d <= g.globeRadiusM) 90.0 else Math.toDegrees(asin(g.globeRadiusM / d))
    }

    /** Chupi's body's angular radius at [distanceM]: a circle round its spread wings. */
    fun bodyDeg(distanceM: Double): Double = Math.toDegrees(asin(min(1.0, BODY_RADIUS_M / distanceM.coerceAtLeast(BODY_RADIUS_M))))

    /** The closest a spot at [distanceM] may sit to the line to the globe's center. */
    fun ringDeg(g: RoomGeometry, distanceM: Double): Double = globeDeg(g) + CompanionConfig.CLEAR_DEG + bodyDeg(distanceM)

    /** How far Chupi's body at [p] is from the globe's silhouette, in degrees (below 0: overlapping it). */
    fun clearanceDeg(p: Vec3, g: RoomGeometry): Double {
        val polar = ViewFrame(g.head, g.globeCenter).polar(p)
        return polar.offDeg - globeDeg(g) - bodyDeg(polar.distanceM)
    }

    fun homeClockDeg(g: RoomGeometry): Double =
        if (g.rightBusy) CompanionConfig.HOME_LEFT_CLOCK_DEG else CompanionConfig.HOME_RIGHT_CLOCK_DEG

    /** The clock angles Chupi may use now. */
    fun arc(g: RoomGeometry): ClosedFloatingPointRange<Double> =
        (if (g.rightBusy) CompanionConfig.ARC_RIGHT_LIMIT_BUSY_DEG else CompanionConfig.ARC_RIGHT_LIMIT_FREE_DEG)..CompanionConfig.ARC_LEFT_LIMIT_DEG

    /** Where [kind] is now, or null for a perch that isn't there (no window yet) or that the globe hides. */
    fun place(kind: SpotKind, g: RoomGeometry): Place? {
        val frame = ViewFrame(g.head, g.globeCenter)
        return when (kind) {
            SpotKind.HOME -> hover(frame, g, homeClockDeg(g), CompanionConfig.HOME_DISTANCE_M)
            SpotKind.POINT -> hover(frame, g, pointClockDeg(g), CompanionConfig.HOME_DISTANCE_M)
            SpotKind.NEAR -> hover(frame, g, CompanionConfig.NEAR_CLOCK_DEG, CompanionConfig.NEAR_DISTANCE_M)
            SpotKind.AWAY -> {
                val d = CompanionConfig.AWAY_DISTANCE_M
                Place(frame.point(Polar(CompanionConfig.AWAY_CLOCK_DEG, ringDeg(g, d) + CompanionConfig.AWAY_EXTRA_DEG, d)), false)
            }
            SpotKind.PERCH -> perch(g)
        }
    }

    /** Pointing at the globe: from home, moved toward the top, so Chupi flies a little and looks down at the middle. */
    fun pointClockDeg(g: RoomGeometry): Double {
        val home = homeClockDeg(g)
        val shifted = home + if (home < 90.0) POINT_SHIFT_DEG else -POINT_SHIFT_DEG
        return shifted.coerceIn(arc(g))
    }

    /** The globe's front point: where a chosen airport lands, since the globe flies it to the middle. */
    fun globeFront(g: RoomGeometry): Vec3 = g.globeCenter + (g.head - g.globeCenter).normalized() * g.globeRadiusM

    /** The yaw (radians about +y) that turns the model's +z from [from] toward [to], or null when they share a spot. */
    fun yawToward(from: Vec3, to: Vec3): Double? {
        val dx = to.x - from.x
        val dz = to.z - from.z
        return if (sqrt(dx * dx + dz * dz) < 1e-6) null else atan2(dx, dz)
    }

    private fun hover(frame: ViewFrame, g: RoomGeometry, clockDeg: Double, distanceM: Double) =
        Place(frame.point(Polar(clockDeg.coerceIn(arc(g)), ringDeg(g, distanceM), distanceM)), false)

    /**
     * The hover over the perch window's branch, where Chupi hands over to its copy in that window, only while Chupi's
     * body there is wholly outside the globe's silhouette: a globe grown nearer (a closer level) would draw over the
     * perch window, and Chupi with it.
     */
    private fun perch(g: RoomGeometry): Place? {
        val p = g.perch ?: return null
        val polar = ViewFrame(g.head, g.globeCenter).polar(p)
        val clear = polar.offDeg - globeDeg(g) - Math.toDegrees(asin(min(1.0, PERCHED_RADIUS_M / polar.distanceM.coerceAtLeast(PERCHED_RADIUS_M))))
        return if (clear < 0.0) null else Place(p, true)
    }

    /** A circle round the spread wings (C2's model: 0.257 × 0.195 m at 0.25 m across). */
    val BODY_RADIUS_M = CompanionConfig.SPAN_M * 0.55

    /** A circle round the body as it lands, wings folding. */
    val PERCHED_RADIUS_M = CompanionConfig.SPAN_M * 0.3
    const val POINT_SHIFT_DEG = 24.0
}
