package com.uaybalam.globehop.platform

/** Spatial container ids (§5.4). Each is opened with its id as the tag, so the system keeps one instance. */
object ContainerIds {
    /** Must match `pico.spatial.windowcontainer.id` on the launcher in AndroidManifest.xml (SP-01). */
    const val SEARCH = "search"
    const val GLOBE = "globe"
    const val SETTINGS = "settings"

    /** The fares window (D28), opened by Search flights. */
    const val FARES = "fares"

    /** The Trips window (D30, SP-20): the saved trips, in the fares window's place. */
    const val TRIPS = "trips"

    /** Debug builds only: the Phase 1 WebView probe (D-29). */
    const val WEBPROBE = "webprobe"
}
