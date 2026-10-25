package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DotMeshBuilderTest {
    private val geometry = GlobeGeometry.REFERENCE

    private fun vertex(mesh: MeshData, i: Int) =
        Vec3(mesh.positions[i * 3].toDouble(), mesh.positions[i * 3 + 1].toDouble(), mesh.positions[i * 3 + 2].toDouble())

    @Test
    fun everyLargeAirportAtTheGlobeLevel() {
        val mesh = DotMeshBuilder.l0(TestData.index, Tier.T1, emptySet(), geometry)
        assertEquals(1_151 * 7, mesh.vertexCount)
        assertEquals(6_906, mesh.triangleCount)
    }

    @Test
    fun fromAndToGetPinsInstead() {
        val mesh = DotMeshBuilder.l0(TestData.index, Tier.T1, setOf("HNL", "CUN"), geometry)
        assertEquals(1_149 * 7, mesh.vertexCount)
        assertEquals(1_149 * 6, mesh.triangleCount)
    }

    @Test
    fun centersSitJustAboveTheSurface() {
        val mesh = DotMeshBuilder.l0(TestData.index, Tier.T1, emptySet(), geometry)
        for (dot in 0 until mesh.vertexCount / DotMeshBuilder.VERTICES_PER_DOT) {
            assertEquals(0.281, vertex(mesh, dot * DotMeshBuilder.VERTICES_PER_DOT).length(), 1e-6)
        }
    }

    @Test
    fun discsAreFlatHexagonsFacingOutward() {
        val mesh = DotMeshBuilder.l0(TestData.index, Tier.T1, emptySet(), geometry)
        for (dot in listOf(0, 500, 1_150)) {
            val base = dot * DotMeshBuilder.VERTICES_PER_DOT
            val center = vertex(mesh, base)
            for (k in 1..6) {
                val corner = vertex(mesh, base + k)
                assertEquals(0.0025, (corner - center).length(), 1e-6)
                assertEquals(0.0, (corner - center) dot center.normalized(), 1e-6)
            }
            // Each triangle winds counter-clockwise seen from outside: its normal points away from the center.
            for (tri in 0 until 6) {
                val t = (dot * 6 + tri) * 3
                val a = vertex(mesh, mesh.indices[t])
                val b = vertex(mesh, mesh.indices[t + 1])
                val c = vertex(mesh, mesh.indices[t + 2])
                assertTrue(((b - a) cross (c - a)) dot center > 0)
            }
        }
    }
}
