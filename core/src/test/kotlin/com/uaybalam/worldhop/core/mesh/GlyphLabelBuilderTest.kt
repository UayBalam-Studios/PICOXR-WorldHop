package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlyphLabelBuilderTest {
    private val geometry = GlobeGeometry.REFERENCE

    /** A made-up atlas: A–Z only, each letter 0.6 em wide plus 0.3 em of plate at a label's ends, one row per position. */
    private val cells =
        GlyphCells { char, position ->
            if (char !in 'A'..'Z') {
                null
            } else {
                val pad = if (position == GlyphPosition.MIDDLE) 0.0 else 0.3
                val u0 = (char - 'A') / 26f
                GlyphCell(u0, position.ordinal / 3f, u0 + 1 / 26f, (position.ordinal + 1) / 3f, 0.6 + pad)
            }
        }

    private fun vertex(mesh: MeshData, i: Int) =
        Vec3(mesh.positions[i * 3].toDouble(), mesh.positions[i * 3 + 1].toDouble(), mesh.positions[i * 3 + 2].toDouble())

    @Test
    fun theWidthLeavesThePlatesPaddingToThePlanner() {
        // 3 letters × 0.6 em; the planner adds QUAD_PAD_EM (0.6) back, so the quad is the cells' 2.4 em.
        assertEquals(1.8, GlyphLabelBuilder.widthEm("LAX", cells)!!, 1e-12)
        assertNull(GlyphLabelBuilder.widthEm("L", cells))
        assertNull(GlyphLabelBuilder.widthEm("L4X", cells))
    }

    @Test
    fun aLabelIsItsLettersSideBySide() {
        val lax = TestData.airport("LAX").latLon
        val request = LabelRequest("LAX", LabelKind.IATA, GlyphLabelBuilder.widthEm("LAX", cells)!!, lax, 1)
        val label = LabelPlanner.planGlobe(1, listOf(request), geometry = geometry).labels.single()
        val mesh = GlyphLabelBuilder.build(listOf(label), cells, flipV = false)
        assertEquals(12, mesh.vertexCount)
        assertEquals(6, mesh.triangleCount)
        // The letters tile the label's quad left to right, 0.9 : 0.6 : 0.9 of its 2.4 em.
        val left = label.center - label.right * (label.widthM / 2)
        val edges = listOf(0.0, 0.9, 1.5, 2.4).map { left + label.right * (label.widthM * it / 2.4) }
        for (letter in 0 until 3) {
            val topLeft = vertex(mesh, letter * 4)
            val topRight = vertex(mesh, letter * 4 + 1)
            assertEquals(0.0, ((topLeft - edges[letter]) dot label.right), 1e-6)
            assertEquals(0.0, ((topRight - edges[letter + 1]) dot label.right), 1e-6)
            assertEquals(label.heightM / 2, (topLeft - label.center) dot label.up, 1e-6)
        }
        // L first (its rounded left end), A in the middle, X last, each from its own row of the atlas.
        assertEquals(('L' - 'A') / 26f, mesh.uvs[0], 1e-6f)
        assertEquals(0f, mesh.uvs[1], 0f)
        assertEquals(1 / 3f, mesh.uvs[8 + 1], 1e-6f)
        assertEquals(('X' - 'A') / 26f, mesh.uvs[16], 1e-6f)
        assertEquals(2 / 3f, mesh.uvs[16 + 1], 1e-6f)
        // Every vertex carries the airport's direction, so MarkerFade fades the label as one with its dot.
        val n = GlobeMath.unit(lax)
        for (i in 0 until mesh.vertexCount) {
            val normal = Vec3(mesh.normals[3 * i].toDouble(), mesh.normals[3 * i + 1].toDouble(), mesh.normals[3 * i + 2].toDouble())
            assertEquals(1.0, normal dot n, 1e-6)
        }
        // Counter-clockwise seen from outside.
        val a = vertex(mesh, mesh.indices[0])
        val b = vertex(mesh, mesh.indices[1])
        val c = vertex(mesh, mesh.indices[2])
        assertTrue(((b - a) cross (c - a)) dot n > 0)
    }

    @Test
    fun undrawableLabelsAreLeftOut() {
        val at = TestData.airport("LAX").latLon
        val labels =
            listOf("LAX", "L4X").map { key ->
                PlacedLabel(LabelRequest(key, LabelKind.IATA, 1.8, at, 1), GlobeMath.unit(at) * 0.3, Vec3(1.0, 0.0, 0.0), Vec3(0.0, 1.0, 0.0), 0.0264, 0.0176)
            }
        assertEquals(12, GlyphLabelBuilder.build(labels, cells).vertexCount)
    }

    @Test
    fun concatenatedMeshesKeepTheirOrder() {
        val one = MeshData(FloatArray(9) { 1f }, FloatArray(9), FloatArray(6), intArrayOf(0, 1, 2))
        val two = MeshData(FloatArray(12) { 2f }, FloatArray(12), FloatArray(8), intArrayOf(0, 2, 3, 0, 3, 1))
        val both = MeshData.concat(one, two)
        assertEquals(7, both.vertexCount)
        assertEquals(listOf(0, 1, 2, 3, 5, 6, 3, 6, 4), both.indices.toList())
        assertEquals(1f, both.positions[8], 0f)
        assertEquals(2f, both.positions[9], 0f)
    }
}
