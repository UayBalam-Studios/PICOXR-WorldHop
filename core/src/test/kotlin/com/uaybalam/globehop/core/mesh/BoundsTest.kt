package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.ToolbarMode
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoundsTest {
    private val foci = listOf(LatLon(0.0, 0.0), LatLon(70.0, 179.9), LatLon(-70.0, -45.0), LatLon(32.54, -116.97))

    private fun assertL0SphereInside(geometry: GlobeGeometry) {
        val offset = Vec3(0.0, geometry.contentCenterYM, 0.0)
        for (hemisphere in Hemisphere.entries) {
            val mesh = SphereMeshBuilder.hemisphere(hemisphere, geometry.r0M)
            for (focus in foci) {
                val rotation = GlobeMath.orientation(focus)
                assertTrue(
                    "L0 $hemisphere at $focus for $geometry",
                    BoundsCheck.isInside(mesh, geometry, rotation, offset),
                )
            }
        }
    }

    @Test
    fun boxIs33CentimetersAtReference() {
        assertEquals(0.33, GlobeGeometry.REFERENCE.boundsHalfM, 1e-9)
    }

    @Test
    fun l0SphereInsideAtReference() = assertL0SphereInside(GlobeGeometry.REFERENCE)

    @Test
    fun l0SphereInsideAtHalfMeterVolume() = assertL0SphereInside(GlobeGeometry(0.50, ToolbarMode.TOOLBAR))

    @Test
    fun l0SphereInsideInPanelGeometry() = assertL0SphereInside(GlobeGeometry(0.70, ToolbarMode.PANEL))
}
