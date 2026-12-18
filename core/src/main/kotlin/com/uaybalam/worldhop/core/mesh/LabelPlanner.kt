package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LabelConfig
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.config.RouteConfig
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.math.Vec3
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** What a label marks. ROUTE arrives in Phase 5, RING (the landmark preview's airport, D43) in V2 round 2. */
enum class LabelKind { FROM, TO, ROUTE, IATA, RING }

/**
 * One label to place. [widthEm] is the text's measured width in ems at the atlas text size (LabelAtlas or the marker
 * atlas measures it), so planning and rendering agree on the quad's size (FR-14). [key] names its atlas cell, or its
 * IATA code. [tier] orders IATA labels; the others leave it 0.
 */
data class LabelRequest(val key: String, val kind: LabelKind, val widthEm: Double, val at: LatLon, val tier: Int = 0)

/**
 * A placed label: a [widthM] × [heightM] quad centered at [center], with [right] along local east and [up] along
 * local north, in the globe frame on its level's sphere (D42).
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

/** A level's IATA labels, and how many didn't fit (`labels_planned … dropped`). */
data class LabelPlan(val labels: List<PlacedLabel>, val dropped: Int) {
    val iataCount: Int get() = labels.count { it.request.kind == LabelKind.IATA }
}

/**
 * Label placement (FR-14, pure): the trip's labels (From, To, the route at the Globe level, the landmark ring's chip)
 * at every level, and each level's IATA labels over the whole sphere (D42), all in the globe frame on the level's
 * sphere R_k, where the level's marker root puts them.
 */
object LabelPlanner {
    fun quadHeight(geometry: GlobeGeometry, labelScale: Double): Double =
        LabelConfig.QUAD_HEIGHT_EM * LabelConfig.LABEL_TEXT_M * labelScale * geometry.scale

    fun quadWidth(widthEm: Double, geometry: GlobeGeometry, labelScale: Double): Double =
        (widthEm + LabelConfig.QUAD_PAD_EM) * LabelConfig.LABEL_TEXT_M * labelScale * geometry.scale

    /**
     * The trip's labels at [level], none ever dropped. From and To each lie in the tangent plane at the pin head's
     * top (R_k + PIN_STEM_H_M + 2 × PIN_HEAD_R_M), centered on its pin and shifted north by half its height +
     * PIN_LABEL_NORTH_M. A To label within LABEL_GAP_M of the From label moves up by one label height + LABEL_GAP_M,
     * at most MAX_TO_MOVES times, and then stays. The [route] label (the Globe level only) comes next: in the tangent
     * plane at the arc's midpoint, LABEL_LIFT_M above the tube's top, shifted north by half its height + LABEL_GAP_M
     * so it sits beside the arc. The fare's label (D27), if any, mirrors it south of the arc, so the pair is no taller
     * than the route label alone (stacked above, it left the PANEL volume, BoundsTest). On a short trip the arc's
     * midpoint lies among the pins, so the route label moves north and the fare's south, a label height + LABEL_GAP_M at
     * a time and at most MAX_ROUTE_MOVES times, until each clears the From and To labels (the human, 2026-11-27: they
     * were drawn over "City A to City B · distance"). The [ring]'s chip (D43) comes last: north of the ring (see
     * [ringLabel]), moved up like the To label until it clears the labels before it.
     */
    fun planTrip(
        level: Int,
        from: LabelRequest?,
        to: LabelRequest?,
        geometry: GlobeGeometry = GlobeGeometry(),
        labelScale: Double = 1.0,
        route: RouteLabel? = null,
        ring: LabelRequest? = null,
    ): List<PlacedLabel> {
        val radius = LevelSpecs[level].surfaceRadiusM(geometry)
        val pins = pinLabels(from, to, radius, geometry, labelScale)
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        val placed = if (route == null) pins else pins + clearOfPins(routeLabels(route, radius, geometry, labelScale), pins, gap)
        return if (ring == null) placed else placed + movedClear(ringLabel(ring, level, radius, geometry, labelScale), placed, gap)
    }

    /** [planTrip] at the Globe level. */
    fun planL0(
        from: LabelRequest?,
        to: LabelRequest?,
        geometry: GlobeGeometry = GlobeGeometry(),
        labelScale: Double = 1.0,
        route: RouteLabel? = null,
        ring: LabelRequest? = null,
    ): List<PlacedLabel> = planTrip(0, from, to, geometry, labelScale, route, ring)

    /**
     * [level]'s IATA labels over the whole sphere (FR-14, D42): each sits LABEL_OFFSET_M right (east) of its dot,
     * LABEL_LIFT_M above R_k, along local east and north, as the caps placed them before. By tier, then by fewest
     * same-tier neighbors that could collide (so labels spread evenly instead of the first airport of a cluster taking
     * it), then by code, one is kept when it keeps LABEL_GAP_M from every kept label, the [trip] labels, the pin heads
     * of [pins] and the white ring around [ring] (`conflicts`, in the tangent plane), up to MAX_GLOBE_LABELS; the rest
     * are dropped. MarkerFade decides which show, so there's no label box. The caller leaves From, To and the ring's
     * airport out of [iata]: their own labels name them. Deterministic.
     */
    fun planGlobe(
        level: Int,
        iata: List<LabelRequest>,
        trip: List<PlacedLabel> = emptyList(),
        pins: List<LabelRequest> = emptyList(),
        ring: LabelRequest? = null,
        geometry: GlobeGeometry = GlobeGeometry(),
        labelScale: Double = 1.0,
    ): LabelPlan {
        val radius = LevelSpecs[level].surfaceRadiusM(geometry)
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        val height = quadHeight(geometry, labelScale)
        val lift = radius + LabelConfig.LABEL_LIFT_M * geometry.scale
        val offset = LabelConfig.LABEL_OFFSET_M * geometry.scale
        val candidates =
            iata.map { request ->
                val (right, up) = tangentBasis(request.at)
                val width = quadWidth(request.widthEm, geometry, labelScale)
                PlacedLabel(request, GlobeMath.unit(request.at) * lift + right * (offset + width / 2), right, up, width, height)
            }
        val obstacles = trip + pins.map { pinHead(it, radius, geometry) } + listOfNotNull(ring?.let { ringSquare(it, level, radius, geometry) })
        // Two labels can only collide when their centers are this close (`conflicts`' own early exit).
        val reach = 2 * ((candidates + obstacles).maxOfOrNull { it.widthM + it.heightM } ?: 0.0) + gap
        val neighbors = neighborCounts(candidates, reach)
        val ordered = candidates.indices.sortedWith(compareBy({ candidates[it].request.tier }, { neighbors[it] }, { candidates[it].request.key }))
        val placed = LabelGrid(reach).apply { obstacles.forEach(::add) }
        val kept = ArrayList<PlacedLabel>()
        var dropped = 0
        for (i in ordered) {
            val label = candidates[i]
            if (kept.size >= LabelConfig.MAX_GLOBE_LABELS || placed.near(label.center).any { conflicts(it, label, gap) }) {
                dropped++
                continue
            }
            kept += label
            placed.add(label)
        }
        return LabelPlan(kept, dropped)
    }

    /**
     * The IATA labels [level] asks for (FR-14): every airport of its label tiers except [exclude] (From, To and the
     * ring's airport have their own labels), measured by [widthEm]; a code it can't measure (null) is left out.
     */
    fun globeRequests(index: AirportIndex, level: Int, exclude: Set<String>, widthEm: (String) -> Double?): List<LabelRequest> {
        val maxTier = LevelSpecs[level].maxLabelTier
        return index.airports
            .filter { it.tier.number <= maxTier && it.iata !in exclude }
            .mapNotNull { airport -> widthEm(airport.iata)?.let { LabelRequest(airport.iata, LabelKind.IATA, it, airport.latLon, airport.tier.number) } }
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

    private fun routeLabels(route: RouteLabel, radius: Double, geometry: GlobeGeometry, labelScale: Double): List<PlacedLabel> {
        val height = quadHeight(geometry, labelScale)
        val u = GlobeMath.unit(route.request.at)
        val (right, up) = tangentBasis(route.request.at)
        val base = u * (radius + route.apexM + (RouteConfig.ARC_TUBE_R_M + LabelConfig.LABEL_LIFT_M) * geometry.scale)
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        fun placed(request: LabelRequest, north: Double) =
            PlacedLabel(request, base + up * north, right, up, quadWidth(request.widthEm, geometry, labelScale), height)
        val north = height / 2 + gap
        val label = placed(route.request, north)
        val price = route.price ?: return listOf(label)
        return listOf(label, placed(price, -north))
    }

    /** The From and To labels on the sphere of [radius]; a To label too close to the From label moves up (see [planTrip]). */
    private fun pinLabels(
        from: LabelRequest?,
        to: LabelRequest?,
        radius: Double,
        geometry: GlobeGeometry,
        labelScale: Double,
    ): List<PlacedLabel> {
        val placedFrom = from?.let { pinLabel(it, radius, geometry, labelScale) }
        val placedTo = to?.let { pinLabel(it, radius, geometry, labelScale) }
        if (placedFrom == null || placedTo == null) return listOfNotNull(placedFrom, placedTo)
        val gap = LabelConfig.LABEL_GAP_M * geometry.scale
        return listOf(placedFrom, movedClear(placedTo, listOf(placedFrom), gap))
    }

    private fun pinLabel(request: LabelRequest, radius: Double, geometry: GlobeGeometry, labelScale: Double): PlacedLabel {
        val height = quadHeight(geometry, labelScale)
        val width = quadWidth(request.widthEm, geometry, labelScale)
        val top = radius + (GlobeConfig.PIN_STEM_H_M + 2 * GlobeConfig.PIN_HEAD_R_M) * geometry.scale
        val (right, up) = tangentBasis(request.at)
        val north = height / 2 + LabelConfig.PIN_LABEL_NORTH_M * geometry.scale
        return PlacedLabel(request, GlobeMath.unit(request.at) * top + up * north, right, up, width, height)
    }

    /**
     * The ring's chip (D43): in the tangent plane at the ring's height, north of the ring by its halo, then
     * LABEL_GAP_M, then half its own height, so it sits just above the ring (board 22).
     */
    private fun ringLabel(request: LabelRequest, level: Int, radius: Double, geometry: GlobeGeometry, labelScale: Double): PlacedLabel {
        val radii = RingMeshBuilder.radii(level, geometry)
        val height = quadHeight(geometry, labelScale)
        val (right, up) = tangentBasis(request.at)
        val north = radii.halo + LabelConfig.LABEL_GAP_M * geometry.scale + height / 2
        val center = GlobeMath.unit(request.at) * (radius + radii.lift) + up * north
        return PlacedLabel(request, center, right, up, quadWidth(request.widthEm, geometry, labelScale), height)
    }

    /** The white ring as a square in its tangent plane: what IATA labels keep clear of (the halo may lie under them). */
    private fun ringSquare(request: LabelRequest, level: Int, radius: Double, geometry: GlobeGeometry): PlacedLabel {
        val radii = RingMeshBuilder.radii(level, geometry)
        val (right, up) = tangentBasis(request.at)
        val side = 2 * radii.outer
        return PlacedLabel(request, GlobeMath.unit(request.at) * (radius + radii.lift), right, up, side, side)
    }

    /** A pin head as a square in its tangent plane: its sphere at the top of the stem. */
    private fun pinHead(request: LabelRequest, radius: Double, geometry: GlobeGeometry): PlacedLabel {
        val r = GlobeConfig.PIN_HEAD_R_M * geometry.scale
        val (right, up) = tangentBasis(request.at)
        val center = GlobeMath.unit(request.at) * (radius + GlobeConfig.PIN_STEM_H_M * geometry.scale + r)
        return PlacedLabel(request, center, right, up, 2 * r, 2 * r)
    }

    /**
     * [label] moved up (or down, with a negative [toward]) by its height + [gap] until it clears every one of [others],
     * at most [maxMoves] times.
     */
    private fun movedClear(
        label: PlacedLabel,
        others: List<PlacedLabel>,
        gap: Double,
        toward: Double = 1.0,
        maxMoves: Int = LabelConfig.MAX_TO_MOVES,
    ): PlacedLabel {
        var moved = label
        var moves = 0
        while (moves < maxMoves && others.any { conflicts(it, moved, gap) }) {
            moved = moved.copy(center = moved.center + moved.up * (toward * (moved.heightM + gap)))
            moves++
        }
        return moved
    }

    /** The route's label moved north and the fare's south until each clears the From and To labels (see [planTrip]). */
    private fun clearOfPins(route: List<PlacedLabel>, pins: List<PlacedLabel>, gap: Double): List<PlacedLabel> {
        if (pins.isEmpty()) return route
        val label = movedClear(route.first(), pins, gap, maxMoves = LabelConfig.MAX_ROUTE_MOVES)
        val fare = route.getOrNull(1)?.let { movedClear(it, pins, gap, toward = -1.0, maxMoves = LabelConfig.MAX_ROUTE_MOVES) }
        return listOfNotNull(label, fare)
    }

    /** For each candidate, how many others of its tier lie within [reach]: how crowded its spot is. */
    private fun neighborCounts(candidates: List<PlacedLabel>, reach: Double): IntArray {
        val grid = LabelGrid(reach).apply { candidates.forEach(::add) }
        return IntArray(candidates.size) { i ->
            val label = candidates[i]
            grid.near(label.center).count { it !== label && it.request.tier == label.request.tier && (it.center - label.center).length() <= reach }
        }
    }

    /** Labels bucketed by their centers in cubes of [cell] meters; [near] returns those in the 27 cubes around a point. */
    private class LabelGrid(private val cell: Double) {
        private val cells = HashMap<Long, MutableList<PlacedLabel>>()

        fun add(label: PlacedLabel) {
            cells.getOrPut(key(index(label.center.x), index(label.center.y), index(label.center.z))) { ArrayList() } += label
        }

        fun near(p: Vec3): Sequence<PlacedLabel> {
            val x = index(p.x)
            val y = index(p.y)
            val z = index(p.z)
            return sequence {
                for (dx in -1..1) for (dy in -1..1) for (dz in -1..1) cells[key(x + dx, y + dy, z + dz)]?.let { yieldAll(it) }
            }
        }

        private fun index(v: Double): Int = floor(v / cell).toInt()

        private fun key(x: Int, y: Int, z: Int): Long = ((x + OFFSET).toLong() shl SHIFT_X) or ((y + OFFSET).toLong() shl SHIFT_Y) or (z + OFFSET).toLong()

        private companion object {
            const val OFFSET = 1 shl 20
            const val SHIFT_X = 42
            const val SHIFT_Y = 21
        }
    }
}
