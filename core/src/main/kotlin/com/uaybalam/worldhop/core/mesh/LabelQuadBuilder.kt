package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.config.GlobeConfig

/** A label's cell in the atlas, as normalized UVs with a top-left origin (DATA-01's mesh convention). */
data class AtlasCell(val u0: Float, val v0: Float, val u1: Float, val v1: Float)

/**
 * Builds every placed label into one mesh (FR-14, D-17): a quad per label, 4 vertices and 2 triangles, textured from
 * its atlas cell, with the normal right × up: away from the surface, at L0 and at the caps alike.
 */
object LabelQuadBuilder {
    fun build(labels: List<PlacedLabel>, cells: Map<String, AtlasCell>, flipV: Boolean = GlobeConfig.FLIP_V): MeshData {
        val placed = labels.filter { it.request.key in cells }
        val positions = FloatArray(placed.size * CORNERS * AXES)
        val normals = FloatArray(positions.size)
        val uvs = FloatArray(placed.size * CORNERS * 2)
        val indices = IntArray(placed.size * TRIANGLES * AXES)
        for ((q, label) in placed.withIndex()) {
            val cell = cells.getValue(label.request.key)
            val halfRight = label.right * (label.widthM / 2)
            val halfUp = label.up * (label.heightM / 2)
            // Top-left, top-right, bottom-left, bottom-right.
            val corners =
                listOf(
                    label.center - halfRight + halfUp,
                    label.center + halfRight + halfUp,
                    label.center - halfRight - halfUp,
                    label.center + halfRight - halfUp,
                )
            val us = floatArrayOf(cell.u0, cell.u1, cell.u0, cell.u1)
            val vs = floatArrayOf(cell.v0, cell.v0, cell.v1, cell.v1)
            val n = (label.right cross label.up).normalized()
            for ((c, corner) in corners.withIndex()) {
                val p = (q * CORNERS + c) * AXES
                positions[p] = corner.x.toFloat()
                positions[p + 1] = corner.y.toFloat()
                positions[p + 2] = corner.z.toFloat()
                normals[p] = n.x.toFloat()
                normals[p + 1] = n.y.toFloat()
                normals[p + 2] = n.z.toFloat()
                val uv = (q * CORNERS + c) * 2
                uvs[uv] = us[c]
                uvs[uv + 1] = if (flipV) 1f - vs[c] else vs[c]
            }
            // Counter-clockwise seen from outside, where right × up points away from the center.
            val base = q * CORNERS
            val t = q * TRIANGLES * AXES
            intArrayOf(base, base + 2, base + 3, base, base + 3, base + 1).copyInto(indices, t)
        }
        return MeshData(positions, normals, uvs, indices)
    }

    private const val CORNERS = 4
    private const val TRIANGLES = 2
    private const val AXES = 3
}
