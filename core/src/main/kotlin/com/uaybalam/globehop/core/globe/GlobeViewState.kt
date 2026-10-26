package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.DefaultFocus
import com.uaybalam.globehop.core.math.LatLon

/** Where a running fly-to lands, and why (FR-11). */
data class FlyTarget(val focus: LatLon, val reason: FocusReason)

/**
 * A level change or recenter in flight (FR-08): the app is building [level] at [focus]. A recenter logs `globe_focus`
 * with [focusReason] once it lands (TransitionDone); a zoom has none.
 */
data class Transition(val level: Int, val focus: LatLon, val focusReason: FocusReason?)

/**
 * The globe's view (FR-08). GlobeSession keeps it app-scoped, so the level and focus survive GlobeVolume closing
 * (SP-09). [level] and [focus] are where the globe rests, or the target of the running [transition]; during an L0
 * fly-to the focus stays at the start until the flight lands, and while the idle spin runs (FR-16) it stays where
 * the spin started at [spinStartMs] (AutoSpin.focusAt gives the drawn one). [dragStart] is the focus when the
 * current drag began. [reduceMotion] and [autoRotate] mirror the Settings switches (FR-20). The route arrives in
 * Phase 5.
 */
data class GlobeViewState(
    val level: Int = 0,
    val focus: LatLon = DefaultFocus.FALLBACK,
    val candidates: CandidateList? = null,
    val transition: Transition? = null,
    val flight: FlyTarget? = null,
    val dragStart: LatLon? = null,
    val lastInteractionMs: Long = 0L,
    val reduceMotion: Boolean = false,
    val autoRotate: Boolean = true,
    val spinStartMs: Long? = null,
) {
    val animating: Boolean get() = flight != null

    /** FR-08's busy rule: taps, zooms, scales and drag ends are ignored until the transition lands. */
    val transitioning: Boolean get() = transition != null

    val spinning: Boolean get() = spinStartMs != null
}
