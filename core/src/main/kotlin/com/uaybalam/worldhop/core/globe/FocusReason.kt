package com.uaybalam.worldhop.core.globe

/**
 * Why the focus changed (`globe_focus reason=…`). DEFAULT is the startup focus from DefaultFocus (D-19), an addition
 * to §5.7's list.
 */
enum class FocusReason(val code: String) {
    DRAG("drag"),
    FLY("fly"),
    RESET("reset"),
    ROUTE("route"),
    SEARCH("search"),
    DEBUG("debug"),
    DEFAULT("default"),

    /** A landmark's preview opened, or its "Fly into" changed (D43): the globe turns to that airport. */
    LANDMARK("landmark"),

    /** A flick's coast came to rest (2026-11-26). */
    COAST("coast"),

    /** Chupi's "Tell me about" a place without a landmark (D56): the globe turns to its airport. */
    CHUPI("chupi"),
}
