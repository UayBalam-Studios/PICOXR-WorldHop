package com.uaybalam.globehop.core.globe

/** Why the level changed (`globe_level reason=…`, FR-12). ROUTE arrives in Phase 5. */
enum class LevelReason(val code: String) {
    TAP("tap"),
    BUTTON("button"),
    GESTURE("gesture"),
    LIST("list"),
    RESET("reset"),
    ROUTE("route"),
    DEBUG("debug"),
}

/** Why the idle spin started or stopped (`spin state reason`, FR-16). ROUTE arrives in Phase 5. */
enum class SpinReason(val code: String) {
    IDLE("idle"),
    INTERACTION("interaction"),
    SETTING("setting"),
    ROUTE("route"),
    LEVEL("level"),

    /** A first-flight tour card is showing (D44): the globe holds still on the user's country. */
    TOUR("tour"),
}
