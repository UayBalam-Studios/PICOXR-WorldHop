package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeLayoutConfig
import com.uaybalam.globehop.core.tour.TourPlacement
import kotlin.math.atan
import kotlin.math.min
import kotlin.math.tan

/** Which of a tour card's edges sits on its anchor point. */
enum class TourAlign {
    CENTER_LEFT,
    BOTTOM_LEFT,
    CENTER_RIGHT,
}

/**
 * Where a tour card's Augment anchors: [point] on the attachments' plane, the card's [align] edge on it. [placement] is
 * the one it got, which is [TourPlacement.BESIDE] when step 4's card doesn't fit right of the dock (its pointer then goes).
 */
data class TourAnchor(val point: LayoutPoint, val align: TourAlign, val placement: TourPlacement)

/** A card's width and the dock's size, in meters as drawn. */
data class TourSizes(val cardWidthM: Double, val dockWidthM: Double, val dockHeightM: Double)

/**
 * Where the first-flight tour's cards sit (D44), on GlobeLayout's plane in front of the sphere, like the dock and the
 * column, seen from where PICO opens a window. Beside the globe a card mirrors the column: its left edge just right of
 * the silhouette, level with the center. Step 4's sits right of the dock, level with its bottom, so its pointer is on
 * Search. The last card sits over the globe's upper right, pointing at the results. No card's far edge goes past
 * [GlobeLayoutConfig.TOUR_MAX_DEG]: at the zoomed levels a card beside the globe slides in over its edge, as the column
 * does, and step 4's card goes beside the globe when it doesn't fit by the dock. Pure.
 */
class TourLayout(private val layout: GlobeLayout = GlobeLayout()) {
    fun anchor(placement: TourPlacement, level: Int, sizes: TourSizes): TourAnchor =
        when (placement) {
            TourPlacement.BESIDE -> beside(level, sizes.cardWidthM)
            TourPlacement.BESIDE_DOCK -> besideDock(level, sizes)
            TourPlacement.OVER_GLOBE -> overGlobe(level, sizes.cardWidthM)
        }

    /** Right of the globe, level with its center. */
    fun beside(level: Int, widthM: Double): TourAnchor {
        val z = layout.frontZ(level)
        val near = across(z, layout.silhouetteDeg(level) + GlobeLayoutConfig.MARGIN_DEG)
        val x = min(near, farthestLeft(z, widthM))
        return TourAnchor(LayoutPoint(x, 0.0, z), TourAlign.CENTER_LEFT, TourPlacement.BESIDE)
    }

    /** Right of the dock, its bottom level with the dock's; beside the globe when that would reach too far out. */
    fun besideDock(level: Int, sizes: TourSizes): TourAnchor {
        val dock = layout.dockTop(level)
        val x = sizes.dockWidthM / 2 + GlobeLayoutConfig.TOUR_DOCK_GAP_M
        if (x > farthestLeft(dock.z, sizes.cardWidthM)) return beside(level, sizes.cardWidthM)
        return TourAnchor(LayoutPoint(x, dock.y - sizes.dockHeightM, dock.z), TourAlign.BOTTOM_LEFT, TourPlacement.BESIDE_DOCK)
    }

    /** In front of the globe's upper right: the card's right edge inside the silhouette, its pointer on that edge. */
    fun overGlobe(level: Int, widthM: Double): TourAnchor {
        val z = layout.frontZ(level)
        val right = min(across(z, layout.silhouetteDeg(level) - GlobeLayoutConfig.TOUR_DONE_INSET_DEG), across(z, GlobeLayoutConfig.TOUR_MAX_DEG))
        val y = across(z, GlobeLayoutConfig.TOUR_DONE_UP_DEG)
        return TourAnchor(LayoutPoint(right, y, z), TourAlign.CENTER_RIGHT, TourPlacement.OVER_GLOBE)
    }

    /** The distance from straight ahead, on the plane at [z], of a point [deg] off to the side. */
    private fun across(z: Double, deg: Double): Double = (GlobeLayoutConfig.VIEW_DISTANCE_M - z) * tan(Math.toRadians(deg))

    /** The furthest right a card [widthM] wide can start on the plane at [z] with its far edge within TOUR_MAX_DEG. */
    private fun farthestLeft(z: Double, widthM: Double): Double = across(z, GlobeLayoutConfig.TOUR_MAX_DEG) - widthM

    companion object {
        /** The angle off straight ahead of the card's far side, horizontally, for a card [widthM] wide at [anchor]. */
        fun farEdgeDeg(anchor: TourAnchor, widthM: Double): Double {
            val far =
                when (anchor.align) {
                    TourAlign.CENTER_LEFT, TourAlign.BOTTOM_LEFT -> anchor.point.x + widthM
                    TourAlign.CENTER_RIGHT -> anchor.point.x
                }
            return Math.toDegrees(atan(far / (GlobeLayoutConfig.VIEW_DISTANCE_M - anchor.point.z)))
        }

        /** The angle off straight ahead of the card's near side, horizontally. */
        fun nearEdgeDeg(anchor: TourAnchor, widthM: Double): Double {
            val near =
                when (anchor.align) {
                    TourAlign.CENTER_LEFT, TourAlign.BOTTOM_LEFT -> anchor.point.x
                    TourAlign.CENTER_RIGHT -> anchor.point.x - widthM
                }
            return Math.toDegrees(atan(near / (GlobeLayoutConfig.VIEW_DISTANCE_M - anchor.point.z)))
        }
    }
}
