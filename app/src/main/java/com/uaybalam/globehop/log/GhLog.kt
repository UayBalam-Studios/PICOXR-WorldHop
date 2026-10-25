package com.uaybalam.globehop.log

import android.util.Log
import com.uaybalam.globehop.core.log.Evt
import com.uaybalam.globehop.core.log.EvtFormat

/** Writes acceptance events to logcat as `GlobeHop: EVT <name> key=value ...` (TECH-02). */
object GhLog {
    const val TAG = "GlobeHop"

    fun evt(name: String, vararg kv: Pair<String, Any?>) {
        Log.i(TAG, EvtFormat.format(name, *kv))
    }

    /** An event a `:core` reducer returned. */
    fun evt(event: Evt) {
        Log.i(TAG, event.format())
    }
}
