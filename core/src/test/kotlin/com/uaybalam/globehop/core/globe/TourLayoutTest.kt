package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.GlobeLayoutConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.tour.TourPlacement
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** D44: where the first-flight tour's cards sit by the device's 1.42 m globe, at every level. */
class TourLayoutTest {
    private val geometry = GlobeGeometry()
    private val zoom = ZoomGeometry(geometry)
    private val layout = GlobeLayout(zoom)
    private val tour = TourLayout(layout)

    /** UiConfig's sizes as drawn: the volume's 0.8 mm a dp times DOCK_SCALE (1.3). */
    private val mPerDp = GlobeConfig.EMULATOR_M_PER_DP * DOCK_SCALE
    private val dock = Pair(DOCK_WIDTH_DP * mPerDp, DOCK_HEIGHT_DP * mPerDp)
    private val widths = mapOf("welcome" to WELCOME_DP * mPerDp, "step" to STEP_DP * mPerDp, "search" to SEARCH_DP * mPerDp)

    private fun sizes(widthM: Double) = TourSizes(widthM, dock.first, dock.second)

    private fun anchors(level: Int) =
        TourPlacement.entries.flatMap { placement -> widths.map { (name, w) -> Triple("$placement/$name", w, tour.anchor(placement, level, sizes(w))) } }

    @Test
    fun noCardReachesPastTheLimit() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            for ((what, width, anchor) in anchors(level)) {
                val far = TourLayout.farEdgeDeg(anchor, width)
                assertTrue("L$level $what: $far", far <= GlobeLayoutConfig.TOUR_MAX_DEG + 1e-9)
            }
        }
    }

    @Test
    fun theCardsShareTheAttachmentsPlaneInsideTheVolume() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            val half = zoom.volumeM(level) / 2
            for ((what, _, anchor) in anchors(level)) {
                val p = anchor.point
                assertEquals("L$level $what", layout.frontZ(level), p.z, 1e-12)
                assertTrue("L$level $what: $p in $half", abs(p.x) <= half && abs(p.y) <= half)
            }
        }
    }

    @Test
    fun atGlobeAStepCardMirrorsTheColumn() {
        val width = widths.getValue("step")
        val anchor = tour.beside(0, width)
        assertEquals(TourAlign.CENTER_LEFT, anchor.align)
        assertEquals(layout.silhouetteDeg(0) + GlobeLayoutConfig.MARGIN_DEG, TourLayout.nearEdgeDeg(anchor, width), 1e-9)
        assertEquals(-layout.columnRight(0).x, anchor.point.x, 1e-12)
        assertEquals(0.0, anchor.point.y, 0.0)
        // A 420 dp step card reaches about 37.8° out.
        assertEquals(37.8, TourLayout.farEdgeDeg(anchor, width), 0.1)
    }

    @Test
    fun atGlobeTheWiderWelcomeSlidesInOverTheGlobesEdge() {
        // The 480 dp welcome would reach 39.8°; it stops at 38°, about 1.2° in over the silhouette.
        val width = widths.getValue("welcome")
        val anchor = tour.beside(0, width)
        assertEquals(GlobeLayoutConfig.TOUR_MAX_DEG, TourLayout.farEdgeDeg(anchor, width), 1e-9)
        assertEquals(17.7, TourLayout.nearEdgeDeg(anchor, width), 0.1)
        assertTrue(TourLayout.nearEdgeDeg(anchor, width) < layout.silhouetteDeg(0))
    }

    @Test
    fun zoomedInACardBesideSlidesOverTheGlobesEdge() {
        val width = widths.getValue("step")
        for (level in 1..LevelSpecs.MAX_LEVEL) {
            val anchor = tour.beside(level, width)
            assertEquals("L$level", GlobeLayoutConfig.TOUR_MAX_DEG, TourLayout.farEdgeDeg(anchor, width), 1e-9)
            assertTrue("L$level", TourLayout.nearEdgeDeg(anchor, width) < layout.silhouetteDeg(level) + GlobeLayoutConfig.MARGIN_DEG)
        }
    }

    @Test
    fun stepFoursCardSitsRightOfTheDockLevelWithItsBottom() {
        val width = widths.getValue("search")
        val anchor = tour.besideDock(0, sizes(width))
        assertEquals(TourPlacement.BESIDE_DOCK, anchor.placement)
        assertEquals(TourAlign.BOTTOM_LEFT, anchor.align)
        assertEquals(dock.first / 2 + GlobeLayoutConfig.TOUR_DOCK_GAP_M, anchor.point.x, 1e-12)
        assertEquals(layout.dockTop(0).y - dock.second, anchor.point.y, 1e-12)
        // Zoomed in (a route brings the globe back to Globe, so it's rare at step 4) it wouldn't fit within 38°, so it
        // goes beside the globe, without its pointer.
        for (level in 1..LevelSpecs.MAX_LEVEL) {
            val anchor = tour.besideDock(level, sizes(width))
            assertEquals("L$level", tour.beside(level, width), anchor)
        }
    }

    @Test
    fun theLastCardSitsOverTheGlobesUpperRight() {
        val width = widths.getValue("search")
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            val anchor = tour.overGlobe(level, width)
            assertEquals(TourAlign.CENTER_RIGHT, anchor.align)
            assertEquals("L$level", layout.silhouetteDeg(level) - GlobeLayoutConfig.TOUR_DONE_INSET_DEG, TourLayout.farEdgeDeg(anchor, width), 1e-9)
            assertTrue("L$level", anchor.point.y > 0)
        }
        // At Globe it spans from just left of center to inside the right edge, as board 29 draws it.
        val atGlobe = tour.overGlobe(0, width)
        assertEquals(-4.6, TourLayout.nearEdgeDeg(atGlobe, width), 0.1)
    }

    private companion object {
        // UiConfig's DOCK_SCALE, DOCK_WIDTH and DOCK_HEIGHT, and the cards' widths (TOUR_*_WIDTH).
        const val DOCK_SCALE = 1.3
        const val DOCK_WIDTH_DP = 656
        const val DOCK_HEIGHT_DP = 96
        const val WELCOME_DP = 480
        const val STEP_DP = 420
        const val SEARCH_DP = 400
    }
}
