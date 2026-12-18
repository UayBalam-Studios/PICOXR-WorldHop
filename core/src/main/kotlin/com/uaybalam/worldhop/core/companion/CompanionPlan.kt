package com.uaybalam.worldhop.core.companion

import com.uaybalam.worldhop.core.config.CompanionConfig
import com.uaybalam.worldhop.core.config.GlobeLayoutConfig
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.globe.GlobeLayout
import com.uaybalam.worldhop.core.globe.TourAlign
import com.uaybalam.worldhop.core.globe.TourAnchor
import com.uaybalam.worldhop.core.globe.ZoomGeometry
import com.uaybalam.worldhop.core.math.Vec3
import kotlin.math.abs
import kotlin.math.atan
import kotlin.math.max
import kotlin.math.tan

/** A tour card as it's drawn: where its Augment anchors (TourLayout) and its measured size in meters. */
data class CardFootprint(val anchor: TourAnchor, val widthM: Double, val heightM: Double)

/**
 * What Chupi plans round, in the globe volume's frame (meters from its center, +y up, +z toward where PICO opened it),
 * so that no zoom moves it (the human's feedback, 2026-11-23: zooming in sent Chupi across the globe). It keeps clear
 * of the globe as the deepest level shows it and of the controls column wherever any level puts it, and its perch
 * window opens far enough left that neither ever covers it. Pure.
 */
class CompanionPlan(private val zoom: ZoomGeometry = ZoomGeometry(), private val layout: GlobeLayout = GlobeLayout(zoom)) {
    /** The deepest level, which Chupi plans round. */
    val level: Int = LevelSpecs.ALL.lastIndex

    /** The planned sphere's radius in the volume's frame. */
    fun radiusM(): Double = zoom.radiusM(level)

    /**
     * The controls column's footprint at [level]: it hangs left of GlobeLayout's right-edge point (its Augment's
     * CenterRight anchor), COLUMN_WIDTH_M wide and COLUMN_FOOTPRINT_HEIGHT_M tall about it. The height is generous:
     * the column turns to face you (an Augment follows the viewer), and on the headset its edges sat higher than the
     * layout said.
     */
    fun column(level: Int): List<Vec3> {
        val a = layout.columnRight(level)
        val h = CompanionConfig.COLUMN_FOOTPRINT_HEIGHT_M / 2.0
        val outer = a.x - CompanionConfig.COLUMN_WIDTH_M
        return listOf(Vec3(a.x, a.y + h, a.z), Vec3(outer, a.y + h, a.z), Vec3(outer, a.y - h, a.z), Vec3(a.x, a.y - h, a.z))
    }

    /** A tour card's corners in the volume's frame, from its anchor's point, which edge sits on it and its size. */
    fun card(f: CardFootprint): List<Vec3> {
        val p = f.anchor.point
        val (left, right) =
            when (f.anchor.align) {
                TourAlign.CENTER_LEFT, TourAlign.BOTTOM_LEFT -> p.x to p.x + f.widthM
                TourAlign.TOP_CENTER -> p.x - f.widthM / 2.0 to p.x + f.widthM / 2.0
            }
        val (bottom, top) =
            when (f.anchor.align) {
                TourAlign.BOTTOM_LEFT -> p.y to p.y + f.heightM
                TourAlign.CENTER_LEFT -> p.y - f.heightM / 2.0 to p.y + f.heightM / 2.0
                TourAlign.TOP_CENTER -> p.y - f.heightM to p.y
            }
        return listOf(Vec3(right, top, p.z), Vec3(left, top, p.z), Vec3(left, bottom, p.z), Vec3(right, bottom, p.z))
    }

    /** The column at every level: Chupi keeps clear of all of them, so a zoom never moves it. */
    fun columns(): List<List<Vec3>> = LevelSpecs.ALL.indices.map(::column)

    /** The level whose volume is nearest [volumeM]: the globe's level, as its window is sized now. */
    fun levelFor(volumeM: Double): Int = LevelSpecs.ALL.indices.minBy { abs(zoom.volumeM(it) - volumeM) }

    /**
     * How far left of the globe's center the perch window's middle goes, at the globe's depth, planned for [at]: seen
     * from where PICO opens windows ([GlobeLayoutConfig.VIEW_DISTANCE_M] in front of it), Chupi's folded body on the twig
     * clears that level's sphere and column (RoomSpots' own perch check), then PERCH_CLEAR_DEG more. Seen from farther
     * back, as you usually are, it clears them by more: the column is nearer you than the perch.
     */
    fun perchCenterXM(at: Int = level): Double {
        val view = GlobeLayoutConfig.VIEW_DISTANCE_M
        val g = RoomGeometry(Vec3(0.0, 0.0, view), Vec3.ZERO, zoom.radiusM(at), nowPanels = listOf(Panel(column(at))))
        var lo = 0.0
        var hi = view * PERCH_SEARCH_TAN
        repeat(PERCH_SEARCH_STEPS) {
            val mid = (lo + hi) / 2.0
            if (RoomSpots.place(SpotKind.PERCH, g.copy(perch = Vec3(-mid, 0.0, 0.0))) != null) hi = mid else lo = mid
        }
        val deg = Math.toDegrees(atan(hi / view)) + CompanionConfig.PERCH_CLEAR_DEG
        return view * tan(Math.toRadians(deg))
    }

    /**
     * The gap between the globe's volume, [volumeM] wide now, and the perch window that puts its middle at
     * [perchCenterXM] for the level the globe shows now: what `Placement.left(globe, offset)` takes, in meters. Planned
     * for the deepest level until 2026-11-26, the perch stood 39.8° off the globe's center beside the Globe level's
     * globe, and Chupi, guiding from it through the walk-through, looked far away (the human: "Chupi now stand very far
     * from the globe"); at the Globe level it's 31.8°. A zoom that grows the globe over it closes the window
     * (CompanionSession), and it reopens beside the bigger globe.
     */
    fun perchGapM(volumeM: Double): Double =
        max(0.0, perchCenterXM(levelFor(volumeM)) - volumeM / 2.0 - CompanionConfig.PERCH_VOLUME_W_M / 2.0)

    private companion object {
        /** The search for the perch's spot runs out to 60° (tan 60°) in this many halvings. */
        const val PERCH_SEARCH_TAN = 1.732
        const val PERCH_SEARCH_STEPS = 40
    }
}
