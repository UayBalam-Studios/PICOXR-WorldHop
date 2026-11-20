package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.terrain.GlobeHeights
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.cos

class PatchDrapeTest {
    private val geometry = GlobeGeometry()
    private val terrainGlobe by lazy { TerrainGlobeBuilder.build(GlobeHeights(TestData.terrainWorld), geometry.r0M) }
    private val plainGlobe by lazy { TerrainGlobeBuilder.build(null, geometry.r0M) }

    /** The Andes over La Paz, Tibet, and a high latitude in the Rockies' north. */
    private val foci = listOf(LatLon(-16.5, -68.2), LatLon(32.0, 88.0), LatLon(55.0, -120.0))

    private fun vertex(mesh: MeshData, v: Int) = Vec3(mesh.positions[v * 3].toDouble(), mesh.positions[v * 3 + 1].toDouble(), mesh.positions[v * 3 + 2].toDouble())

    private fun angleDeg(a: Vec3, b: Vec3) = Math.toDegrees(acos((a.normalized() dot b.normalized()).coerceIn(-1.0, 1.0)))

    /** [globe]'s triangles with a corner within [deg] of [focus]. */
    private fun trianglesNear(globe: TerrainGlobe, focus: LatLon, deg: Double): List<Int> {
        val mesh = globe.mesh
        val f = GlobeMath.unit(focus)
        val near = cos(Math.toRadians(deg))
        return (0 until mesh.triangleCount).filter { t -> (0..2).any { (vertex(mesh, mesh.indices[t * 3 + it]).normalized() dot f) >= near } }
    }

    /** How far from the center the ray along [d] meets [globe]'s surface, scaled by [scale], among [triangles]. */
    private fun surfaceAlong(globe: TerrainGlobe, triangles: List<Int>, d: Vec3, scale: Double): Double? {
        val mesh = globe.mesh
        val near = cos(Math.toRadians(3.0))
        for (t in triangles) {
            val ia = mesh.indices[t * 3]
            if ((vertex(mesh, ia).normalized() dot d) < near) continue
            val a = vertex(mesh, ia) * scale
            val b = vertex(mesh, mesh.indices[t * 3 + 1]) * scale
            val c = vertex(mesh, mesh.indices[t * 3 + 2]) * scale
            // Möller–Trumbore from the center.
            val e1 = b - a
            val e2 = c - a
            val p = d cross e2
            val det = e1 dot p
            if (abs(det) < 1e-15) continue
            val u = ((a * -1.0) dot p) / det
            val q = (a * -1.0) cross e1
            val v = (d dot q) / det
            if (u < -1e-9 || v < -1e-9 || u + v > 1 + 1e-9) continue
            val dist = (e2 dot q) / det
            if (dist > 0) return dist
        }
        return null
    }

    @Test
    fun thePatchLiesOnTheTerrainGlobeScaledOntoItsSphere() {
        // Every part of the patch is on a globe triangle, so the globe, shown BASE_SINK_M lower, never pokes through.
        for (level in 1..3) {
            val scale = LevelSpecs[level].surfaceRadiusM(geometry) / terrainGlobe.radiusM
            for (focus in foci) {
                val mesh = PatchDrape.build(level, focus, terrainGlobe, geometry = geometry).mesh
                val triangles = trianglesNear(terrainGlobe, focus, LevelSpecs[level].thetaDeg!! + 3)
                val step = maxOf(1, mesh.vertexCount / 150)
                for (v in 0 until mesh.vertexCount step step) {
                    val p = vertex(mesh, v)
                    val surface = surfaceAlong(terrainGlobe, triangles, p.normalized(), scale)
                    assertNotNull("L$level at $focus, vertex $v", surface)
                    assertEquals("L$level at $focus, vertex $v", surface!!, p.length(), 1e-6)
                }
            }
        }
    }

    @Test
    fun everyVertexIsWithinThetaOfTheFocus() {
        for (level in 1..3) {
            val theta = LevelSpecs[level].thetaDeg!!
            for (focus in foci) {
                val mesh = PatchDrape.build(level, focus, terrainGlobe, geometry = geometry).mesh
                val f = GlobeMath.unit(focus)
                for (v in 0 until mesh.vertexCount) assertTrue("L$level at $focus", angleDeg(vertex(mesh, v), f) <= theta + 1e-6)
            }
        }
    }

    @Test
    fun aPlainPatchCoversTheCap() {
        // On a plain sphere the parts' area lies between the cap's at θ − 1° (the parts' steps on the rim) and at θ.
        for (level in 1..3) {
            val theta = Math.toRadians(LevelSpecs[level].thetaDeg!!)
            val r = LevelSpecs[level].surfaceRadiusM(geometry)
            for (focus in foci) {
                val mesh = PatchDrape.build(level, focus, plainGlobe, geometry = geometry).mesh
                var area = 0.0
                for (t in 0 until mesh.triangleCount) {
                    val a = vertex(mesh, mesh.indices[t * 3])
                    area += ((vertex(mesh, mesh.indices[t * 3 + 1]) - a) cross (vertex(mesh, mesh.indices[t * 3 + 2]) - a)).length() / 2
                }
                val cap = { angle: Double -> 2 * PI * r * r * (1 - cos(angle)) }
                assertTrue("L$level at $focus: $area", area <= cap(theta) && area >= cap(theta - Math.toRadians(1.0)))
            }
        }
    }

    @Test
    fun aMountainKeepsItsVerticesWhenThePatchMoves() {
        // Two foci 1° apart: every vertex of the first well inside the second patch is in it, bit for bit.
        val a = LatLon(-16.5, -68.2)
        val b = LatLon(-15.7, -67.6)
        for (level in 1..3) {
            val theta = LevelSpecs[level].thetaDeg!!
            val first = PatchDrape.build(level, a, terrainGlobe, geometry = geometry).mesh
            val second = PatchDrape.build(level, b, terrainGlobe, geometry = geometry).mesh
            val seen = HashSet<Triple<Float, Float, Float>>()
            for (v in 0 until second.vertexCount) seen += Triple(second.positions[v * 3], second.positions[v * 3 + 1], second.positions[v * 3 + 2])
            val fb = GlobeMath.unit(b)
            var checked = 0
            for (v in 0 until first.vertexCount) {
                if (angleDeg(vertex(first, v), fb) > theta - 3) continue
                assertTrue("L$level vertex $v", Triple(first.positions[v * 3], first.positions[v * 3 + 1], first.positions[v * 3 + 2]) in seen)
                checked++
            }
            assertTrue(checked > 100)
        }
    }

    @Test
    fun theTrianglesStayNearTenThousand() {
        for (level in 1..3) {
            for (focus in foci) {
                val tris = PatchDrape.build(level, focus, terrainGlobe, geometry = geometry).mesh.triangleCount
                assertTrue("L$level at $focus: $tris", tris in 4_000..12_500)
            }
        }
    }

    @Test
    fun trianglesFaceOutwardAndTheRiseIsTheHighestVertex() {
        for (focus in foci) {
            val patch = PatchDrape.build(3, focus, terrainGlobe, geometry = geometry)
            val mesh = patch.mesh
            val r = LevelSpecs[3].surfaceRadiusM(geometry)
            for (t in 0 until mesh.triangleCount) {
                val a = vertex(mesh, mesh.indices[t * 3])
                val b = vertex(mesh, mesh.indices[t * 3 + 1])
                val c = vertex(mesh, mesh.indices[t * 3 + 2])
                assertTrue("$focus triangle $t", (((b - a) cross (c - a)) dot (a + b + c)) > 0)
            }
            val highest = (0 until mesh.vertexCount).maxOf { vertex(mesh, it).length() } - r
            assertEquals(highest, patch.riseMaxM, 1e-6)
        }
        // The Andes and Tibet stand well up at Close-up.
        assertTrue(PatchDrape.build(3, LatLon(32.0, 88.0), terrainGlobe, geometry = geometry).riseMaxM > 0.02)
    }
}
