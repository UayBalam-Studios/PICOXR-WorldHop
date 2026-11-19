package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.GlobeLayoutConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.mesh.MeshData
import com.uaybalam.globehop.core.mesh.TerrainPatchBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.asin
import kotlin.math.exp
import kotlin.math.sqrt

class TerrainLiftTest {
    private val geometry = GlobeGeometry()

    /** A 6,000 m mountain (σ = 1°) at (0, 0) on a 0.05° grid over ±16°: a stand-in for both t0 and a region. */
    private val mountain: HeightField by lazy {
        val ppd = 20.0
        val size = (32 * ppd).toInt()
        val codes =
            ByteArray(size * size) {
                val lat = 16.0 - (it / size + 0.5) / ppd
                val lon = -16.0 + (it % size + 0.5) / ppd
                TerrainCode.encode(6000.0 * exp(-(lat * lat + lon * lon) / 2.0)).toByte()
            }
        HeightField(codes, size, size, 16.0, -16.0, ppd, ppd)
    }

    @Test
    fun theFeatherFadesTheOuterFifteenPercent() {
        assertEquals(1.0, TerrainLift.feather(0.0, 14.0), 0.0)
        assertEquals(1.0, TerrainLift.feather(14.0 * 0.85, 14.0), 1e-9)
        assertEquals(0.5, TerrainLift.feather(14.0 * 0.925, 14.0), 1e-9)
        assertEquals(0.0, TerrainLift.feather(14.0, 14.0), 0.0)
        assertEquals(0.0, TerrainLift.feather(30.0, 14.0), 0.0)
    }

    @Test
    fun onlyAreaAndCloseUpRise() {
        val peak = LatLon(0.0, 0.0)
        assertEquals(0.0, TerrainLift.heightM(mountain, peak, 0), 0.0)
        assertEquals(0.0, TerrainLift.heightM(mountain, peak, 1), 0.0)
        for (level in 2..3) {
            val h = TerrainLift.heightM(mountain, peak, level)
            assertEquals(mountain.maxLandWithin(0.0, 0.0, ReliefConfig.LIFT_REACH * ReliefConfig.CAP_SPACING_DEG[level]) * ReliefConfig.LIFT_MARGIN, h, 1e-6)
        }
        // At Close-up a meter of terrain rises RISE · 0.933 / 6,371,009 m.
        assertEquals(ReliefConfig.RISE[3] * LevelSpecs[3].surfaceRadiusM(geometry) / ReliefConfig.EARTH_RADIUS_M, TerrainLift.scale(3, geometry), 1e-15)
    }

    @Test
    fun aLiftFollowsThePatchsFeather() {
        val focus = GlobeMath.unit(0.0, 0.0)
        val h = 4000.0
        val full = h * TerrainLift.scale(3, geometry)
        assertEquals(full, TerrainLift.liftM(h, focus, focus, 3, geometry), 1e-12)
        assertEquals(0.0, TerrainLift.liftM(h, GlobeMath.unit(0.0, 14.0), focus, 3, geometry), 1e-12)
        assertEquals(0.0, TerrainLift.liftM(h, GlobeMath.unit(0.0, 30.0), focus, 3, geometry), 0.0)
        assertEquals(0.0, TerrainLift.liftM(h, focus, focus, 1, geometry), 0.0)
    }

    @Test
    fun noPatchVertexRisesAboveAMarkerOverIt() {
        // Markers on a 0.25° grid round the mountain, each against the patch vertices that can reach it.
        val focusAt = LatLon(0.0, 0.0)
        val box = RegionBox.of(focusAt, 3)
        val patch = TerrainPatchBuilder.build(3, focusAt, mountain, box, geometry).mesh
        val focus = GlobeMath.unit(focusAt)
        val radius = LevelSpecs[3].surfaceRadiusM(geometry)
        val reach = Math.toRadians(1.5 * ReliefConfig.CAP_SPACING_DEG[3])
        var checked = 0
        for (i in -12..12) {
            for (j in -12..12) {
                val at = LatLon(i * 0.25, j * 0.25)
                val n = GlobeMath.unit(at)
                val lift = TerrainLift.liftM(TerrainLift.heightM(mountain, at, 3), n, focus, 3, geometry)
                for (v in 0 until patch.vertexCount) {
                    val p = Vec3(patch.positions[v * 3].toDouble(), patch.positions[v * 3 + 1].toDouble(), patch.positions[v * 3 + 2].toDouble())
                    val pn = p.normalized()
                    if ((pn dot n) < kotlin.math.cos(reach)) continue
                    assertTrue("$at: vertex ${p.length() - radius} over lift $lift", p.length() - radius <= lift + 1e-6)
                    checked++
                }
            }
        }
        assertTrue(checked > 1000)
    }

    @Test
    fun aMarkerNearTheRimStaysOverTheTerrainItCovers() {
        // A mountain 12.6° from the focus, in the feather band (11.9°–14° at Close-up): the terrain on its focus side
        // fades less than a marker's own spot, so each marker's feather is taken where its reach comes nearest the
        // focus. Dots, and labels reaching 1°, on a 0.25° grid round it, against every patch vertex they cover.
        val ppd = 20.0
        val width = (48 * ppd).toInt()
        val height = (32 * ppd).toInt()
        val codes =
            ByteArray(width * height) {
                val lat = 16.0 - (it / width + 0.5) / ppd
                val lon = -16.0 + (it % width + 0.5) / ppd - 12.6
                TerrainCode.encode(6000.0 * exp(-(lat * lat + lon * lon) / 2.0)).toByte()
            }
        val field = HeightField(codes, width, height, 16.0, -16.0, ppd, ppd)
        val focusAt = LatLon(0.0, 0.0)
        val patch = TerrainPatchBuilder.build(3, focusAt, field, RegionBox.of(focusAt, 3), geometry).mesh
        val focus = GlobeMath.unit(focusAt)
        val radius = LevelSpecs[3].surfaceRadiusM(geometry)
        var checked = 0
        for (extra in listOf(0.0, 1.0)) {
            val covers = Math.toRadians(extra + 1.5 * ReliefConfig.CAP_SPACING_DEG[3])
            for (i in -8..8) {
                for (j in -8..8) {
                    val at = LatLon(i * 0.25, 12.6 + j * 0.25)
                    val n = GlobeMath.unit(at)
                    val stand = TerrainLift.stand(field, at, 3, extra)
                    val lift = TerrainLift.liftM(stand.heightM, n, focus, 3, geometry, reachDeg = stand.reachDeg)
                    for (v in 0 until patch.vertexCount) {
                        val p = Vec3(patch.positions[v * 3].toDouble(), patch.positions[v * 3 + 1].toDouble(), patch.positions[v * 3 + 2].toDouble())
                        if ((p.normalized() dot n) < kotlin.math.cos(covers)) continue
                        assertTrue("$at +$extra°: vertex ${p.length() - radius} over lift $lift", p.length() - radius <= lift + 1e-6)
                        checked++
                    }
                }
            }
        }
        assertTrue(checked > 1000)
    }

    @Test
    fun aReachTakesTheFeatherNearerTheFocus() {
        val focus = GlobeMath.unit(0.0, 0.0)
        val n = GlobeMath.unit(0.0, 13.0)
        val full = 4000.0 * TerrainLift.scale(3, geometry)
        // 13° is in the feather band; a 2° reach takes it at 11°, inside, where nothing fades.
        assertTrue(TerrainLift.liftM(4000.0, n, focus, 3, geometry) < full / 2)
        assertEquals(full, TerrainLift.liftM(4000.0, n, focus, 3, geometry, reachDeg = 2.0), 1e-12)
        assertEquals(TerrainLift.reachDeg(3, 1.0), ReliefConfig.LIFT_REACH * ReliefConfig.CAP_SPACING_DEG[3] + 1.0, 1e-12)
        assertEquals(0.0, TerrainLift.reachDeg(0, 1.0), 0.0)
    }

    @Test
    fun vertexStandsAskOncePerMarker() {
        val n1 = GlobeMath.unit(10.0, 20.0)
        val n2 = GlobeMath.unit(-5.0, 40.0)
        val normals = FloatArray(4 * 3) { i -> (if (i < 9) n1 else n2).let { n -> floatArrayOf(n.x.toFloat(), n.y.toFloat(), n.z.toFloat())[i % 3] } }
        val mesh = MeshData(FloatArray(12), normals, FloatArray(8), IntArray(0))
        var calls = 0
        val stands = TerrainLift.vertexStands(mesh) { n -> calls++; if (n.y > 0) TerrainLift.Stand(1000.0, 1.5) else TerrainLift.Stand(-50.0, 0.7) }
        assertEquals(2, calls)
        assertEquals(listOf(1000f, 1000f, 1000f, 0f), stands.heights.toList())
        assertEquals(listOf(1.5f, 1.5f, 1.5f, 0.7f), stands.reaches.toList())
    }

    @Test
    fun reliftMovesEachVertexAlongItsNormal() {
        val focus = GlobeMath.unit(0.0, 0.0)
        val near = GlobeMath.unit(1.0, 1.0)
        val off = GlobeMath.unit(0.0, 20.0)
        val radius = LevelSpecs[3].surfaceRadiusM(geometry)
        val dirs = listOf(near, off)
        val mesh =
            MeshData(
                FloatArray(6) { (dirs[it / 3] * radius).let { p -> floatArrayOf(p.x.toFloat(), p.y.toFloat(), p.z.toFloat())[it % 3] } },
                FloatArray(6) { dirs[it / 3].let { n -> floatArrayOf(n.x.toFloat(), n.y.toFloat(), n.z.toFloat())[it % 3] } },
                FloatArray(4),
                IntArray(0),
            )
        val out = FloatArray(6)
        TerrainLift.relift(mesh, TerrainLift.VertexStands(floatArrayOf(5000f, 5000f), floatArrayOf(0f, 0f)), focus, 3, geometry, out)
        val lifted = Vec3(out[0].toDouble(), out[1].toDouble(), out[2].toDouble())
        assertEquals(radius + 5000 * TerrainLift.scale(3, geometry), lifted.length(), 1e-6)
        // 20° off the focus is off the patch: unmoved.
        assertEquals(radius, Vec3(out[3].toDouble(), out[4].toDouble(), out[5].toDouble()).length(), 1e-6)
    }

    @Test
    fun pickingOnTheSphereStaysInsideThePickRadius() {
        // A pinch lands on R_k where the line of sight to a lifted marker crosses it, off the marker's airport by the
        // lift's parallax. The worst case: the highest lift a marker gets (LAND_MAX_M × LIFT_MARGIN), feathered like the
        // patch, seen from the viewer at every angle out to the patch's rim. Within half the pick radius the airport
        // stays a candidate with the other half left for the hand's own aim (about 132 km of 277 at ×40, 48 at ×15).
        val radius = LevelSpecs[3].surfaceRadiusM(geometry)
        val height = ReliefConfig.LAND_MAX_M * ReliefConfig.LIFT_MARGIN
        val eye = Vec3(0.0, 0.0, GlobeLayoutConfig.VIEW_DISTANCE_M)
        val focus = Vec3(0.0, 0.0, 1.0)
        var worstKm = 0.0
        val steps = 200
        for (i in 0..steps) {
            val angle = Math.toRadians(LevelSpecs[3].thetaDeg!! * i / steps)
            val n = Vec3(kotlin.math.sin(angle), 0.0, kotlin.math.cos(angle))
            val point = n * (radius + TerrainLift.liftM(height, n, focus, 3, geometry))
            // Where the eye's ray through the lifted point meets R_k.
            val dir = (point - eye).normalized()
            val b = eye dot dir
            val t = -b - sqrt(b * b - ((eye dot eye) - radius * radius))
            val hit = (eye + dir * t).normalized()
            worstKm = maxOf(worstKm, asin((hit cross n).length().coerceAtMost(1.0)) * GlobeMath.EARTH_RADIUS_KM)
        }
        assertTrue("$worstKm km", worstKm < LevelSpecs[3].pickRadiusKm(geometry) / 2)
    }
}
