package com.uaybalam.worldhop.core.finder

import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.itinerary.Meal
import com.uaybalam.worldhop.core.itinerary.TimeOfDay
import com.uaybalam.worldhop.core.landmarks.codePointLength
import com.uaybalam.worldhop.core.trip.Decoded
import com.uaybalam.worldhop.core.trip.StoreJson
import kotlinx.serialization.Serializable
import java.time.Month

/**
 * One of Chupi's premade ideas for a guide place (D57, offline Plan my trip): a thing to do ([title], an optional short
 * [note]) at a time of day ([slot]), the trip style it suits, and for a seasonal one the [months] it's in. Since D58 a
 * sight has its [area] (a neighborhood, or a day trip's town) and may be a [dayTrip]; a [meal] pick has the meal's slot
 * and an area only when it's tied to one (else it works anywhere).
 *
 * In Chinese (D59) [title], [note] and [areaLabel] are the translation's, while [key] keeps the English title and
 * [area] the English area: the planner matches areas by it, and a plan made in English still finds its ideas by [key].
 */
data class Idea(
    val title: String,
    val note: String?,
    val slot: TimeOfDay,
    val style: TripStyle?,
    val months: Set<Month>?,
    val area: String? = null,
    val meal: Meal? = null,
    val dayTrip: Boolean = false,
    val key: String = title,
    val areaLabel: String? = null,
) {
    /** Whether it can happen in [month]: an idea without months can happen in any. */
    fun inSeason(month: Month): Boolean = months == null || month in months

    /** The area as it's written for the reader: the translation's label, else the English area. */
    val shownArea: String? get() = areaLabel ?: area

    /** Whether [text] is this idea's title in either language. */
    fun isTitled(text: String): Boolean = text == title || text == key
}

/** The ideas that decoded, by place id in the file's order, or every rule they break, each with its path. */
sealed interface IdeasFile {
    data class Ok(val ideas: Map<String, List<Idea>>) : IdeasFile

    data class Invalid(val errors: List<String>) : IdeasFile
}

/**
 * `assets/finder/ideas.json` (D57; version 2 since D58, pure): `{"version":2,"areas":{"<place id>":["<area>",…]},
 * "ideas":{"<place id>":[{"title","note","slot","style","months","area","meal","dayTrip"}]}}`. Unknown fields are
 * ignored. tools/finder_ideas/build_ideas.py writes it and checks the same rules (FinderConfig, ItineraryConfig):
 * - with [Guide], every key is a guide place's id;
 * - a place has MIN_AREAS to MAX_AREAS areas, each one line, not blank, at most MAX_AREA code points, unique (ignoring
 *   case), and each with at least one sight;
 * - a title is one line, not blank, at most MAX_TITLE code points and unique within its place (ignoring case);
 * - a note, when given, is not blank and at most MAX_NOTE code points;
 * - a slot is a time of day's code (`early_morning` … `night`), a style a trip style's code;
 * - months, when given, are 1–12, ascending, without repeats, and not empty;
 * - an area, when given, is one of its place's;
 * - a sight (no meal) has an area; a day trip is a sight that starts in the morning (early to late morning);
 * - a meal is a meal's code, at that meal's slot (breakfast in the morning, lunch at midday, dinner in the evening),
 *   and never a day trip;
 * - a place has MIN_SIGHTS to MAX_SIGHTS sights, at most MAX_DAY_TRIPS of them day trips, and MIN_MEALS to MAX_MEALS
 *   picks of each meal, at least MIN_ANYWHERE_MEALS of them year-round with no area.
 */
object IdeasCodec {
    fun decode(text: String, guide: Guide? = null): IdeasFile =
        when (val decoded = StoreJson.decode(text, IdeasRecord.serializer()) { it }) {
            is Decoded.Corrupt -> IdeasFile.Invalid(listOf(decoded.reason))
            is Decoded.Ok -> validate(decoded.value, guide)
        }

    private fun validate(file: IdeasRecord, guide: Guide?): IdeasFile {
        val errors = mutableListOf<String>()
        if (file.version != FinderConfig.IDEAS_VERSION) errors += "version: must be ${FinderConfig.IDEAS_VERSION}"
        if (file.ideas.isEmpty()) errors += "ideas: none"
        val decoded = LinkedHashMap<String, List<Idea>>()
        for ((id, records) in file.ideas) {
            val at = "ideas.$id"
            if (guide != null && guide.place(id) == null) errors += "$at: not a guide place"
            val areas = file.areas[id].orEmpty()
            errors += areaProblems("areas.$id", areas)
            val titles = HashSet<String>()
            val ideas = ArrayList<Idea>(records.size)
            records.forEachIndexed { index, record ->
                val problems = record.problems("$at[$index]", areas)
                if (!titles.add(record.title.trim().lowercase())) problems += "$at[$index].title: \"${record.title}\" twice"
                errors += problems
                if (problems.isEmpty()) ideas += record.toIdea()
            }
            errors += countProblems(at, records)
            for (area in areas) {
                if (records.none { it.meal == null && it.area == area }) errors += "areas.$id: \"$area\" has no sight"
            }
            decoded[id] = ideas
        }
        for (id in file.areas.keys - file.ideas.keys) errors += "areas.$id: no ideas"
        return if (errors.isEmpty()) IdeasFile.Ok(decoded) else IdeasFile.Invalid(errors)
    }

    private fun areaProblems(at: String, areas: List<String>): List<String> {
        val problems = mutableListOf<String>()
        if (areas.size !in FinderConfig.MIN_AREAS..FinderConfig.MAX_AREAS) {
            problems += "$at: ${areas.size} areas, not ${FinderConfig.MIN_AREAS}–${FinderConfig.MAX_AREAS}"
        }
        val seen = HashSet<String>()
        areas.forEachIndexed { index, area ->
            when {
                area.isBlank() -> problems += "$at[$index]: blank"
                '\n' in area -> problems += "$at[$index]: not one line"
                area.codePointLength() > FinderConfig.MAX_AREA -> problems += "$at[$index]: over ${FinderConfig.MAX_AREA}"
            }
            if (!seen.add(area.trim().lowercase())) problems += "$at[$index]: \"$area\" twice"
        }
        return problems
    }

    private fun countProblems(at: String, records: List<IdeaRecord>): List<String> {
        val problems = mutableListOf<String>()
        val sights = records.filter { it.meal == null }
        if (sights.size !in FinderConfig.MIN_SIGHTS..FinderConfig.MAX_SIGHTS) {
            problems += "$at: ${sights.size} sights, not ${FinderConfig.MIN_SIGHTS}–${FinderConfig.MAX_SIGHTS}"
        }
        val trips = sights.count { it.dayTrip }
        if (trips > FinderConfig.MAX_DAY_TRIPS) problems += "$at: $trips day trips, over ${FinderConfig.MAX_DAY_TRIPS}"
        for (meal in Meal.entries) {
            val picks = records.filter { it.meal == meal.code }
            if (picks.size !in FinderConfig.MIN_MEALS..FinderConfig.MAX_MEALS) {
                problems += "$at: ${picks.size} ${meal.code} picks, not ${FinderConfig.MIN_MEALS}–${FinderConfig.MAX_MEALS}"
            }
            val anywhere = picks.count { it.area == null && it.months == null }
            if (anywhere < FinderConfig.MIN_ANYWHERE_MEALS) {
                problems += "$at: $anywhere year-round ${meal.code} picks with no area, not ${FinderConfig.MIN_ANYWHERE_MEALS} or more"
            }
        }
        return problems
    }
}

@Serializable
private data class IdeasRecord(
    val version: Int = 0,
    val areas: Map<String, List<String>> = emptyMap(),
    val ideas: Map<String, List<IdeaRecord>> = emptyMap(),
)

@Serializable
private data class IdeaRecord(
    val title: String = "",
    val note: String? = null,
    val slot: String = "",
    val style: String? = null,
    val months: List<Int>? = null,
    val area: String? = null,
    val meal: String? = null,
    val dayTrip: Boolean = false,
) {
    fun problems(at: String, areas: List<String>): MutableList<String> {
        val problems = mutableListOf<String>()
        when {
            title.isBlank() -> problems += "$at.title: blank"
            '\n' in title -> problems += "$at.title: not one line"
            title.codePointLength() > ItineraryConfig.MAX_TITLE -> problems += "$at.title: over ${ItineraryConfig.MAX_TITLE}"
        }
        if (note != null) {
            when {
                note.isBlank() -> problems += "$at.note: blank"
                note.codePointLength() > ItineraryConfig.MAX_NOTE -> problems += "$at.note: over ${ItineraryConfig.MAX_NOTE}"
            }
        }
        val time = TimeOfDay.of(slot)
        if (time == null) problems += "$at.slot: \"$slot\" isn't a time of day"
        if (style != null && TripStyle.of(style) == null) problems += "$at.style: \"$style\" isn't a trip style"
        if (months != null) {
            when {
                months.isEmpty() -> problems += "$at.months: empty"
                months.any { it !in 1..MONTHS } -> problems += "$at.months: not 1–$MONTHS"
                months.zipWithNext().any { (a, b) -> b <= a } -> problems += "$at.months: not ascending"
            }
        }
        if (area != null && area !in areas) problems += "$at.area: \"$area\" isn't one of the place's areas"
        if (meal == null) {
            if (area == null) problems += "$at.area: a sight needs one"
            if (dayTrip && time != null && time > TimeOfDay.LATE_MORNING) problems += "$at.dayTrip: a day trip starts in the morning"
        } else {
            val kind = Meal.of(meal)
            when {
                kind == null -> problems += "$at.meal: \"$meal\" isn't a meal"
                time != null && time != kind.slot -> problems += "$at.slot: a $meal is at ${kind.slot.code}"
            }
            if (dayTrip) problems += "$at.dayTrip: a meal isn't a day trip"
        }
        return problems
    }

    fun toIdea() =
        Idea(
            title = title.trim(),
            note = note?.trim(),
            slot = checkNotNull(TimeOfDay.of(slot)),
            style = TripStyle.of(style),
            months = months?.map(Month::of)?.toSet(),
            area = area,
            meal = Meal.of(meal),
            dayTrip = dayTrip,
        )

    private companion object {
        const val MONTHS = 12
    }
}
