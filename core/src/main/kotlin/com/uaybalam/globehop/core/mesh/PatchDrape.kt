package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.cos
import kotlin.math.min

/** A built detail patch: its [mesh] and its highest point above R_k, in meters (`cap_build … rise_max_mm`). */
class TerrainPatch(val mesh: MeshData, val riseMaxM: Double)

/**
 * A cap level's detail patch draped on the terrain globe (D46, pure; it replaced D45's TerrainPatchBuilder, whose own
 * risen grid faded flat at the patch's edge). The globe's triangles round [focus] are each split into [splits]² parts
 * and scaled from the globe's radius onto R_k, so every part lies on a globe triangle: the patch has the globe's shape,
 * just above the base globe, which L0Group shows BASE_SINK_M lower, and the two can't cross, whatever the terrain. The
 * parts with all three corners within θ_k of the focus are kept, so their UVs stay in [box], the region texture. A
 * point on an edge two globe triangles share is worked out from the edge's lower-numbered vertex, so both sides agree
 * and the patch has no cracks; a mountain keeps its vertices when the patch is rebuilt after a drag. Normals are the
 * vertices' unit directions (GlobeSurface shades from the region terrain's slopes); the parts keep the globe's winding.
 */
object PatchDrape {
    fun build(
        level: Int,
        focus: LatLon,
        globe: TerrainGlobe,
        box: RegionBox = RegionBox.of(focus, level),
        geometry: GlobeGeometry = GlobeGeometry(),
        splits: Int = ReliefConfig.PATCH_SPLITS[level],
        flipV: Boolean = GlobeConfig.FLIP_V,
    ): TerrainPatch {
        val spec = LevelSpecs[level]
        val theta = checkNotNull(spec.thetaDeg) { "level $level is the sphere, not a cap" }
        require(splits >= 1) { "level $level has no splits" }
        val radius = spec.surfaceRadiusM(geometry)
        val scale = radius / globe.radiusM
        val f = GlobeMath.unit(focus)
        val cosKeep = cos(Math.toRadians(theta))
        val cosNear = cos(Math.toRadians(min(theta + NEAR_DEG, HALF_TURN)))
        val src = globe.mesh
        val dirs = src.normals
        val idx = src.indices

        fun near(v: Int) = dirs[v * AXES] * f.x + dirs[v * AXES + 1] * f.y + dirs[v * AXES + 2] * f.z >= cosNear
        val candidates = ArrayList<Int>()
        for (t in 0 until src.triangleCount) {
            if (near(idx[t * 3]) || near(idx[t * 3 + 1]) || near(idx[t * 3 + 2])) candidates += t
        }

        val k = splits
        val gridSize = (k + 1) * (k + 2) / 2
        val positions = FloatArray(candidates.size * gridSize * AXES)
        val normals = FloatArray(candidates.size * gridSize * AXES)
        val uvs = FloatArray(candidates.size * gridSize * 2)
        val indices = IntArray(candidates.size * k * k * 3)
        var vertexCount = 0
        var indexCount = 0
        var riseMax = 0.0
        val local = IntArray(gridSize)
        val points = arrayOfNulls<Vec3>(gridSize)

        fun at(v: Int) = Vec3(src.positions[v * AXES].toDouble(), src.positions[v * AXES + 1].toDouble(), src.positions[v * AXES + 2].toDouble()) * scale

        // A point m/k of the way along edge u → v, worked out from the lower-numbered vertex.
        fun edge(
            u: Int,
            v: Int,
            m: Int,
        ): Vec3 {
            val (lo, hi, steps) = if (u < v) Triple(u, v, m) else Triple(v, u, k - m)
            val a = at(lo)
            return a + (at(hi) - a) * (steps.toDouble() / k)
        }

        fun slot(
            i: Int,
            j: Int,
        ) = i * (2 * k + 3 - i) / 2 + j

        for (t in candidates) {
            val ia = idx[t * 3]
            val ib = idx[t * 3 + 1]
            val ic = idx[t * 3 + 2]
            val a = at(ia)
            val b = at(ib)
            val c = at(ic)
            if (((b - a) cross (c - a)).length() < DEGENERATE_M2) continue
            for (i in 0..k) {
                for (j in 0..(k - i)) {
                    points[slot(i, j)] =
                        when {
                            j == 0 -> edge(ia, ib, i)
                            i == 0 -> edge(ia, ic, j)
                            i + j == k -> edge(ib, ic, j)
                            else -> a + (b - a) * (i.toDouble() / k) + (c - a) * (j.toDouble() / k)
                        }
                }
            }
            local.fill(-1)

            fun inside(s: Int): Boolean {
                val p = checkNotNull(points[s])
                return (p dot f) >= cosKeep * p.length()
            }

            fun vertex(s: Int): Int {
                if (local[s] >= 0) return local[s]
                val p = checkNotNull(points[s])
                val length = p.length()
                val n = p * (1.0 / length)
                riseMax = maxOf(riseMax, length - radius)
                positions[vertexCount * AXES] = p.x.toFloat()
                positions[vertexCount * AXES + 1] = p.y.toFloat()
                positions[vertexCount * AXES + 2] = p.z.toFloat()
                normals[vertexCount * AXES] = n.x.toFloat()
                normals[vertexCount * AXES + 1] = n.y.toFloat()
                normals[vertexCount * AXES + 2] = n.z.toFloat()
                val ll = GlobeMath.latLonOf(n)
                val tv = box.v(ll.lat)
                uvs[vertexCount * 2] = box.u(ll.lon).toFloat()
                uvs[vertexCount * 2 + 1] = (if (flipV) 1.0 - tv else tv).toFloat()
                local[s] = vertexCount
                return vertexCount++
            }

            fun part(
                s0: Int,
                s1: Int,
                s2: Int,
            ) {
                if (!inside(s0) || !inside(s1) || !inside(s2)) return
                indices[indexCount++] = vertex(s0)
                indices[indexCount++] = vertex(s1)
                indices[indexCount++] = vertex(s2)
            }
            for (i in 0 until k) {
                for (j in 0 until k - i) {
                    part(slot(i, j), slot(i + 1, j), slot(i, j + 1))
                    if (i + j < k - 1) part(slot(i + 1, j), slot(i + 1, j + 1), slot(i, j + 1))
                }
            }
        }
        val mesh =
            MeshData(
                positions.copyOf(vertexCount * AXES),
                normals.copyOf(vertexCount * AXES),
                uvs.copyOf(vertexCount * 2),
                indices.copyOf(indexCount),
            )
        return TerrainPatch(mesh, riseMax)
    }

    /** How far past θ_k a globe triangle's corner may lie and the triangle still reach inside: two globe cells. */
    private const val NEAR_DEG = 2 * ReliefConfig.GLOBE_SPACING_DEG

    /** A triangle with less than this (twice its area, m²) is one of a pole row's slivers: no parts. */
    private const val DEGENERATE_M2 = 1e-12

    private const val AXES = 3
    private const val HALF_TURN = 180.0
}
