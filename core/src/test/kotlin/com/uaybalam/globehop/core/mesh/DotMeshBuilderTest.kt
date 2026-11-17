package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DotMeshBuilderTest {
    private val geometry = GlobeGeometry.REFERENCE

    /** Each tier's sprite in its own quarter of the atlas, so a test can tell them apart. */
    private val sprites =
        mapOf(
            Tier.T1 to AtlasCell(0f, 0f, 0.25f, 0.25f),
            Tier.T2 to AtlasCell(0.25f, 0f, 0.5f, 0.25f),
            Tier.T3 to AtlasCell(0.5f, 0f, 0.75f, 0.25f),
        )

    private fun vertex(mesh: MeshData, i: Int) =
        Vec3(mesh.positions[i * 3].toDouble(), mesh.positions[i * 3 + 1].toDouble(), mesh.positions[i * 3 + 2].toDouble())

    private fun normal(mesh: MeshData, i: Int) =
        Vec3(mesh.normals[i * 3].toDouble(), mesh.normals[i * 3 + 1].toDouble(), mesh.normals[i * 3 + 2].toDouble())

    private fun center(mesh: MeshData, dot: Int): Vec3 {
        val base = dot * DotMeshBuilder.VERTICES_PER_DOT
        return (vertex(mesh, base) + vertex(mesh, base + 1) + vertex(mesh, base + 2) + vertex(mesh, base + 3)) * 0.25
    }

    @Test
    fun everyAirportOfTheLevelsTiersOverTheWholeSphere() {
        // D42: 1,151 large airports at the Globe level, plus 2,093 medium at Region, plus 889 small at Area and Close-up.
        val expected = listOf(1_151, 3_244, 4_133, 4_133)
        for (level in 0..3) {
            val mesh = DotMeshBuilder.layer(TestData.index, level, emptySet(), sprites, geometry)
            assertEquals("L$level", expected[level] * 4, mesh.vertexCount)
            assertEquals("L$level", expected[level] * 2, mesh.triangleCount)
        }
    }

    @Test
    fun fromAndToGetPinsInstead() {
        val mesh = DotMeshBuilder.layer(TestData.index, 0, setOf("HNL", "CUN"), sprites, geometry)
        assertEquals(1_149 * 4, mesh.vertexCount)
        assertEquals(1_149 * 2, mesh.triangleCount)
    }

    @Test
    fun centersSitJustAboveTheLevelsSphere() {
        for (level in 0..3) {
            val mesh = DotMeshBuilder.layer(TestData.index, level, emptySet(), sprites, geometry)
            val radius = LevelSpecs[level].surfaceRadiusM(geometry) + GlobeConfig.DOT_LIFT_M
            for (dot in listOf(0, 700, mesh.vertexCount / 4 - 1)) assertEquals("L$level dot $dot", radius, center(mesh, dot).length(), 1e-6)
        }
    }

    @Test
    fun quadsAreFlatAndFaceOutward() {
        val mesh = DotMeshBuilder.layer(TestData.index, 0, emptySet(), sprites, geometry)
        // A Globe-level (T1) quad's half side keeps FR-13's disc radius once the sprite's margin is taken out.
        val half = 0.0025 / GlobeConfig.DOT_SPRITE_FILL
        for (dot in listOf(0, 500, 1_150)) {
            val base = dot * DotMeshBuilder.VERTICES_PER_DOT
            val c = center(mesh, dot)
            for (k in 0 until 4) {
                val offset = vertex(mesh, base + k) - c
                assertEquals(half * Math.sqrt(2.0), offset.length(), 1e-6)
                assertEquals(0.0, offset dot c.normalized(), 1e-6)
            }
            for (tri in 0 until 2) {
                val t = (dot * 2 + tri) * 3
                val a = vertex(mesh, mesh.indices[t])
                val b = vertex(mesh, mesh.indices[t + 1])
                val d = vertex(mesh, mesh.indices[t + 2])
                assertTrue(((b - a) cross (d - a)) dot c > 0)
            }
        }
    }

    @Test
    fun normalsCarryTheAirportsDirection() {
        val mesh = DotMeshBuilder.layer(TestData.index, 1, emptySet(), sprites, geometry)
        for (dot in listOf(0, 1_000, 3_243)) {
            val c = center(mesh, dot).normalized()
            for (k in 0 until 4) assertEquals(1.0, normal(mesh, dot * 4 + k) dot c, 1e-6)
        }
        // The first T1 dot's normal is its airport's direction exactly.
        val first = TestData.index.tier(Tier.T1).first()
        val firstT1 = 3_244 - 1_151
        assertEquals(1.0, normal(mesh, firstT1 * 4) dot GlobeMath.unit(first.latLon), 1e-6)
    }

    @Test
    fun smallAirportsComeFirstAndShowTheirTiersSprite() {
        val mesh = DotMeshBuilder.layer(TestData.index, 2, emptySet(), sprites, geometry, flipV = false)
        // T3 (889), then T2 (2,093), then T1 (1,151): larger dots draw over smaller ones.
        assertEquals(0.5f, mesh.uvs[0], 0f)
        assertEquals(0.25f, mesh.uvs[889 * 4 * 2], 0f)
        assertEquals(0f, mesh.uvs[(889 + 2_093) * 4 * 2], 0f)
        // Top-left, top-right, bottom-left, bottom-right of the T3 cell.
        val uv = mesh.uvs.copyOfRange(0, 8).toList()
        assertEquals(listOf(0.5f, 0f, 0.75f, 0f, 0.5f, 0.25f, 0.75f, 0.25f), uv)
        val flipped = DotMeshBuilder.layer(TestData.index, 2, emptySet(), sprites, geometry)
        assertEquals(1f, flipped.uvs[1], 0f)
        assertEquals(0.75f, flipped.uvs[5], 0f)
    }
}
