package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeLayoutConfig
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.tan

/** A point by the globe, in meters from the volume's center: +x right, +y up, +z toward the viewer. */
data class LayoutPoint(val x: Double, val y: Double, val z: Double)

/**
 * Where the globe's attachments sit (D41): the search dock under the globe, the panels above the dock (its lists, its
 * hint and the dates panel) and the controls column left of it. They share a plane just in front of the sphere's
 * nearest point, so nothing they hold is ever inside the globe at any level. On that plane, seen from where PICO opens
 * a window, the dock's top sits just below the sphere's silhouette and the column's right edge just left of it, and
 * neither goes further than MAX_DOWN_DEG or MAX_SIDE_DEG from straight ahead: past Area the globe is wider than that,
 * so they cross in front of its edge instead of riding the grown volume out of view (zoom-3d). Pure.
 */
class GlobeLayout(private val zoom: ZoomGeometry = ZoomGeometry()) {
    /** The attachments' plane at [level]: [GlobeLayoutConfig.CLEAR_M] in front of the sphere. */
    fun frontZ(level: Int): Double = zoom.radiusM(level) + GlobeLayoutConfig.CLEAR_M

    /** The sphere's angular radius at [level], seen from [GlobeLayoutConfig.VIEW_DISTANCE_M]. */
    fun silhouetteDeg(level: Int): Double = Math.toDegrees(asin(zoom.radiusM(level) / GlobeLayoutConfig.VIEW_DISTANCE_M))

    /** The dock's top center at [level]; the panels above the dock sit on its plane, their bottom just above it. */
    fun dockTop(level: Int): LayoutPoint {
        val z = frontZ(level)
        val angle = min(silhouetteDeg(level) + GlobeLayoutConfig.MARGIN_DEG, GlobeLayoutConfig.MAX_DOWN_DEG)
        return LayoutPoint(0.0, -(GlobeLayoutConfig.VIEW_DISTANCE_M - z) * tan(Math.toRadians(angle)), z)
    }

    /**
     * The trip title's bottom center at [level] (D51): on the same plane, [GlobeLayoutConfig.TITLE_MARGIN_DEG] above the
     * sphere's silhouette, and never further up than [GlobeLayoutConfig.MAX_UP_DEG].
     */
    fun titleBottom(level: Int): LayoutPoint {
        val z = frontZ(level)
        val angle = min(silhouetteDeg(level) + GlobeLayoutConfig.TITLE_MARGIN_DEG, GlobeLayoutConfig.MAX_UP_DEG)
        return LayoutPoint(0.0, (GlobeLayoutConfig.VIEW_DISTANCE_M - z) * tan(Math.toRadians(angle)), z)
    }

    /** The controls column's right edge, at its middle, at [level]: [GlobeLayoutConfig.COLUMN_MARGIN_DEG] left of the silhouette. */
    fun columnRight(level: Int): LayoutPoint {
        val z = frontZ(level)
        val angle = min(silhouetteDeg(level) + GlobeLayoutConfig.COLUMN_MARGIN_DEG, GlobeLayoutConfig.MAX_SIDE_DEG)
        return LayoutPoint(-(GlobeLayoutConfig.VIEW_DISTANCE_M - z) * tan(Math.toRadians(angle)), 0.0, z)
    }

    /**
     * Whether a note [noteWidthM] wide fits left of the controls column, [columnWidthM] wide, at [level] (Talk to Chupi's,
     * 2026-11-29): its far edge within TOUR_EDGE_MAX_DEG, PICO's limit. Where it doesn't (Area and Close-up), the note
     * goes right of the column, over the globe's edge, which the column crosses there anyway.
     */
    fun noteFitsLeftOfColumn(level: Int, columnWidthM: Double, noteWidthM: Double): Boolean {
        val right = columnRight(level)
        val far = -right.x + columnWidthM + noteWidthM
        return Math.toDegrees(atan(far / (GlobeLayoutConfig.VIEW_DISTANCE_M - right.z))) <= GlobeLayoutConfig.TOUR_EDGE_MAX_DEG
    }

    companion object {
        /** How far off straight ahead [point] is, seen from [GlobeLayoutConfig.VIEW_DISTANCE_M] in front of the center. */
        fun offAxisDeg(point: LayoutPoint): Double =
            Math.toDegrees(atan(hypot(point.x, point.y) / (GlobeLayoutConfig.VIEW_DISTANCE_M - point.z)))
    }
}
