package com.uaybalam.worldhop.core.itinerary

import com.uaybalam.worldhop.core.config.ItineraryConfig

/** Day [day]'s stop [index] in a plan, both 0-based (D39). */
data class StopRef(val day: Int, val index: Int)

/** The stop "Add a stop" adds (D39): the human's own words, or one of Things to do's places. */
sealed interface NewStop {
    data class Text(val title: String) : NewStop

    data class AtPlace(val place: PlaceSnapshot) : NewStop

    /** One of Chupi's ideas (D58): it lands at its own [slot] instead of the end of the day, with its [note] and [meal]. */
    data class FromGuide(val title: String, val note: String?, val slot: TimeOfDay, val meal: Meal?) : NewStop
}

/** Why an edit changed nothing (D39); [code] goes in `plan_edit_refused reason`. */
enum class EditRefusal(val code: String) {
    /** No such day or stop. */
    NO_STOP("no_stop"),

    /** The flights stay put. */
    PINNED("pinned"),
    BEFORE_LANDING("before_landing"),
    AFTER_HOME("after_home"),

    /** A stop with no title. */
    BLANK("blank"),
}

/** What an edit did (D39). */
sealed interface EditResult {
    /**
     * The edited plan. [stop] is the stop moved (with its new time of day), added or removed; [at] is where it is now,
     * or where it was for a removal; [slotFrom] is its time of day before, null for an add.
     */
    data class Done(val itinerary: Itinerary, val stop: ItineraryStop, val at: StopRef, val slotFrom: TimeOfDay?) : EditResult

    /** Dropped where it was: nothing changes. */
    data object Same : EditResult

    data class Refused(val reason: EditRefusal) : EditResult
}

/**
 * The human's edits to a plan (D39): moving a stop to any position of any day, removing it, and adding one. The pinned
 * flights never move, and nothing goes before the landing or after the trip home. A moved stop keeps its time of day
 * unless its new neighbors rule it out; then it takes the nearest one they allow ([slotBetween]). So every day stays
 * in [ItineraryStop.ORDER], and a stable sort never undoes the human's order. Each edit stamps `editedAtEpochMs`.
 */
object ItineraryEdits {
    /**
     * The positions a stop can take in [day], counted in its stops without the one at [without] (the moving stop, when
     * it's in this day): from just after the landing to just before the trip home.
     */
    fun insertRange(day: ItineraryDay, without: Int? = null): IntRange {
        val stops = day.stops.filterIndexed { index, _ -> index != without }
        val first = stops.indexOfLast { it.kind == StopKind.ARRIVAL } + 1
        val home = stops.indexOfFirst { it.kind == StopKind.DEPARTURE }
        return first..(if (home >= 0) home else stops.size)
    }

    /**
     * The time of day a stop takes between [before] and [after]: its [own], moved only as far as they need. With no
     * stop before, the day starts early in the morning; with none after, or only the trip home (which has no time), it
     * ends at night.
     */
    fun slotBetween(own: TimeOfDay, before: ItineraryStop?, after: ItineraryStop?): TimeOfDay {
        val low = before?.timeOfDay ?: TimeOfDay.EARLY_MORNING
        val high = after?.timeOfDay ?: TimeOfDay.NIGHT
        // A day out of order (a file edited by hand) still gets a slot.
        return if (high < low) low else own.coerceIn(low, high)
    }

    /** The time of day a stop added at the end of [day] gets: the slot after the day's last timed stop, at most night. */
    fun addSlot(day: ItineraryDay): TimeOfDay {
        val last = day.stops.lastOrNull { it.timeOfDay != null }?.timeOfDay ?: return TimeOfDay.MORNING
        return TimeOfDay.entries.getOrNull(last.ordinal + 1) ?: TimeOfDay.NIGHT
    }

    /**
     * Moves stop [from] to position [toIndex] of day [toDay], counted in that day's stops without the moving one, so
     * it's the stop's index once it lands.
     */
    fun move(itinerary: Itinerary, from: StopRef, toDay: Int, toIndex: Int, nowEpochMs: Long): EditResult {
        val stop = itinerary.stopAt(from) ?: return EditResult.Refused(EditRefusal.NO_STOP)
        if (stop.pinned) return EditResult.Refused(EditRefusal.PINNED)
        val target = itinerary.days.getOrNull(toDay) ?: return EditResult.Refused(EditRefusal.NO_STOP)
        val without = from.index.takeIf { toDay == from.day }
        val rest = target.stops.filterIndexed { index, _ -> index != without }
        if (toIndex < 0 || toIndex > rest.size) return EditResult.Refused(EditRefusal.NO_STOP)
        val range = insertRange(target, without)
        if (toIndex < range.first) return EditResult.Refused(EditRefusal.BEFORE_LANDING)
        if (toIndex > range.last) return EditResult.Refused(EditRefusal.AFTER_HOME)
        if (toDay == from.day && toIndex == from.index) return EditResult.Same
        val own = stop.timeOfDay ?: TimeOfDay.NIGHT
        val moved = stop.copy(timeOfDay = slotBetween(own, rest.getOrNull(toIndex - 1), rest.getOrNull(toIndex)))
        val landed = rest.toMutableList().apply { add(toIndex, moved) }
        val days =
            itinerary.days.mapIndexed { index, day ->
                when (index) {
                    toDay -> day.copy(stops = landed)
                    from.day -> day.copy(stops = day.stops.filterIndexed { stopIndex, _ -> stopIndex != from.index })
                    else -> day
                }
            }
        return EditResult.Done(itinerary.copy(days = days, editedAtEpochMs = nowEpochMs), moved, StopRef(toDay, toIndex), stop.timeOfDay)
    }

    /** Removes stop [from]; the flights can't be removed. */
    fun remove(itinerary: Itinerary, from: StopRef, nowEpochMs: Long): EditResult {
        val stop = itinerary.stopAt(from) ?: return EditResult.Refused(EditRefusal.NO_STOP)
        if (stop.pinned) return EditResult.Refused(EditRefusal.PINNED)
        val days =
            itinerary.days.mapIndexed { index, day ->
                if (index == from.day) day.copy(stops = day.stops.filterIndexed { stopIndex, _ -> stopIndex != from.index }) else day
            }
        return EditResult.Done(itinerary.copy(days = days, editedAtEpochMs = nowEpochMs), stop, from, stop.timeOfDay)
    }

    /**
     * Adds [stop] at the end of day [day], before the trip home, at [addSlot]. Its title is the human's words or the
     * place's name, one line of at most MAX_TITLE characters, and it has no note: a place's card shows its kind instead.
     */
    fun add(itinerary: Itinerary, day: Int, stop: NewStop, nowEpochMs: Long): EditResult {
        val target = itinerary.days.getOrNull(day) ?: return EditResult.Refused(EditRefusal.NO_STOP)
        val place = (stop as? NewStop.AtPlace)?.place
        val words =
            when (stop) {
                is NewStop.Text -> stop.title
                is NewStop.AtPlace -> stop.place.title
                is NewStop.FromGuide -> stop.title
            }
        val title = ItineraryParser.clean(words, ItineraryConfig.MAX_TITLE)
        if (title.isEmpty()) return EditResult.Refused(EditRefusal.BLANK)
        val range = insertRange(target)
        val index: Int
        val slot: TimeOfDay
        if (stop is NewStop.FromGuide) {
            // Before the first stop that's later in the day (or untimed: the trip home), inside the movable stops.
            index =
                target.stops.indexOfFirst { it.timeOfDay == null || it.timeOfDay > stop.slot }
                    .let { if (it < 0) target.stops.size else it }
                    .coerceIn(range)
            slot = slotBetween(stop.slot, target.stops.getOrNull(index - 1), target.stops.getOrNull(index))
        } else {
            index = range.last
            slot = addSlot(target)
        }
        val guide = stop as? NewStop.FromGuide
        val note = guide?.note?.let { ItineraryParser.clean(it, ItineraryConfig.MAX_NOTE) }?.takeIf { it.isNotEmpty() }
        val added = ItineraryStop(StopKind.SUGGESTED, slot, title, note = note, place = place, meal = guide?.meal)
        val stops = target.stops.toMutableList().apply { add(index, added) }
        val days = itinerary.days.mapIndexed { dayIndex, item -> if (dayIndex == day) item.copy(stops = stops) else item }
        return EditResult.Done(itinerary.copy(days = days, editedAtEpochMs = nowEpochMs), added, StopRef(day, index), slotFrom = null)
    }

    private fun Itinerary.stopAt(ref: StopRef): ItineraryStop? = days.getOrNull(ref.day)?.stops?.getOrNull(ref.index)
}
