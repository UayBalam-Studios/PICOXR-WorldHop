package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.math.LatLon

/** What can happen to the globe's view (FR-08, the L0 subset for Phase 2). Times are passed in. */
sealed interface GlobeAction {
    /** A pinch on the globe, already converted to the lat/lon under it (FR-10 `latLonAt`). */
    data class TapAt(val hit: LatLon, val nowMs: Long) : GlobeAction

    /** A row of the candidate list; [index] is 0-based. */
    data class ChooseCandidate(val index: Int, val nowMs: Long) : GlobeAction

    data class DismissCandidates(val reason: String) : GlobeAction

    data class DragStart(val nowMs: Long) : GlobeAction

    /** The drag's cumulative translation since it started, in volume meters (+x right, +y up). */
    data class DragUpdate(val dx: Double, val dy: Double) : GlobeAction

    data class DragEnd(val dx: Double, val dy: Double, val nowMs: Long) : GlobeAction

    /** Choosing an airport by text, or another fly-to (FR-11). */
    data class FlyTo(val target: LatLon, val reason: FocusReason) : GlobeAction

    /** The toolbar's Reset: fly to [target], the From airport or the default focus. */
    data class Reset(val target: LatLon, val nowMs: Long) : GlobeAction

    /** FrameDriver landed the running fly-to. */
    data object AnimationDone : GlobeAction

    /** A fly-to was interrupted: the globe rests where it's drawn now. */
    data class Settle(val focus: LatLon) : GlobeAction

    /** An instant focus change: DBG `focus`, or the startup default. */
    data class SetFocus(val focus: LatLon, val reason: FocusReason) : GlobeAction

    /** The Settings reduce-motion switch (FR-20, SP-10): fly-tos become instant; a running one lands at once. */
    data class SetReduceMotion(val on: Boolean) : GlobeAction
}
