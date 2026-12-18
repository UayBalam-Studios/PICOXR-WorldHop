package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.TestData
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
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

    @Test
    fun onAShortTripTheRouteAndFareLabelsMoveOffTheFromAndToLabels() {
        // Shiraz to Dubai (the human's trip, 2026-11-27): about 500 km, so the arc's midpoint lies among the pins and the
        // route label started on top of the From and To labels.
        val from = request(LabelKind.FROM, "SYZ")
        val to = request(LabelKind.TO, "DXB")
        val arc = RouteArcBuilder.arc(TestData.airport("SYZ").latLon, TestData.airport("DXB").latLon, geometry)
        val price = LabelRequest("route_price", LabelKind.ROUTE, 5.0, arc.midpoint)
        val route = RouteLabel(LabelRequest("route", LabelKind.ROUTE, 16.0, arc.midpoint), arc.heightM, price)
        val (aloneRoute, aloneFare) = LabelPlanner.planL0(null, null, geometry, route = route)
        val (fromLabel, toLabel, routeLabel, fareLabel) = LabelPlanner.planL0(from, to, geometry, route = route)
        assertTrue(LabelPlanner.conflicts(fromLabel, aloneRoute, 0.002) || LabelPlanner.conflicts(toLabel, aloneRoute, 0.002))
        for (pin in listOf(fromLabel, toLabel)) {
            assertFalse(LabelPlanner.conflicts(pin, routeLabel, 0.002))
            assertFalse(LabelPlanner.conflicts(pin, fareLabel, 0.002))
        }
        // The route label went north and the fare south; neither moved sideways.
        assertTrue((routeLabel.center - aloneRoute.center) dot aloneRoute.up > 0)
        assertTrue((fareLabel.center - aloneFare.center) dot aloneFare.up <= 0)
        assertEquals(0.0, (routeLabel.center - aloneRoute.center) dot aloneRoute.right, 1e-9)
    }

    @Test
    fun onALongTripTheRouteLabelStaysOverTheArc() {
        val arc = RouteArcBuilder.arc(TestData.airport("TIJ").latLon, TestData.airport("CUN").latLon, geometry)
        val route = RouteLabel(LabelRequest("route", LabelKind.ROUTE, 11.0, arc.midpoint), arc.heightM)
        val alone = LabelPlanner.planL0(null, null, geometry, route = route).single()
        val withPins = LabelPlanner.planL0(request(LabelKind.FROM, "TIJ"), request(LabelKind.TO, "CUN"), geometry, route = route).last()
        assertEquals(alone, withPins)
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

    // D42: each level's IATA labels cover the whole sphere, laid out once; MarkerFade decides which show.

    /** Every code three ems wide: about the widest three letters (Inter Bold), the worst case for collisions. */
    private fun requests(level: Int, exclude: Set<String> = emptySet()) = LabelPlanner.globeRequests(TestData.index, level, exclude) { 3.0 }

    private val plans: Map<Int, LabelPlan> by lazy { (1..3).associateWith { LabelPlanner.planGlobe(it, requests(it), geometry = geometry) } }

    @Test
    fun levelsAskForTheirLabelTiersOnly() {
        assertTrue(requests(0).isEmpty())
        for (level in 1..3) {
            val maxTier = LevelSpecs[level].maxLabelTier
            val asked = requests(level)
            assertEquals("L$level", TestData.index.airports.count { it.tier.number <= maxTier }, asked.size)
            assertTrue("L$level", asked.all { it.kind == LabelKind.IATA && it.tier <= maxTier })
        }
        assertFalse(requests(1, setOf("JFK")).any { it.key == "JFK" })
        // A code the atlas can't draw isn't asked for.
        assertTrue(LabelPlanner.globeRequests(TestData.index, 1, emptySet()) { null }.isEmpty())
    }

    @Test
    fun globeLabelsNeverOverlap() {
        for ((level, plan) in plans) {
            val labels = plan.labels
            for (i in labels.indices) {
                for (j in i + 1 until labels.size) {
                    assertFalse("L$level ${labels[i].request.key} / ${labels[j].request.key}", LabelPlanner.conflicts(labels[i], labels[j], 0.002 - 1e-9))
                }
            }
        }
    }

    @Test
    fun everyRequestIsKeptOrDropped() {
        for ((level, plan) in plans) {
            assertEquals("L$level", requests(level).size, plan.iataCount + plan.dropped)
            assertTrue("L$level keeps ${plan.iataCount}", plan.iataCount > 0)
        }
        // Larger globes fit more labels: Area and Close-up keep more than Region.
        assertTrue(plans.getValue(2).iataCount > plans.getValue(1).iataCount)
        assertTrue(plans.getValue(3).iataCount >= plans.getValue(2).iataCount)
    }

    @Test
    fun iataLabelsSitRightOfTheirDotsOnTheLevelsSphere() {
        for ((level, plan) in plans) {
            val radius = LevelSpecs[level].surfaceRadiusM(geometry) + 0.002
            for (label in plan.labels.take(50)) {
                val n = GlobeMath.unit(label.request.at)
                val (east, north) = LabelPlanner.tangentBasis(label.request.at)
                val expected = n * radius + east * (0.005 + label.widthM / 2)
                assertEquals("L$level ${label.request.key}", 0.0, (label.center - expected).length(), 1e-9)
                assertEquals(1.0, label.right dot east, 1e-12)
                assertEquals(1.0, label.up dot north, 1e-12)
            }
        }
    }

    @Test
    fun largerAirportsAreLabeledFirst() {
        // At Area, every large airport whose label collides with a medium one's keeps its label.
        val plan = plans.getValue(2)
        val keptLarge = plan.labels.filter { it.request.tier == 1 }.map { it.request.key }.toSet()
        val all = LabelPlanner.planGlobe(2, requests(2).filter { it.tier == 1 }, geometry = geometry)
        assertEquals(all.labels.map { it.request.key }.toSet(), keptLarge)
    }

    @Test
    fun theLayoutIsDeterministic() {
        val again = LabelPlanner.planGlobe(1, requests(1).shuffled(java.util.Random(7)), geometry = geometry)
        assertEquals(plans.getValue(1).labels.map { it.request.key }, again.labels.map { it.request.key })
    }

    @Test
    fun iataLabelsKeepOffTheTripsLabelsPinsAndRing() {
        val from = request(LabelKind.FROM, "LAX")
        val to = request(LabelKind.TO, "JFK")
        val ring = request(LabelKind.RING, "BUR", widthEm = 12.0)
        for (level in 1..3) {
            val trip = LabelPlanner.planTrip(level, from, to, geometry, ring = ring)
            val exclude = setOf("LAX", "JFK", "BUR")
            val plan = LabelPlanner.planGlobe(level, requests(level, exclude), trip, listOf(from, to), ring, geometry)
            val radii = RingMeshBuilder.radii(level, geometry)
            val radius = LevelSpecs[level].surfaceRadiusM(geometry)
            val burbank = GlobeMath.unit(ring.at)
            val (east, north) = LabelPlanner.tangentBasis(ring.at)
            val ringSquare = PlacedLabel(ring, burbank * (radius + radii.lift), east, north, 2 * radii.outer, 2 * radii.outer)
            for (label in plan.labels) {
                assertFalse("L$level ${label.request.key}", label.request.key in exclude)
                for (placed in trip + ringSquare) {
                    assertFalse("L$level ${label.request.key} on ${placed.request.key}", LabelPlanner.conflicts(placed, label, 0.002 - 1e-9))
                }
            }
        }
    }

    @Test
    fun tripLabelsSitOnEachLevelsSphere() {
        for (level in 0..3) {
            val (from) = LabelPlanner.planTrip(level, request(LabelKind.FROM, "SEA"), null, geometry)
            val n = GlobeMath.unit(TestData.airport("SEA").latLon)
            val top = LevelSpecs[level].surfaceRadiusM(geometry) + 0.014 + 2 * 0.0042
            assertEquals("L$level", top, from.center dot n, 1e-9)
        }
        assertEquals(LabelPlanner.planL0(request(LabelKind.FROM, "SEA"), null, geometry), LabelPlanner.planTrip(0, request(LabelKind.FROM, "SEA"), null, geometry))
    }
}
