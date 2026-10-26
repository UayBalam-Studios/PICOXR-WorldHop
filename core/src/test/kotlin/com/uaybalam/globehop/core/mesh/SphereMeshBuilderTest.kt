package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class SphereMeshBuilderTest {
    private val r0 = GlobeGeometry.REFERENCE.r0M
    private val west = SphereMeshBuilder.hemisphere(Hemisphere.WEST, r0)
    private val east = SphereMeshBuilder.hemisphere(Hemisphere.EAST, r0)

    private fun vertex(mesh: MeshData, index: Int) =
        Vec3(
            mesh.positions[index * 3].toDouble(),
            mesh.positions[index * 3 + 1].toDouble(),
            mesh.positions[index * 3 + 2].toDouble(),
        )

    @Test
    fun countsPerHemisphere() {
        for (mesh in listOf(west, east)) {
            assertEquals(65 * 65, mesh.vertexCount)
            assertEquals(8_192, mesh.triangleCount)
        }
    }

    @Test
    fun everyVertexOnTheSphere() {
        for (mesh in listOf(west, east)) {
            for (i in 0 until mesh.vertexCount) {
                val p = vertex(mesh, i)
                assertEquals(r0, sqrt(p dot p), 1e-5)
            }
        }
    }

    @Test
    fun uvsInUnitRange() {
        for (mesh in listOf(west, east)) {
            assertTrue(mesh.uvs.all { it in 0f..1f })
        }
    }

    @Test
    fun westUSpansMinus180To0() {
        // Row 32 is the equator; column 0 is λ −180 and column 64 is λ 0.
        val row = 32 * 65
        assertEquals(0f, west.uvs[row * 2], 0f)
        assertEquals(0.5f, west.uvs[(row + 64) * 2], 0f)
        assertEquals(-180.0, GlobeMath.latLonOf(vertex(west, row)).lon.let { if (it > 0) it - 360 else it }, 1e-4)
        assertEquals(0.0, GlobeMath.latLonOf(vertex(west, row + 64)).lon, 1e-4)
    }

    @Test
    fun bothHalvesShareOneWorldTexture() {
        // The halves meet mid-texture at 0° (no texture edge there), and ±180° sit at u 0 and 1, which wrap onto
        // each other (D26).
        for (row in listOf(0, 16 * 65, 32 * 65, 64 * 65)) {
            assertEquals(west.uvs[(row + 64) * 2], east.uvs[row * 2], 0f)
            assertEquals(0.5f, east.uvs[row * 2], 0f)
            assertEquals(1f, east.uvs[(row + 64) * 2], 0f)
            assertEquals(west.uvs[row * 2 + 1], east.uvs[row * 2 + 1], 0f)
        }
    }

    @Test
    fun windsCounterClockwiseFromOutside() {
        // A triangle in the band just north of the equator (row 31), away from the degenerate pole rows.
        val quad = 31 * 64 + 20
        val base = quad * 6
        for (offset in listOf(0, 3)) {
            val p0 = vertex(west, west.indices[base + offset])
            val p1 = vertex(west, west.indices[base + offset + 1])
            val p2 = vertex(west, west.indices[base + offset + 2])
            val normal = (p1 - p0) cross (p2 - p0)
            val centroid = (p0 + p1 + p2) * (1.0 / 3)
            assertTrue(normal dot centroid > 0)
        }
    }
}
