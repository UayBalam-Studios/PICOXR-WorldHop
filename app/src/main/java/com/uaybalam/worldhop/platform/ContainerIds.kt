package com.uaybalam.worldhop.platform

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

    /** Chupi's picks (D56): the three places its questions found, right of the globe in the shelf's place. */
    const val PICKS = "chupi_picks"

    /**
     * The room Stage (D50): Mixed style, so a trip's landmarks (D37) and Chupi stand and fly in the room, in Full
     * Space. It was D37's `landmarks` Stage.
     */
    const val ROOM = "room"

    /**
     * Chupi's perch (D50): a small fixed-scale volume left of the globe holding a branch, opened the first time Chupi
     * goes to rest. While it rests, Chupi sits in it, so the window carries it when you move it.
     */
    const val PERCH = "chupi_perch"

    /** Debug builds only: the Phase 1 WebView probe (D-29). */
    const val WEBPROBE = "webprobe"
}
