package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.math.LatLon

/**
 * What can happen to the globe's view (FR-08). Times are passed in, in uptime milliseconds: a user interaction
 * stops the idle spin where it's drawn at that time and restarts the idle timer (FR-16).
 */
sealed interface GlobeAction {
    /** A pinch on the globe, already converted to the lat/lon under it (FR-10 `latLonAt`). */
    data class TapAt(val hit: LatLon, val nowMs: Long) : GlobeAction

    /** A row of the candidate list; [index] is 0-based. */
    data class ChooseCandidate(val index: Int, val nowMs: Long) : GlobeAction

    data class DismissCandidates(val reason: String, val nowMs: Long) : GlobeAction

    /** The list's "Zoom in here" (UI-08): one level in, centered on the pinch. */
    data class ZoomInHere(val nowMs: Long) : GlobeAction

    /** The toolbar's + and − (UI-07), or DBG `zoom`. */
    data class ZoomIn(val nowMs: Long) : GlobeAction

    data class ZoomOut(val nowMs: Long) : GlobeAction

    /** A two-hand scale gesture ended at [factor], the product of its ratios (FR-12). */
    data class ScaleEnd(val factor: Double, val nowMs: Long) : GlobeAction

    data class DragStart(val nowMs: Long) : GlobeAction

    /** The drag's cumulative translation since it started, in volume meters (+x right, +y up). L0 only. */
    data class DragUpdate(val dx: Double, val dy: Double) : GlobeAction

    /**
     * The drag ended where it turned the globe (FR-11). [speedX] is the hand's speed along x as it let go (volume meters a
     * second, DragVelocity): fast enough, the globe coasts on (2026-11-26).
     */
    data class DragEnd(val dx: Double, val dy: Double, val nowMs: Long, val speedX: Double = 0.0) : GlobeAction

    /** FrameDriver drew a coast to its end: the globe rests there. */
    data class CoastDone(val nowMs: Long) : GlobeAction

    /** Choosing an airport by text, or another fly-to (FR-11): animates at L0, recenters a cap. */
    data class FlyTo(val target: LatLon, val reason: FocusReason, val nowMs: Long) : GlobeAction

    /** The toolbar's Reset: L0 facing [target], the From airport or the default focus (FR-12). */
    data class Reset(val target: LatLon, val nowMs: Long) : GlobeAction

    /** FrameDriver landed the running fly-to. */
    data object AnimationDone : GlobeAction

    /** The app attached the level it was building at [focus] and the crossfade ended (FR-08). */
    data class TransitionDone(val level: Int, val focus: LatLon) : GlobeAction

    /** A fly-to was interrupted: the globe rests where it's drawn now. */
    data class Settle(val focus: LatLon) : GlobeAction

    /** GlobeVolume closed or went to the background: the spin stops where it's drawn (SP-09). */
    data class Pause(val nowMs: Long) : GlobeAction

    /** An instant focus change at L0, or a recenter at a cap: DBG `focus`, or the startup default. */
    data class SetFocus(val focus: LatLon, val reason: FocusReason) : GlobeAction

    /** DBG `level`: that level at the current focus (`globe_level reason=debug`). */
    data class SetLevel(val level: Int, val reason: LevelReason, val nowMs: Long) : GlobeAction

    /** The app's idle check (FR-16): starts the spin when the globe has been idle long enough. */
    data class Tick(val nowMs: Long) : GlobeAction

    /** The Settings reduce-motion switch (FR-20, SP-10): fly-tos become instant; a running one lands at once. */
    data class SetReduceMotion(val on: Boolean, val nowMs: Long) : GlobeAction

    /** The Settings auto-rotate switch (FR-16, FR-20). */
    data class SetAutoRotate(val on: Boolean, val nowMs: Long) : GlobeAction

    /** The trip's From and To, whenever either changes (FR-17): both set and different make a route. */
    data class SetRoute(val from: Airport?, val to: Airport?, val nowMs: Long) : GlobeAction

    /**
     * A first-flight tour card shows ([held]) or goes (D44). Held, a running spin stops where it's drawn (reason=tour)
     * and none starts; released, the idle timer starts over.
     */
    data class HoldSpin(val held: Boolean, val nowMs: Long) : GlobeAction
}
