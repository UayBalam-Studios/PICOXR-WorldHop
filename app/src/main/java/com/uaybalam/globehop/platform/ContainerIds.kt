package com.uaybalam.globehop.platform

/** Spatial container ids (§5.4). Each is opened with its id as the tag, so the system keeps one instance. */
object ContainerIds {
    /**
     * The globe, the launch window since D41: must match `pico.spatial.windowcontainer.id` on the launcher in
     * AndroidManifest.xml. The search dock and the controls column are Augments of it, not containers.
     */
    const val GLOBE = "globe"
    const val SETTINGS = "settings"

    /** The fares window (D28), opened by Search flights. */
    const val FARES = "fares"

    /** The Trips window (D30, SP-20): the saved trips, in the fares window's place. */
    const val TRIPS = "trips"

    /** The landmark shelf (D43), right of the globe like the fares and Trips windows, which it shares a place with. */
    const val SHELF = "shelf"

    /** A landmark's 3D preview (D43): a small fixed-scale volume in the shelf's place, its card an Augment under it. */
    const val PREVIEW = "landmark_preview"

    /** The Stage for a trip's landmarks (D37): Mixed style, so the props stand in the room in Full Space. */
    const val LANDMARKS = "landmarks"

    /** Debug builds only: the Phase 1 WebView probe (D-29). */
    const val WEBPROBE = "webprobe"
}
