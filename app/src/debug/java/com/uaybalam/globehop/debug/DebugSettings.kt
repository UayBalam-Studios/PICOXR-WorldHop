package com.uaybalam.globehop.debug

import android.content.Context

/** Debug-only preferences, `globehop_debug` (DATA-05): the human's Phase 1 probe answers so far. */
class DebugSettings(context: Context) {
    private val prefs = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun putProbeResult(key: String, value: String) = prefs.edit().putString(PROBE_PREFIX + key, value).apply()

    fun probeResults(): Map<String, String> =
        prefs.all.filterKeys { it.startsWith(PROBE_PREFIX) }
            .mapKeys { it.key.removePrefix(PROBE_PREFIX) }
            .mapValues { it.value.toString() }

    private companion object {
        const val NAME = "globehop_debug"
        const val PROBE_PREFIX = "probe_"
    }
}
