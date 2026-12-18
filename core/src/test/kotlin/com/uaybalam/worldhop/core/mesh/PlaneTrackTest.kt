package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.math.Quat
import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class PlaneTrackTest {
    private val arc = RouteArcBuilder.arc(TestData.airport("TIJ").latLon, TestData.airport("CUN").latLon, GlobeGeometry.REFERENCE)
    private val track = PlaneTrack(arc)
    private val pose = DoubleArray(PlaneTrack.POSE_SIZE)

    private fun position() = Vec3(pose[0], pose[1], pose[2])

    private fun rotation() = Quat(pose[3], pose[4], pose[5], pose[6])

    private fun assertAt(expected: Vec3, what: String) {
        assertEquals(what, 0.0, (position() - expected).length(), 1e-12)
    }

    @Test
    fun itFliesFromToInFiveSecondsThenWaits() {
        track.poseInto(PlaneTrack.tAt(0), pose)
        assertAt(arc.point(0), "at 0 ms")
        track.poseInto(PlaneTrack.tAt(2_500), pose)
        assertAt(arc.point(48), "at 2,500 ms")
        track.poseInto(PlaneTrack.tAt(5_000), pose)
        assertAt(arc.point(96), "at 5,000 ms")
        track.poseInto(PlaneTrack.tAt(5_799), pose)
        assertAt(arc.point(96), "at 5,799 ms (the dwell)")
        track.poseInto(PlaneTrack.tAt(5_800), pose)
        assertAt(arc.point(0), "at 5,800 ms (again)")
    }

    @Test
    fun itFliesNoseFirstWithItsFinUp() {
        for (step in 0..20) {
            val t = step / 20.0
            track.poseInto(t, pose)
            val q = rotation()
            assertEquals("t $t", 1.0, sqrt(q.x * q.x + q.y * q.y + q.z * q.z + q.w * q.w), 1e-9)
            val forward = q.rotate(Vec3.FORWARD)
            val up = q.rotate(Vec3.UP)
            assertEquals("t $t", 1.0, forward.length(), 1e-9)
            // Forward follows the arc toward To. Up is the radial direction made perpendicular to it: the climb at
            // the ends tilts it back by about 24° on this route.
            val along = arc.point(minOf(step * 96 / 20 + 1, 96)) - arc.point(maxOf(step * 96 / 20 - 1, 0))
            assertTrue("t $t", (forward dot along.normalized()) > 0.99)
            assertEquals("t $t", 0.0, up dot forward, 1e-9)
            assertTrue("t $t", (up dot position().normalized()) > 0.9)
        }
    }

    @Test
    fun parkedMidRoute() {
        track.poseInto(0.5, pose)
        assertAt(arc.point(48), "parked")
    }
}
