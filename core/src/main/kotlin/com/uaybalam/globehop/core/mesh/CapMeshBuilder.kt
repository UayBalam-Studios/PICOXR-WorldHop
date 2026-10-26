package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.cos
import kotlin.math.sin

/**
 * A cap level's lens (FR-09, pure). It's the part of a sphere of radius R_k, centered at c_k = (0, 0, apex − R_k),
 * within θ_k of the +z axis: an apex vertex, then CAP_RINGS rings of CAP_SEGMENTS vertices. Ring i lies at angle
 * α = i / CAP_RINGS · θ_k and segment j at β = j / CAP_SEGMENTS · 2π, so u = (sin α cos β, sin α sin β, cos α) and
 * the vertex is c_k + R_k · u, in view coordinates relative to the content center (CapGroup isn't rotated, SP-06).
 * Normals are u. Each vertex's UV is its lat/lon (Oᵀ · u) in the region texture's [RegionBox].
 */
object CapMeshBuilder {
    /** c_k, the center of the cap's sphere, relative to the content center. */
    fun center(level: Int, geometry: GlobeGeometry = GlobeGeometry()): Vec3 =
        Vec3(0.0, 0.0, geometry.capApexZM - LevelSpecs[level].surfaceRadiusM(geometry))

    fun build(
        level: Int,
        focus: LatLon,
        box: RegionBox = RegionBox.of(focus, level),
        geometry: GlobeGeometry = GlobeGeometry(),
        flipV: Boolean = GlobeConfig.FLIP_V,
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): MeshData {
        val spec = LevelSpecs[level]
        val theta = Math.toRadians(checkNotNull(spec.thetaDeg) { "level $level is the sphere, not a cap" })
        val radius = spec.surfaceRadiusM(geometry)
        val center = center(level, geometry)
        val toGlobe = GlobeMath.orientation(focus).conjugate()
        val rings = GlobeConfig.CAP_RINGS
        val segments = GlobeConfig.CAP_SEGMENTS
        val vertexCount = 1 + rings * segments
        val positions = FloatArray(vertexCount * AXES)
        val normals = FloatArray(vertexCount * AXES)
        val uvs = FloatArray(vertexCount * 2)

        fun put(vertex: Int, u: Vec3) {
            val p = center + u * radius
            val at = GlobeMath.latLonOf(toGlobe.rotate(u))
            positions[vertex * AXES] = p.x.toFloat()
            positions[vertex * AXES + 1] = p.y.toFloat()
            positions[vertex * AXES + 2] = p.z.toFloat()
            normals[vertex * AXES] = u.x.toFloat()
            normals[vertex * AXES + 1] = u.y.toFloat()
            normals[vertex * AXES + 2] = u.z.toFloat()
            val v = box.v(at.lat)
            uvs[vertex * 2] = box.u(at.lon).toFloat()
            uvs[vertex * 2 + 1] = (if (flipV) 1.0 - v else v).toFloat()
        }

        put(APEX, Vec3.FORWARD)
        for (i in 1..rings) {
            val alpha = theta * i / rings
            for (j in 0 until segments) {
                val beta = 2 * Math.PI * j / segments
                put(ringVertex(i, j, segments), Vec3(sin(alpha) * cos(beta), sin(alpha) * sin(beta), cos(alpha)))
            }
        }

        // Counter-clockwise seen from +z: β grows counter-clockwise in the x/y plane.
        val indices = IntArray((segments + (rings - 1) * segments * 2) * AXES)
        var k = 0
        fun triangle(a: Int, b: Int, c: Int) {
            indices[k++] = a
            indices[k++] = if (windingCcw) b else c
            indices[k++] = if (windingCcw) c else b
        }
        for (j in 0 until segments) {
            triangle(APEX, ringVertex(1, j, segments), ringVertex(1, (j + 1) % segments, segments))
        }
        for (i in 1 until rings) {
            for (j in 0 until segments) {
                val next = (j + 1) % segments
                val a = ringVertex(i, j, segments)
                val b = ringVertex(i, next, segments)
                val c = ringVertex(i + 1, j, segments)
                val d = ringVertex(i + 1, next, segments)
                triangle(a, c, d)
                triangle(a, d, b)
            }
        }
        return MeshData(positions, normals, uvs, indices)
    }

    private fun ringVertex(ring: Int, segment: Int, segments: Int): Int = 1 + (ring - 1) * segments + segment

    private const val APEX = 0
    private const val AXES = 3
}
