package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.config.RouteConfig
import com.uaybalam.globehop.core.config.ToolbarMode
import com.uaybalam.globehop.core.globe.ZoomGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.terrain.GlobeHeights
import com.uaybalam.globehop.core.terrain.HeightField
import com.uaybalam.globehop.core.terrain.TerrainCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class BoundsTest {
    private val foci = listOf(LatLon(0.0, 0.0), LatLon(70.0, 179.9), LatLon(-70.0, -45.0), LatLon(32.54, -116.97))

    /** D46: the highest smoothed land on the world terrain (Tibet's), what any part of the terrain globe can rise from. */
    private val highestM: Double by lazy { GlobeHeights(TestData.terrainWorld).smoothed.max().toDouble() }

    /** The terrain globe with [highestM] everywhere, on [geometry]'s L0 sphere: the tallest it can be, turned any way. */
    private fun tallestGlobe(geometry: GlobeGeometry): MeshData {
        val everywhere = HeightField(ByteArray(360 * 180) { TerrainCode.encode(highestM).toByte() }, 360, 180, 90.0, -180.0, 1.0, 1.0)
        return TerrainGlobeBuilder.build(GlobeHeights(everywhere), geometry.r0M).mesh
    }

    private fun assertL0SphereInside(geometry: GlobeGeometry) {
        val offset = Vec3(0.0, geometry.contentCenterYM, 0.0)
        val mesh = tallestGlobe(geometry)
        for (focus in foci) {
            val rotation = GlobeMath.orientation(focus)
            assertTrue("L0 globe at $focus for $geometry", BoundsCheck.isInside(mesh, geometry, rotation, offset))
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

    /** Each tier's sprite: the whole atlas, as only positions matter here. */
    private val sprites = Tier.entries.associateWith { AtlasCell(0f, 0f, 1f, 1f) }

    /**
     * D42: a level's markers hang under L0Group through a root that undoes its growth, so they stand in the volume at
     * their own size, turned with the globe: check them turned to every focus at the level's bound.
     */
    private fun assertMarkersInside(mesh: MeshData, geometry: GlobeGeometry, level: Int, what: String) {
        val offset = Vec3(0.0, geometry.contentCenterYM, 0.0)
        // D46: every marker may stand on the terrain globe, at most the highest smoothed land × RISE above R_k.
        val most = 1 + highestM * ReliefConfig.RISE / ReliefConfig.EARTH_RADIUS_M
        val raised = MeshData(FloatArray(mesh.positions.size) { (mesh.positions[it] * most).toFloat() }, mesh.normals, mesh.uvs, mesh.indices)
        for (focus in foci) {
            assertTrue("$what at $focus for $geometry", BoundsCheck.isInside(mesh, geometry, GlobeMath.orientation(focus), offset, level))
            assertTrue("$what raised at $focus for $geometry", BoundsCheck.isInside(raised, geometry, GlobeMath.orientation(focus), offset, level))
        }
    }

    @Test
    fun everyLevelsDotsInside() {
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            assertMarkersInside(DotMeshBuilder.layer(TestData.index, 0, emptySet(), sprites, geometry), geometry, 0, "L0 dots")
        }
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.50, ToolbarMode.TOOLBAR))) {
            for (level in 1..3) assertMarkersInside(DotMeshBuilder.layer(TestData.index, level, emptySet(), sprites, geometry), geometry, level, "L$level dots")
        }
    }

    @Test
    fun pinLabelsInsideAtEveryLevel() {
        // A long label (12 em) at a high latitude, the worst case for the label's reach.
        val from = LabelRequest("from", LabelKind.FROM, 12.0, TestData.airport("ANC").latLon)
        val to = LabelRequest("to", LabelKind.TO, 12.0, TestData.airport("HNL").latLon)
        val cells = mapOf("from" to AtlasCell(0f, 0f, 1f, 1f), "to" to AtlasCell(0f, 0f, 1f, 1f))
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            val labels = LabelPlanner.planL0(from, to, geometry, labelScale = 1.5)
            assertMarkersInside(LabelQuadBuilder.build(labels, cells), geometry, 0, "L0 From/To labels")
        }
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.50, ToolbarMode.TOOLBAR))) {
            for (level in 1..3) {
                val labels = LabelPlanner.planTrip(level, from, to, geometry, labelScale = 1.5)
                assertMarkersInside(LabelQuadBuilder.build(labels, cells), geometry, level, "L$level From/To labels")
            }
        }
    }

    @Test
    fun everyLevelsIataLabelsInside() {
        // Three wide ems a code at 1.5×, Settings' largest labels: the worst case for a label's reach.
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.50, ToolbarMode.TOOLBAR))) {
            for (level in 1..3) {
                val requests = LabelPlanner.globeRequests(TestData.index, level, emptySet()) { 3.0 }
                val plan = LabelPlanner.planGlobe(level, requests, geometry = geometry, labelScale = 1.5)
                val cells = plan.labels.associate { it.request.key to AtlasCell(0f, 0f, 1f, 1f) }
                assertMarkersInside(LabelQuadBuilder.build(plan.labels, cells), geometry, level, "L$level IATA labels")
            }
        }
    }

    // Caps (Phase 4): built in view coordinates, so only the content center offsets them. zoom-3d: each level has its
    // own volume, grown to fit the level's sphere.
    private val geometries = listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.50, ToolbarMode.TOOLBAR), GlobeGeometry(0.70, ToolbarMode.PANEL))

    /** A cap level's foci: both latitude limits, both sides of the date line, and a busy spot. */
    /** The largest |x|, |y| or |z| of [mesh] in L0Group's frame, turned to [focus] and grown by [scale], in the volume. */
    private fun grownReach(mesh: MeshData, geometry: GlobeGeometry, focus: LatLon, scale: Double): Double =
        scale * BoundsCheck.maxAbsCoordinate(mesh, GlobeMath.orientation(focus), Vec3(0.0, geometry.contentCenterYM / scale, 0.0))

    @Test
    fun theGrownGlobeInsideEachLevelsVolume() {
        for (geometry in geometries) {
            val zoom = ZoomGeometry(geometry)
            for (level in 1..3) {
                val scale = zoom.pose(level).scale
                val mesh = tallestGlobe(geometry)
                for (focus in foci) {
                    val reach = grownReach(mesh, geometry, focus, scale)
                    assertTrue("L$level globe at $focus for $geometry: $reach", reach <= LevelSpecs[level].boundsHalfM(geometry))
                }
            }
        }
    }

    // The detail patches lie on the terrain globe (PatchDrapeTest), so they stay inside with it (D46).

    // The landmark preview's ring and its chip (D43), with a long chip at 1.5× (Settings' largest labels).
    @Test
    fun theRingAndItsChipInside() {
        val cell = mapOf("ring" to AtlasCell(0f, 0f, 1f, 1f))
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            val radii = RingMeshBuilder.radii(0, geometry)
            val halo = RingMeshBuilder.annulus(radii.outer, radii.halo, radii.lift)
            for (iata in listOf("ANC", "HNL", "SEA")) {
                val at = TestData.airport(iata).latLon
                val stand = RingMeshBuilder.stand(0, at, geometry)
                assertInsideForEveryFocus(RingMeshBuilder.placed(halo, stand), geometry, "the ring at $iata")
                val chip = LabelPlanner.planL0(null, null, geometry, labelScale = 1.5, ring = LabelRequest("ring", LabelKind.RING, 14.0, at))
                assertInsideForEveryFocus(LabelQuadBuilder.build(chip, cell), geometry, "the ring's chip at $iata")
            }
        }
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.50, ToolbarMode.TOOLBAR))) {
            for (level in 1..3) {
                val radii = RingMeshBuilder.radii(level, geometry)
                val halo = RingMeshBuilder.annulus(radii.outer, radii.halo, radii.lift)
                for (iata in listOf("ANC", "HNL", "SEA")) {
                    val at = TestData.airport(iata).latLon
                    assertMarkersInside(RingMeshBuilder.placed(halo, RingMeshBuilder.stand(level, at, geometry)), geometry, level, "L$level ring at $iata")
                    val chip = LabelPlanner.planTrip(level, null, null, geometry, 1.5, ring = LabelRequest("ring", LabelKind.RING, 14.0, at))
                    assertMarkersInside(LabelQuadBuilder.build(chip, cell), geometry, level, "L$level ring chip at $iata")
                }
            }
        }
    }

    // The route (Phase 5): the tallest arc, the plane at its apex, and its label.
    private val longest = listOf(TestData.airport("SFO").latLon to TestData.airport("SIN").latLon, LatLon(10.0, 20.0) to LatLon(-10.0, -160.0))

    @Test
    fun routeTubesInside() {
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            for ((from, to) in longest) {
                val arc = RouteArcBuilder.arc(from, to, geometry)
                assertEquals(0.030 * geometry.scale, arc.heightM, 1e-12)
                assertInsideForEveryFocus(RouteArcBuilder.tube(arc, geometry = geometry), geometry, "route $from → $to")
            }
        }
    }

    @Test
    fun thePlaneAtTheApexInside() {
        // The model's box corners, scaled to PLANE_LEN_M and posed at t = 0.5. Its farthest corner bounds any rotation.
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            for ((from, to) in longest) {
                val pose = DoubleArray(PlaneTrack.POSE_SIZE)
                PlaneTrack(RouteArcBuilder.arc(from, to, geometry)).poseInto(0.5, pose)
                val rotation = Quat(pose[3], pose[4], pose[5], pose[6])
                val center = Vec3(pose[0], pose[1], pose[2])
                val length = RouteConfig.PLANE_LEN_M * geometry.scale
                var farthest = 0.0
                for (corner in 0 until 8) {
                    val c = DoubleArray(3) { axis -> if (corner shr axis and 1 == 0) RouteConfig.PLANE_MODEL_MIN[axis] else RouteConfig.PLANE_MODEL_MAX[axis] }
                    val v = center + rotation.rotate(Vec3(c[0], c[1], c[2]) * length)
                    farthest = maxOf(farthest, v.length())
                }
                assertTrue("plane $from → $to for $geometry: $farthest", farthest + abs(geometry.contentCenterYM) <= geometry.boundsHalfM)
            }
        }
    }

    @Test
    fun theRouteOnAGrownGlobeInsideEachLevelsVolume() {
        // zoom-3d: the route keeps its world size on a grown globe (shrink = 1 / scale), so it tops out its height
        // above the base sphere. PANEL mode's raised center isn't covered: TOOLBAR is the adopted mode (CLAUDE.md).
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.50, ToolbarMode.TOOLBAR))) {
            val zoom = ZoomGeometry(geometry)
            for (level in 1..3) {
                val scale = zoom.pose(level).scale
                val bound = LevelSpecs[level].boundsHalfM(geometry)
                for ((from, to) in longest) {
                    val arc = RouteArcBuilder.arc(from, to, geometry, shrink = 1.0 / scale)
                    val tube = RouteArcBuilder.tube(arc, geometry = geometry, shrink = 1.0 / scale)
                    for (focus in foci) {
                        val reach = grownReach(tube, geometry, focus, scale)
                        assertTrue("L$level route $from → $to at $focus for $geometry: $reach", reach <= bound)
                    }
                    val pose = DoubleArray(PlaneTrack.POSE_SIZE)
                    PlaneTrack(arc).poseInto(0.5, pose)
                    val rotation = Quat(pose[3], pose[4], pose[5], pose[6])
                    val center = Vec3(pose[0], pose[1], pose[2])
                    val length = RouteConfig.PLANE_LEN_M * geometry.scale / scale
                    var farthest = 0.0
                    for (corner in 0 until 8) {
                        val c = DoubleArray(3) { axis -> if (corner shr axis and 1 == 0) RouteConfig.PLANE_MODEL_MIN[axis] else RouteConfig.PLANE_MODEL_MAX[axis] }
                        farthest = maxOf(farthest, (center + rotation.rotate(Vec3(c[0], c[1], c[2]) * length)).length())
                    }
                    assertTrue("L$level plane $from → $to for $geometry", scale * farthest + abs(geometry.contentCenterYM) <= bound)
                }
            }
        }
    }

    @Test
    fun routeLabelsInside() {
        for (geometry in listOf(GlobeGeometry.REFERENCE, GlobeGeometry(0.70, ToolbarMode.PANEL))) {
            for ((from, to) in longest) {
                val arc = RouteArcBuilder.arc(from, to, geometry)
                // A long label ("SFO → SIN · 13,582 km") at 150%, under a long fare with its code ("from MX$123,456
                // MXN", D27, D28).
                val price = LabelRequest("route_price", LabelKind.ROUTE, 12.0, arc.midpoint)
                val route = RouteLabel(LabelRequest("route", LabelKind.ROUTE, 11.0, arc.midpoint), arc.heightM, price)
                val labels = LabelPlanner.planL0(null, null, geometry, labelScale = 1.5, route = route)
                val cell = AtlasCell(0f, 0f, 1f, 1f)
                val mesh = LabelQuadBuilder.build(labels, mapOf("route" to cell, "route_price" to cell))
                assertInsideForEveryFocus(mesh, geometry, "route label $from → $to")
            }
        }
    }
}
