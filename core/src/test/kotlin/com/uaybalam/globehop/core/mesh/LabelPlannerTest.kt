package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.TestData
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.GlobeMath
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
}
