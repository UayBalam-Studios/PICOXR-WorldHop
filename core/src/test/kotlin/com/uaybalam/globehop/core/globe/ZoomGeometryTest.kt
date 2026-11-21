package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZoomGeometryTest {
    private val geometry = GlobeGeometry.REFERENCE
    private val zoom = ZoomGeometry(geometry)

    @Test
    fun theGlobeLevelIsTheUnscaledSphereInTheBaseVolume() {
        assertEquals(1.0, zoom.pose(0).scale, 1e-12)
        assertEquals(0.70, zoom.volumeM(0), 1e-12)
    }

    @Test
    fun eachLevelGrowsTheGlobeAndItsVolume() {
        // zoom-3d, re-spaced in D41: 0.33, 0.39 and 0.46 reference spheres in 0.80, 0.92 and 1.06 volumes (D46: room for
        // the terrain). Since D48 the globe itself is the level's sphere, R_k exactly: no detail patch to sink under.
        for ((level, radius, volume) in listOf(Triple(1, 0.33, 0.80), Triple(2, 0.39, 0.92), Triple(3, 0.46, 1.06))) {
            assertEquals(radius, zoom.radiusM(level), 1e-12)
            assertEquals(volume, zoom.volumeM(level), 1e-12)
            assertEquals(radius / geometry.r0M, zoom.pose(level).scale, 1e-12)
        }
    }

    @Test
    fun theWholeSphereFitsItsVolumeAtEveryLevel() {
        for (level in 0..3) {
            assertTrue("L$level", zoom.radiusM(level) <= LevelSpecs[level].boundsHalfM(geometry))
        }
    }

    @Test
    fun theGrowthStartsAndEndsOnTheLevels() {
        for (from in 0..3) {
            for (to in 0..3) {
                assertEquals(zoom.pose(from).scale, zoom.poseAt(from, to, 0.0).scale, 1e-9)
                assertEquals(zoom.pose(to).scale, zoom.poseAt(from, to, 1.0).scale, 1e-9)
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
    fun theGrowingSphereStaysInsideTheLargerVolume() {
        // A zoom-in grows the volume first and a zoom-out shrinks it last, so the sphere always has the larger one.
        for (from in 0..3) {
            for (to in 0..3) {
                val bound = maxOf(LevelSpecs[from].boundsHalfM(geometry), LevelSpecs[to].boundsHalfM(geometry))
                for (step in 0..STEPS) {
                    val radius = zoom.poseAt(from, to, step.toDouble() / STEPS).scale * geometry.r0M
                    assertTrue("L$from→L$to step $step: $radius", radius <= bound)
                }
            }
        }
    }

    @Test
    fun aMarkerBuiltOnTheLevelsSphereShowsWhereItsLatLonAre() {
        // D42/D48: a level's markers are built in the globe frame on R_k under a root scaled by 1 / the level's pose, so a
        // marker point p shows at O(focus)·p at every level and focus, on the globe's own surface (pose · r0 = R_k).
        val foci = listOf(LatLon(0.0, 0.0), LatLon(51.47, -0.46), LatLon(-33.9, 151.2), LatLon(35.5, 179.9))
        val points = listOf(Vec3(0.0, 0.0, 0.2), Vec3(0.1, -0.2, 0.15), Vec3(-0.3, 0.3, -0.1))
        for (level in 0..3) {
            val pose = zoom.pose(level)
            assertEquals(zoom.radiusM(level), pose.scale * geometry.r0M, 1e-12)
            for (focus in foci) {
                for (p in points) {
                    val shown = GlobeMath.orientation(focus).rotate(p * (1.0 / pose.scale) * pose.scale)
                    val expected = GlobeMath.toView(focus, p)
                    assertEquals(expected.x, shown.x, 1e-9)
                    assertEquals(expected.y, shown.y, 1e-9)
                    assertEquals(expected.z, shown.z, 1e-9)
                }
            }
        }
    }

    @Test
    fun theReliefsStrengthFollowsTheGrowthsEasing() {
        // D48: the per-level relief strength eases with the same curve as the pose's radius.
        assertEquals(0.0, zoom.progressAt(0.0), 0.0)
        assertEquals(1.0, zoom.progressAt(1.0), 0.0)
        assertEquals(0.5, zoom.progressAt(0.5), 1e-12)
        assertTrue(zoom.progressAt(0.25) < 0.25)
        assertEquals(1.0, zoom.progressAt(3.0), 0.0)
    }

    private companion object {
        const val STEPS = 20
    }
}
