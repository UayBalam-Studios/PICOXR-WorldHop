package com.uaybalam.globehop.core.finder

import com.uaybalam.globehop.core.config.FinderConfig
import java.time.Month
import java.time.MonthDay

/** What you love on a trip (D56, board 4): the questionnaire's choices and the guide's `styles` keys. */
enum class TripStyle(val code: String) {
    BEACHES("beaches"),
    CITIES("cities"),
    NATURE("nature"),
    FOOD("food"),
    HISTORY("history"),
    SNOW("snow"),
    ;

    companion object {
        fun of(code: String?): TripStyle? = entries.firstOrNull { it.code == code }
    }
}

/** Who's coming (board 3): the questionnaire's choices and the guide's `who` keys. */
enum class Company(val code: String) {
    SOLO("solo"),
    COUPLE("couple"),
    FAMILY("family"),
    FRIENDS("friends"),
    ;

    companion object {
        fun of(code: String?): Company? = entries.firstOrNull { it.code == code }
    }
}

/** A month's weather, from its typical daily high. */
enum class Climate(val code: String) {
    WARM("warm"),
    MILD("mild"),
    COOL("cool"),
}

/** Warm from FinderConfig.WARM_FROM_C, mild from MILD_FROM_C, cool below. */
fun climateOf(highC: Double): Climate =
    when {
        highC >= FinderConfig.WARM_FROM_C -> Climate.WARM
        highC >= FinderConfig.MILD_FROM_C -> Climate.MILD
        else -> Climate.COOL
    }

/** Something that peaks each year between [from] and [to] ("cherry blossoms"); the window may wrap the year's end. */
data class Peak(val from: MonthDay, val to: MonthDay, val what: String) {
    fun contains(day: MonthDay): Boolean = if (from <= to) day >= from && day <= to else day >= from || day <= to
}

/**
 * A place in the guide (D56): its [iata] airport, its [shelf] city when it has 3D landmarks, how well it suits each
 * style and company (0–3), its best [months] (0–3, January first), its snow season when it has one, its typical daily
 * [highs] in °C, what peaks there, and the card's [pitch].
 */
data class GuidePlace(
    val id: String,
    val name: String,
    val country: String,
    val iata: String,
    val shelf: String?,
    val styles: Map<TripStyle, Int>,
    val company: Map<Company, Int>,
    val months: List<Int>,
    val snowMonths: List<Int>?,
    val highs: List<Double>,
    val peaks: List<Peak>,
    val pitch: String,
) {
    fun style(style: TripStyle): Int = styles[style] ?: 0

    fun company(who: Company): Int = company[who] ?: 0

    /** [month]'s score: the snow season's when [snow] and the place has one, else the best time's. */
    fun season(month: Month, snow: Boolean = false): Int = (snowMonths.takeIf { snow } ?: months)[month.ordinal]

    fun climate(month: Month): Climate = climateOf(highs[month.ordinal])
}

/**
 * The guide's places, in the file's order, and Chupi's ideas for them by place id (D57; none when `ideas.json` didn't
 * load).
 */
class Guide(val places: List<GuidePlace>, val ideas: Map<String, List<Idea>> = emptyMap()) {
    private val byId = places.associateBy { it.id }
    private val byIata = places.associateBy { it.iata }

    fun place(id: String?): GuidePlace? = id?.let(byId::get)

    /** The place flying into [iata] (the codec allows one place per airport). */
    fun placeAt(iata: String?): GuidePlace? = iata?.let(byIata::get)

    /** Chupi's ideas for [place]; empty when there are none. */
    fun ideasFor(place: GuidePlace): List<Idea> = ideas[place.id].orEmpty()

    /** The same places with [ideas]. */
    fun withIdeas(ideas: Map<String, List<Idea>>): Guide = Guide(places, ideas)

    companion object {
        val EMPTY = Guide(emptyList())
    }
}
