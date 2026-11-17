package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.globe.VisibleSet
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LabelPlannerTest {
    private val geometry = GlobeGeometry.REFERENCE

    private fun request(kind: LabelKind, iata: String, widthEm: Double = 5.2) =
        LabelRequest(key = "${kind}_$iata", kind = kind, widthEm = widthEm, at = TestData.airport(iata).latLon)

    @Test
    fun fromAndToAreAlwaysPlaced() {
        assertEquals(
            listOf(LabelKind.FROM, LabelKind.TO),
            LabelPlanner.planL0(request(LabelKind.FROM, "TIJ"), request(LabelKind.TO, "CUN"), geometry).map { it.request.kind },
        )
        assertEquals(listOf(LabelKind.TO), LabelPlanner.planL0(null, request(LabelKind.TO, "CUN"), geometry).map { it.request.kind })
    }

    @Test
    fun aCloseToLabelMovesUpUntilItClearsTheFromLabel() {
        val alone = LabelPlanner.planL0(null, request(LabelKind.TO, "LGA"), geometry).single()
        val (from, to) = LabelPlanner.planL0(request(LabelKind.FROM, "JFK"), request(LabelKind.TO, "LGA"), geometry)
        // JFK and LGA are about 0.76 mm apart at L0, so the labels would overlap where they start.
        assertTrue(LabelPlanner.conflicts(from, alone, 0.002))
        assertFalse(LabelPlanner.conflicts(from, to, 0.002))
        assertTrue((to.center - alone.center) dot alone.up > 0)
    }

    @Test
    fun distantLabelsStayPut() {
        val alone = LabelPlanner.planL0(null, request(LabelKind.TO, "CUN"), geometry).single()
        val (_, to) = LabelPlanner.planL0(request(LabelKind.FROM, "TIJ"), request(LabelKind.TO, "CUN"), geometry)
        assertEquals(alone, to)
    }

    @Test
    fun quadSizesFollowTheWidthEmRule() {
        val normal = LabelPlanner.planL0(request(LabelKind.FROM, "TIJ", widthEm = 5.2), null, geometry).single()
        assertEquals(0.0638, normal.widthM, 1e-9)
        assertEquals(0.0176, normal.heightM, 1e-9)
        val large = LabelPlanner.planL0(request(LabelKind.FROM, "TIJ", widthEm = 5.2), null, geometry, labelScale = 1.5).single()
        assertEquals(0.0638 * 1.5, large.widthM, 1e-9)
        assertEquals(0.0176 * 1.5, large.heightM, 1e-9)
    }

    @Test
    fun labelsSitAboveThePinHeadNorthOfThePin() {
        val label = LabelPlanner.planL0(request(LabelKind.FROM, "TIJ"), null, geometry).single()
        val pinTop = 0.28 + 0.014 + 2 * 0.0042
        assertEquals(pinTop, label.center dot GlobeMath.unit(TestData.airport("TIJ").latLon), 1e-9)
        assertEquals(0.0176 / 2 + 0.004, label.center dot label.up, 1e-9)
    }

    @Test
    fun theRouteLabelComesLastAboveTheArcsApex() {
        val arc = RouteArcBuilder.arc(TestData.airport("TIJ").latLon, TestData.airport("CUN").latLon, geometry)
        val route = RouteLabel(LabelRequest("route", LabelKind.ROUTE, 11.0, arc.midpoint), arc.heightM)
        val labels = LabelPlanner.planL0(request(LabelKind.FROM, "TIJ"), request(LabelKind.TO, "CUN"), geometry, route = route)
        assertEquals(listOf(LabelKind.FROM, LabelKind.TO, LabelKind.ROUTE), labels.map { it.request.kind })
        val label = labels.last()
        // In the tangent plane at the midpoint, LABEL_LIFT_M above the tube's top, half its height + LABEL_GAP_M north.
        assertEquals(0.28 + arc.heightM + 0.0012 + 0.002, label.center dot GlobeMath.unit(arc.midpoint), 1e-9)
        assertEquals(label.heightM / 2 + 0.002, label.center dot label.up, 1e-9)
        // Without From and To it still shows.
        assertEquals(listOf(LabelKind.ROUTE), LabelPlanner.planL0(null, null, geometry, route = route).map { it.request.kind })
    }

    @Test
    fun theFareSitsAcrossTheArcFromTheRouteLabel() {
        // D27: "TIJ → CUN · 3,235 km" north of the arc and "from $142" south of it, in the same tangent plane.
        val arc = RouteArcBuilder.arc(TestData.airport("TIJ").latLon, TestData.airport("CUN").latLon, geometry)
        val price = LabelRequest("route_price", LabelKind.ROUTE, 5.0, arc.midpoint)
        val withFare = RouteLabel(LabelRequest("route", LabelKind.ROUTE, 11.0, arc.midpoint), arc.heightM, price)
        val labels = LabelPlanner.planL0(null, null, geometry, route = withFare)
        assertEquals(listOf("route", "route_price"), labels.map { it.request.key })
        val (route, fare) = labels
        val step = fare.center - route.center
        assertEquals(-(route.heightM + 2 * 0.002), step dot route.up, 1e-9)
        assertEquals(0.0, step dot route.right, 1e-9)
        assertEquals(route.center dot GlobeMath.unit(arc.midpoint), fare.center dot GlobeMath.unit(arc.midpoint), 1e-9)
    }

    // The landmark preview's ring (D43): its chip north of the ring, clear of the pins' labels.
    @Test
    fun theRingsChipSitsJustNorthOfTheRing() {
        val sea = TestData.airport("SEA").latLon
        val chip = LabelPlanner.planL0(null, null, geometry, ring = request(LabelKind.RING, "SEA")).single()
        val n = GlobeMath.unit(sea)
        val radii = RingMeshBuilder.radii(0, geometry)
        assertEquals(LabelKind.RING, chip.request.kind)
        // In the tangent plane at the ring's height, its bottom edge LABEL_GAP_M north of the halo.
        assertEquals(geometry.r0M + radii.lift, chip.center dot n, 1e-9)
        val ring = n * (geometry.r0M + radii.lift)
        assertEquals(radii.halo + 0.002, ((chip.center - ring) dot chip.up) - chip.heightM / 2, 1e-9)
    }

    @Test
    fun theRingsChipMovesUpOffTheFromLabel() {
        val ring = request(LabelKind.RING, "BUR", widthEm = 12.0)
        val alone = LabelPlanner.planL0(null, null, geometry, ring = ring).single()
        val (from, chip) = LabelPlanner.planL0(request(LabelKind.FROM, "LAX"), null, geometry, ring = ring)
        // Burbank is about 1.3 mm north of LAX at L0, so its chip would cover the From label where it starts.
        assertTrue(LabelPlanner.conflicts(from, alone, 0.002))
        assertFalse(LabelPlanner.conflicts(from, chip, 0.002))
        assertEquals(LabelKind.RING, chip.request.kind)
    }

    @Test
    fun capsKeepTheirIataLabelsOffTheRingAndItsChip() {
        val lax = TestData.airport("LAX").latLon
        val bur = TestData.airport("BUR").latLon
        for (level in 1..3) {
            val plan = LabelPlanner.planCap(level, lax, null, null, iata(level, lax, setOf("BUR")), geometry, ring = request(LabelKind.RING, "BUR", widthEm = 12.0))
            val chip = plan.labels.single { it.request.kind == LabelKind.RING }
            val limit = LevelSpecs[level].patchHalfWidthM(geometry) + 0.02
            assertTrue("L$level", LabelPlanner.rect(chip).within(limit + 1e-9))
            val radii = RingMeshBuilder.radii(level, geometry)
            val c = GlobeMath.toView(lax, GlobeMath.unit(bur)) * (LevelSpecs[level].surfaceRadiusM(geometry) + radii.lift)
            val ringBox = LabelPlanner.Rect(c.x - radii.outer, c.y - radii.outer, c.x + radii.outer, c.y + radii.outer)
            val iataLabels = plan.labels.filter { it.request.kind == LabelKind.IATA }
            assertTrue("L$level", iataLabels.isNotEmpty())
            for (label in iataLabels) {
                val box = LabelPlanner.rect(label)
                assertTrue("L$level ${label.request.key} on the chip", box.clearOf(LabelPlanner.rect(chip), 0.002 - 1e-9))
                assertTrue("L$level ${label.request.key} on the ring", box.clearOf(ringBox, 0.002 - 1e-9))
            }
        }
    }

    // Caps (Phase 4): IATA labels around busy foci, and across the date line.
    private val capFoci = listOf("JFK", "LHR", "HND", "NAN").map { TestData.airport(it).latLon }

    private fun iata(level: Int, focus: LatLon, exclude: Set<String> = emptySet()) =
        LabelPlanner.iataRequests(TestData.index, level, focus, exclude) { IATA_EM }

    private fun capPlans(): List<Pair<String, LabelPlan>> =
        (1..3).flatMap { level ->
            capFoci.map { focus ->
                val from = request(LabelKind.FROM, "JFK")
                val to = request(LabelKind.TO, "LGA")
                val drawn = VisibleSet.shownOnCap(TestData.index, level, focus).map { it.iata }
                val plan =
                    LabelPlanner.planCap(
                        level,
                        focus,
                        from.takeIf { "JFK" in drawn },
                        to.takeIf { "LGA" in drawn },
                        iata(level, focus, setOf("JFK", "LGA")),
                        geometry,
                    )
                "L$level at $focus" to plan
            }
        }

    @Test
    fun capsAskForTheirLabelTiersOnly() {
        for (level in 1..3) {
            val requests = iata(level, TestData.airport("JFK").latLon, exclude = setOf("JFK"))
            assertTrue(requests.isNotEmpty())
            assertTrue(requests.none { it.key == "JFK" })
            for (request in requests) {
                assertEquals(LabelKind.IATA, request.kind)
                assertEquals(TestData.airport(request.key).latLon, request.at)
                assertTrue(request.tier <= LevelSpecs[level].maxLabelTier)
            }
        }
    }

    @Test
    fun capsKeepAtMost40IataLabels() {
        for (level in 1..3) {
            for (focus in capFoci) {
                val requests = iata(level, focus)
                val plan = LabelPlanner.planCap(level, focus, null, null, requests, geometry)
                assertTrue("L$level at $focus", plan.iataCount <= 40)
                assertEquals("L$level at $focus", requests.size, plan.iataCount + plan.dropped)
            }
        }
    }

    @Test
    fun largerAirportsAreLabeledFirst() {
        for (iata in listOf("LHR", "KEF")) {
            val at = TestData.airport(iata).latLon
            val tiers = LabelPlanner.planCap(2, at, null, null, iata(2, at), geometry).labels.map { it.request.tier }
            assertEquals(iata, tiers.sorted(), tiers)
        }
        // Large airports come first. D41's smaller Area sphere leaves room for fewer labels in meters, so around London,
        // as around Reykjavik, medium airports get the places the large ones' labels can't take without overlapping.
        val lhr = TestData.airport("LHR").latLon
        assertEquals(setOf(1, 2), LabelPlanner.planCap(2, lhr, null, null, iata(2, lhr), geometry).labels.map { it.request.tier }.toSet())
        val kef = TestData.airport("KEF").latLon
        assertEquals(setOf(1, 2), LabelPlanner.planCap(2, kef, null, null, iata(2, kef), geometry).labels.map { it.request.tier }.toSet())
    }

    @Test
    fun capLabelsNeverOverlap() {
        for ((what, plan) in capPlans()) {
            val labels = plan.labels
            for (i in labels.indices) {
                for (j in i + 1 until labels.size) {
                    // From and To follow the L0 rule (the To label moves up at most 3 times).
                    if (labels[i].request.kind != LabelKind.IATA && labels[j].request.kind != LabelKind.IATA) continue
                    val clear = LabelPlanner.rect(labels[i]).clearOf(LabelPlanner.rect(labels[j]), 0.002 - 1e-9)
                    assertTrue("$what: ${labels[i].request.key} and ${labels[j].request.key}", clear)
                }
            }
        }
    }

    @Test
    fun capLabelsStayInsideTheLabelBox() {
        for ((what, plan) in capPlans()) {
            for (label in plan.labels) assertTrue("$what: ${label.request.key}", LabelPlanner.rect(label).within(0.32 + 1e-9))
        }
    }

    @Test
    fun fromAndToAreKeptWhen40IataLabelsCompete() {
        val jfk = TestData.airport("JFK").latLon
        val requests = iata(1, jfk, setOf("JFK", "LGA"))
        assertTrue(requests.size > 40)
        val plan = LabelPlanner.planCap(1, jfk, request(LabelKind.FROM, "JFK"), request(LabelKind.TO, "LGA"), requests, geometry)
        assertEquals(listOf(LabelKind.FROM, LabelKind.TO), plan.labels.take(2).map { it.request.kind })
        assertTrue(plan.dropped > 0)
    }

    @Test
    fun aFromLabelAtTheLensEdgeIsShiftedInside() {
        val jfk = TestData.airport("JFK").latLon
        val orientation = GlobeMath.orientation(jfk)
        val edge = VisibleSet.shownOnCap(TestData.index, 1, jfk).minBy { orientation.rotate(GlobeMath.unit(it.latLon)).z }
        val from = LabelRequest("from", LabelKind.FROM, 12.0, edge.latLon)
        val label = LabelPlanner.planCap(1, jfk, from, null, emptyList(), geometry, labelScale = 1.5).labels.single()
        assertTrue(LabelPlanner.rect(label).within(0.32 + 1e-9))
    }

    private companion object {
        /** About the width of a three-letter code in the atlas's bold sans-serif. */
        const val IATA_EM = 2.0
    }
}
