package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CapMeshBuilderTest {
    private val geometry = GlobeGeometry.REFERENCE
    private val edgeZ = mapOf(1 to 0.1196, 2 to 0.1738, 3 to 0.1908)

    private fun build(level: Int, focus: LatLon = LatLon(0.0, 0.0), flipV: Boolean = false) =
        CapMeshBuilder.build(level, focus, geometry = geometry, flipV = flipV, windingCcw = true)

    private fun vertex(mesh: MeshData, i: Int) =
        Vec3(mesh.positions[i * 3].toDouble(), mesh.positions[i * 3 + 1].toDouble(), mesh.positions[i * 3 + 2].toDouble())

    @Test
    fun everyCapHasTheSameTopology() {
        for (level in 1..3) {
            val mesh = build(level)
            assertEquals(1_537, mesh.vertexCount)
            assertEquals(3_008, mesh.triangleCount)
        }
    }

    @Test
    fun theApexSitsAt20Centimeters() {
        for (level in 1..3) {
            val apex = vertex(build(level, LatLon(10.0, 20.0)), 0)
            assertEquals(0.0, apex.x, 1e-6)
            assertEquals(0.0, apex.y, 1e-6)
            assertEquals(0.20, apex.z, 1e-6)
        }
    }

    @Test
    fun theEdgeRingIsThe30CentimeterCircle() {
        for ((level, z) in edgeZ) {
            val mesh = build(level)
            for (j in 0 until 64) {
                val edge = vertex(mesh, 1 + 23 * 64 + j)
                assertEquals("L$level", 0.30 * 0.30, edge.x * edge.x + edge.y * edge.y, 1e-5)
                assertEquals("L$level", z, edge.z, 1e-4)
            }
        }
    }

    @Test
    fun capsStayInsideTheVolume() {
        for (level in 1..3) assertTrue("L$level", BoundsCheck.isInside(build(level, LatLon(40.0, -73.0)), geometry))
    }

    @Test
    fun normalsFaceTheUser() {
        for (level in 1..3) {
            val normals = build(level).normals
            for (v in 0 until normals.size / 3) assertTrue("L$level vertex $v", normals[v * 3 + 2] > 0f)
        }
    }

    @Test
    fun trianglesWindCounterClockwiseSeenFromTheUser() {
        val mesh = build(2)
        for (t in 0 until mesh.triangleCount) {
            val a = vertex(mesh, mesh.indices[t * 3])
            val b = vertex(mesh, mesh.indices[t * 3 + 1])
            val c = vertex(mesh, mesh.indices[t * 3 + 2])
            assertTrue("triangle $t", ((b - a) cross (c - a)).z > 0)
        }
    }

    @Test
    fun theFocusMapsToTheMiddleOfTheRegionTexture() {
        val uvs = build(2, LatLon(51.47, -0.46)).uvs
        assertEquals(0.5f, uvs[0], 1e-6f)
        assertEquals(0.5f, uvs[1], 1e-6f)
    }

    @Test
    fun uvsStayInsideTheRegionTexture() {
        for (level in 1..3) {
            for (focus in listOf(LatLon(0.0, 0.0), LatLon(59.0, 179.0), LatLon(-59.0, -179.0))) {
                for (uv in build(level, focus, flipV = true).uvs) assertTrue("L$level at $focus: $uv", uv in 0f..1f)
            }
        }
    }
}
