package com.uaybalam.worldhop.platform

import com.uaybalam.worldhop.log.GhLog
import java.io.IOException
import java.net.URL

/**
 * D57's guarantee: World Hop opens a connection only while Live services is on (offline mode is the default). Each of the
 * places that open one asks here first: closed, the gate logs `network_blocked kind host` (never the URL, which can hold
 * a key) and the request doesn't go out, so a path the offline UI missed shows in the log instead. AppContainer keeps
 * [allowed] in step with the setting; it starts closed, so nothing goes out before the settings are read.
 */
object NetworkGate {
    @Volatile
    var allowed: Boolean = false
        internal set

    /** Whether a request to [url] may go out; when not, logs `network_blocked`. */
    fun isOpen(kind: String, url: URL): Boolean {
        if (allowed) return true
        GhLog.evt("network_blocked", "kind" to kind, "host" to url.host)
        return false
    }

    /** As [isOpen], for callers whose network errors throw: closed, it throws [Closed], an IOException ("offline"). */
    fun open(kind: String, url: URL) {
        if (!isOpen(kind, url)) throw Closed()
    }

    /** What a request turned back by the gate fails with. */
    class Closed : IOException(OFFLINE_MODE)

    /** `network_blocked kind`, and the failures' detail. */
    const val FARES = "fares"
    const val LOGO = "logo"
    const val DESTINATION = "destination"
    const val PHOTO = "photo"
    const val PLANNER = "planner"
    const val CHUPI = "chupi"

    /** A key's free check when it's saved in Settings (D60). */
    const val KEY_CHECK = "key_check"
    const val OFFLINE_MODE = "offline_mode"
}
