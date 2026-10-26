package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.log.evt
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.trip.SelectSource

/**
 * The globe's view rules (FR-08, FR-10, FR-11; pure). Phase 2 is the Globe level: taps pick through [picker], drags
 * rotate live, fly-tos animate. [picker] is null until the airports load, and taps then find nothing. The picking
 * field lives in the TripDraft: a selection goes out as an effect, and TripRepository fills the active field.
 */
class GlobeReducer(private val picker: GlobePicker?, private val geometry: GlobeGeometry = GlobeGeometry()) {
    fun reduce(state: GlobeViewState, action: GlobeAction): GlobeResult =
        when (action) {
            is GlobeAction.TapAt -> tap(state, action)
            is GlobeAction.ChooseCandidate -> choose(state, action)
            is GlobeAction.DismissCandidates ->
                if (state.candidates == null) {
                    GlobeResult(state, emptyList())
                } else {
                    GlobeResult(state.copy(candidates = null), listOf(dismissed(action.reason)))
                }
            is GlobeAction.DragStart ->
                GlobeResult(
                    state.copy(dragStart = state.focus, flight = null, lastInteractionMs = action.nowMs),
                    stopFlight(state),
                )
            is GlobeAction.DragUpdate -> {
                val start = state.dragStart
                if (start == null) GlobeResult(state, emptyList()) else GlobeResult(state.copy(focus = dragged(start, action.dx, action.dy)), emptyList())
            }
            is GlobeAction.DragEnd -> {
                val focus = dragged(state.dragStart ?: state.focus, action.dx, action.dy)
                GlobeResult(
                    state.copy(focus = focus, dragStart = null, flight = null, lastInteractionMs = action.nowMs),
                    stopFlight(state) + GlobeEffect.Emit(GlobeEvents.focus(focus, FocusReason.DRAG)),
                )
            }
            is GlobeAction.FlyTo -> fly(state, action.target, action.reason)
            is GlobeAction.Reset -> {
                val effects = if (state.candidates != null) listOf(dismissed("reset")) else emptyList()
                val flown = fly(state.copy(candidates = null, lastInteractionMs = action.nowMs), action.target, FocusReason.RESET)
                GlobeResult(flown.state, effects + flown.effects)
            }
            GlobeAction.AnimationDone -> {
                val flight = state.flight
                if (flight == null) {
                    GlobeResult(state, emptyList())
                } else {
                    GlobeResult(state.copy(focus = flight.focus, flight = null), listOf(GlobeEffect.Emit(GlobeEvents.focus(flight.focus, flight.reason))))
                }
            }
            is GlobeAction.Settle -> GlobeResult(state.copy(focus = clamp(action.focus, state.level), flight = null), emptyList())
            is GlobeAction.SetFocus -> {
                val focus = clamp(action.focus, state.level)
                GlobeResult(state.copy(focus = focus, flight = null), stopFlight(state) + GlobeEffect.Emit(GlobeEvents.focus(focus, action.reason)))
            }
            is GlobeAction.SetReduceMotion -> {
                val flight = state.flight
                if (action.on && flight != null) {
                    GlobeResult(
                        state.copy(reduceMotion = true, focus = flight.focus, flight = null),
                        listOf(GlobeEffect.StopAnimation, GlobeEffect.Emit(GlobeEvents.focus(flight.focus, flight.reason))),
                    )
                } else {
                    GlobeResult(state.copy(reduceMotion = action.on), emptyList())
                }
            }
        }

    private fun tap(state: GlobeViewState, action: GlobeAction.TapAt): GlobeResult {
        if (state.transitioning) {
            return GlobeResult(state, listOf(GlobeEffect.Emit(GlobeEvents.pick(action.hit, state.level, 0, "busy"))))
        }
        val found = picker?.candidates(action.hit, state.focus, state.level).orEmpty()
        val next = state.copy(flight = null, lastInteractionMs = action.nowMs)
        val effects = stopFlight(state).toMutableList()
        return when (val result = PickResolver.resolve(action.hit, found)) {
            is PickResult.Select -> {
                if (state.candidates != null) effects += dismissed("selection")
                effects += GlobeEffect.Emit(GlobeEvents.pick(action.hit, state.level, found.size, "select"))
                effects += GlobeEffect.SelectAirport(result.iata, result.source)
                GlobeResult(next.copy(candidates = null), effects)
            }
            is PickResult.ShowList -> {
                effects += GlobeEffect.Emit(GlobeEvents.pick(action.hit, state.level, found.size, "list"))
                effects += GlobeEffect.Emit(evt("candidate_list_shown", "count" to result.list.airports.size))
                GlobeResult(next.copy(candidates = result.list), effects)
            }
            PickResult.None -> {
                effects += GlobeEffect.Emit(GlobeEvents.pick(action.hit, state.level, 0, "none"))
                effects += GlobeEffect.ShowMessage(GlobeMessage.NO_AIRPORTS_HERE)
                GlobeResult(next, effects)
            }
        }
    }

    private fun choose(state: GlobeViewState, action: GlobeAction.ChooseCandidate): GlobeResult {
        val airport = state.candidates?.airports?.getOrNull(action.index) ?: return GlobeResult(state, emptyList())
        return GlobeResult(
            state.copy(candidates = null, flight = null, lastInteractionMs = action.nowMs),
            stopFlight(state) +
                GlobeEffect.Emit(evt("candidate_chosen", "index" to action.index + 1, "iata" to airport.iata)) +
                GlobeEffect.SelectAirport(airport.iata, SelectSource.LIST),
        )
    }

    /**
     * At L0 a fly-to animates, and the focus moves when it lands (AnimationDone). With reduce motion on it lands at
     * once (FR-11).
     */
    private fun fly(state: GlobeViewState, target: LatLon, reason: FocusReason): GlobeResult {
        val to = clamp(target, state.level)
        if (state.reduceMotion) {
            return GlobeResult(state.copy(focus = to, flight = null), stopFlight(state) + GlobeEffect.Emit(GlobeEvents.focus(to, reason)))
        }
        val from = state.focus
        return GlobeResult(
            state.copy(flight = FlyTarget(to, reason)),
            stopFlight(state) + GlobeEffect.Animate(from, to, OrientationAnimator.durationMs(from, to)),
        )
    }

    /**
     * FR-11's live L0 rotation from the cumulative drag (dx, dy) since the drag started: the surface follows the
     * hand, so moving right turns the focus west and moving up turns it south.
     */
    private fun dragged(start: LatLon, dx: Double, dy: Double): LatLon {
        val r0 = geometry.r0M
        val lat = (start.lat - Math.toDegrees(dy / r0)).coerceIn(-GlobeConfig.L0_LAT_LIMIT_DEG, GlobeConfig.L0_LAT_LIMIT_DEG)
        return LatLon(lat, GlobeMath.wrap180(start.lon - Math.toDegrees(dx / r0)))
    }

    private fun clamp(focus: LatLon, level: Int): LatLon = GlobeMath.clampFocus(focus, LevelSpecs[level].focusLatLimitDeg)

    private fun stopFlight(state: GlobeViewState): List<GlobeEffect> =
        if (state.flight != null) listOf(GlobeEffect.StopAnimation) else emptyList()

    private fun dismissed(reason: String) = GlobeEffect.Emit(evt("candidate_list_dismissed", "reason" to reason))
}
