package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.RouteConfig
import com.uaybalam.globehop.core.math.Geo
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.GreatCircle
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * A route's arc in the globe frame (FR-17): ARC_SEGMENTS + 1 points along the great circle from [from] to [to] at
 * R0 + h · sin(πt), with h = [heightM], as x, y, z in [points]. [km] is the haversine distance (FR-22) and [midpoint]
 * the great circle's middle, where the label goes.
 */
class RouteArc(
    val from: LatLon,
    val to: LatLon,
    val km: Double,
    val midpoint: LatLon,
    val heightM: Double,
    val points: DoubleArray,
) {
    val pointCount: Int get() = points.size / AXES

    fun point(i: Int): Vec3 = Vec3(points[AXES * i], points[AXES * i + 1], points[AXES * i + 2])

    private companion object {
        const val AXES = 3
    }
}

/**
 * The route's arc and its tube (FR-17, pure), in the globe frame: L0Group's rotation turns them. On the grown globe
 * (zoom-3d) L0Group also scales them, so [arc] and [tube] take a `shrink` (1 / the globe's scale) that keeps the arc's
 * height and the tube's radius the same size in the world at every level.
 */
object RouteArcBuilder {
    /** h for a route of [km]: ARC_H_MIN_M + 0.030 · d / 20015.1 km, at most ARC_H_MAX_M, scaled with the volume. */
    fun heightM(km: Double, geometry: GlobeGeometry = GlobeGeometry()): Double =
        min(RouteConfig.ARC_H_MAX_M, RouteConfig.ARC_H_MIN_M + RouteConfig.ARC_H_SLOPE_M * km / RouteConfig.HALF_EARTH_KM) * geometry.scale

    /**
     * The arc from [from] to [to]; [liftFromM] and [liftToM] (D46) raise its ends onto the terrain globe at the two
     * airports, in the globe frame's meters (they grow with the globe, unlike the arc's height), blended along the way.
     */
    fun arc(
        from: LatLon,
        to: LatLon,
        geometry: GlobeGeometry = GlobeGeometry(),
        shrink: Double = 1.0,
        liftFromM: Double = 0.0,
        liftToM: Double = 0.0,
    ): RouteArc {
        val a = GlobeMath.unit(from)
        val b = GlobeMath.unit(to)
        val km = Geo.distanceKm(from, to)
        val height = heightM(km, geometry) * shrink
        val segments = RouteConfig.ARC_SEGMENTS
        val points = DoubleArray((segments + 1) * AXES)
        for (i in 0..segments) {
            val t = i.toDouble() / segments
            val p = GreatCircle.direction(a, b, t) * (geometry.r0M + height * sin(PI * t) + liftFromM * (1 - t) + liftToM * t)
            points[AXES * i] = p.x
            points[AXES * i + 1] = p.y
            points[AXES * i + 2] = p.z
        }
        return RouteArc(from, to, km, GreatCircle.midpoint(from, to), height, points)
    }

    /**
     * The tube around the arc's first [segments] segments: a ring of ARC_TUBE_SIDES vertices, ARC_TUBE_R_M from each
     * point, around the arc's tangent, so (segments + 1) × 6 vertices and segments × 12 triangles, wound
     * counter-clockwise seen from outside when [windingCcw]. Normals point out from the tube's axis; UVs are unused.
     */
    fun tube(
        arc: RouteArc,
        segments: Int = RouteConfig.ARC_SEGMENTS,
        geometry: GlobeGeometry = GlobeGeometry(),
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
        shrink: Double = 1.0,
    ): MeshData {
        val sides = RouteConfig.ARC_TUBE_SIDES
        val radius = RouteConfig.ARC_TUBE_R_M * geometry.scale * shrink
        val rings = segments + 1
        val positions = FloatArray(rings * sides * AXES)
        val normals = FloatArray(positions.size)
        val last = arc.pointCount - 1
        var p = 0
        for (i in 0 until rings) {
            val center = arc.point(i)
            // Right-handed (tangent, normal, binormal): the normal is the radial direction made perpendicular.
            val tangent = (arc.point(min(i + 1, last)) - arc.point(maxOf(i - 1, 0))).normalized()
            val binormal = (tangent cross center.normalized()).normalized()
            val normal = binormal cross tangent
            for (j in 0 until sides) {
                val angle = 2 * PI * j / sides
                val out = normal * cos(angle) + binormal * sin(angle)
                val v = center + out * radius
                positions[p] = v.x.toFloat()
                positions[p + 1] = v.y.toFloat()
                positions[p + 2] = v.z.toFloat()
                normals[p] = out.x.toFloat()
                normals[p + 1] = out.y.toFloat()
                normals[p + 2] = out.z.toFloat()
                p += AXES
            }
        }
        val indices = IntArray(segments * sides * 2 * AXES)
        var k = 0
        fun triangle(a: Int, b: Int, c: Int) {
            indices[k++] = a
            indices[k++] = if (windingCcw) b else c
            indices[k++] = if (windingCcw) c else b
        }
        for (i in 0 until segments) {
            for (j in 0 until sides) {
                val next = (j + 1) % sides
                val a = i * sides + j
                val b = i * sides + next
                val c = (i + 1) * sides + j
                val d = (i + 1) * sides + next
                triangle(a, d, c)
                triangle(a, b, d)
            }
        }
        return MeshData(positions, normals, FloatArray(rings * sides * 2), indices)
    }

    private const val AXES = 3
}
