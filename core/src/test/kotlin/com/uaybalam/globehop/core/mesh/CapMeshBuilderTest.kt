package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CapMeshBuilderTest {
    private val geometry = GlobeGeometry.REFERENCE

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
    fun theApexSitsOnTheLevelsSphere() {
        // zoom-3d: the patch lies on the whole sphere of radius R_k, centered at the content center: 0.45, 0.70, 1.00 m.
        for ((level, radius) in mapOf(1 to 0.45, 2 to 0.70, 3 to 1.00)) {
            val apex = vertex(build(level, LatLon(10.0, 20.0)), 0)
            assertEquals(0.0, apex.x, 1e-6)
            assertEquals(0.0, apex.y, 1e-6)
            assertEquals(radius, apex.z, 1e-6)
        }
    }

    @Test
    fun theEdgeRingIsThePatchRim() {
        // θ_k from the apex: about 0.48 m across at every level (R_k · sin θ_k), at z = R_k · cos θ_k.
        for ((level, z) in mapOf(1 to 0.3897, 2 to 0.6578, 3 to 0.9703)) {
            val mesh = build(level)
            val halfWidth = LevelSpecs[level].patchHalfWidthM(geometry)
            for (j in 0 until 64) {
                val edge = vertex(mesh, 1 + 23 * 64 + j)
                assertEquals("L$level", halfWidth * halfWidth, edge.x * edge.x + edge.y * edge.y, 1e-5)
                assertEquals("L$level", z, edge.z, 1e-4)
            }
        }
    }

    @Test
    fun capsStayInsideTheirVolume() {
        for (level in 1..3) assertTrue("L$level", BoundsCheck.isInside(build(level, LatLon(40.0, -73.0)), geometry, level = level))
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
