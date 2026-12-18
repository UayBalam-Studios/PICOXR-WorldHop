package com.uaybalam.worldhop.debug

import android.content.Context
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Debug-only preferences, `globehop_debug` (DATA-05): `link_opener` (real|fake), `today` (ISO, or absent), and the
 * human's Phase 1 probe answers.
 */
class DebugSettings(context: Context) {
    private val prefs = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun putProbeResult(key: String, value: String) = prefs.edit().putString(PROBE_PREFIX + key, value).apply()

    fun probeResults(): Map<String, String> =
        prefs.all.filterKeys { it.startsWith(PROBE_PREFIX) }
            .mapKeys { it.key.removePrefix(PROBE_PREFIX) }
            .mapValues { it.value.toString() }

    var fakeLinks: Boolean
        get() = prefs.getString(LINK_OPENER, null) == FAKE
        set(value) {
            prefs.edit().putString(LINK_OPENER, if (value) FAKE else REAL).apply()
        }

    var today: LocalDate?
        get() =
            prefs.getString(TODAY, null)?.let {
                try {
                    LocalDate.parse(it)
                } catch (e: DateTimeParseException) {
                    null
                }
            }
        set(value) {
            prefs.edit().apply { if (value == null) remove(TODAY) else putString(TODAY, value.toString()) }.apply()
        }

    private companion object {
        const val NAME = "globehop_debug"
        const val PROBE_PREFIX = "probe_"
        const val LINK_OPENER = "link_opener"
        const val TODAY = "today"
        const val FAKE = "fake"
        const val REAL = "real"
    }
}
