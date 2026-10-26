package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoomGeometryTest {
    private val geometry = GlobeGeometry.REFERENCE
    private val zoom = ZoomGeometry(geometry)

    private fun assertPose(expected: ZoomGeometry.Pose, actual: ZoomGeometry.Pose) {
        assertEquals(expected.scale, actual.scale, 1e-9)
        assertEquals(expected.centerZM, actual.centerZM, 1e-9)
    }

    private fun assertVec(expected: Vec3, actual: Vec3) {
        assertEquals(expected.x, actual.x, 1e-9)
        assertEquals(expected.y, actual.y, 1e-9)
        assertEquals(expected.z, actual.z, 1e-9)
    }

    @Test
    fun theGlobeLevelIsTheUnscaledSphere() {
        assertPose(ZoomGeometry.Pose(scale = 1.0, centerZM = 0.0), zoom.pose(0))
    }

    @Test
    fun eachCapIsTheSphereItsLensIsCutFrom() {
        // R_k = 0.30 m / sin θ_k, centered at the 0.20 m apex − R_k; the base sphere sinks 3 mm under it.
        for ((level, radius) in listOf(1 to 0.600, 2 to 1.728, 3 to 4.914)) {
            assertEquals(radius, zoom.radiusM(level), 5e-4)
            assertEquals(geometry.capApexZM - zoom.radiusM(level), zoom.centerZM(level), 1e-12)
            val pose = zoom.pose(level)
            assertEquals((zoom.radiusM(level) - GlobeConfig.BASE_SINK_M) / geometry.r0M, pose.scale, 1e-12)
            assertEquals(zoom.centerZM(level), pose.centerZM, 1e-12)
        }
    }

    @Test
    fun theGrowthStartsAndEndsOnTheLevels() {
        for (from in 0..3) {
            for (to in 0..3) {
                assertPose(zoom.pose(from), zoom.poseAt(from, to, 0.0))
                assertPose(zoom.pose(to), zoom.poseAt(from, to, 1.0))
            }
        }
    }

    @Test
    fun zoomingInOnlyGrows() {
        for (from in 0..2) {
            var last = zoom.poseAt(from, from + 1, 0.0).scale
            for (step in 1..STEPS) {
                val scale = zoom.poseAt(from, from + 1, step.toDouble() / STEPS).scale
                assertTrue("L$from→L${from + 1} step $step", scale >= last)
                last = scale
            }
        }
    }

    @Test
    fun theFrontStaysInsideTheVolume() {
        // The base sphere's front (center + radius) never leaves the volume's front bound while it grows (SP-05).
        for (from in 0..3) {
            for (to in 0..3) {
                for (step in 0..STEPS) {
                    val pose = zoom.poseAt(from, to, step.toDouble() / STEPS)
                    val front = pose.centerZM + pose.scale * geometry.r0M
                    assertTrue("L$from→L$to step $step: $front", front > 0 && front <= geometry.boundsHalfM)
                }
            }
        }
    }

    @Test
    fun aPatchShowsWhereItWasBuiltThenTurnsWithTheGlobe() {
        // L0Group draws its local point q at c + O(focus)·(s·q); the patch's transform maps a view point p to q.
        val foci = listOf(LatLon(0.0, 0.0), LatLon(51.47, -0.46), LatLon(-33.9, 151.2), LatLon(35.5, 179.9))
        val points = listOf(Vec3(0.0, 0.0, 0.2), Vec3(0.1, -0.2, 0.15), Vec3(-0.3, 0.3, -0.1))
        for (level in 0..3) {
            for (focus in foci) {
                val pose = zoom.pose(level)
                val patch = zoom.patchTransform(focus, pose)
                for (p in points) {
                    val local = patch.translation + patch.rotation.rotate(p * patch.scale)
                    val shown = Vec3(0.0, 0.0, pose.centerZM) + GlobeMath.orientation(focus).rotate(local * pose.scale)
                    assertVec(p, shown)
                }
            }
        }
    }

    private companion object {
        const val STEPS = 20
    }
}
