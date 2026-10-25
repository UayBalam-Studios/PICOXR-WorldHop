package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.airports.Tier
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

    private fun assertInsideForEveryFocus(mesh: MeshData, geometry: GlobeGeometry, what: String) {
        val offset = Vec3(0.0, geometry.contentCenterYM, 0.0)
        for (focus in foci) {
            assertTrue("$what at $focus for $geometry", BoundsCheck.isInside(mesh, geometry, GlobeMath.orientation(focus), offset))
        }
    }

    @Test
    fun l0DotsInside() {
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            assertInsideForEveryFocus(DotMeshBuilder.l0(TestData.index, Tier.T1, emptySet(), geometry), geometry, "T1 dots")
        }
    }

    @Test
    fun l0PinLabelsInside() {
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            // A long label (12 em) at a high latitude, the worst case for the label's reach.
            val from = LabelRequest("from", LabelKind.FROM, 12.0, TestData.airport("ANC").latLon)
            val to = LabelRequest("to", LabelKind.TO, 12.0, TestData.airport("HNL").latLon)
            val labels = LabelPlanner.planL0(from, to, geometry, labelScale = 1.5)
            val mesh = LabelQuadBuilder.build(labels, mapOf("from" to AtlasCell(0f, 0f, 1f, 1f), "to" to AtlasCell(0f, 0f, 1f, 1f)))
            assertInsideForEveryFocus(mesh, geometry, "From/To labels")
        }
    }
}
