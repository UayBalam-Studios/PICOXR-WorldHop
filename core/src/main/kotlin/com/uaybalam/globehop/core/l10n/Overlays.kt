package com.uaybalam.globehop.core.l10n

import com.uaybalam.globehop.core.finder.Guide
import com.uaybalam.globehop.core.finder.Idea
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.trip.Decoded
import com.uaybalam.globehop.core.trip.StoreJson
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

/** One translated text and the hash of the English it was made from (D59, SourceHash). */
data class Translation(val zh: String, val src: String) {
    fun isFreshFor(english: String): Boolean = src == SourceHash.of(english)
}

/**
 * How an overlay laid over its English (D59): how many texts it translated, and the English texts it has nothing
 * for ([missing]) or a translation of older English for ([stale]), each by its overlay key. Both show the English's
 * key in the app's log and fail the bundled tests (the human's choice).
 */
data class OverlayReport(val applied: Int, val missing: List<String>, val stale: List<String>) {
    val complete: Boolean get() = missing.isEmpty() && stale.isEmpty()
}

/** An overlay file that decoded, or every rule it breaks, each with its path. */
sealed interface OverlayFile<out T> {
    data class Ok<T>(val value: T) : OverlayFile<T>

    data class Invalid(val errors: List<String>) : OverlayFile<Nothing>
}

/**
 * The Simplified Chinese written beside World Hop's content (D59), from `tools/l10n/build_l10n.py`: Chupi's guide
 * (`places.zh-Hans.json`), its ideas (`ideas.zh-Hans.json`) and the landmark shelf (`shelf.zh-Hans.json`). Each is
 * `{"version": 1, "language": "zh-Hans", …}` with every text as `{"zh", "src"}`. Laid over the English only when the
 * UI is Chinese; the English stays the key wherever code matches text (the planner's areas, the shelf's cities for the
 * home airports), and a text the overlay lacks stays English.
 */
object Overlays {
    const val VERSION = 1
    const val LANGUAGE = "zh-Hans"

    data class PlaceText(val name: Translation?, val country: Translation?, val pitch: Translation?, val peaks: List<Translation>)

    data class IdeaText(val title: Translation?, val note: Translation?)

    data class IdeasText(val areas: Map<String, Map<String, Translation>>, val ideas: Map<String, Map<String, IdeaText>>)

    data class CityText(val name: Translation?, val place: Translation?, val labels: Map<String, Translation>)

    data class ShelfText(val cities: Map<String, CityText>, val landmarks: Map<String, Translation>, val facts: Map<String, Translation>)

    // ---- decoding

    fun decodeGuide(text: String): OverlayFile<Map<String, PlaceText>> =
        decode(text, GuideRecord.serializer(), { it.version to it.language }) { record, errors ->
            record.places.mapValues { (id, p) ->
                PlaceText(
                    cell("places.$id.name", p.name, errors),
                    cell("places.$id.country", p.country, errors),
                    cell("places.$id.pitch", p.pitch, errors),
                    p.peaks.mapIndexedNotNull { i, c -> cell("places.$id.peaks[$i]", c, errors) },
                )
            }
        }

    fun decodeIdeas(text: String): OverlayFile<IdeasText> =
        decode(text, IdeasRecord.serializer(), { it.version to it.language }) { record, errors ->
            IdeasText(
                areas = record.areas.mapValues { (id, areas) -> areas.mapNotNull { (a, c) -> cell("areas.$id.$a", c, errors)?.let { a to it } }.toMap() },
                ideas =
                    record.ideas.mapValues { (id, ideas) ->
                        ideas.mapValues { (title, f) -> IdeaText(cell("ideas.$id.$title.title", f.title, errors), cell("ideas.$id.$title.note", f.note, errors)) }
                    },
            )
        }

    fun decodeShelf(text: String): OverlayFile<ShelfText> =
        decode(text, ShelfRecord.serializer(), { it.version to it.language }) { record, errors ->
            ShelfText(
                cities =
                    record.cities.mapValues { (id, c) ->
                        CityText(
                            cell("cities.$id.name", c.name, errors),
                            cell("cities.$id.place", c.place, errors),
                            c.labels.mapNotNull { (iata, cl) -> cell("cities.$id.labels.$iata", cl, errors)?.let { iata to it } }.toMap(),
                        )
                    },
                landmarks = record.landmarks.mapNotNull { (id, c) -> cell("landmarks.$id", c, errors)?.let { id to it } }.toMap(),
                facts = record.facts.mapNotNull { (id, c) -> cell("facts.$id", c, errors)?.let { id to it } }.toMap(),
            )
        }

    private fun <R : Any, T> decode(
        text: String,
        serializer: KSerializer<R>,
        header: (R) -> Pair<Int, String>,
        convert: (R, MutableList<String>) -> T,
    ): OverlayFile<T> {
        val record =
            when (val decoded = StoreJson.decode(text, serializer) { it }) {
                is Decoded.Ok -> decoded.value
                is Decoded.Corrupt -> return OverlayFile.Invalid(listOf("json"))
            }
        val errors = mutableListOf<String>()
        val (version, language) = header(record)
        if (version != VERSION) errors += "version: must be $VERSION"
        if (language != LANGUAGE) errors += "language: must be $LANGUAGE"
        val value = convert(record, errors)
        return if (errors.isEmpty()) OverlayFile.Ok(value) else OverlayFile.Invalid(errors)
    }

    private fun cell(at: String, cell: Cell?, errors: MutableList<String>): Translation? {
        cell ?: return null
        when {
            cell.zh.isBlank() -> errors += "$at.zh: blank"
            !SourceHash.isHash(cell.src) -> errors += "$at.src: not ${SourceHash.LENGTH} hex digits"
            else -> return Translation(cell.zh, cell.src)
        }
        return null
    }

    // ---- laying over the English

    /** [guide]'s places with [overlay]'s name, country, pitch and what peaks. */
    fun applyGuide(guide: Guide, overlay: Map<String, PlaceText>): Pair<Guide, OverlayReport> {
        val report = Report()
        val places =
            guide.places.map { place ->
                val text = overlay[place.id]
                place.copy(
                    name = report.pick("place|${place.id}|name", place.name, text?.name),
                    country = report.pick("place|${place.id}|country", place.country, text?.country),
                    pitch = report.pick("place|${place.id}|pitch", place.pitch, text?.pitch),
                    peaks = place.peaks.mapIndexed { i, peak -> peak.copy(what = report.pick("place|${place.id}|peak$i", peak.what, text?.peaks?.getOrNull(i))) },
                )
            }
        return Guide(places, guide.ideas) to report.done()
    }

    /**
     * [ideas] with [overlay]'s titles, notes and area labels: each idea keeps its English title as [Idea.key] and its
     * English area as [Idea.area], and gets its Chinese area as [Idea.areaLabel].
     */
    fun applyIdeas(ideas: Map<String, List<Idea>>, overlay: IdeasText): Pair<Map<String, List<Idea>>, OverlayReport> {
        val report = Report()
        val labelled = HashSet<String>()
        val out =
            ideas.mapValues { (placeId, items) ->
                val areas = overlay.areas[placeId].orEmpty()
                val texts = overlay.ideas[placeId].orEmpty()
                items.map { idea ->
                    val text = texts[idea.title]
                    val label =
                        idea.area?.let { area ->
                            val key = "area|$placeId|$area"
                            if (labelled.add(key)) report.pick(key, area, areas[area]) else (areas[area]?.zh ?: area)
                        }
                    idea.copy(
                        title = report.pick("idea|$placeId|${idea.title}|title", idea.title, text?.title),
                        note = idea.note?.let { report.pick("idea|$placeId|${idea.title}|note", it, text?.note) },
                        key = idea.title,
                        areaLabel = label,
                    )
                }
            }
        return out to report.done()
    }

    /** [catalog] with [overlay]'s Chinese names, place lines, airport labels and landmark names beside the English, and its facts. */
    fun applyShelf(catalog: ShelfCatalog, overlay: ShelfText): Pair<ShelfCatalog, OverlayReport> {
        val report = Report()
        val cities =
            catalog.cities.map { city ->
                val text = overlay.cities[city.id]
                city.copy(
                    nameZh = report.pick("city|${city.id}|name", city.name, text?.name),
                    placeZh = report.pick("city|${city.id}|place", city.place, text?.place),
                    airports =
                        city.airports.map { airport ->
                            if (airport.label.isBlank()) airport else airport.copy(labelZh = report.pick("city|${city.id}|label:${airport.iata}", airport.label, text?.labels?.get(airport.iata)))
                        },
                    landmarks = city.landmarks.map { it.copy(nameZh = report.pick("landmark|${it.id}", it.name, overlay.landmarks[it.id])) },
                )
            }
        val facts = catalog.facts.mapValues { (id, fact) -> report.pick("fact|$id", fact, overlay.facts[id]) }
        return ShelfCatalog(cities, facts) to report.done()
    }

    private class Report {
        var applied = 0
        val missing = mutableListOf<String>()
        val stale = mutableListOf<String>()

        /** [translation]'s Chinese for [english], counted; the English when there's none. */
        fun pick(key: String, english: String, translation: Translation?): String {
            if (translation == null) {
                missing += key
                return english
            }
            applied++
            if (!translation.isFreshFor(english)) stale += key
            return translation.zh
        }

        fun done() = OverlayReport(applied, missing, stale)
    }
}

@Serializable
private data class Cell(val zh: String = "", val src: String = "")

@Serializable
private data class PlaceRecord(val name: Cell? = null, val country: Cell? = null, val pitch: Cell? = null, val peaks: List<Cell> = emptyList())

@Serializable
private data class GuideRecord(val version: Int = 0, val language: String = "", val places: Map<String, PlaceRecord> = emptyMap())

@Serializable
private data class IdeaRecord(val title: Cell? = null, val note: Cell? = null)

@Serializable
private data class IdeasRecord(
    val version: Int = 0,
    val language: String = "",
    val areas: Map<String, Map<String, Cell>> = emptyMap(),
    val ideas: Map<String, Map<String, IdeaRecord>> = emptyMap(),
)

@Serializable
private data class CityRecord(val name: Cell? = null, val place: Cell? = null, val labels: Map<String, Cell> = emptyMap())

@Serializable
private data class ShelfRecord(
    val version: Int = 0,
    val language: String = "",
    val cities: Map<String, CityRecord> = emptyMap(),
    val landmarks: Map<String, Cell> = emptyMap(),
    val facts: Map<String, Cell> = emptyMap(),
)
