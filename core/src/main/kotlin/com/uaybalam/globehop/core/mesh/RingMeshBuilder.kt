package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.globe.VisibleSet
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The ring's radii and height at one level (D43): the level's dot radius times GlobeConfig's RING_*_DOTS. */
data class RingRadii(val inner: Double, val outer: Double, val halo: Double, val lift: Double)

/** Where a ring stands: its [base] on the level's sphere and the sphere's [normal] there. */
data class RingStand(val base: Vec3, val normal: Vec3)

/**
 * The landmark preview's ring on the globe (D43, board 22, pure): a white ring and a translucent gold halo around the
 * previewed airport, two flat annuli RING_LIFT_M above its tangent plane, over its dot and its neighbors'. [annulus]
 * builds one in an entity's own frame: in the x/z plane, facing +y (east (1, 0, 0) × north (0, 0, −1) = +y, the dots'
 * rule), so the entity turned with +y on the normal and moved to [stand]'s base lays it on the globe, as the pins stand.
 */
object RingMeshBuilder {
    fun radii(level: Int, geometry: GlobeGeometry): RingRadii {
        val dot = LevelSpecs[level].dotRadiusM(geometry)
        return RingRadii(
            inner = dot * GlobeConfig.RING_INNER_DOTS,
            outer = dot * GlobeConfig.RING_OUTER_DOTS,
            halo = dot * GlobeConfig.RING_HALO_DOTS,
            lift = GlobeConfig.RING_LIFT_M * geometry.scale,
        )
    }

    /**
     * An annulus from [inner] to [outer] in the x/z plane at height [lift], facing +y: an inner and an outer vertex at
     * each of [segments] angles, two triangles between neighbors.
     */
    fun annulus(
        inner: Double,
        outer: Double,
        lift: Double,
        segments: Int = GlobeConfig.RING_SEGMENTS,
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): MeshData {
        require(segments >= MIN_SEGMENTS && inner >= 0 && outer > inner) { "annulus $inner–$outer in $segments segments" }
        val positions = FloatArray(2 * segments * AXES)
        val normals = FloatArray(positions.size)
        for (k in 0 until segments) {
            // Counter-clockwise seen from +y as the angle grows.
            val angle = 2 * PI * k / segments
            val c = cos(angle)
            val s = -sin(angle)
            for ((j, radius) in listOf(inner, outer).withIndex()) {
                val p = (2 * k + j) * AXES
                positions[p] = (c * radius).toFloat()
                positions[p + 1] = lift.toFloat()
                positions[p + 2] = (s * radius).toFloat()
                normals[p + 1] = 1f
            }
        }
        val indices = IntArray(2 * segments * AXES)
        for (k in 0 until segments) {
            val innerHere = 2 * k
            val outerHere = innerHere + 1
            val innerNext = 2 * ((k + 1) % segments)
            val outerNext = innerNext + 1
            val t = 2 * k * AXES
            triangle(indices, t, innerHere, outerHere, outerNext, windingCcw)
            triangle(indices, t + AXES, innerHere, outerNext, innerNext, windingCcw)
        }
        return MeshData(positions, normals, FloatArray(2 * segments * 2), indices)
    }

    /**
     * Where the ring stands for the airport at [at]: at L0 on the globe's sphere in the globe frame (L0Group turns it,
     * and the sphere hides it on the back); at a cap on the cap's sphere in view coordinates around [focus], and nowhere
     * (null) when the cap doesn't draw the airport (VisibleSet), as for the pins.
     */
    fun stand(level: Int, focus: LatLon, at: LatLon, geometry: GlobeGeometry): RingStand? {
        val n = GlobeMath.unit(at)
        if (level == 0) return RingStand(n * geometry.r0M, n)
        val u = GlobeMath.toView(focus, n)
        if (!VisibleSet.drawnOnCap(level, u)) return null
        return RingStand(u * LevelSpecs[level].surfaceRadiusM(geometry), u)
    }

    /** [mesh] as an entity standing at [stand] shows it: turned +y onto the normal, then moved to the base (BoundsTest). */
    fun placed(mesh: MeshData, stand: RingStand): MeshData {
        val turn = Quat.fromTo(Vec3.UP, stand.normal)
        val positions = FloatArray(mesh.positions.size)
        val normals = FloatArray(mesh.normals.size)
        for (i in 0 until mesh.vertexCount) {
            val p = i * AXES
            val q = turn.rotate(Vec3(mesh.positions[p].toDouble(), mesh.positions[p + 1].toDouble(), mesh.positions[p + 2].toDouble())) + stand.base
            val n = turn.rotate(Vec3(mesh.normals[p].toDouble(), mesh.normals[p + 1].toDouble(), mesh.normals[p + 2].toDouble()))
            positions[p] = q.x.toFloat()
            positions[p + 1] = q.y.toFloat()
            positions[p + 2] = q.z.toFloat()
            normals[p] = n.x.toFloat()
            normals[p + 1] = n.y.toFloat()
            normals[p + 2] = n.z.toFloat()
        }
        return MeshData(positions, normals, mesh.uvs.copyOf(), mesh.indices.copyOf())
    }

    private fun triangle(indices: IntArray, at: Int, a: Int, b: Int, c: Int, windingCcw: Boolean) {
        indices[at] = a
        indices[at + 1] = if (windingCcw) b else c
        indices[at + 2] = if (windingCcw) c else b
    }

    private const val AXES = 3
    private const val MIN_SEGMENTS = 3
}
