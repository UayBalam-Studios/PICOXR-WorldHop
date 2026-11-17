package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.LabelConfig
import com.uaybalam.globehop.core.math.GlobeMath

/** Where a letter falls in its label: its cell carries the plate's rounded left end, plain plate, or the right end. */
enum class GlyphPosition { FIRST, MIDDLE, LAST }

/**
 * One letter's atlas cell (D42), as normalized UVs with a top-left origin, and its width in ems at the atlas text size:
 * the letter's advance, plus the plate's end padding (CELL_PAD_PX) for a label's first or last letter.
 */
data class GlyphCell(val u0: Float, val v0: Float, val u1: Float, val v1: Float, val widthEm: Double)

/** The marker atlas's letter cells: [cell] for [char] at [position], or null when the atlas lacks it. */
fun interface GlyphCells {
    fun cell(char: Char, position: GlyphPosition): GlyphCell?
}

/**
 * IATA labels from letter cells (FR-14, D-17, D42; pure). A level's labels cover the whole sphere, more than any atlas
 * of whole labels holds, so each label is its letters' quads side by side: the first letter's cell carries the 55%
 * plate's rounded left end and padding, middle letters plain plate, the last the right end. The cells' widths are the
 * letters' advances (no kerning), so [widthEm] is what LabelPlanner sizes the quad by. Every vertex's normal is the
 * airport's direction, so MarkerFade fades a label as one with its dot.
 */
object GlyphLabelBuilder {
    /**
     * [text]'s width in ems as LabelPlanner wants it (QUAD_PAD_EM added back gives the cells' total), or null when it
     * can't be drawn: under two letters, or a letter the atlas lacks.
     */
    fun widthEm(text: String, cells: GlyphCells): Double? = cellsOf(text, cells)?.let { letters -> letters.sumOf { it.widthEm } - LabelConfig.QUAD_PAD_EM }

    /** Each of [labels] as its letters' quads; a label whose text can't be drawn is left out. */
    fun build(
        labels: List<PlacedLabel>,
        cells: GlyphCells,
        flipV: Boolean = GlobeConfig.FLIP_V,
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): MeshData {
        val drawable = labels.mapNotNull { label -> cellsOf(label.request.key, cells)?.let { label to it } }
        val quads = drawable.sumOf { it.second.size }
        val positions = FloatArray(quads * CORNERS * AXES)
        val normals = FloatArray(positions.size)
        val uvs = FloatArray(quads * CORNERS * 2)
        val indices = IntArray(quads * TRIANGLES * AXES)
        var quad = 0
        for ((label, letters) in drawable) {
            val n = GlobeMath.unit(label.request.at)
            val total = letters.sumOf { it.widthEm }
            val halfUp = label.up * (label.heightM / 2)
            var left = label.center - label.right * (label.widthM / 2)
            for (cell in letters) {
                val width = label.widthM * cell.widthEm / total
                val right = left + label.right * width
                // Top-left, top-right, bottom-left, bottom-right.
                val corners = arrayOf(left + halfUp, right + halfUp, left - halfUp, right - halfUp)
                val us = floatArrayOf(cell.u0, cell.u1, cell.u0, cell.u1)
                val vs = floatArrayOf(cell.v0, cell.v0, cell.v1, cell.v1)
                val base = quad * CORNERS
                for ((c, corner) in corners.withIndex()) {
                    val p = (base + c) * AXES
                    positions[p] = corner.x.toFloat()
                    positions[p + 1] = corner.y.toFloat()
                    positions[p + 2] = corner.z.toFloat()
                    normals[p] = n.x.toFloat()
                    normals[p + 1] = n.y.toFloat()
                    normals[p + 2] = n.z.toFloat()
                    val t = (base + c) * 2
                    uvs[t] = us[c]
                    uvs[t + 1] = if (flipV) 1f - vs[c] else vs[c]
                }
                DotMeshBuilder.quadIndices(base, windingCcw).copyInto(indices, quad * TRIANGLES * AXES)
                left = right
                quad++
            }
        }
        return MeshData(positions, normals, uvs, indices)
    }

    private fun cellsOf(text: String, cells: GlyphCells): List<GlyphCell>? {
        if (text.length < 2) return null
        return text.mapIndexed { i, char ->
            val position =
                when (i) {
                    0 -> GlyphPosition.FIRST
                    text.lastIndex -> GlyphPosition.LAST
                    else -> GlyphPosition.MIDDLE
                }
            cells.cell(char, position) ?: return null
        }
    }

    private const val CORNERS = 4
    private const val TRIANGLES = 2
    private const val AXES = 3
}
