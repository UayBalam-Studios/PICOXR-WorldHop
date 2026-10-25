package com.uaybalam.globehop.core.globe

/**
 * Why the focus changed (`globe_focus reason=…`). DEFAULT is the startup focus from DefaultFocus (D-19), an addition
 * to §5.7's list.
 */
enum class FocusReason(val code: String) {
    DRAG("drag"),
    PAN("pan"),
    FLY("fly"),
    RESET("reset"),
    ROUTE("route"),
    SEARCH("search"),
    DEBUG("debug"),
    DEFAULT("default"),
}
