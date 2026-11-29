package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import com.uaybalam.globehop.core.landmarks.codePointLength
import com.uaybalam.globehop.core.trip.Decoded
import com.uaybalam.globehop.core.trip.StoreJson
import kotlinx.serialization.Serializable
import java.time.Month

/**
 * One of Chupi's premade ideas for a guide place (D57, offline Plan my trip): a thing to do ([title], an optional short
 * [note]) at a time of day ([slot]), the trip style it suits, and for a seasonal one the [months] it's in.
 */
data class Idea(val title: String, val note: String?, val slot: TimeOfDay, val style: TripStyle?, val months: Set<Month>?) {
    /** Whether it can happen in [month]: an idea without months can happen in any. */
    fun inSeason(month: Month): Boolean = months == null || month in months
}

/** The ideas that decoded, by place id in the file's order, or every rule they break, each with its path. */
sealed interface IdeasFile {
    data class Ok(val ideas: Map<String, List<Idea>>) : IdeasFile

    data class Invalid(val errors: List<String>) : IdeasFile
}

/**
 * `assets/finder/ideas.json` (D57, pure): `{"version":1,"ideas":{"<place id>":[{"title","note","slot","style",
 * "months"}]}}`. Unknown fields are ignored. The rules (FinderConfig, ItineraryConfig):
 * - with [Guide], every key is a guide place's id;
 * - a place has MIN_IDEAS to MAX_IDEAS ideas;
 * - a title is one line, not blank, at most MAX_TITLE code points and unique within its place (ignoring case);
 * - a note, when given, is not blank and at most MAX_NOTE code points;
 * - a slot is a time of day's code (`early_morning` … `night`), a style a trip style's code;
 * - months, when given, are 1–12, ascending, without repeats, and not empty.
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
            if (records.size !in FinderConfig.MIN_IDEAS..FinderConfig.MAX_IDEAS) {
                errors += "$at: ${records.size} ideas, not ${FinderConfig.MIN_IDEAS}–${FinderConfig.MAX_IDEAS}"
            }
            val titles = HashSet<String>()
            val ideas = ArrayList<Idea>(records.size)
            records.forEachIndexed { index, record ->
                val problems = record.problems("$at[$index]")
                if (!titles.add(record.title.trim().lowercase())) problems += "$at[$index].title: \"${record.title}\" twice"
                errors += problems
                if (problems.isEmpty()) ideas += record.toIdea()
            }
            decoded[id] = ideas
        }
        return if (errors.isEmpty()) IdeasFile.Ok(decoded) else IdeasFile.Invalid(errors)
    }
}

@Serializable
private data class IdeasRecord(val version: Int = 0, val ideas: Map<String, List<IdeaRecord>> = emptyMap())

@Serializable
private data class IdeaRecord(
    val title: String = "",
    val note: String? = null,
    val slot: String = "",
    val style: String? = null,
    val months: List<Int>? = null,
) {
    fun problems(at: String): MutableList<String> {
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
        if (TimeOfDay.of(slot) == null) problems += "$at.slot: \"$slot\" isn't a time of day"
        if (style != null && TripStyle.of(style) == null) problems += "$at.style: \"$style\" isn't a trip style"
        if (months != null) {
            when {
                months.isEmpty() -> problems += "$at.months: empty"
                months.any { it !in 1..MONTHS } -> problems += "$at.months: not 1–$MONTHS"
                months.zipWithNext().any { (a, b) -> b <= a } -> problems += "$at.months: not ascending"
            }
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
        )

    private companion object {
        const val MONTHS = 12
    }
}
