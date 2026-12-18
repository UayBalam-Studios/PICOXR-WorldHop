package com.uaybalam.worldhop.core.itinerary

/** A rectangle in px, in the plan board's own coordinates (D39). */
data class Bounds(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val centerY: Float get() = (top + bottom) / 2

    fun contains(x: Float, y: Float): Boolean = x >= left && x < right && y >= top && y < bottom
}

/** Where a lifted stop would land (D39): position [index] of day [day] (both 0-based), or the remove area. */
sealed interface DropSpot {
    data class InDay(val day: Int, val index: Int) : DropSpot

    data object Remove : DropSpot
}

/**
 * One day column as the board drew it: its x range, its cards' bounds in order, the lifted stop left out, and the
 * positions a stop can take there ([ItineraryEdits.insertRange] without the lifted stop). A card's bounds are where it's
 * drawn, unclipped, so a card scrolled out of the column's view still counts.
 */
data class DayFrame(val day: Int, val left: Float, val right: Float, val stops: List<Bounds>, val range: IntRange)

/**
 * The board as drawn: the day row's visible area, its columns [gap] apart, the remove area (while it shows), and the
 * "Drop here" slot ([slot], [slotExtent] tall with its gap), which pushes the cards after it down.
 */
data class DropFrame(
    val row: Bounds,
    val days: List<DayFrame>,
    val remove: Bounds?,
    val slot: DropSpot.InDay?,
    val slotExtent: Float,
    val gap: Float,
)

/** The plan board's drop geometry (D39), pure, in px. */
object DropTargets {
    /**
     * Where a stop held at ([x], [y]) would land: the remove area wins; otherwise, inside the day row, the day whose
     * column (widened by half the gap on each side) holds x, at the position after every card whose middle is above y,
     * kept inside the day's range (after the landing, before the trip home). Cards after the shown slot count at their
     * rest positions, as if the slot weren't there, so the spot a slot shows is the spot it gives again: it can't flip
     * between two positions. Null is nowhere: a release there changes nothing.
     */
    fun spot(x: Float, y: Float, frame: DropFrame): DropSpot? {
        if (frame.remove?.contains(x, y) == true) return DropSpot.Remove
        if (!frame.row.contains(x, y)) return null
        val half = frame.gap / 2
        val day = frame.days.firstOrNull { x >= it.left - half && x < it.right + half } ?: return null
        val slot = frame.slot?.takeIf { it.day == day.day }
        val above =
            day.stops.withIndex().count { (index, bounds) ->
                val rest = if (slot != null && index >= slot.index) bounds.centerY - frame.slotExtent else bounds.centerY
                rest < y
            }
        if (day.range.isEmpty()) return null
        return DropSpot.InDay(day.day, above.coerceIn(day.range))
    }

    /**
     * How fast to scroll while a stop is held at [position] of a view from [start] to [end]: nothing between the
     * [band]s at its edges, then faster toward the edge, up to [max] at it and beyond; negative toward [start].
     */
    fun edgeSpeed(position: Float, start: Float, end: Float, band: Float, max: Float): Float {
        if (band <= 0f || end <= start) return 0f
        return when {
            position < start + band -> -max * ((start + band - position) / band).coerceAtMost(1f)
            position > end - band -> max * ((position - (end - band)) / band).coerceAtMost(1f)
            else -> 0f
        }
    }
}
