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
 * current drag began. [reduceMotion] and [autoRotate] mirror the Settings switches (FR-20). [route] is the trip's
 * From/To pair once both are set (FR-17); it shows at the Globe level only. [spinHeld] keeps the idle spin from starting
 * while a first-flight tour card shows (D44). [coast] is a flick's coast (2026-11-26): like the spin, the focus stays
 * where the drag let go and AutoSpin.focusAt gives the drawn one.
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
    val route: Route? = null,
    val spinHeld: Boolean = false,
    val coast: Coast? = null,
) {
    val animating: Boolean get() = flight != null

    /** FR-08's busy rule: taps, zooms, scales and drag ends are ignored until the transition lands. */
    val transitioning: Boolean get() = transition != null

    val spinning: Boolean get() = spinStartMs != null

    val coasting: Boolean get() = coast != null

    /** The user turns the globe: a drag, or the coast it let go into. The airport dots hide meanwhile (2026-11-26). */
    val turning: Boolean get() = dragStart != null || coast != null

    /** FR-17's route shows at every level on the growing globe (zoom-3d). */
    val routeShown: Boolean get() = route != null
}
