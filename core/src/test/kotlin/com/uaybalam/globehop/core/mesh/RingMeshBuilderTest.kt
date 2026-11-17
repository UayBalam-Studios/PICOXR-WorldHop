package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class RingMeshBuilderTest {
    private val geometry = GlobeGeometry.REFERENCE

    private fun vertex(mesh: MeshData, i: Int) =
        Vec3(mesh.positions[3 * i].toDouble(), mesh.positions[3 * i + 1].toDouble(), mesh.positions[3 * i + 2].toDouble())

    @Test
    fun anAnnulusIsFlatAtItsLiftBetweenItsRadii() {
        val mesh = RingMeshBuilder.annulus(0.01, 0.02, 0.003, segments = 12)
        assertEquals(24, mesh.vertexCount)
        assertEquals(24, mesh.triangleCount)
        for (i in 0 until mesh.vertexCount) {
            val p = vertex(mesh, i)
            assertEquals(0.003, p.y, 1e-7)
            assertEquals(if (i % 2 == 0) 0.01 else 0.02, hypot(p.x, p.z), 1e-7)
            assertEquals(1f, mesh.normals[3 * i + 1])
        }
    }

    @Test
    fun itFacesUp() {
        // Counter-clockwise seen from +y, so its front faces out of the globe once it stands there; clockwise flips it.
        for ((ccw, sign) in listOf(true to 1.0, false to -1.0)) {
            val mesh = RingMeshBuilder.annulus(0.01, 0.02, 0.0, segments = 12, windingCcw = ccw)
            for (t in 0 until mesh.triangleCount) {
                val (a, b, c) = (0..2).map { vertex(mesh, mesh.indices[3 * t + it]) }
                assertTrue("triangle $t, ccw=$ccw", ((b - a) cross (c - a)).y * sign > 0)
            }
        }
    }

    @Test
    fun theRadiiFollowTheLevelsDotRadius() {
        val l0 = RingMeshBuilder.radii(0, geometry)
        assertEquals(0.0025 * 3.6, l0.inner, 1e-12)
        assertEquals(0.0025 * 4.4, l0.outer, 1e-12)
        assertEquals(0.0025 * 7.0, l0.halo, 1e-12)
        assertEquals(0.0015, l0.lift, 1e-12)
        // On the device geometry (D41), at Close-up.
        val device = GlobeGeometry()
        val l3 = RingMeshBuilder.radii(3, device)
        assertEquals(0.0040 * 7.0 * device.scale, l3.halo, 1e-12)
        assertEquals(0.0015 * device.scale, l3.lift, 1e-12)
    }

    @Test
    fun itStandsWhereTheLevelDrawsTheAirport() {
        val sea = TestData.airport("SEA").latLon
        val l0 = RingMeshBuilder.stand(0, LatLon(0.0, 0.0), sea, geometry)!!
        assertEquals(geometry.r0M, l0.base.length(), 1e-12)
        val n = GlobeMath.unit(sea)
        assertEquals(1.0, l0.normal dot n, 1e-12)
        // At a cap, in view coordinates around its focus (the focus faces +z), and nowhere when the cap doesn't draw it.
        val cap = RingMeshBuilder.stand(3, sea, sea, geometry)!!
        assertEquals(LevelSpecs[3].surfaceRadiusM(geometry), cap.base.length(), 1e-9)
        assertEquals(1.0, cap.normal.z, 1e-9)
        assertNull(RingMeshBuilder.stand(3, sea, TestData.airport("HND").latLon, geometry))
    }

    @Test
    fun placedItLiesOverTheTangentPlane() {
        val sea = TestData.airport("SEA").latLon
        val stand = RingMeshBuilder.stand(0, LatLon(0.0, 0.0), sea, geometry)!!
        val radii = RingMeshBuilder.radii(0, geometry)
        val placed = RingMeshBuilder.placed(RingMeshBuilder.annulus(radii.outer, radii.halo, radii.lift), stand)
        for (i in 0 until placed.vertexCount) {
            val p = vertex(placed, i)
            assertEquals(geometry.r0M + radii.lift, p dot stand.normal, 1e-6)
            assertEquals(if (i % 2 == 0) radii.outer else radii.halo, (p - stand.base - stand.normal * radii.lift).length(), 1e-6)
            assertEquals(1.0, Vec3(placed.normals[3 * i].toDouble(), placed.normals[3 * i + 1].toDouble(), placed.normals[3 * i + 2].toDouble()) dot stand.normal, 1e-6)
        }
    }
}
