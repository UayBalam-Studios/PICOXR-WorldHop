package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.log.Evt
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.trip.SelectSource

/** One-line messages the globe asks SearchWindow to show. */
enum class GlobeMessage { NO_AIRPORTS_HERE }

/** What the app does after a [GlobeAction] (FR-08). */
sealed interface GlobeEffect {
    /** Sent to TripRepository, which fills the active field. */
    data class SelectAirport(val iata: String, val source: SelectSource) : GlobeEffect

    /** Fly from [from] to [to]; FrameDriver runs it, then sends [GlobeAction.AnimationDone]. */
    data class Animate(val from: LatLon, val to: LatLon, val durationMs: Long) : GlobeEffect

    /** Stop the running fly-to where it is. */
    data object StopAnimation : GlobeEffect

    /**
     * Build [level] at [focus], attach it and crossfade to it (at once when [instant]), then send
     * [GlobeAction.TransitionDone] with the same level and focus (FR-12). A newer Rebuild replaces this one.
     */
    data class Rebuild(val level: Int, val focus: LatLon, val instant: Boolean) : GlobeEffect

    /**
     * At a cap the focus moved without a transition (a drag, a fly-to, DBG `focus`): rebuild the level's detail patch
     * at [focus] and swap it in. Nothing waits for it, and a newer one replaces it (zoom-3d).
     */
    data class RefreshDetail(val level: Int, val focus: LatLon) : GlobeEffect

    data class ShowMessage(val message: GlobeMessage) : GlobeEffect

    data class Emit(val evt: Evt) : GlobeEffect
}

data class GlobeResult(val state: GlobeViewState, val effects: List<GlobeEffect>)
