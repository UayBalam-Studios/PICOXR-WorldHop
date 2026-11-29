package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.itinerary.ItinerarySchema
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.time.LocalDate

/**
 * Offline Plan my trip (D57, pure; the human: "an offline version of Plan your Days with some premade plans of any
 * suggestions chupy can provide"): a day-by-day plan from Chupi's ideas for a guide place, written in the plan schema's
 * JSON (ItinerarySchema), so ItineraryParser pins the trip home, caps the stops and cleans the text exactly as it does
 * Claude's answer. A plan saved offline has no flight, so there's no landing to pin.
 */
object GuidePlanner {
    /** A day's parts, each filled by one idea from its slots. */
    enum class Part(val slots: Set<TimeOfDay>) {
        MORNING(setOf(TimeOfDay.EARLY_MORNING, TimeOfDay.MORNING, TimeOfDay.LATE_MORNING)),
        AFTERNOON(setOf(TimeOfDay.MIDDAY, TimeOfDay.AFTERNOON)),
        EVENING(setOf(TimeOfDay.EVENING, TimeOfDay.NIGHT)),
        ;

        companion object {
            fun of(slot: TimeOfDay): Part = entries.first { slot in it.slots }
        }
    }

    /** One stop of a planned day: an idea's [slot], [title] and [note], or the free day's line. */
    data class Stop(val slot: TimeOfDay, val title: String, val note: String?)

    /**
     * Each of [days] days' stops from [start], for [city]'s [ideas]. The parts a day wants:
     * - Day 1 an afternoon and an evening idea (when the flight lands isn't known);
     * - [departureDay], the plan day of the trip home when it's inside the plan, a morning idea before it;
     * - every other day a morning, an afternoon and an evening idea.
     *
     * A week or more wants more ideas than a place has, so they're spread over the trip ([layout]): every day gets one
     * before any gets a second. Each idea is used once, a seasonal one only on a day in one of its months, and the trip's
     * seasonal ideas before the rest of their part; a part's ideas go to its days in order. [seed] rotates the order of
     * the rest (Plan again rearranges). A day other than [departureDay] that's left with nothing gets "Free day to
     * explore {city}".
     */
    fun days(city: String, ideas: List<Idea>, start: LocalDate, days: Int, departureDay: Int?, seed: Int): List<List<Stop>> {
        val dates = (0 until days).map { start.plusDays(it.toLong()) }
        val tripMonths = dates.map { it.month }.toSet()
        val pools =
            Part.entries.associateWith { part ->
                val mine = ideas.filter { Part.of(it.slot) == part }
                val seasonal = mine.filter { idea -> idea.months != null && tripMonths.any(idea::inSeason) }
                seasonal + rotated(mine.filter { it.months == null }, seed)
            }
        val wanted =
            (1..days).map { number ->
                when (number) {
                    departureDay -> if (number == 1) listOf(Part.AFTERNOON) else listOf(Part.MORNING)
                    1 -> listOf(Part.AFTERNOON, Part.EVENING)
                    else -> Part.entries
                }
            }
        val parts = layout(wanted, pools.mapValues { it.value.size })
        val stops = List(days) { mutableListOf<Stop>() }
        val used = HashSet<Idea>()
        for (part in Part.entries) {
            for (index in parts.indices) {
                if (part !in parts[index]) continue
                val idea = pools.getValue(part).firstOrNull { it !in used && it.inSeason(dates[index].month) } ?: continue
                used += idea
                stops[index] += Stop(idea.slot, idea.title, idea.note)
            }
        }
        return stops.mapIndexed { index, day ->
            if (day.isEmpty() && index + 1 != departureDay) listOf(Stop(TimeOfDay.MORNING, FREE_DAY.format(city), null)) else day.sortedBy { it.slot }
        }
    }

    /**
     * The parts each day gets from [supply] ideas a part, in rounds: no day gets a second idea while a day that wants one
     * has none, nor a third before every day has two. In a round the days with fewer parts choose first (the trip home's
     * morning, then Day 1), and a day takes, of its parts still empty, the one with the most ideas left for the days
     * still wanting it; ties go in the day's own order.
     */
    private fun layout(wanted: List<List<Part>>, supply: Map<Part, Int>): List<Set<Part>> {
        val left = supply.toMutableMap()
        val taken = List(wanted.size) { mutableSetOf<Part>() }
        val order = wanted.indices.sortedBy { wanted[it].size }
        fun share(part: Part): Double = left.getValue(part).toDouble() / wanted.indices.count { part in wanted[it] && part !in taken[it] }
        repeat(Part.entries.size) {
            for (day in order) {
                val part = wanted[day].filter { it !in taken[day] && left.getValue(it) > 0 }.maxByOrNull(::share) ?: continue
                taken[day] += part
                left[part] = left.getValue(part) - 1
            }
        }
        return taken
    }

    /** [days] as the plan schema's JSON: `{"days":[{"stops":[{"time_of_day","title","note"}]}]}`. */
    fun json(days: List<List<Stop>>): String =
        buildJsonObject {
            putJsonArray(ItinerarySchema.DAYS) {
                for (stops in days) {
                    addJsonObject {
                        putJsonArray(ItinerarySchema.STOPS) {
                            for (stop in stops) {
                                addJsonObject {
                                    put(ItinerarySchema.TIME_OF_DAY, stop.slot.code)
                                    put(ItinerarySchema.TITLE, stop.title)
                                    stop.note?.let { put(ItinerarySchema.NOTE, it) }
                                }
                            }
                        }
                    }
                }
            }
        }.toString()

    /** [items] starting [seed] places in, wrapping round. */
    private fun <T> rotated(items: List<T>, seed: Int): List<T> {
        if (items.isEmpty()) return items
        val shift = Math.floorMod(seed, items.size)
        return items.drop(shift) + items.take(shift)
    }

    /** A day with no idea left; the person can replace it. */
    const val FREE_DAY = "Free day to explore %s"
}
