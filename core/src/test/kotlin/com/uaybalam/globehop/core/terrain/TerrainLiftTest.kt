package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.mesh.MeshData
import com.uaybalam.globehop.core.mesh.TerrainGlobeBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.exp

class TerrainLiftTest {
    private val geometry = GlobeGeometry()

    /** A 6,000 m mountain (σ = 1°) at (0, 0) on a 0.05° grid over ±16°, sea all round it. */
    private val heights: GlobeHeights by lazy {
        val ppd = 20.0
        val size = (32 * ppd).toInt()
        val codes =
            ByteArray(size * size) {
                val lat = 16.0 - (it / size + 0.5) / ppd
                val lon = -16.0 + (it % size + 0.5) / ppd
                TerrainCode.encode(6000.0 * exp(-(lat * lat + lon * lon) / 2.0)).toByte()
            }
        GlobeHeights(HeightField(codes, size, size, 16.0, -16.0, ppd, ppd))
    }

    @Test
    fun everyLevelRisesByTheSameFractionOfItsSphere() {
        for (level in LevelSpecs.ALL.indices) {
            val r = LevelSpecs[level].surfaceRadiusM(geometry)
            assertEquals(ReliefConfig.RISE * r / ReliefConfig.EARTH_RADIUS_M, TerrainLift.scale(level, geometry), 1e-15)
            assertEquals(4000 * TerrainLift.scale(level, geometry), TerrainLift.liftM(4000.0, level, geometry), 1e-12)
        }
        assertEquals(0.0, TerrainLift.liftM(-50.0, 3, geometry), 0.0)
        assertEquals(0.0, TerrainLift.liftM(4000.0, 3, geometry, rise = 0.0), 0.0)
    }

    @Test
    fun aMarkerStandsOnTheHighestLandWithinItsReach() {
        val at = LatLon(0.0, 2.0)
        assertEquals(ReliefConfig.LIFT_REACH * ReliefConfig.GLOBE_SPACING_DEG + 0.4, TerrainLift.reachDeg(0.4), 1e-12)
        assertEquals(heights.maxWithin(at.lat, at.lon, TerrainLift.reachDeg(0.4)), TerrainLift.heightM(heights, at, 0.4), 1e-9)
        // Further out reaches higher ground, never lower.
        assertTrue(TerrainLift.heightM(heights, at, 1.0) >= TerrainLift.heightM(heights, at, 0.0))
        assertTrue(TerrainLift.dotFootprintDeg(3, geometry) > 0.0)
    }

    @Test
    fun noTerrainGlobeVertexUnderAMarkerIsAboveIt() {
        // Markers on a 0.25° grid round the mountain, dots and labels reaching 1°, against every vertex of the terrain
        // globe within their footprint plus a triangle's span: the triangles under them, and the patch on those.
        val globe = TerrainGlobeBuilder.build(heights, radiusM = 1.0)
        val dirs = globe.mesh.normals
        var checked = 0
        for (footprint in listOf(TerrainLift.dotFootprintDeg(3, geometry), 1.0)) {
            val covers = cos(Math.toRadians(footprint + 1.42 * ReliefConfig.GLOBE_SPACING_DEG))
            for (i in -10..10) {
                for (j in -10..10) {
                    val at = LatLon(i * 0.25, j * 0.25)
                    val n = GlobeMath.unit(at)
                    val stand = TerrainLift.heightM(heights, at, footprint) * ReliefConfig.RISE / ReliefConfig.EARTH_RADIUS_M
                    for (v in 0 until globe.mesh.vertexCount) {
                        val d = Vec3(dirs[v * 3].toDouble(), dirs[v * 3 + 1].toDouble(), dirs[v * 3 + 2].toDouble())
                        if ((d dot n) < covers) continue
                        assertTrue("$at +$footprint°: vertex ${globe.relative[v]} over $stand", globe.relative[v] <= stand + 1e-9)
                        checked++
                    }
                }
            }
        }
        assertTrue(checked > 10_000)
    }

    @Test
    fun vertexHeightsAskOncePerMarker() {
        val n1 = GlobeMath.unit(10.0, 20.0)
        val n2 = GlobeMath.unit(-5.0, 40.0)
        val normals = FloatArray(4 * 3) { i -> (if (i < 9) n1 else n2).let { n -> floatArrayOf(n.x.toFloat(), n.y.toFloat(), n.z.toFloat())[i % 3] } }
        val mesh = MeshData(FloatArray(12), normals, FloatArray(8), IntArray(0))
        var calls = 0
        val heights = TerrainLift.vertexHeights(mesh) { n -> calls++; if (n.y > 0) 1000.0 else -50.0 }
        assertEquals(2, calls)
        assertEquals(listOf(1000f, 1000f, 1000f, 0f), heights.toList())
    }

    @Test
    fun liftedMovesEachVertexAlongItsNormal() {
        val radius = LevelSpecs[3].surfaceRadiusM(geometry)
        val dirs = listOf(GlobeMath.unit(1.0, 1.0), GlobeMath.unit(0.0, 20.0))
        val mesh =
            MeshData(
                FloatArray(6) { (dirs[it / 3] * radius).let { p -> floatArrayOf(p.x.toFloat(), p.y.toFloat(), p.z.toFloat())[it % 3] } },
                FloatArray(6) { dirs[it / 3].let { n -> floatArrayOf(n.x.toFloat(), n.y.toFloat(), n.z.toFloat())[it % 3] } },
                FloatArray(4),
                IntArray(0),
            )
        val out = FloatArray(6)
        TerrainLift.lifted(mesh, floatArrayOf(5000f, 0f), 3, geometry, out)
        assertEquals(radius + 5000 * TerrainLift.scale(3, geometry), Vec3(out[0].toDouble(), out[1].toDouble(), out[2].toDouble()).length(), 1e-6)
        // Wherever it is on the globe, a vertex on sea level stays on the sphere.
        assertEquals(radius, Vec3(out[3].toDouble(), out[4].toDouble(), out[5].toDouble()).length(), 1e-6)
    }
}
