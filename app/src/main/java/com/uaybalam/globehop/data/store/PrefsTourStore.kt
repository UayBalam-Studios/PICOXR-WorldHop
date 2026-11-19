package com.uaybalam.globehop.data.store

import android.content.Context
import android.content.SharedPreferences
import com.uaybalam.globehop.core.tour.TourRecord

/**
 * The first-flight tour's record (D44) as `tour` in SharedPreferences `globehop_prefs`, beside the Settings choices
 * (each store writes only its own keys). A missing, unknown or unreadable value is null, decided again. Blocking: every
 * call, the first `getSharedPreferences` included, runs on Dispatchers.IO.
 */
class PrefsTourStore(private val context: Context) {
    private val prefs: SharedPreferences by lazy { context.getSharedPreferences(PrefsSettingsStore.NAME, Context.MODE_PRIVATE) }

    fun load(): TourRecord? =
        try {
            TourRecord.of(prefs.getString(KEY, null))
        } catch (e: ClassCastException) {
            null
        }

    /** Writes [record]; null removes it (DBG `tour reset`). */
    fun save(record: TourRecord?) {
        val editor = prefs.edit()
        if (record == null) editor.remove(KEY) else editor.putString(KEY, record.code)
        editor.commit()
    }

    private companion object {
        const val KEY = "tour"
    }
}
