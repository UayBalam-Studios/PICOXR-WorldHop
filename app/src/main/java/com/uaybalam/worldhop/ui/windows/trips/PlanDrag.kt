package com.uaybalam.worldhop.ui.windows.trips

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.layout.LayoutCoordinates
import com.pico.spatial.ui.platform.SpatialAudioEffectPlayer
import com.pico.spatial.ui.platform.SpatialSoundEffect
import com.uaybalam.worldhop.core.itinerary.Bounds
import com.uaybalam.worldhop.core.itinerary.DayFrame
import com.uaybalam.worldhop.core.itinerary.DropFrame
import com.uaybalam.worldhop.core.itinerary.DropSpot
import com.uaybalam.worldhop.core.itinerary.DropTargets
import com.uaybalam.worldhop.core.itinerary.Itinerary
import com.uaybalam.worldhop.core.itinerary.ItineraryEdits
import com.uaybalam.worldhop.core.itinerary.ItineraryStop
import com.uaybalam.worldhop.core.itinerary.StopRef
import com.uaybalam.worldhop.core.saved.SavedTrip

/**
 * Where the plan board drew its parts (D39), for the drag: the board itself, the day row's view, each day's column and
 * stops view, each card drawn (by its stop), and the foot strip. Kept as LayoutCoordinates and turned into the board's
 * px when asked, so scrolling needs no bookkeeping; a part that left composition no longer counts. Plain fields, not
 * state: the gesture and the auto-scroll read them, never the composition.
 */
internal class BoardLayout {
    var board: LayoutCoordinates? = null
    var row: LayoutCoordinates? = null
    var foot: LayoutCoordinates? = null
    val columns = HashMap<Int, LayoutCoordinates>()
    val viewports = HashMap<Int, LayoutCoordinates>()
    val cards = HashMap<StopRef, LayoutCoordinates>()
    var slot: LayoutCoordinates? = null

    /**
     * Where DBG's frozen drag draws the lifted card, in the board's px: by the slot, or just above the remove area. It's
     * state, set once they're placed, so the card follows them: a placement can't read a part placed in the same pass.
     */
    var debugAnchor by mutableStateOf<Offset?>(null)
        private set

    /** The slot, or with [above] the remove area, was placed at [coordinates]. */
    fun anchorAt(coordinates: LayoutCoordinates, above: Boolean = false) {
        val bounds = boundsOf(coordinates, clip = false) ?: return
        val spot = Offset(bounds.left, if (above) bounds.top - (bounds.bottom - bounds.top) else bounds.top)
        if (debugAnchor != spot) debugAnchor = spot
    }

    /** [coordinates] in the board, whole, or [clip]ped to what shows of it. */
    fun boundsOf(coordinates: LayoutCoordinates?, clip: Boolean): Bounds? {
        val board = board?.takeIf { it.isAttached } ?: return null
        val part = coordinates?.takeIf { it.isAttached } ?: return null
        val rect = board.localBoundingBoxOf(part, clipBounds = clip)
        return Bounds(rect.left, rect.top, rect.right, rect.bottom)
    }

    /** The movable stop of [plan] whose card shows at [position], if any. */
    fun stopAt(position: Offset, plan: Itinerary): StopRef? =
        cards.entries.firstOrNull { (ref, coordinates) ->
            plan.days.getOrNull(ref.day)?.stops?.getOrNull(ref.index)?.pinned == false &&
                boundsOf(coordinates, clip = true)?.contains(position.x, position.y) == true
        }?.key

    /** The board as drawn while [drag] is on: the frame DropTargets reads. */
    fun frame(plan: Itinerary, drag: PlanDrag, slotExtent: Float, gap: Float): DropFrame? {
        val row = boundsOf(row, clip = true) ?: return null
        val days =
            plan.days.indices.mapNotNull { day ->
                val column = boundsOf(columns[day], clip = false) ?: return@mapNotNull null
                val stops =
                    cards.entries
                        .filter { (ref, coordinates) -> ref.day == day && ref != drag.from && coordinates.isAttached }
                        .sortedBy { it.key.index }
                        .mapNotNull { boundsOf(it.value, clip = false) }
                val without = drag.from.index.takeIf { drag.from.day == day }
                DayFrame(day, column.left, column.right, stops, ItineraryEdits.insertRange(plan.days[day], without))
            }
        return DropFrame(row, days, boundsOf(foot, clip = true), drag.over as? DropSpot.InDay, slotExtent, gap)
    }

    /** The day whose column holds [x], if one does. */
    fun dayAt(x: Float): Int? = columns.entries.firstOrNull { (_, column) -> boundsOf(column, clip = false)?.let { x >= it.left && x < it.right } == true }?.key
}

/** A lifted card that landed nowhere, fading where it was let go (D39). */
internal data class Fade(val stop: ItineraryStop, val at: Offset)

/**
 * The plan board's drag (D39): the gesture's callbacks, the pointer while a stop is lifted, and the fade of a card let
 * go over nothing. [trip] and [plan] are the board's, set after each composition. It asks [editor] to lift, move and
 * drop, so a real drag and DBG's frozen one share everything past the gesture, and plays PICO's drag sounds.
 */
@Stable
internal class BoardDrag(private val layout: BoardLayout, private val editor: PlanEditor, private val audio: SpatialAudioEffectPlayer) {
    var trip: SavedTrip? = null
    var plan: Itinerary? = null
    var slotExtent = 0f
    var gap = 0f

    /** Where the hand holds the lifted card, in the board's px; null without a real drag. */
    var pointer by mutableStateOf<Offset?>(null)
        private set

    /** Where on the card it was taken, so the card stays under the hand. */
    var grab by mutableStateOf(Offset.Zero)
        private set

    var fade by mutableStateOf<Fade?>(null)

    private var dragId: Long? = null

    fun stopAt(position: Offset): StopRef? = plan?.let { layout.stopAt(position, it) }

    /** The hold on [ref] became a lift at [position]: the drag's id, or null when the stop can't move now. */
    fun onLift(ref: StopRef, position: Offset): Long? {
        val trip = trip ?: return null
        val card = layout.boundsOf(layout.cards[ref], clip = false) ?: return null
        val id = editor.onDragStart(trip, ref) ?: return null
        dragId = id
        fade = null
        grab = position - Offset(card.left, card.top)
        pointer = position
        audio.playSystem(SpatialSoundEffect.OpDragBegin)
        return id
    }

    fun onMove(id: Long, position: Offset) {
        if (id != dragId) return
        pointer = position
        editor.onDragOver(id, spotAt(position))
    }

    /** Let go at [position]: the stop lands where it would, or fades when that's nowhere. */
    fun onRelease(id: Long, position: Offset) {
        if (id != dragId) return
        val spot = spotAt(position)
        if (spot == null) fadeOut()
        editor.onDrop(id, spot)
        end()
    }

    /** The system cancelled the gesture, or the board went ([reason]): nothing changes. */
    fun onCancel(id: Long, reason: String) {
        if (id != dragId) return
        fadeOut()
        editor.onDragCancel(id, reason)
        end()
    }

    /** Runs the spot again for a hand that stays while the content scrolls under it. */
    fun refresh() {
        val id = dragId ?: return
        pointer?.let { editor.onDragOver(id, spotAt(it)) }
    }

    private fun spotAt(position: Offset): DropSpot? {
        val drag = editor.drag.value ?: return null
        val plan = plan ?: return null
        val frame = layout.frame(plan, drag, slotExtent, gap) ?: return null
        return DropTargets.spot(position.x, position.y, frame)
    }

    private fun fadeOut() {
        val stop = editor.drag.value?.stop ?: return
        pointer?.let { fade = Fade(stop, it - grab) }
    }

    private fun end() {
        dragId = null
        pointer = null
        audio.playSystem(SpatialSoundEffect.OpDragEnd)
    }
}

/**
 * The plan board's gesture (D39). A press on a movable stop that's held for the system's long-press time lifts it; a
 * tap is left to the card (a place opens on Google Maps), and a scroll of the row or the column, which consumes the
 * moves, ends the hold. Once lifted, every event is read in the Initial pass and consumed, so the card's click and the
 * scrolls below see consumed events and cancel: a hold let go without moving opens nothing. A release lands the stop;
 * a system cancel arrives as an up that's already consumed (Compose's synthetic cancel) and changes nothing; so does
 * the board leaving composition mid-drag.
 */
internal suspend fun PointerInputScope.detectPlanDrag(drag: BoardDrag) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val ref = drag.stopAt(down.position) ?: return@awaitEachGesture
        val hold = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
        val id = drag.onLift(ref, hold.position) ?: return@awaitEachGesture
        var ended = false
        try {
            while (!ended) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                // Another pointer's event (a gaze hover, the other hand) isn't this drag's: the hand that holds the
                // card always ends with an up, or the system's cancel.
                val change = event.changes.firstOrNull { it.id == hold.id } ?: continue
                val cancelled = !change.pressed && change.isConsumed
                change.consume()
                when {
                    cancelled -> {
                        ended = true
                        drag.onCancel(id, PlanEditor.REASON_POINTER)
                    }
                    !change.pressed -> {
                        ended = true
                        drag.onRelease(id, change.position)
                    }
                    else -> drag.onMove(id, change.position)
                }
            }
        } finally {
            if (!ended) drag.onCancel(id, PlanEditor.REASON_BOARD_GONE)
        }
    }
}

/**
 * While a stop is lifted (D39): near the day row's sides the days scroll, and near the top or bottom of the column under
 * the hand its stops scroll, faster toward the edge ([band] px, up to [speed] px a second); the spot is found again each
 * frame, as the content moves under the hand. Runs until cancelled.
 */
internal suspend fun autoScroll(drag: BoardDrag, layout: BoardLayout, row: ScrollState, days: List<ScrollState>, band: Float, speed: Float) {
    var last = withFrameNanos { it }
    while (true) {
        val now = withFrameNanos { it }
        val seconds = (now - last) / NANOS_PER_SECOND
        last = now
        val pointer = drag.pointer ?: continue
        val view = layout.boundsOf(layout.row, clip = true) ?: continue
        val across = DropTargets.edgeSpeed(pointer.x, view.left, view.right, band, speed)
        if (across != 0f) row.dispatchRawDelta(across * seconds)
        if (pointer.y >= view.top && pointer.y < view.bottom) {
            val day = layout.dayAt(pointer.x)
            val stops = day?.let { layout.boundsOf(layout.viewports[it], clip = true) }
            if (day != null && stops != null) {
                val down = DropTargets.edgeSpeed(pointer.y, stops.top, stops.bottom, band, speed)
                if (down != 0f) days.getOrNull(day)?.dispatchRawDelta(down * seconds)
            }
        }
        drag.refresh()
    }
}

private const val NANOS_PER_SECOND = 1_000_000_000f
