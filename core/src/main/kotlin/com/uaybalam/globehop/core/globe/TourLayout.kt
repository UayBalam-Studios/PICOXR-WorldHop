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
    TOP_CENTER,
}

/**
 * Where a tour card's Augment anchors: [point] on the attachments' plane, the card's [align] edge on it. [placement] is
 * the one it got, which is [TourPlacement.BESIDE] when step 4's card doesn't fit right of the dock (its pointer then goes).
 */
data class TourAnchor(val point: LayoutPoint, val align: TourAlign, val placement: TourPlacement)

/** A card's width and the dock's size, in meters as drawn. */
data class TourSizes(val cardWidthM: Double, val dockWidthM: Double, val dockHeightM: Double)

/**
 * Where the walk-through's cards sit when Chupi can't show them (D44, D51), on GlobeLayout's plane in front of the
 * sphere, like the dock and the column, seen from where PICO opens a window. None covers the globe at the Globe level
 * (the human, 2026-11-26: "The planet should look free"). Beside the globe a card's left edge sits just right of the
 * silhouette, level with the center, and may reach out to [GlobeLayoutConfig.TOUR_EDGE_MAX_DEG]; zoomed in, where that
 * doesn't fit, it slides in over the edge, as the column does. Search's sits right of the dock, level with its bottom,
 * so its pointer is on Search (beside the globe when its far edge would pass [GlobeLayoutConfig.TOUR_MAX_DEG]). The
 * results' and the saved trip's hang under the dock, since the results and Trips windows hold the right. Pure.
 */
class TourLayout(private val layout: GlobeLayout = GlobeLayout()) {
    fun anchor(placement: TourPlacement, level: Int, sizes: TourSizes): TourAnchor =
        when (placement) {
            TourPlacement.BESIDE -> beside(level, sizes.cardWidthM)
            TourPlacement.BESIDE_DOCK -> besideDock(level, sizes)
            TourPlacement.UNDER_DOCK -> underDock(level, sizes)
        }

    /** Right of the globe, level with its center; in over its edge only when even TOUR_EDGE_MAX_DEG can't hold it. */
    fun beside(level: Int, widthM: Double): TourAnchor {
        val z = layout.frontZ(level)
        val near = across(z, layout.silhouetteDeg(level) + GlobeLayoutConfig.MARGIN_DEG)
        val x = min(near, across(z, GlobeLayoutConfig.TOUR_EDGE_MAX_DEG) - widthM)
        return TourAnchor(LayoutPoint(x, 0.0, z), TourAlign.CENTER_LEFT, TourPlacement.BESIDE)
    }

    /** Right of the dock, its bottom level with the dock's; beside the globe when that would reach too far out. */
    fun besideDock(level: Int, sizes: TourSizes): TourAnchor {
        val dock = layout.dockTop(level)
        val x = sizes.dockWidthM / 2 + GlobeLayoutConfig.TOUR_DOCK_GAP_M
        if (x > farthestLeft(dock.z, sizes.cardWidthM)) return beside(level, sizes.cardWidthM)
        return TourAnchor(LayoutPoint(x, dock.y - sizes.dockHeightM, dock.z), TourAlign.BOTTOM_LEFT, TourPlacement.BESIDE_DOCK)
    }

    /** Under the dock, centered, its top TOUR_DOCK_GAP_M below the dock's bottom. */
    fun underDock(level: Int, sizes: TourSizes): TourAnchor {
        val dock = layout.dockTop(level)
        val y = dock.y - sizes.dockHeightM - GlobeLayoutConfig.TOUR_DOCK_GAP_M
        return TourAnchor(LayoutPoint(0.0, y, dock.z), TourAlign.TOP_CENTER, TourPlacement.UNDER_DOCK)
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
                    TourAlign.TOP_CENTER -> anchor.point.x + widthM / 2
                }
            return Math.toDegrees(atan(far / (GlobeLayoutConfig.VIEW_DISTANCE_M - anchor.point.z)))
        }

        /** The angle off straight ahead of the card's near side, horizontally. */
        fun nearEdgeDeg(anchor: TourAnchor, widthM: Double): Double {
            val near =
                when (anchor.align) {
                    TourAlign.CENTER_LEFT, TourAlign.BOTTOM_LEFT -> anchor.point.x
                    TourAlign.TOP_CENTER -> anchor.point.x - widthM / 2
                }
            return Math.toDegrees(atan(near / (GlobeLayoutConfig.VIEW_DISTANCE_M - anchor.point.z)))
        }
    }
}
