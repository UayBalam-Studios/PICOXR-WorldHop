package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.math.GlobeMath

/** The two halves of the L0 sphere, each textured with its own 180° × 180° basemap bitmap (FR-18). */
enum class Hemisphere(val lonMinDeg: Double) {
    WEST(-180.0),
    EAST(0.0),
}

/**
 * Builds one L0 hemisphere in the globe frame (FR-09): rows run from the north pole to the south pole and
 * columns from west to east, giving (latSegments + 1) × (lonSegments / 2 + 1) vertices. UVs are per hemisphere,
 * u = (λ − λmin) / 180 and v = (90 − φ) / 180 (top-left origin, flipped when [flipV]). Triangles wind
 * counter-clockwise seen from outside when [windingCcw]; the pole rows keep their degenerate triangles so the
 * count stays latSegments × lonSegments.
 */
object SphereMeshBuilder {
    fun hemisphere(
        hemisphere: Hemisphere,
        radiusM: Double,
        latSegments: Int = GlobeConfig.SPHERE_LAT_SEGMENTS,
        lonSegments: Int = GlobeConfig.SPHERE_LON_SEGMENTS,
        flipV: Boolean = GlobeConfig.FLIP_V,
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): MeshData {
        val rows = latSegments
        val cols = lonSegments / 2
        val vertexCount = (rows + 1) * (cols + 1)
        val positions = FloatArray(vertexCount * 3)
        val normals = FloatArray(vertexCount * 3)
        val uvs = FloatArray(vertexCount * 2)
        var p = 0
        var t = 0
        for (i in 0..rows) {
            val lat = 90.0 - 180.0 * i / rows
            val v = i.toDouble() / rows
            for (j in 0..cols) {
                val lon = hemisphere.lonMinDeg + 180.0 * j / cols
                val n = GlobeMath.unit(lat, lon)
                normals[p] = n.x.toFloat()
                normals[p + 1] = n.y.toFloat()
                normals[p + 2] = n.z.toFloat()
                positions[p] = (n.x * radiusM).toFloat()
                positions[p + 1] = (n.y * radiusM).toFloat()
                positions[p + 2] = (n.z * radiusM).toFloat()
                p += 3
                uvs[t] = (j.toDouble() / cols).toFloat()
                uvs[t + 1] = (if (flipV) 1.0 - v else v).toFloat()
                t += 2
            }
        }
        val indices = IntArray(rows * cols * 6)
        var k = 0
        for (i in 0 until rows) {
            for (j in 0 until cols) {
                // a b  (north row: west, east)
                // c d  (south row)
                val a = i * (cols + 1) + j
                val b = a + 1
                val c = a + cols + 1
                val d = c + 1
                if (windingCcw) {
                    indices[k++] = a; indices[k++] = c; indices[k++] = d
                    indices[k++] = a; indices[k++] = d; indices[k++] = b
                } else {
                    indices[k++] = a; indices[k++] = d; indices[k++] = c
                    indices[k++] = a; indices[k++] = b; indices[k++] = d
                }
            }
        }
        return MeshData(positions, normals, uvs, indices)
    }
}
