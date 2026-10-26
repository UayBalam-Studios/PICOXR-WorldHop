package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.DefaultFocus
import com.uaybalam.globehop.core.math.LatLon

/** Where a running fly-to lands, and why (FR-11). */
data class FlyTarget(val focus: LatLon, val reason: FocusReason)

/**
 * The globe's view (FR-08). GlobeSession keeps it app-scoped, so the level and focus survive GlobeVolume closing
 * (SP-09). [focus] is where the globe rests: during a fly-to it stays at the start until the flight lands.
 * [dragStart] is the focus when the current drag began (L0 live rotation, FR-11). [reduceMotion] mirrors the
 * Settings switch (FR-20): fly-tos land at once. Zoom, spin and the route arrive in Phases 4 and 5.
 */
data class GlobeViewState(
    val level: Int = 0,
    val focus: LatLon = DefaultFocus.FALLBACK,
    val candidates: CandidateList? = null,
    val transitioning: Boolean = false,
    val flight: FlyTarget? = null,
    val dragStart: LatLon? = null,
    val lastInteractionMs: Long = 0L,
    val reduceMotion: Boolean = false,
) {
    val animating: Boolean get() = flight != null
}
