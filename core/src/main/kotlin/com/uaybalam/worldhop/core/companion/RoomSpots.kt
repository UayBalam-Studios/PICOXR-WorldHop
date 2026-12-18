package com.uaybalam.worldhop.core.companion

import com.uaybalam.worldhop.core.config.CompanionConfig
import com.uaybalam.worldhop.core.math.Vec3
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** A flat piece of UI beside the globe (the controls column, a tour card), as its corners in the room. */
data class Panel(val corners: List<Vec3>)

/**
 * A panel's outline seen from the head, round the line to the globe's center: points along its edges, each a clock
 * angle and how far off that line. A window always draws over the room, so Chupi keeps outside it as it does the globe.
 */
class PanelOutline(val points: List<Polar>) {
    /**
     * How far out the panel reaches near [clockDeg], for a body [bodyDeg] across: the farthest outline point the body,
     * at that clock, could touch; null when the panel is elsewhere.
     */
    fun edgeAt(clockDeg: Double, bodyDeg: Double): Double? {
        var edge: Double? = null
        for (p in points) {
            if (abs(wrapDeg(p.clockDeg - clockDeg)) <= RoomSpots.clockSpanDeg(p.offDeg, bodyDeg)) edge = max(edge ?: p.offDeg, p.offDeg)
        }
        return edge
    }
}

/**
 * What Chupi needs to know about the room, in the Stage's floor frame (meters; the origin on the floor under the
 * headset when the Stage opened, +y up, −z ahead): the user's head, the globe, the hover over its perch (in the perch
 * window, once that shows), the UI beside the globe, and whether windows hold the globe's right or left side.
 *
 * Chupi plans round the globe as the deepest level shows it (the human's feedback, 2026-11-23: a zoom mustn't send it
 * elsewhere), so [globeRadiusM] is that sphere's radius and [panels] the controls column wherever any level puts it.
 * [nowRadiusM] and [nowPanels] are the globe and the column as they are now: they decide only whether the perch window,
 * which you can move, is hidden behind them. [card] is the first-flight tour's card while one shows, where it is now:
 * Chupi keeps clear of it as it does the column, and waits a little further right.
 */
data class RoomGeometry(
    val head: Vec3,
    val globeCenter: Vec3,
    val globeRadiusM: Double,
    val perch: Vec3? = null,
    val rightBusy: Boolean = false,
    val leftBusy: Boolean = false,
    val panels: List<Panel> = emptyList(),
    val nowRadiusM: Double = globeRadiusM,
    val nowPanels: List<Panel> = panels,
    val card: Panel? = null,
) {
    val frame: ViewFrame by lazy { ViewFrame(head, globeCenter) }
    val outlines: List<PanelOutline> by lazy { (panels + listOfNotNull(card)).map { RoomSpots.outline(frame, it) } }
    val nowOutlines: List<PanelOutline> by lazy { (nowPanels + listOfNotNull(card)).map { RoomSpots.outline(frame, it) } }
}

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
 * [CompanionConfig.CLEAR_DEG] outside the globe's silhouette and the UI beside it (the controls column), at clock
 * angles clear of the dock (below), and right or left of the globe only while no window holds that side. Pure.
 */
object RoomSpots {
    /** The planned globe's angular radius from the head. */
    fun globeDeg(g: RoomGeometry): Double = sphereDeg(g, g.globeRadiusM)

    /** Chupi's body's angular radius at [distanceM]: a circle round its spread wings. */
    fun bodyDeg(distanceM: Double): Double = radiusDeg(BODY_RADIUS_M, distanceM)

    /**
     * How far from the line to the globe's center the UI reaches at [clockDeg], for a body [bodyDeg] wide: the
     * globe's silhouette, or a panel's outer edge where the body would reach into its clock span.
     */
    fun edgeDeg(g: RoomGeometry, clockDeg: Double, bodyDeg: Double): Double = edge(globeDeg(g), g.outlines, clockDeg, bodyDeg)

    /** The closest a spot at [distanceM] and [clockDeg] may sit to the line to the globe's center. */
    fun ringDeg(g: RoomGeometry, distanceM: Double, clockDeg: Double): Double {
        val body = bodyDeg(distanceM)
        return edgeDeg(g, clockDeg, body) + CompanionConfig.CLEAR_DEG + body
    }

    /** How far Chupi's body at [p] is from the globe's silhouette and the UI beside it, in degrees (below 0: over them). */
    fun clearanceDeg(p: Vec3, g: RoomGeometry): Double {
        val polar = g.frame.polar(p)
        val body = bodyDeg(polar.distanceM)
        return polar.offDeg - edgeDeg(g, polar.clockDeg, body) - body
    }

    fun homeClockDeg(g: RoomGeometry): Double =
        when {
            !g.rightBusy && g.card != null -> CompanionConfig.HOME_RIGHT_TOUR_CLOCK_DEG
            !g.rightBusy -> CompanionConfig.HOME_RIGHT_CLOCK_DEG
            !g.leftBusy -> CompanionConfig.HOME_LEFT_CLOCK_DEG
            else -> CompanionConfig.HOME_TOP_CLOCK_DEG
        }

    /** Near you: upper left, or upper right while a window holds the left, or above while windows hold both. */
    fun nearClockDeg(g: RoomGeometry): Double =
        when {
            !g.leftBusy -> CompanionConfig.NEAR_CLOCK_DEG
            !g.rightBusy -> 180.0 - CompanionConfig.NEAR_CLOCK_DEG
            else -> CompanionConfig.HOME_TOP_CLOCK_DEG
        }

    /**
     * Where Chupi comes from and goes to, out of view: up and out beyond home's side, so it never crosses the globe
     * to get home (it came from the upper left whatever the side, 2026-11-23).
     */
    fun awayClockDeg(g: RoomGeometry): Double =
        if (homeClockDeg(g) < 90.0) 180.0 - CompanionConfig.AWAY_CLOCK_DEG else CompanionConfig.AWAY_CLOCK_DEG

    /** The clock angles Chupi may use now. */
    fun arc(g: RoomGeometry): ClosedFloatingPointRange<Double> {
        val right = if (g.rightBusy) CompanionConfig.ARC_RIGHT_LIMIT_BUSY_DEG else CompanionConfig.ARC_RIGHT_LIMIT_FREE_DEG
        val left = if (g.leftBusy) CompanionConfig.ARC_LEFT_LIMIT_BUSY_DEG else CompanionConfig.ARC_LEFT_LIMIT_DEG
        return right..left
    }

    /** Where [kind] is now, or null for a perch that isn't there (no window yet) or that the globe or its UI hides. */
    fun place(kind: SpotKind, g: RoomGeometry): Place? =
        when (kind) {
            SpotKind.HOME -> hover(g, homeClockDeg(g), CompanionConfig.HOME_DISTANCE_M)
            SpotKind.POINT -> hover(g, pointClockDeg(g), CompanionConfig.HOME_DISTANCE_M)
            SpotKind.NEAR -> hover(g, nearClockDeg(g), CompanionConfig.NEAR_DISTANCE_M)
            SpotKind.AWAY -> {
                val d = CompanionConfig.AWAY_DISTANCE_M
                val clock = awayClockDeg(g)
                Place(g.frame.point(Polar(clock, ringDeg(g, d, clock) + CompanionConfig.AWAY_EXTRA_DEG, d)), false)
            }
            SpotKind.PERCH -> perch(g)
        }

    /** Pointing at the globe: from home, moved toward the top, so Chupi flies a little and looks down at the middle. */
    fun pointClockDeg(g: RoomGeometry): Double {
        val home = homeClockDeg(g)
        val shifted = home + if (home < 90.0) POINT_SHIFT_DEG else -POINT_SHIFT_DEG
        return shifted.coerceIn(arc(g))
    }

    /** The globe's front point as it is now: where a chosen airport lands, since the globe flies it to the middle. */
    fun globeFront(g: RoomGeometry): Vec3 = g.globeCenter + (g.head - g.globeCenter).normalized() * g.nowRadiusM

    /** The yaw (radians about +y) that turns the model's +z from [from] toward [to], or null when they share a spot. */
    fun yawToward(from: Vec3, to: Vec3): Double? {
        val dx = to.x - from.x
        val dz = to.z - from.z
        return if (sqrt(dx * dx + dz * dz) < 1e-6) null else atan2(dx, dz)
    }

    /** [panel]'s outline seen in [frame]: OUTLINE_STEPS points along each of its edges. */
    fun outline(frame: ViewFrame, panel: Panel): PanelOutline {
        val c = panel.corners
        val points = ArrayList<Polar>(c.size * OUTLINE_STEPS)
        for (i in c.indices) {
            val a = c[i]
            val b = c[(i + 1) % c.size]
            for (k in 0 until OUTLINE_STEPS) points += frame.polar(a + (b - a) * (k.toDouble() / OUTLINE_STEPS))
        }
        return PanelOutline(points)
    }

    /** How many clock degrees round the line to the globe's center an angle of [deg], plus the clear sky, spans at [offDeg]. */
    fun clockSpanDeg(offDeg: Double, deg: Double): Double {
        val s = sin(Math.toRadians(offDeg))
        if (s <= 1e-6) return 180.0
        val ratio = sin(Math.toRadians(deg + CompanionConfig.CLEAR_DEG)) / s
        return if (ratio >= 1.0) 180.0 else Math.toDegrees(asin(ratio))
    }

    private fun hover(g: RoomGeometry, clockDeg: Double, distanceM: Double): Place {
        val clock = clockDeg.coerceIn(arc(g))
        return Place(g.frame.point(Polar(clock, ringDeg(g, distanceM, clock), distanceM)), false)
    }

    /**
     * The hover over the perch window's branch, where Chupi hands over to its copy in that window, only while Chupi's
     * body there is wholly outside the globe and the column as they are now: either, nearer you, would draw over the
     * perch window, and Chupi with it.
     */
    private fun perch(g: RoomGeometry): Place? {
        val p = g.perch ?: return null
        val polar = g.frame.polar(p)
        val body = radiusDeg(PERCHED_RADIUS_M, polar.distanceM)
        val clear = polar.offDeg - edge(sphereDeg(g, g.nowRadiusM), g.nowOutlines, polar.clockDeg, body) - body
        return if (clear < 0.0) null else Place(p, true)
    }

    private fun sphereDeg(g: RoomGeometry, radiusM: Double): Double {
        val d = (g.globeCenter - g.head).length()
        return if (d <= radiusM) 90.0 else Math.toDegrees(asin(radiusM / d))
    }

    private fun edge(sphereDeg: Double, outlines: List<PanelOutline>, clockDeg: Double, bodyDeg: Double): Double {
        var edge = sphereDeg
        for (o in outlines) o.edgeAt(clockDeg, bodyDeg)?.let { edge = max(edge, it) }
        return edge
    }

    private fun radiusDeg(radiusM: Double, distanceM: Double): Double =
        Math.toDegrees(asin(min(1.0, radiusM / distanceM.coerceAtLeast(radiusM))))

    /** A circle round the spread wings (C2's model: 0.257 × 0.195 m at 0.25 m across). */
    val BODY_RADIUS_M = CompanionConfig.SPAN_M * 0.55

    /** A circle round the body as it lands, wings folding. */
    val PERCHED_RADIUS_M = CompanionConfig.SPAN_M * 0.3
    const val POINT_SHIFT_DEG = 15.0

    /** Points along each edge of a panel's outline. */
    const val OUTLINE_STEPS = 12
}

/** An angle in degrees, wrapped into (−180°, 180°]. */
internal fun wrapDeg(deg: Double): Double {
    val r = ((deg + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
    return if (r == -180.0) 180.0 else r
}
