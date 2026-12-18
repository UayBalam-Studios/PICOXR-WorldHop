package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.config.ReliefConfig
import com.uaybalam.worldhop.core.globe.ZoomGeometry
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.math.Vec3
import com.uaybalam.worldhop.core.terrain.GlobeHeights
import com.uaybalam.worldhop.core.terrain.HeightField
import com.uaybalam.worldhop.core.terrain.TerrainCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI

class TerrainGlobeBuilderTest {
    private val geometry = GlobeGeometry()
    private val world by lazy { GlobeHeights(TestData.terrainWorld) }
    private val terrainGlobe by lazy { TerrainGlobeBuilder.build(world, geometry.r0M) }

    private fun vertex(mesh: MeshData, v: Int) = Vec3(mesh.positions[v * 3].toDouble(), mesh.positions[v * 3 + 1].toDouble(), mesh.positions[v * 3 + 2].toDouble())

    @Test
    fun theGridHasAbout82000TrianglesAtOneDegree() {
        val mesh = terrainGlobe.mesh
        assertEquals(TerrainGlobeBuilder.triangleCount(TerrainGlobeBuilder.rows(1.0)), mesh.triangleCount)
        assertTrue("${mesh.triangleCount}", mesh.triangleCount in 81_000..84_000)
        assertTrue("${mesh.vertexCount}", mesh.vertexCount < 65_536)
    }

    @Test
    fun aPlainSphereCoversTheWholeGlobe() {
        // Without terrain: every vertex on the sphere, and the triangles' area the sphere's, 4πR², within its chords.
        val plain = TerrainGlobeBuilder.build(null, 1.0).mesh
        for (v in 0 until plain.vertexCount) assertEquals(1.0, vertex(plain, v).length(), 1e-6)
        var area = 0.0
        for (t in 0 until plain.triangleCount) {
            val a = vertex(plain, plain.indices[t * 3])
            area += ((vertex(plain, plain.indices[t * 3 + 1]) - a) cross (vertex(plain, plain.indices[t * 3 + 2]) - a)).length() / 2
        }
        assertEquals(4 * PI, area, 4 * PI * 0.001)
    }

    @Test
    fun trianglesFaceOutward() {
        val mesh = terrainGlobe.mesh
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
            assertTrue("triangle $t", (n dot (a + b + c)) > 0)
        }
        // Only the pole rows' slivers are degenerate: one for each segment of the rows beside the poles.
        val rows = TerrainGlobeBuilder.rows(ReliefConfig.GLOBE_SPACING_DEG)
        assertEquals(rows[1].lons.size - 1 + rows[rows.size - 2].lons.size - 1, degenerate)
    }

    @Test
    fun theSeamCopiesItsFirstVertexAndSpansTheTexture() {
        val mesh = terrainGlobe.mesh
        var start = 0
        for (row in TerrainGlobeBuilder.rows(ReliefConfig.GLOBE_SPACING_DEG)) {
            val last = start + row.lons.size - 1
            assertEquals(0.0, (vertex(mesh, start) - vertex(mesh, last)).length(), 1e-6)
            assertEquals(0f, mesh.uvs[start * 2], 1e-6f)
            assertEquals(1f, mesh.uvs[last * 2], 1e-6f)
            start = last + 1
        }
        assertEquals(mesh.vertexCount, start)
    }

    @Test
    fun landRisesBySmoothedHeightAndTheSeaStaysOnTheSphere() {
        val mesh = terrainGlobe.mesh
        val r = geometry.r0M
        var sea = 0
        var v = 0
        for (row in TerrainGlobeBuilder.rows(ReliefConfig.GLOBE_SPACING_DEG)) {
            for (lon in row.lons) {
                val h = world.at(row.lat, if (kotlin.math.abs(row.lat) >= 90.0) 0.0 else lon)
                assertEquals("${row.lat}, $lon", r * (1 + h * ReliefConfig.RISE / ReliefConfig.EARTH_RADIUS_M), vertex(mesh, v).length(), 1e-6)
                assertEquals(0.0, (vertex(mesh, v).normalized() - GlobeMath.unit(row.lat, lon)).length(), 1e-6)
                if (h < 1.0) sea++
                v++
            }
        }
        assertTrue(sea > mesh.vertexCount / 2)
        // Tibet stands well up: its plateau, smoothed over a degree, is over 4,000 m.
        assertTrue(world.at(32.0, 88.0) > 4000.0)
        assertTrue(terrainGlobe.relativeMax > 4000 * ReliefConfig.RISE / ReliefConfig.EARTH_RADIUS_M)
    }

    @Test
    fun theTallestTerrainStaysInsideEachLevelsVolume() {
        // SP-05 with the highest land the code holds everywhere, at each level's pose, from the content center.
        val ppd = 2.0
        val tallest = HeightField(ByteArray(720 * 360) { TerrainCode.encode(9000.0).toByte() }, 720, 360, 90.0, -180.0, ppd, ppd)
        val mesh = TerrainGlobeBuilder.build(GlobeHeights(tallest), geometry.r0M).mesh
        val zoom = ZoomGeometry(geometry)
        for (level in LevelSpecs.ALL.indices) {
            val scale = zoom.pose(level).scale
            val reach = scale * BoundsCheck.maxAbsCoordinate(mesh, offset = Vec3(0.0, geometry.contentCenterYM / scale, 0.0))
            assertTrue("L$level: $reach", reach <= LevelSpecs[level].boundsHalfM(geometry))
        }
    }

    @Test
    fun aMountainKeepsItsPlaceOnEveryRow() {
        // Each row's vertices sit at multiples of 360° / its count from −180°: the same wherever the globe is turned.
        for (row in TerrainGlobeBuilder.rows(2.0)) {
            val step = 360.0 / (row.lons.size - 1)
            row.lons.forEachIndexed { i, lon -> assertEquals(-180.0 + i * step, lon, 1e-9) }
        }
        assertEquals(LatLon(-90.0, 0.0).lat, TerrainGlobeBuilder.rows(2.0).first().lat, 0.0)
    }
}
