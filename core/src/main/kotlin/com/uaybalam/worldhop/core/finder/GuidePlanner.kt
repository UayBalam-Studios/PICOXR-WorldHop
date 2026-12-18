package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.itinerary.ItinerarySchema
import com.uaybalam.worldhop.core.itinerary.Meal
import com.uaybalam.worldhop.core.itinerary.TimeOfDay
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.time.LocalDate

/**
 * Offline Plan my trip (D57, pure; the human: "an offline version of Plan your Days with some premade plans of any
 * suggestions chupy can provide"): a day-by-day plan from Chupi's ideas for a guide place, written in the plan schema's
 * JSON (ItinerarySchema), so ItineraryParser pins the flights, caps the stops and cleans the text exactly as it does
 * Claude's answer. Since D58 a day has meals (the human: "breakfast, lunch, dinner entries"), check-in and check-out,
 * starts after the landing, and keeps lunch and dinner near the day's sights.
 */
object GuidePlanner {
    /** A day's sight parts, each filled by one idea from its slots. */
    enum class Part(val slots: Set<TimeOfDay>) {
        MORNING(setOf(TimeOfDay.EARLY_MORNING, TimeOfDay.MORNING, TimeOfDay.LATE_MORNING)),
        AFTERNOON(setOf(TimeOfDay.MIDDAY, TimeOfDay.AFTERNOON)),
        EVENING(setOf(TimeOfDay.EVENING, TimeOfDay.NIGHT)),
        ;

        companion object {
            fun of(slot: TimeOfDay): Part = entries.first { slot in it.slots }
        }
    }

    /** One stop of a planned day: an idea's [slot], [title] and [note], a fixed line, and the [meal] a pick is. */
    data class Stop(val slot: TimeOfDay, val title: String, val note: String?, val meal: Meal? = null)

    /** What a day is (D58). */
    internal enum class Kind { ARRIVAL, FULL, DAY_TRIP, TRIP_HOME, SAME_DAY }

    /**
     * What a day can hold. The declaration order is the order a day's stops are written, and the stops are then sorted
     * by slot, stably, so a sunrise comes before breakfast, breakfast before a sight in the same slot, lunch before a
     * midday sight, a sunset before dinner and a night sight after it, and check-in right after the landing. [latest] is
     * the latest slot the item can be at, which decides whether it fits a Day 1 that starts late.
     */
    internal enum class Item(val latest: TimeOfDay, val part: Part? = null, val meal: Meal? = null) {
        CHECK_IN(TimeOfDay.NIGHT),
        BREAKFAST(TimeOfDay.MORNING, meal = Meal.BREAKFAST),
        MORNING_SIGHT(TimeOfDay.LATE_MORNING, part = Part.MORNING),
        LUNCH(TimeOfDay.MIDDAY, meal = Meal.LUNCH),
        AFTERNOON_SIGHT(TimeOfDay.AFTERNOON, part = Part.AFTERNOON),
        EVENING_SIGHT(TimeOfDay.NIGHT, part = Part.EVENING),
        DINNER(TimeOfDay.EVENING, meal = Meal.DINNER),
        CHECK_OUT(TimeOfDay.LATE_MORNING),
        ;

        companion object {
            fun sight(part: Part): Item = entries.first { it.part == part }
        }
    }

    /** A day before its sights are chosen: its [kind], when it starts ([from], Day 1 only) and the [items] it holds. */
    internal data class Frame(val kind: Kind, val from: TimeOfDay?, val items: List<Item>)

    /** Day 1 keeps its items in this order of importance, as many as fit after it starts. */
    private val ARRIVAL_PRIORITY =
        listOf(Item.CHECK_IN, Item.DINNER, Item.AFTERNOON_SIGHT, Item.LUNCH, Item.EVENING_SIGHT, Item.BREAKFAST, Item.MORNING_SIGHT)
    private val FULL_ITEMS = listOf(Item.BREAKFAST, Item.MORNING_SIGHT, Item.LUNCH, Item.AFTERNOON_SIGHT, Item.DINNER)
    private val TRIP_HOME_ITEMS = listOf(Item.BREAKFAST, Item.MORNING_SIGHT, Item.CHECK_OUT)
    private val DAY_TRIP_ITEMS = listOf(Item.BREAKFAST, Item.MORNING_SIGHT, Item.LUNCH, Item.DINNER)
    private val SAME_DAY_ITEMS = listOf(Item.LUNCH, Item.AFTERNOON_SIGHT)

    /**
     * Each day's frame, before day trips. A day holds at most MAX_STOPS_PER_DAY stops counting the flights the parser
     * pins (the landing on Day 1 for a trip saved with one, the trip home on [departureDay]), so the parser drops none:
     * - Day 1 starts at the [landing]'s time of day, or DAY_ONE_FROM without one, and keeps ARRIVAL_PRIORITY's items
     *   that fit after that, at most DAY_ONE_STOPS; landing at night, just check-in;
     * - the trip home's day: breakfast, a morning sight and check-out; Day 1 as the trip home: lunch and an afternoon
     *   sight that fit;
     * - every other day: breakfast, a morning sight, lunch, an afternoon sight and dinner.
     */
    internal fun frames(days: Int, departureDay: Int?, landing: TimeOfDay?): List<Frame> =
        (1..days).map { number ->
            val pinned = (if (number == 1 && landing != null) 1 else 0) + (if (number == departureDay) 1 else 0)
            val cap = ItineraryConfig.MAX_STOPS_PER_DAY - pinned
            when {
                number == 1 -> {
                    val from = landing ?: FinderConfig.DAY_ONE_FROM
                    when {
                        number == departureDay -> Frame(Kind.SAME_DAY, from, SAME_DAY_ITEMS.filter { it.latest >= from }.take(cap))
                        from == TimeOfDay.NIGHT -> Frame(Kind.ARRIVAL, from, listOf(Item.CHECK_IN))
                        else -> {
                            val kept = ARRIVAL_PRIORITY.filter { it.latest >= from }.take(minOf(cap, FinderConfig.DAY_ONE_STOPS))
                            Frame(Kind.ARRIVAL, from, kept.sorted())
                        }
                    }
                }
                number == departureDay -> Frame(Kind.TRIP_HOME, null, TRIP_HOME_ITEMS.take(cap))
                else -> Frame(Kind.FULL, null, FULL_ITEMS.take(cap))
            }
        }

    /**
     * Each of [days] days' stops from [start], for [city]'s [ideas] (sights and meal picks), with the trip home on
     * [departureDay] when it's inside the plan and the [landing]'s time of day for a trip saved with a flight:
     * - **day trips** take full days when the trip has DAY_TRIP_FROM_FULL_DAYS of them, one per FULL_DAYS_PER_DAY_TRIP
     *   (rounded up), spread over the trip; a day-trip day is breakfast, the trip, lunch in its town and dinner;
     * - **sights** are spread fairly ([layout]): every day gets one before any gets two. A full day wants a morning and
     *   an afternoon sight, and an evening sight fills in only where those run out. A day's first sight is the next in
     *   its part, its second prefers the first one's area (a seasonal idea still wins), and on Day 1 a sight can't be
     *   before the day starts. A full day with no sight left is "Free day to explore {city}";
     * - **meals** follow the day's sights: breakfast the morning sight's area, lunch the morning's or else the
     *   afternoon's (a day trip's town on its day), dinner the evening's, else the afternoon's, else the morning's (not
     *   a day trip's). Each is an unused pick in that area, else an unused pick that works anywhere (not for a lunch in
     *   a day trip's town), else a plain line.
     *
     * Each idea and pick is used once; a seasonal one only on a day in one of its months, and before the rest of its
     * kind. [seed] rotates the order of the rest (Plan again rearranges); the same seed gives the same plan. The plan's
     * own lines are [lines], in the plan's language (D59), with each area as its idea's label shows it.
     */
    fun days(
        city: String,
        ideas: List<Idea>,
        start: LocalDate,
        days: Int,
        departureDay: Int?,
        landing: TimeOfDay?,
        seed: Int,
        lines: GuideLines = GuideLines.EN,
    ): List<List<Stop>> {
        val dates = (0 until days).map { start.plusDays(it.toLong()) }
        val tripMonths = dates.map { it.month }.toSet()

        fun ordered(items: List<Idea>): List<Idea> {
            val seasonal = items.filter { idea -> idea.months != null && tripMonths.any(idea::inSeason) }
            return seasonal + rotated(items.filter { it.months == null }, seed)
        }

        val sights = ideas.filter { it.meal == null }
        val labels = ideas.mapNotNull { idea -> idea.area?.let { it to (idea.shownArea ?: it) } }.toMap()
        val pools = Part.entries.associateWith { part -> ordered(sights.filter { !it.dayTrip && Part.of(it.slot) == part }) }
        val anywhere = Meal.entries.associateWith { meal -> ordered(ideas.filter { it.meal == meal && it.area == null }) }
        val byArea =
            Meal.entries.associateWith { meal ->
                ideas.filter { it.meal == meal && it.area != null }.groupBy { it.area!! }.mapValues { (_, picks) -> ordered(picks) }
            }

        val frames = frames(days, departureDay, landing).toMutableList()
        val trips = assignDayTrips(frames, dates, ordered(sights.filter { it.dayTrip }))
        val wanted = frames.map { frame -> if (frame.kind == Kind.DAY_TRIP) emptyList() else frame.items.mapNotNull { it.part } }
        val parts = layout(wanted, pools.mapValues { it.value.size }).map { it.toMutableSet() }
        fillWithEvenings(frames, parts, pools.getValue(Part.EVENING).size - parts.count { Part.EVENING in it })

        val used = HashSet<Idea>()
        return frames.mapIndexed { index, frame ->
            val date = dates[index]
            val from = frame.from.takeIf { index == 0 }
            val chosen = LinkedHashMap<Item, Idea>()
            trips[index]?.let { chosen[Item.MORNING_SIGHT] = it }
            var anchor: String? = null
            for (part in Part.entries) {
                if (part !in parts[index]) continue
                val fits = { idea: Idea -> idea !in used && idea.inSeason(date.month) && (from == null || idea.slot >= from) }
                val pool = pools.getValue(part)
                val idea =
                    (if (anchor != null) pool.firstOrNull { fits(it) && (it.months != null || it.area == anchor) } else null)
                        ?: pool.firstOrNull(fits)
                        ?: continue
                used += idea
                chosen[Item.sight(part)] = idea
                if (anchor == null) anchor = idea.area
            }
            val stops = ArrayList<Pair<Item, Stop>>()
            for (item in frame.items + chosen.keys.filter { it !in frame.items }) {
                val stop =
                    when (item) {
                        Item.CHECK_IN -> Stop(frame.from ?: FinderConfig.DAY_ONE_FROM, lines.checkIn, null)
                        Item.CHECK_OUT -> Stop(FinderConfig.CHECK_OUT_AT, lines.checkOut, lines.checkOutNote)
                        Item.BREAKFAST, Item.LUNCH, Item.DINNER -> {
                            val meal = item.meal!!
                            val area = mealArea(meal, frame.kind, chosen)
                            val fits = { pick: Idea -> pick !in used && pick.inSeason(date.month) }
                            // A day trip's lunch is in its town: the city's anywhere picks don't fit there.
                            val inTown = frame.kind == Kind.DAY_TRIP && meal == Meal.LUNCH
                            val pick =
                                area?.let { byArea.getValue(meal)[it] }?.firstOrNull(fits)
                                    ?: if (inTown) null else anywhere.getValue(meal).firstOrNull(fits)
                            if (pick != null) {
                                used += pick
                                Stop(meal.slot, pick.title, pick.note, meal)
                            } else {
                                Stop(meal.slot, fallback(meal, area?.let { labels[it] ?: it }, city, lines), null, meal)
                            }
                        }
                        else -> chosen[item]?.let { Stop(it.slot, it.title, it.note) }
                    } ?: continue
                stops += item to stop
            }
            if (frame.kind == Kind.FULL && chosen.isEmpty()) stops += Item.MORNING_SIGHT to Stop(TimeOfDay.MORNING, lines.freeDay.format(city), null)
            stops.sortedBy { it.first }.map { it.second }.sortedBy { it.slot }
        }
    }

    /** The area a [meal] follows on a day of [kind] whose sights are [chosen], or null for none. */
    private fun mealArea(meal: Meal, kind: Kind, chosen: Map<Item, Idea>): String? {
        val morning = chosen[Item.MORNING_SIGHT]?.area
        val afternoon = chosen[Item.AFTERNOON_SIGHT]?.area
        val evening = chosen[Item.EVENING_SIGHT]?.area
        return when (meal) {
            Meal.BREAKFAST -> if (kind == Kind.DAY_TRIP) null else morning
            Meal.LUNCH -> morning ?: afternoon
            Meal.DINNER -> if (kind == Kind.DAY_TRIP) evening else evening ?: afternoon ?: morning
        }
    }

    /** The plain line a [meal] gets when no pick is left: breakfast never names an area, dinner falls back to the city. */
    private fun fallback(meal: Meal, area: String?, city: String, lines: GuideLines): String =
        when (meal) {
            Meal.BREAKFAST -> lines.breakfastAnywhere
            Meal.LUNCH -> area?.let { lines.lunchIn.format(it) } ?: lines.lunchAnywhere
            Meal.DINNER -> lines.dinnerIn.format(area ?: city)
        }

    /**
     * Day trips into [frames]: with at least DAY_TRIP_FROM_FULL_DAYS full days, one for every FULL_DAYS_PER_DAY_TRIP of
     * them (rounded up) as far as [trips] go, each on a full day spread over the trip and in season there. Returns the
     * trip each day got.
     */
    private fun assignDayTrips(frames: MutableList<Frame>, dates: List<LocalDate>, trips: List<Idea>): Map<Int, Idea> {
        val full = frames.indices.filter { frames[it].kind == Kind.FULL }
        if (full.size < FinderConfig.DAY_TRIP_FROM_FULL_DAYS || trips.isEmpty()) return emptyMap()
        val count = minOf((full.size + FinderConfig.FULL_DAYS_PER_DAY_TRIP - 1) / FinderConfig.FULL_DAYS_PER_DAY_TRIP, trips.size)
        val assigned = LinkedHashMap<Int, Idea>()
        for (i in 0 until count) {
            val day = full[(i + 1) * full.size / (count + 1)]
            val trip = trips.firstOrNull { it !in assigned.values && it.inSeason(dates[day].month) } ?: continue
            assigned[day] = trip
            frames[day] = Frame(Kind.DAY_TRIP, null, DAY_TRIP_ITEMS)
        }
        return assigned
    }

    /**
     * An evening sight for full days a morning or afternoon sight couldn't fill, while [left] remain: the days with
     * fewer sights first, then in order.
     */
    private fun fillWithEvenings(frames: List<Frame>, parts: List<MutableSet<Part>>, left: Int) {
        var remaining = left
        val short = frames.indices.filter { frames[it].kind == Kind.FULL && parts[it].size < FULL_DAY_SIGHTS }.sortedBy { parts[it].size }
        for (day in short) {
            if (remaining <= 0) return
            if (parts[day].add(Part.EVENING)) remaining--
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

    /** [days] as the plan schema's JSON: `{"days":[{"stops":[{"time_of_day","title","note","meal"}]}]}`. */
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
                                    stop.meal?.let { put(ItinerarySchema.MEAL, it.code) }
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

    /** A full day's sights: a morning and an afternoon one. */
    private const val FULL_DAY_SIGHTS = 2

    /** A day with no idea left; the person can replace it. These are GuideLines.EN's (D59). */
    const val FREE_DAY = "Free day to explore %s"

    /** Day 1's first stop (D58), at the landing's time of day, or DAY_ONE_FROM without a flight. */
    const val CHECK_IN = "Check in and settle"

    /** The trip home's day (D58), at CHECK_OUT_AT, before the flight home. */
    const val CHECK_OUT = "Check out"
    const val CHECK_OUT_NOTE = "Ask to store your bags"

    /** The plain lines a meal gets when its picks run out (D58); a meal's title never names the meal (the card does). */
    const val BREAKFAST_ANYWHERE = "A café near where you stay"
    const val LUNCH_IN = "A bite in %s"
    const val LUNCH_ANYWHERE = "A bite nearby"
    const val DINNER_IN = "A table in %s"
}

/**
 * The lines GuidePlanner writes itself (D58), in the plan's language (D59): the app passes its strings', English by
 * default. Each `%s` is a city or an area. A meal's line never names the meal: the card does.
 */
data class GuideLines(
    val freeDay: String = GuidePlanner.FREE_DAY,
    val checkIn: String = GuidePlanner.CHECK_IN,
    val checkOut: String = GuidePlanner.CHECK_OUT,
    val checkOutNote: String = GuidePlanner.CHECK_OUT_NOTE,
    val breakfastAnywhere: String = GuidePlanner.BREAKFAST_ANYWHERE,
    val lunchIn: String = GuidePlanner.LUNCH_IN,
    val lunchAnywhere: String = GuidePlanner.LUNCH_ANYWHERE,
    val dinnerIn: String = GuidePlanner.DINNER_IN,
) {
    /** Every line, the ones with a city or an area marked by `%s`. */
    val all: List<String> get() = listOf(freeDay, checkIn, checkOut, checkOutNote, breakfastAnywhere, lunchIn, lunchAnywhere, dinnerIn)

    companion object {
        val EN = GuideLines()
    }
}
