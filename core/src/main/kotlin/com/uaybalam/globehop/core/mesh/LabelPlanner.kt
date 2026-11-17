package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LabelConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.RouteConfig
import com.uaybalam.globehop.core.globe.VisibleSet
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** What a label marks. ROUTE arrives in Phase 5, RING (the landmark preview's airport, D43) in V2 round 2. */
enum class LabelKind { FROM, TO, ROUTE, IATA, RING }

/**
 * One label to place. [widthEm] is the text's measured width in ems at the atlas text size (LabelAtlas measures it),
 * so planning and rendering agree on the quad's size (FR-14). [key] names its atlas cell. [tier] orders IATA labels;
 * the others leave it 0.
 */
data class LabelRequest(val key: String, val kind: LabelKind, val widthEm: Double, val at: LatLon, val tier: Int = 0)

/**
 * A placed label: a [widthM] × [heightM] quad centered at [center], with [right] along local east and [up] along
 * local north: in the globe frame at L0, in view coordinates at a cap.
 */
data class PlacedLabel(
    val request: LabelRequest,
    val center: Vec3,
    val right: Vec3,
    val up: Vec3,
    val widthM: Double,
    val heightM: Double,
)

/**
 * The route's label (FR-17): its request (kind ROUTE, at the arc's midpoint), the arc's height there, and the trip's
 * fare as a second label ("from $142", D27) across the arc from it.
 */
data class RouteLabel(val request: LabelRequest, val apexM: Double, val price: LabelRequest? = null)

/** A cap's labels, and how many IATA labels didn't fit (`labels_planned … dropped`). */
data class LabelPlan(val labels: List<PlacedLabel>, val dropped: Int) {
    val iataCount: Int get() = labels.count { it.request.kind == LabelKind.IATA }
}

/** Label placement (FR-14, pure): the From/To and ring labels at every level, and the IATA labels at the caps. */
object LabelPlanner {
    fun quadHeight(geometry: GlobeGeometry, labelScale: Double): Double =
        LabelConfig.QUAD_HEIGHT_EM * LabelConfig.LABEL_TEXT_M * labelScale * geometry.scale

    fun quadWidth(widthEm: Double, geometry: GlobeGeometry, labelScale: Double): Double =
        (widthEm + LabelConfig.QUAD_PAD_EM) * LabelConfig.LABEL_TEXT_M * labelScale * geometry.scale

    /**
     * The From and To labels at L0, which are never dropped. Each lies in the tangent plane at the pin head's top
     * (surface + PIN_STEM_H_M + 2 × PIN_HEAD_R_M), centered on its pin and shifted north by half its height +
     * PIN_LABEL_NORTH_M. A To label within LABEL_GAP_M of the From label moves up by one label height +
     * LABEL_GAP_M, at most MAX_TO_MOVES times, and then stays. The [route] label comes after them, also never
     * dropped: in the tangent plane at the arc's midpoint, LABEL_LIFT_M above the tube's top, shifted north by half
     * its height + LABEL_GAP_M so it sits beside the arc. The fare's label (D27), if any, mirrors it south of the arc,
     * so the pair is no taller than the route label alone (stacked above, it left the PANEL volume, BoundsTest).
     * The [ring]'s chip (D43) comes last, also never dropped: north of the ring (see [ringLabel]), moved up like the
     * To label until it clears the labels before it.
     */
    fun planL0(
        from: LabelRequest?,
        to: LabelRequest?,
        geometry: GlobeGeometry = GlobeGeometry(),
        labelScale: Double = 1.0,
        route: RouteLabel? = null,
        ring: LabelRequest? = null,
    ): List<PlacedLabel> {
        val frame = Frame(Quat.IDENTITY, Vec3.ZERO, geometry.r0M, viewFrame = false)
        val pins = pinLabels(from, to, frame, geometry, labelScale)
        val placed = if (route == null) pins else pins + routeLabels(route, frame, geometry, labelScale)
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        return if (ring == null) placed else placed + movedClear(ringLabel(ring, 0, frame, geometry, labelScale), placed, gap)
    }

    private fun routeLabels(route: RouteLabel, frame: Frame, geometry: GlobeGeometry, labelScale: Double): List<PlacedLabel> {
        val height = quadHeight(geometry, labelScale)
        val u = frame.direction(route.request.at)
        val (right, up) = frame.basis(route.request.at, u)
        val radius = frame.radius + route.apexM + (RouteConfig.ARC_TUBE_R_M + LabelConfig.LABEL_LIFT_M) * geometry.scale
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        val base = frame.center + u * radius
        fun placed(request: LabelRequest, north: Double) =
            PlacedLabel(request, base + up * north, right, up, quadWidth(request.widthEm, geometry, labelScale), height)
        val north = height / 2 + gap
        val label = placed(route.request, north)
        val price = route.price ?: return listOf(label)
        return listOf(label, placed(price, -north))
    }

    /**
     * The labels of cap [level] centered on [focus], in view coordinates relative to the content center. From and To
     * come first, placed as at L0 on the cap's sphere and never dropped; one that would cross the label box
     * (|x|, |y| ≤ the detail patch's half width + LABEL_BOX_MARGIN_M) is shifted back inside it. Then the IATA labels, by tier,
     * then by angle from the focus: each sits LABEL_OFFSET_M right of its dot, LABEL_LIFT_M above the surface. One is
     * kept when its rectangle in the view's x/y plane keeps LABEL_GAP_M from every kept label and pin head, stays
     * inside the label box, and fewer than MAX_LABELS IATA labels are kept; otherwise it's dropped. The [ring]'s chip
     * (D43) follows From and To, never dropped: placed as at L0, moved clear of them, then shifted inside the box; the
     * IATA labels keep clear of it and of the white ring (the halo may lie under them). The caller leaves the ring's
     * airport out of [iata]: its chip names it.
     */
    fun planCap(
        level: Int,
        focus: LatLon,
        from: LabelRequest?,
        to: LabelRequest?,
        iata: List<LabelRequest>,
        geometry: GlobeGeometry = GlobeGeometry(),
        labelScale: Double = 1.0,
        ring: LabelRequest? = null,
    ): LabelPlan {
        val orientation = GlobeMath.orientation(focus)
        val frame = Frame(orientation, Vec3.ZERO, LevelSpecs[level].surfaceRadiusM(geometry), viewFrame = true)
        val limit = LevelSpecs[level].patchHalfWidthM(geometry) + LabelConfig.LABEL_BOX_MARGIN_M * geometry.scale
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        val kept = pinLabels(from, to, frame, geometry, labelScale).map { keepInside(it, limit) }.toMutableList()
        ring?.let { kept += keepInside(movedClear(ringLabel(it, level, frame, geometry, labelScale), kept, gap), limit) }
        val obstacles = kept.map(::rect).toMutableList()
        obstacles += listOfNotNull(from, to).map { pinHead(it, frame, geometry) }
        ring?.let { obstacles += ringRect(it, level, frame, geometry) }

        val height = quadHeight(geometry, labelScale)
        val lift = frame.radius + LabelConfig.LABEL_LIFT_M * geometry.scale
        val offset = LabelConfig.LABEL_OFFSET_M * geometry.scale
        val ordered = iata.map { it to frame.direction(it.at) }.sortedWith(compareBy({ it.first.tier }, { -it.second.z }))
        var count = 0
        var dropped = 0
        for ((request, u) in ordered) {
            if (count >= LabelConfig.MAX_LABELS) {
                dropped++
                continue
            }
            val (right, up) = frame.basis(request.at, u)
            val width = quadWidth(request.widthEm, geometry, labelScale)
            val label = PlacedLabel(request, frame.center + u * lift + right * (offset + width / 2), right, up, width, height)
            val box = rect(label)
            if (!box.within(limit) || obstacles.any { !it.clearOf(box, gap) }) {
                dropped++
                continue
            }
            kept += label
            obstacles += box
            count++
        }
        return LabelPlan(kept, dropped)
    }

    /**
     * The IATA labels cap [level] asks for around [focus] (FR-14): airports drawn there (VisibleSet) in the level's
     * label tiers, except [exclude] (From and To have their own labels). [widthEm] measures each code; the key is the
     * code itself.
     */
    fun iataRequests(
        index: AirportIndex,
        level: Int,
        focus: LatLon,
        exclude: Set<String>,
        widthEm: (String) -> Double,
    ): List<LabelRequest> {
        val maxTier = LevelSpecs[level].maxLabelTier
        return VisibleSet.shownOnCap(index, level, focus)
            .filter { it.tier.number <= maxTier && it.iata !in exclude }
            .map { LabelRequest(it.iata, LabelKind.IATA, widthEm(it.iata), it.latLon, it.tier.number) }
    }

    /**
     * True when [b]'s rectangle comes within [gap] of [a]'s, measured in [a]'s plane. Labels far apart on the
     * sphere never conflict; for nearby ones the two tangent planes are practically the same.
     */
    fun conflicts(a: PlacedLabel, b: PlacedLabel, gap: Double): Boolean {
        val d = b.center - a.center
        if (d.length() > a.widthM + b.widthM + a.heightM + b.heightM + gap) return false
        val dx = abs(d dot a.right)
        val dy = abs(d dot a.up)
        return dx < (a.widthM + b.widthM) / 2 + gap && dy < (a.heightM + b.heightM) / 2 + gap
    }

    /** Local east and north at [at], in the globe frame. */
    fun tangentBasis(at: LatLon): Pair<Vec3, Vec3> {
        val phi = Math.toRadians(at.lat)
        val lambda = Math.toRadians(at.lon)
        val east = Vec3(cos(lambda), 0.0, -sin(lambda))
        val north = Vec3(-sin(phi) * sin(lambda), cos(phi), -sin(phi) * cos(lambda))
        return east to north
    }

    /** A label's rectangle in the view's x/y plane. */
    fun rect(label: PlacedLabel): Rect {
        val halfRight = label.right * (label.widthM / 2)
        val halfUp = label.up * (label.heightM / 2)
        val corners = listOf(halfRight + halfUp, halfRight - halfUp, halfUp - halfRight, (halfRight + halfUp) * -1.0)
        return Rect(
            corners.minOf { label.center.x + it.x },
            corners.minOf { label.center.y + it.y },
            corners.maxOf { label.center.x + it.x },
            corners.maxOf { label.center.y + it.y },
        )
    }

    /** An axis-aligned rectangle in the view's x/y plane. */
    data class Rect(val minX: Double, val minY: Double, val maxX: Double, val maxY: Double) {
        fun within(limit: Double): Boolean = minX >= -limit && maxX <= limit && minY >= -limit && maxY <= limit

        /** At least [gap] apart along x or along y. */
        fun clearOf(other: Rect, gap: Double): Boolean =
            other.minX >= maxX + gap || minX >= other.maxX + gap || other.minY >= maxY + gap || minY >= other.maxY + gap
    }

    /**
     * Where labels lie: directions turned by [rotation] onto a sphere of [radius] about [center]. L0 is the globe
     * frame (no rotation, the content center, R0); a cap is the [viewFrame] (O(focus), c_k, R_k).
     */
    private class Frame(val rotation: Quat, val center: Vec3, val radius: Double, val viewFrame: Boolean) {
        fun direction(at: LatLon): Vec3 = rotation.rotate(GlobeMath.unit(at))

        /** Local east and north turned into the frame; near a pole in the view frame, +x and +y in the tangent plane. */
        fun basis(at: LatLon, normal: Vec3): Pair<Vec3, Vec3> {
            if (viewFrame && abs(at.lat) > LabelConfig.POLE_BASIS_LAT_DEG) {
                val x = Vec3(1.0, 0.0, 0.0)
                val y = Vec3(0.0, 1.0, 0.0)
                return (x - normal * (x dot normal)).normalized() to (y - normal * (y dot normal)).normalized()
            }
            val (east, north) = tangentBasis(at)
            return rotation.rotate(east) to rotation.rotate(north)
        }
    }

    /** The From and To labels on [frame]; a To label too close to the From label moves up (see [planL0]). */
    private fun pinLabels(
        from: LabelRequest?,
        to: LabelRequest?,
        frame: Frame,
        geometry: GlobeGeometry,
        labelScale: Double,
    ): List<PlacedLabel> {
        val placedFrom = from?.let { pinLabel(it, frame, geometry, labelScale) }
        val placedTo = to?.let { pinLabel(it, frame, geometry, labelScale) }
        if (placedFrom == null || placedTo == null) return listOfNotNull(placedFrom, placedTo)
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        var moved: PlacedLabel = placedTo
        var moves = 0
        while (moves < LabelConfig.MAX_TO_MOVES && conflicts(placedFrom, moved, gap)) {
            moved = moved.copy(center = moved.center + moved.up * (moved.heightM + gap))
            moves++
        }
        return listOf(placedFrom, moved)
    }

    private fun pinLabel(request: LabelRequest, frame: Frame, geometry: GlobeGeometry, labelScale: Double): PlacedLabel {
        val height = quadHeight(geometry, labelScale)
        val width = quadWidth(request.widthEm, geometry, labelScale)
        val radius = frame.radius + (GlobeConfig.PIN_STEM_H_M + 2 * GlobeConfig.PIN_HEAD_R_M) * geometry.scale
        val u = frame.direction(request.at)
        val (right, up) = frame.basis(request.at, u)
        val north = height / 2 + LabelConfig.PIN_LABEL_NORTH_M * geometry.scale
        return PlacedLabel(request, frame.center + u * radius + up * north, right, up, width, height)
    }

    /**
     * The ring's chip (D43): in the tangent plane at the ring's height on [frame], north of the ring by its halo, then
     * LABEL_GAP_M, then half its own height, so it sits just above the ring (board 22).
     */
    private fun ringLabel(request: LabelRequest, level: Int, frame: Frame, geometry: GlobeGeometry, labelScale: Double): PlacedLabel {
        val radii = RingMeshBuilder.radii(level, geometry)
        val height = quadHeight(geometry, labelScale)
        val u = frame.direction(request.at)
        val (right, up) = frame.basis(request.at, u)
        val north = radii.halo + LabelConfig.LABEL_GAP_M * geometry.scale + height / 2
        return PlacedLabel(request, frame.center + u * (frame.radius + radii.lift) + up * north, right, up, quadWidth(request.widthEm, geometry, labelScale), height)
    }

    /** The white ring's square in the view's x/y plane: what a cap's IATA labels keep clear of. */
    private fun ringRect(request: LabelRequest, level: Int, frame: Frame, geometry: GlobeGeometry): Rect {
        val radii = RingMeshBuilder.radii(level, geometry)
        val c = frame.center + frame.direction(request.at) * (frame.radius + radii.lift)
        return Rect(c.x - radii.outer, c.y - radii.outer, c.x + radii.outer, c.y + radii.outer)
    }

    /** [label] moved up by its height + [gap] until it clears every one of [others], at most MAX_TO_MOVES times. */
    private fun movedClear(label: PlacedLabel, others: List<PlacedLabel>, gap: Double): PlacedLabel {
        var moved = label
        var moves = 0
        while (moves < LabelConfig.MAX_TO_MOVES && others.any { conflicts(it, moved, gap) }) {
            moved = moved.copy(center = moved.center + moved.up * (moved.heightM + gap))
            moves++
        }
        return moved
    }

    /** The pin head's rectangle: its sphere at the top of the stem. */
    private fun pinHead(request: LabelRequest, frame: Frame, geometry: GlobeGeometry): Rect {
        val r = GlobeConfig.PIN_HEAD_R_M * geometry.scale
        val c = frame.center + frame.direction(request.at) * (frame.radius + GlobeConfig.PIN_STEM_H_M * geometry.scale + r)
        return Rect(c.x - r, c.y - r, c.x + r, c.y + r)
    }

    /** Shifts [label] in the view's x/y plane until its rectangle lies within ±[limit]. */
    private fun keepInside(label: PlacedLabel, limit: Double): PlacedLabel {
        val box = rect(label)
        val dx = min(0.0, limit - box.maxX) + max(0.0, -limit - box.minX)
        val dy = min(0.0, limit - box.maxY) + max(0.0, -limit - box.minY)
        return if (dx == 0.0 && dy == 0.0) label else label.copy(center = label.center + Vec3(dx, dy, 0.0))
    }
}
