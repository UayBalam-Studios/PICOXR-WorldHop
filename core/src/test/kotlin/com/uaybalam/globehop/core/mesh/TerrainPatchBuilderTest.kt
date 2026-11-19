package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.terrain.HeightField
import com.uaybalam.globehop.core.terrain.TerrainCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.acos
import kotlin.math.ceil

class TerrainPatchBuilderTest {
    private val geometry = GlobeGeometry()

    /** A region grid over [box] at t1's 22.76 px a degree, each pixel's code from [meters] at its center. */
    private fun field(box: RegionBox, meters: (Double, Double) -> Double): HeightField {
        val ppd = 1024.0 / 45
        val w = ceil(box.lonSpan * ppd).toInt()
        val h = ceil(box.latSpan * ppd).toInt()
        val west = box.focus.lon - box.lonHalfDeg
        val codes = ByteArray(w * h) { TerrainCode.encode(meters(box.latMax - (it / w + 0.5) * box.latSpan / h, west + (it % w + 0.5) * box.lonSpan / w)).toByte() }
        return HeightField(codes, w, h, box.latMax, west, h / box.latSpan, w / box.lonSpan)
    }

    private fun vertex(mesh: MeshData, i: Int) = Vec3(mesh.positions[i * 3].toDouble(), mesh.positions[i * 3 + 1].toDouble(), mesh.positions[i * 3 + 2].toDouble())

    private fun normal(mesh: MeshData, i: Int) = Vec3(mesh.normals[i * 3].toDouble(), mesh.normals[i * 3 + 1].toDouble(), mesh.normals[i * 3 + 2].toDouble())

    private fun angleDeg(a: Vec3, b: Vec3) = Math.toDegrees(acos((a.normalized() dot b.normalized()).coerceIn(-1.0, 1.0)))

    private fun build(level: Int, focus: LatLon, meters: (Double, Double) -> Double = { _, _ -> 3000.0 }): TerrainPatch {
        val box = RegionBox.of(focus, level)
        return TerrainPatchBuilder.build(level, focus, field(box, meters), box, geometry)
    }

    @Test
    fun theTrianglesStayNearTenThousand() {
        // The base sphere draws under the patch (16,384) and Close-up's markers take about 12,200: PERF-07's 40,000.
        for (level in 1..3) {
            val limit = LevelSpecs[level].focusLatLimitDeg
            for (focus in listOf(LatLon(0.0, 0.0), LatLon(-22.0, -68.0), LatLon(limit, 120.0), LatLon(-limit, 179.9))) {
                val tris = build(level, focus).mesh.triangleCount
                assertTrue("L$level at $focus: $tris", tris <= if (level == 1) 7_000 else 11_000)
                assertTrue("L$level at $focus: $tris", tris >= if (level == 1) 4_000 else 8_500)
            }
        }
    }

    @Test
    fun theRimIsACircleAtThetaAndNothingRisesThere() {
        for (level in 1..3) {
            val focus = LatLon(-22.0, -68.0)
            val theta = LevelSpecs[level].thetaDeg!!
            val mesh = build(level, focus) { _, _ -> 6000.0 }.mesh
            val f = GlobeMath.unit(focus)
            var onRim = 0
            for (i in 0 until mesh.vertexCount) {
                val a = angleDeg(vertex(mesh, i), f)
                // Positions are floats: angles come back within 1e-4°.
                assertTrue("L$level vertex at $a", a <= theta + 1e-4)
                if (a > theta - 1e-4) {
                    onRim++
                    assertEquals(LevelSpecs[level].surfaceRadiusM(geometry), vertex(mesh, i).length(), 1e-6)
                }
            }
            assertTrue("L$level: $onRim rim vertices", onRim > 50)
        }
    }

    @Test
    fun waterAndTheFlatLevelsStayOnTheSphere() {
        val radius = { level: Int -> LevelSpecs[level].surfaceRadiusM(geometry) }
        val sea = build(3, LatLon(0.0, -150.0)) { _, _ -> -4000.0 }
        assertEquals(0.0, sea.riseMaxM, 0.0)
        for (i in 0 until sea.mesh.vertexCount) assertEquals(radius(3), vertex(sea.mesh, i).length(), 1e-6)
        // Region doesn't rise (RISE 0), whatever the land.
        val region = build(1, LatLon(30.0, 85.0)) { _, _ -> 5000.0 }
        for (i in 0 until region.mesh.vertexCount) assertEquals(radius(1), vertex(region.mesh, i).length(), 1e-6)
    }

    @Test
    fun landRisesRiseTimesItsHeight() {
        val patch = build(3, LatLon(20.0, 40.0)) { _, _ -> 4000.0 }
        val expected = TerrainCode.landMeters(TerrainCode.encode(4000.0)) * ReliefConfig.RISE[3] * LevelSpecs[3].surfaceRadiusM(geometry) / ReliefConfig.EARTH_RADIUS_M
        assertEquals(expected, patch.riseMaxM, 1e-6)
        // At the focus, the full rise along the vertex's own direction; its normal stays the sphere's.
        val f = GlobeMath.unit(20.0, 40.0)
        val center = (0 until patch.mesh.vertexCount).minBy { angleDeg(vertex(patch.mesh, it), f) }
        assertEquals(LevelSpecs[3].surfaceRadiusM(geometry) + expected, vertex(patch.mesh, center).length(), 1e-6)
        assertEquals(0.0, angleDeg(vertex(patch.mesh, center), normal(patch.mesh, center)), 1e-4)
    }

    @Test
    fun aMountainKeepsItsVerticesWhenTheFocusMoves() {
        // Two foci 1° apart: every vertex well inside both patches sits at the same place (no popping after a drag). The
        // region grid under them is resampled per focus, so heights may differ by far less than a tenth of a millimeter.
        val mountain = { lat: Double, lon: Double -> 6000.0 * kotlin.math.exp(-((lat + 20) * (lat + 20) + (lon + 68) * (lon + 68)) / 8.0) }
        val a = LatLon(-21.0, -68.5)
        val b = LatLon(-20.3, -67.6)
        val pa = build(3, a, mountain).mesh
        val pb = build(3, b, mountain).mesh
        val keyed = HashMap<Long, Vec3>()
        fun key(v: Vec3): Long {
            val n = v.normalized()
            return (Math.round(n.x * 1e6) * 31 + Math.round(n.y * 1e6)) * 31 + Math.round(n.z * 1e6)
        }
        val inner = LevelSpecs[3].thetaDeg!! * (1 - ReliefConfig.FEATHER) - 1.5
        for (i in 0 until pa.vertexCount) {
            val v = vertex(pa, i)
            if (angleDeg(v, GlobeMath.unit(a)) < inner && angleDeg(v, GlobeMath.unit(b)) < inner) keyed[key(v)] = v
        }
        var shared = 0
        for (i in 0 until pb.vertexCount) {
            val v = vertex(pb, i)
            val other = keyed[key(v)] ?: continue
            assertEquals(other.length(), v.length(), 1e-4)
            shared++
        }
        assertTrue("$shared shared vertices", shared > 2000)
    }

    @Test
    fun trianglesFaceOutward() {
        for (focus in listOf(LatLon(0.0, 0.0), LatLon(60.0, -179.5), LatLon(-75.0, 30.0))) {
            val mesh = build(3, focus).mesh
            var degenerate = 0
            for (t in 0 until mesh.triangleCount) {
                val a = vertex(mesh, mesh.indices[t * 3])
                val b = vertex(mesh, mesh.indices[t * 3 + 1])
                val c = vertex(mesh, mesh.indices[t * 3 + 2])
                val n = (b - a) cross (c - a)
                if (n.length() < 1e-12) {
                    degenerate++
                    continue
                }
                assertTrue("$focus triangle $t", (n dot (a + b + c)) > 0)
            }
            assertTrue("$focus: $degenerate degenerate", degenerate < mesh.triangleCount / 50)
        }
    }

    @Test
    fun thePatchCoversItsCapWithoutHolesOrOverlaps() {
        // Flat (all water), the triangles' area matches the cap's, 2πR²(1 − cos θ), at every level and latitude.
        for (level in 1..3) {
            val r = LevelSpecs[level].surfaceRadiusM(geometry)
            val theta = Math.toRadians(LevelSpecs[level].thetaDeg!!)
            val cap = 2 * Math.PI * r * r * (1 - kotlin.math.cos(theta))
            for (focus in listOf(LatLon(0.0, 0.0), LatLon(LevelSpecs[level].focusLatLimitDeg, -179.5), LatLon(-45.0, 100.0))) {
                val mesh = build(level, focus) { _, _ -> -100.0 }.mesh
                var area = 0.0
                for (t in 0 until mesh.triangleCount) {
                    val a = vertex(mesh, mesh.indices[t * 3])
                    val b = vertex(mesh, mesh.indices[t * 3 + 1])
                    val c = vertex(mesh, mesh.indices[t * 3 + 2])
                    area += ((b - a) cross (c - a)).length() / 2
                }
                assertEquals("L$level at $focus", 1.0, area / cap, 0.004)
            }
        }
    }

    @Test
    fun uvsStayInTheRegionTexture() {
        for (level in 1..3) {
            for (focus in listOf(LatLon(0.0, 179.9), LatLon(LevelSpecs[level].focusLatLimitDeg, -10.0), TestData.airport("LPB").latLon)) {
                val mesh = build(level, focus).mesh
                for (u in mesh.uvs) assertTrue("L$level at $focus: $u", u in -1e-6f..1.000001f)
            }
        }
    }

    @Test
    fun theTallestTerrainStaysInsideEachLevelsVolume() {
        // SP-05 with the highest possible land everywhere, turned to the focus as LevelDirector shows it.
        for (level in 1..3) {
            for (focus in listOf(LatLon(0.0, 0.0), LatLon(LevelSpecs[level].focusLatLimitDeg, 90.0), LatLon(-30.0, 179.9))) {
                val mesh = build(level, focus) { _, _ -> 9000.0 }.mesh
                val reach = BoundsCheck.maxAbsCoordinate(mesh, GlobeMath.orientation(focus), Vec3(0.0, geometry.contentCenterYM, 0.0))
                assertTrue("L$level at $focus: $reach", reach <= LevelSpecs[level].boundsHalfM(geometry))
            }
        }
    }
}
