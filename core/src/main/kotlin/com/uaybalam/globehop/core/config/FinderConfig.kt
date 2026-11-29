package com.uaybalam.globehop.core.config

/**
 * Chupi's offline trip finder (D56, 2026-11-28): the built-in guide `assets/finder/places.json` and how the
 * questionnaire's answers pick places from it. The human's choices: no internet and no AI; six questions in four steps
 * (from; who's coming and how far; trip style and weather; months and trip length); about 60 places that Claude drafts
 * and the human reviews; three picks, each with its best months.
 */
object FinderConfig {
    const val DIR = "finder"
    const val FILE = "places.json"
    const val VERSION = 1

    /** A place's id is a lowercase slug and its airport an IATA code, as for landmarks. */
    val ID = LandmarkConfig.ID
    val IATA = LandmarkConfig.IATA

    /** The guide holds at most this many places. */
    const val MAX_PLACES = 120

    /** Lengths in code points: the card's name and country, its pitch, and what peaks ("cherry blossoms"). */
    const val MAX_NAME = 32
    const val MAX_COUNTRY = 32
    const val MAX_PITCH = 90
    const val MAX_PEAK_WHAT = 40
    const val MAX_PEAKS = 3

    /** Styles, company and months are scored 0 (not great) to MAX_SCORE (great), a month at a time. */
    const val MAX_SCORE = 3
    const val MONTHS = 12

    /** A place with a snow score of at least this gives its snow season too (`snowMonths`). */
    const val SNOW_SEASON_FROM = 2

    /** Typical daily highs in °C: warm from WARM_FROM_C, mild from MILD_FROM_C, cool below. */
    const val MIN_HIGH_C = -30.0
    const val MAX_HIGH_C = 50.0
    const val WARM_FROM_C = 25.0
    const val MILD_FROM_C = 16.0

    /** A place's score: these shares of how well it fits the styles, the months, the weather, who's coming and the length. */
    const val WEIGHT_STYLE = 0.35
    const val WEIGHT_SEASON = 0.30
    const val WEIGHT_WEATHER = 0.15
    const val WEIGHT_COMPANY = 0.10
    const val WEIGHT_LENGTH = 0.10

    /** Flight time from the great-circle distance: a cruise speed, plus time to climb and land. */
    const val CRUISE_KMH = 800.0
    const val GROUND_HOURS = 0.5

    /** A place closer than this to From is a drive, not a trip to suggest. */
    const val MIN_TRIP_KM = 300.0

    /**
     * "Under 4 h" and "4 to 8 h". With fewer than PICKS places inside, Chupi looks farther: under 4 h grows RELAX_STEP_H
     * at a time to MID_HOURS, then anywhere; 4 to 8 h drops its lower bound, then grows to WIDE_HOURS, then anywhere.
     */
    const val SHORT_HOURS = 4.0
    const val MID_HOURS = 8.0
    const val WIDE_HOURS = 12.0
    const val RELAX_STEP_H = 2.0

    /** Without an answer, a part of the score counts this much; a style blends its best match and the mean this way. */
    const val NEUTRAL_SHARE = 0.5
    const val STYLE_BEST_SHARE = 0.5

    /** A month one band off the weather you like (warm for mild) counts this much; two bands off, nothing. */
    const val WEATHER_NEAR_SHARE = 0.4

    /**
     * How well the flight suits the stay: full up to the first number of hours, none from the second, in between a
     * straight line. Two weeks suit any flight.
     */
    const val LONG_WEEKEND_FULL_H = 4.0
    const val LONG_WEEKEND_NONE_H = 10.0
    const val WEEK_FULL_H = 12.0
    const val WEEK_NONE_H = 20.0

    /** Chupi suggests this many places at a time. */
    const val PICKS = 3

    /** "Somewhere closer" keeps the places that score at least this share of the best one. */
    const val CLOSER_SHARE = 0.6

    /** Suggested dates start at least LEAD_DAYS from today; Chupi offers DATE_OPTIONS of them. */
    const val LEAD_DAYS = 14L
    const val DATE_OPTIONS = 2

    /** "Suggested from your time zone": at most this many airports, the second within HOME_NEAR_KM of the first. */
    const val HOME_SUGGESTIONS = 2
    const val HOME_NEAR_KM = 300.0

    /** Somewhere else's field (the human, 2026-11-28): at most this many matching airports under it. */
    const val FROM_MATCHES = 3

    /**
     * Chupi's premade ideas (D57, offline Plan my trip): `assets/finder/ideas.json`, version IDEAS_VERSION, MIN_IDEAS to
     * MAX_IDEAS things to do for a guide place. A plan made from them names GUIDE_MODEL as its model.
     */
    const val IDEAS_FILE = "ideas.json"
    const val IDEAS_VERSION = 1
    const val MIN_IDEAS = 10
    const val MAX_IDEAS = 20
    const val GUIDE_MODEL = "chupi-guide"
}
