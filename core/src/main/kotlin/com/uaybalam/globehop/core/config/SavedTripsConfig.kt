package com.uaybalam.globehop.core.config

/** Saved trips (D30, FR-30 to FR-38). */
object SavedTripsConfig {
    /** saved_trips.json keeps at most this many trips; Save refuses the next one (FR-32). */
    const val MAX_SAVED_TRIPS = 50

    /** A trip keeps its price at save and the newest checks after it: this many points in all (FR-31). */
    const val MAX_PRICE_POINTS = 30

    /** How long "Trip deleted" offers Undo (FR-37). */
    const val UNDO_MS = 5000L

    /** A trip saved less than this long ago reads "Saved just now" (FR-34). */
    const val JUST_SAVED_MS = 60_000L

    /** A note keeps at most this many characters (FR-36). */
    const val NOTE_MAX_CHARS = 2000

    /** A note is saved this long after its last keystroke (FR-36). */
    const val NOTE_SAVE_DELAY_MS = 600L

    /** The destination's local time difference rounds to this many minutes (FR-35). */
    const val LOCAL_TIME_STEP_MIN = 15

    /** A local time difference beyond this many minutes either way (14 h) isn't believed (FR-35). */
    const val MAX_LOCAL_OFFSET_MIN = 14 * 60
}
