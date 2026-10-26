package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.RouteConfig
import com.uaybalam.globehop.core.config.ToolbarMode
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class RouteArcTest {
    private val geometry = GlobeGeometry.REFERENCE
    private val tijCun = RouteArcBuilder.arc(TestData.airport("TIJ").latLon, TestData.airport("CUN").latLon, geometry)

    private fun vertex(mesh: MeshData, i: Int) =
        Vec3(mesh.positions[i * 3].toDouble(), mesh.positions[i * 3 + 1].toDouble(), mesh.positions[i * 3 + 2].toDouble())

    @Test
    fun tijuanaToCancun() {
        assertEquals(3234.8, tijCun.km, 0.5)
        assertEquals(27.601, tijCun.midpoint.lat, 0.01)
        assertEquals(-101.139, tijCun.midpoint.lon, 0.01)
        assertEquals(0.0198, tijCun.heightM, 0.0001)
    }

    @Test
    fun newYorkToLondon() {
        val arc = RouteArcBuilder.arc(TestData.airport("JFK").latLon, TestData.airport("LHR").latLon, geometry)
        assertEquals(5539.8, arc.km, 0.5)
        assertEquals(52.215, arc.midpoint.lat, 0.01)
        assertEquals(-41.307, arc.midpoint.lon, 0.01)
        assertEquals(0.0233, arc.heightM, 0.0001)
    }

    @Test
    fun theArcRisesFromTheSurfaceToItsApex() {
        assertEquals(97, tijCun.pointCount)
        assertEquals(0.28, tijCun.point(0).length(), 1e-12)
        assertEquals(0.28, tijCun.point(96).length(), 1e-12)
        assertEquals(0.28 + tijCun.heightM, tijCun.point(48).length(), 1e-12)
    }

    @Test
    fun aShrunkArcKeepsItsWorldSizeOnAGrownGlobe() {
        // zoom-3d: on a globe grown 4×, L0Group's local meters are 4× larger in the world, so the arc's height and the
        // tube's radius shrink by 4 while the arc stays on the r0 sphere.
        val shrunk = RouteArcBuilder.arc(TestData.airport("TIJ").latLon, TestData.airport("CUN").latLon, geometry, shrink = 0.25)
        assertEquals(tijCun.heightM * 0.25, shrunk.heightM, 1e-12)
        assertEquals(0.28, shrunk.point(0).length(), 1e-12)
        assertEquals(0.28 + tijCun.heightM * 0.25, shrunk.point(48).length(), 1e-12)
        val tube = RouteArcBuilder.tube(shrunk, geometry = geometry, shrink = 0.25)
        val ring = (0 until 6).map { (vertex(tube, it) - shrunk.point(0)).length() }
        for (radius in ring) assertEquals(RouteConfig.ARC_TUBE_R_M * 0.25, radius, 1e-6)
    }

    @Test
    fun longRoutesTopOutAt3Centimeters() {
        val arc = RouteArcBuilder.arc(TestData.airport("SFO").latLon, TestData.airport("SIN").latLon, geometry)
        assertEquals(0.030, arc.heightM, 1e-12)
    }

    @Test
    fun theTubeHasSixSidesPerSegment() {
        val full = RouteArcBuilder.tube(tijCun, geometry = geometry)
        assertEquals(97 * 6, full.vertexCount)
        assertEquals(1_152, full.triangleCount)
        val partial = RouteArcBuilder.tube(tijCun, segments = 4, geometry = geometry)
        assertEquals(5 * 6, partial.vertexCount)
        assertEquals(48, partial.triangleCount)
        // A partial tube is the start of the full one.
        for (i in 0 until partial.vertexCount * 3) assertEquals(full.positions[i], partial.positions[i], 0f)
    }

    @Test
    fun tubeTrianglesFaceOutward() {
        val tube = RouteArcBuilder.tube(tijCun, geometry = geometry, windingCcw = true)
        for (t in 0 until tube.triangleCount) {
            val a = tube.indices[t * 3]
            val pa = vertex(tube, a)
            val face = (vertex(tube, tube.indices[t * 3 + 1]) - pa) cross (vertex(tube, tube.indices[t * 3 + 2]) - pa)
            val out = Vec3(tube.normals[a * 3].toDouble(), tube.normals[a * 3 + 1].toDouble(), tube.normals[a * 3 + 2].toDouble())
            assertTrue("triangle $t", (face dot out) > 0)
        }
    }

    @Test
    fun theLongestTubeStaysInsideTheVolume() {
        // An antipodal pair gets the full 3 cm; any rotation keeps the tube within its farthest vertex's distance.
        for (g in listOf(geometry, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            val tube = RouteArcBuilder.tube(RouteArcBuilder.arc(LatLon(10.0, 20.0), LatLon(-10.0, -160.0), g), geometry = g)
            val farthest = (0 until tube.vertexCount).maxOf { vertex(tube, it).length() }
            assertTrue("$g: $farthest", farthest + abs(g.contentCenterYM) <= g.boundsHalfM)
        }
    }

    @Test
    fun anAntipodalPairStillMakesAnArc() {
        val arc = RouteArcBuilder.arc(LatLon(0.0, 0.0), LatLon(0.0, 180.0), geometry)
        assertTrue(arc.points.all { it.isFinite() })
        for (i in 0 until arc.pointCount - 1) assertTrue("segment $i", (arc.point(i + 1) - arc.point(i)).length() > 1e-4)
        val tube = RouteArcBuilder.tube(arc, geometry = geometry)
        assertTrue(tube.positions.all { it.isFinite() } && tube.normals.all { it.isFinite() })
    }
}
