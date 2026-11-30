package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.landmarks.codePointLength
import com.uaybalam.globehop.core.trip.Decoded
import com.uaybalam.globehop.core.trip.StoreJson
import kotlinx.serialization.Serializable
import java.time.DateTimeException
import java.time.MonthDay

/** A guide that decoded, or every rule it breaks, each with its path ("places[2].months: …"). */
sealed interface GuideFile {
    data class Ok(val guide: Guide) : GuideFile

    data class Invalid(val errors: List<String>) : GuideFile
}

/**
 * `assets/finder/places.json` (D56, pure): `{"version":1,"places":[{"id","name","country","iata","shelf",
 * "styles":{style: 0–3},"who":{company: 0–3},"months":[12],"snowMonths":[12],"highs":[12],
 * "peaks":[{"from":"MM-DD","to":"MM-DD","what"}],"pitch"}]}`. Unknown fields are ignored. The rules (FinderConfig):
 * - a place has a unique slug id, a name, a country, its own IATA code (no two places share one) and a pitch, lengths
 *   in code points;
 * - `styles` and `who` score exactly their keys, 0–MAX_SCORE; `months` are 12 such scores with at least one great;
 * - `snowMonths` are given exactly when the snow score is at least SNOW_SEASON_FROM;
 * - `highs` are 12 typical daily highs in °C, within MIN_HIGH_C–MAX_HIGH_C;
 * - at most MAX_PEAKS peaks, each between two MM-DD dates (a window may wrap the year's end);
 * - with [airports], every airport is in airports.tsv; with [shelf], a `shelf` is a landmark city's id, the place's
 *   airport is one of the city's, and no two places share a city.
 */
object GuideCodec {
    fun decode(text: String, airports: AirportIndex? = null, shelf: ShelfCatalog? = null): GuideFile =
        when (val decoded = StoreJson.decode(text, GuideRecord.serializer()) { it }) {
            is Decoded.Corrupt -> GuideFile.Invalid(listOf(decoded.reason))
            is Decoded.Ok -> validate(decoded.value, airports, shelf)
        }

    private fun validate(file: GuideRecord, airports: AirportIndex?, shelf: ShelfCatalog?): GuideFile {
        val errors = mutableListOf<String>()
        if (file.version != FinderConfig.VERSION) errors += "version: must be ${FinderConfig.VERSION}"
        if (file.places.size !in 1..FinderConfig.MAX_PLACES) errors += "places: not 1–${FinderConfig.MAX_PLACES} places"
        val ids = mutableSetOf<String>()
        val iatas = mutableMapOf<String, String>()
        val cities = mutableMapOf<String, String>()
        file.places.forEachIndexed { i, place ->
            val at = "places[$i]"
            errors += place.problems(at, ids)
            if (FinderConfig.IATA.matches(place.iata)) {
                val other = iatas.put(place.iata, place.id)
                if (other != null) errors += "$at.iata: ${place.iata} is $other's too"
                if (airports != null && airports[place.iata] == null) errors += "$at.iata: ${place.iata} isn't in airports.tsv"
            }
            val city = place.shelf ?: return@forEachIndexed
            val other = cities.put(city, place.id)
            if (other != null) errors += "$at.shelf: $city is $other's too"
            if (shelf != null) {
                val found = shelf.city(city)
                when {
                    found == null -> errors += "$at.shelf: $city isn't a landmark city"
                    !found.hasAirport(place.iata) -> errors += "$at.iata: not one of $city's airports"
                }
            }
        }
        if (errors.isNotEmpty()) return GuideFile.Invalid(errors)
        return GuideFile.Ok(Guide(file.places.map { it.toPlace() }))
    }
}

/** "MM-DD" as a day of the year; null when it isn't one ("02-30"), or is February 29, which most years lack. */
internal fun monthDay(text: String): MonthDay? {
    val match = MONTH_DAY.matchEntire(text) ?: return null
    val month = match.groupValues[1].toInt()
    val day = match.groupValues[2].toInt()
    if (month == LEAP_MONTH && day == LEAP_DAY) return null
    return try {
        MonthDay.of(month, day)
    } catch (e: DateTimeException) {
        null
    }
}

private const val LEAP_MONTH = 2
private const val LEAP_DAY = 29

private val MONTH_DAY = Regex("^(\\d{2})-(\\d{2})$")

@Serializable
private data class GuideRecord(val version: Int = 0, val places: List<PlaceRecord> = emptyList())

@Serializable
private data class PlaceRecord(
    val id: String = "",
    val name: String = "",
    val country: String = "",
    val iata: String = "",
    val shelf: String? = null,
    val styles: Map<String, Int> = emptyMap(),
    val who: Map<String, Int> = emptyMap(),
    val months: List<Int> = emptyList(),
    val snowMonths: List<Int>? = null,
    val highs: List<Double> = emptyList(),
    val peaks: List<PeakRecord> = emptyList(),
    val pitch: String = "",
) {
    fun problems(at: String, ids: MutableSet<String>): List<String> =
        buildList {
            if (!FinderConfig.ID.matches(id)) add("$at.id: not a lowercase slug")
            if (!ids.add(id)) add("$at.id: used twice")
            text("$at.name", name, FinderConfig.MAX_NAME)
            text("$at.country", country, FinderConfig.MAX_COUNTRY)
            if (!FinderConfig.IATA.matches(iata)) add("$at.iata: not an IATA code")
            if (shelf != null && !FinderConfig.ID.matches(shelf)) add("$at.shelf: not a lowercase slug")
            scores("$at.styles", styles, TripStyle.entries.map { it.code })
            scores("$at.who", who, Company.entries.map { it.code })
            months("$at.months", months)
            if (months.size == FinderConfig.MONTHS && months.none { it == FinderConfig.MAX_SCORE }) add("$at.months: no great month")
            val snow = styles[TripStyle.SNOW.code] ?: 0
            when {
                snowMonths == null && snow >= FinderConfig.SNOW_SEASON_FROM ->
                    add("$at.snowMonths: needed when the snow score is ${FinderConfig.SNOW_SEASON_FROM} or more")
                snowMonths != null && snow < FinderConfig.SNOW_SEASON_FROM ->
                    add("$at.snowMonths: only when the snow score is ${FinderConfig.SNOW_SEASON_FROM} or more")
                snowMonths != null -> months("$at.snowMonths", snowMonths)
            }
            if (highs.size != FinderConfig.MONTHS) {
                add("$at.highs: not ${FinderConfig.MONTHS} months")
            } else if (highs.any { !it.isFinite() || it < FinderConfig.MIN_HIGH_C || it > FinderConfig.MAX_HIGH_C }) {
                add("$at.highs: not between ${FinderConfig.MIN_HIGH_C} and ${FinderConfig.MAX_HIGH_C} °C")
            }
            if (peaks.size > FinderConfig.MAX_PEAKS) add("$at.peaks: more than ${FinderConfig.MAX_PEAKS}")
            peaks.forEachIndexed { j, peak -> addAll(peak.problems("$at.peaks[$j]")) }
            text("$at.pitch", pitch, FinderConfig.MAX_PITCH)
        }

    fun toPlace(): GuidePlace =
        GuidePlace(
            id = id,
            name = name.trim(),
            country = country.trim(),
            iata = iata,
            shelf = shelf,
            styles = TripStyle.entries.associateWith { styles.getValue(it.code) },
            company = Company.entries.associateWith { who.getValue(it.code) },
            months = months,
            snowMonths = snowMonths,
            highs = highs,
            peaks = peaks.map { Peak(monthDay(it.from)!!, monthDay(it.to)!!, it.what.trim()) },
            pitch = pitch.trim(),
        )
}

@Serializable
private data class PeakRecord(val from: String = "", val to: String = "", val what: String = "") {
    fun problems(at: String): List<String> =
        buildList {
            if (monthDay(from) == null) add("$at.from: not a MM-DD date")
            if (monthDay(to) == null) add("$at.to: not a MM-DD date")
            text("$at.what", what, FinderConfig.MAX_PEAK_WHAT)
        }
}

private fun MutableList<String>.text(at: String, value: String, max: Int) {
    if (value.isBlank()) add("$at: blank")
    if (value.codePointLength() > max) add("$at: longer than $max")
}

private fun MutableList<String>.scores(at: String, scores: Map<String, Int>, keys: List<String>) {
    val missing = keys.filter { it !in scores }
    val unknown = scores.keys.filter { it !in keys }
    if (missing.isNotEmpty()) add("$at: missing ${missing.joinToString()}")
    if (unknown.isNotEmpty()) add("$at: unknown ${unknown.joinToString()}")
    if (scores.values.any { it !in 0..FinderConfig.MAX_SCORE }) add("$at: not 0–${FinderConfig.MAX_SCORE}")
}

private fun MutableList<String>.months(at: String, values: List<Int>) {
    if (values.size != FinderConfig.MONTHS) add("$at: not ${FinderConfig.MONTHS} months")
    if (values.any { it !in 0..FinderConfig.MAX_SCORE }) add("$at: not 0–${FinderConfig.MAX_SCORE}")
}
