package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.log.evt
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.trip.SelectSource
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * The globe's view rules at every level (FR-08 to FR-12, FR-16, FR-17; pure). Taps pick through [picker]; L0 drags
 * rotate live and L0 fly-tos animate. Zooms, cap pans and cap recenters start a transition (a [GlobeEffect.Rebuild]):
 * the level and focus become the target at once, and until the app sends TransitionDone, taps, zooms, scales and drag
 * ends are ignored (busy). Every user interaction stops the idle spin where it's drawn and restarts the idle timer.
 * A From/To pair is a route, shown at the Globe level only.
 * [picker] is null until the airports load, and taps then find nothing. The picking field lives in the TripDraft: a
 * selection goes out as an effect, and TripRepository fills the active field.
 */
class GlobeReducer(private val picker: GlobePicker?, private val geometry: GlobeGeometry = GlobeGeometry()) {
    fun reduce(state: GlobeViewState, action: GlobeAction): GlobeResult {
        val effects = ArrayList<GlobeEffect>()
        val next =
            when (action) {
                is GlobeAction.TapAt -> tap(interact(state, action.nowMs, effects), action.hit, effects)
                is GlobeAction.ChooseCandidate -> choose(interact(state, action.nowMs, effects), action.index, effects)
                is GlobeAction.DismissCandidates -> dismiss(interact(state, action.nowMs, effects), action.reason, effects)
                is GlobeAction.ZoomInHere -> zoomInHere(interact(state, action.nowMs, effects), effects)
                is GlobeAction.ZoomIn -> zoomBy(interact(state, action.nowMs, effects), 1, LevelReason.BUTTON, effects)
                is GlobeAction.ZoomOut -> zoomBy(interact(state, action.nowMs, effects), -1, LevelReason.BUTTON, effects)
                is GlobeAction.ScaleEnd -> scaled(interact(state, action.nowMs, effects), action.factor, effects)
                is GlobeAction.DragStart -> {
                    val still = interact(state, action.nowMs, effects)
                    effects += stopFlight(still)
                    still.copy(dragStart = still.focus, flight = null)
                }
                is GlobeAction.DragUpdate -> {
                    val start = state.dragStart
                    if (start == null || state.level != 0 || state.transitioning) {
                        state
                    } else {
                        state.copy(focus = dragged(start, action.dx, action.dy))
                    }
                }
                is GlobeAction.DragEnd -> dragEnd(interact(state, action.nowMs, effects), action.dx, action.dy, effects)
                is GlobeAction.FlyTo -> fly(interact(state, action.nowMs, effects), action.target, action.reason, effects)
                is GlobeAction.Reset -> reset(interact(state, action.nowMs, effects), action.target, effects)
                GlobeAction.AnimationDone -> {
                    val flight = state.flight
                    if (flight == null) {
                        state
                    } else {
                        effects += GlobeEffect.Emit(GlobeEvents.focus(flight.focus, flight.reason))
                        state.copy(focus = flight.focus, flight = null)
                    }
                }
                is GlobeAction.TransitionDone -> transitionDone(state, action, effects)
                is GlobeAction.Settle -> state.copy(focus = clamp(action.focus, state.level), flight = null)
                is GlobeAction.Pause -> stopSpin(state, action.nowMs, SpinReason.INTERACTION, effects).copy(dragStart = null)
                is GlobeAction.SetFocus -> setFocus(spinOff(state, SpinReason.INTERACTION, effects), action.focus, action.reason, effects)
                is GlobeAction.SetLevel -> {
                    val level = action.level.coerceIn(0, LevelSpecs.MAX_LEVEL)
                    if (level == state.level) {
                        state
                    } else {
                        val still = stopSpin(state, action.nowMs, SpinReason.LEVEL, effects)
                        changeLevel(still, level, still.focus, action.reason, effects)
                    }
                }
                is GlobeAction.Tick ->
                    if (AutoSpin.shouldStart(state, action.nowMs)) {
                        effects += GlobeEffect.Emit(GlobeEvents.spin(on = true, SpinReason.IDLE))
                        state.copy(spinStartMs = action.nowMs)
                    } else {
                        state
                    }
                is GlobeAction.SetReduceMotion -> setReduceMotion(state, action, effects)
                is GlobeAction.SetAutoRotate -> {
                    val still = if (action.on) state else stopSpin(state, action.nowMs, SpinReason.SETTING, effects)
                    still.copy(autoRotate = action.on)
                }
                is GlobeAction.SetRoute -> setRoute(state, action, effects)
            }
        return GlobeResult(next, effects)
    }

    /**
     * FR-17's route mode. A new pair counts as an interaction: it stops the spin (reason=route) and takes the view to
     * the Globe level facing the route's midpoint, with a fly-to at L0 or a level change from a cap. Clearing either
     * field removes the route. The same pair changes nothing.
     */
    private fun setRoute(state: GlobeViewState, action: GlobeAction.SetRoute, effects: MutableList<GlobeEffect>): GlobeViewState {
        val route = Route.between(action.from, action.to)
        val current = state.route
        if (route == null) {
            if (current == null) return state
            if (state.routeShown) effects += GlobeEffect.Emit(GlobeEvents.routeHidden(HIDDEN_CLEARED))
            return state.copy(route = null)
        }
        if (route.sameAirports(current)) return state
        val still = stopSpin(state, action.nowMs, SpinReason.ROUTE, effects).copy(route = route, lastInteractionMs = action.nowMs)
        if (still.level > 0) return changeLevel(still, 0, route.flyTarget, LevelReason.ROUTE, effects, FocusReason.ROUTE)
        effects += GlobeEffect.Emit(GlobeEvents.routeShown(route))
        return fly(still, route.flyTarget, FocusReason.ROUTE, effects)
    }

    private fun tap(state: GlobeViewState, hit: LatLon, effects: MutableList<GlobeEffect>): GlobeViewState {
        if (state.transitioning) {
            effects += GlobeEffect.Emit(GlobeEvents.pick(hit, state.level, 0, "busy"))
            return state
        }
        val found = picker?.candidates(hit, state.focus, state.level).orEmpty()
        effects += stopFlight(state)
        val next = state.copy(flight = null)
        return when (val result = PickResolver.resolve(hit, found, state.level)) {
            is PickResult.Select -> {
                if (state.candidates != null) effects += dismissed("selection")
                effects += GlobeEffect.Emit(GlobeEvents.pick(hit, state.level, found.size, "select"))
                effects += GlobeEffect.SelectAirport(result.iata, result.source)
                next.copy(candidates = null)
            }
            is PickResult.ShowList -> {
                effects += GlobeEffect.Emit(GlobeEvents.pick(hit, state.level, found.size, "list"))
                effects += GlobeEffect.Emit(evt("candidate_list_shown", "count" to result.list.airports.size))
                next.copy(candidates = result.list)
            }
            PickResult.Zoom -> {
                effects += GlobeEffect.Emit(GlobeEvents.pick(hit, state.level, 0, "zoom"))
                changeLevel(next, state.level + 1, hit, LevelReason.TAP, effects)
            }
            PickResult.None -> {
                effects += GlobeEffect.Emit(GlobeEvents.pick(hit, state.level, 0, "none"))
                effects += GlobeEffect.ShowMessage(GlobeMessage.NO_AIRPORTS_HERE)
                next
            }
        }
    }

    private fun choose(state: GlobeViewState, index: Int, effects: MutableList<GlobeEffect>): GlobeViewState {
        val airport = state.candidates?.airports?.getOrNull(index) ?: return state
        effects += stopFlight(state)
        effects += GlobeEffect.Emit(evt("candidate_chosen", "index" to index + 1, "iata" to airport.iata))
        effects += GlobeEffect.SelectAirport(airport.iata, SelectSource.LIST)
        return state.copy(candidates = null, flight = null)
    }

    private fun dismiss(state: GlobeViewState, reason: String, effects: MutableList<GlobeEffect>): GlobeViewState {
        if (state.candidates == null) return state
        effects += dismissed(reason)
        return state.copy(candidates = null)
    }

    /** The list's "Zoom in here" (UI-08): one level in, centered on the pinch. L3's list has none. */
    private fun zoomInHere(state: GlobeViewState, effects: MutableList<GlobeEffect>): GlobeViewState {
        val list = state.candidates
        if (state.transitioning || list == null || !list.zoomable) return state
        return changeLevel(state, state.level + 1, list.hit, LevelReason.LIST, effects)
    }

    /** One level in or out keeping the focus (FR-12): the toolbar's + / −, DBG `zoom`, the scale gesture. */
    private fun zoomBy(state: GlobeViewState, step: Int, reason: LevelReason, effects: MutableList<GlobeEffect>): GlobeViewState {
        val level = state.level + step
        if (state.transitioning || level !in 0..LevelSpecs.MAX_LEVEL) return state
        return changeLevel(state, level, state.focus, reason, effects)
    }

    /** FR-12's two-hand scale: in at SCALE_ZOOM_IN or more, out at SCALE_ZOOM_OUT or less, otherwise nothing. */
    private fun scaled(state: GlobeViewState, factor: Double, effects: MutableList<GlobeEffect>): GlobeViewState =
        when {
            factor >= GlobeConfig.SCALE_ZOOM_IN -> zoomBy(state, 1, LevelReason.GESTURE, effects)
            factor <= GlobeConfig.SCALE_ZOOM_OUT -> zoomBy(state, -1, LevelReason.GESTURE, effects)
            else -> state
        }

    /** At L0 the drag ends where it turned the globe; at a cap it pans (FR-11). Busy while a transition runs. */
    private fun dragEnd(state: GlobeViewState, dx: Double, dy: Double, effects: MutableList<GlobeEffect>): GlobeViewState {
        val start = state.dragStart ?: state.focus
        val ended = state.copy(dragStart = null)
        if (state.transitioning) return ended
        if (state.level > 0) return recenter(ended, panned(state.focus, state.level, dx, dy), FocusReason.PAN, effects)
        val focus = dragged(start, dx, dy)
        effects += stopFlight(state)
        effects += GlobeEffect.Emit(GlobeEvents.focus(focus, FocusReason.DRAG))
        return ended.copy(focus = focus, flight = null)
    }

    /**
     * A fly-to (FR-11). At L0 it animates, and the focus moves when it lands (AnimationDone); with reduce motion on it
     * lands at once. At a cap, or while a transition runs, it recenters.
     */
    private fun fly(state: GlobeViewState, target: LatLon, reason: FocusReason, effects: MutableList<GlobeEffect>): GlobeViewState {
        if (state.level > 0 || state.transitioning) return recenter(state, target, reason, effects)
        val to = clamp(target, 0)
        effects += stopFlight(state)
        if (state.reduceMotion) {
            effects += GlobeEffect.Emit(GlobeEvents.focus(to, reason))
            return state.copy(focus = to, flight = null)
        }
        effects += GlobeEffect.Animate(state.focus, to, OrientationAnimator.durationMs(state.focus, to))
        return state.copy(flight = FlyTarget(to, reason))
    }

    /** The toolbar's Reset (FR-12): L0 facing [target]; a fly-to at L0, a level change from a cap. */
    private fun reset(state: GlobeViewState, target: LatLon, effects: MutableList<GlobeEffect>): GlobeViewState {
        val closed = dismiss(state, "reset", effects)
        return if (closed.level == 0) {
            fly(closed, target, FocusReason.RESET, effects)
        } else {
            changeLevel(closed, 0, target, LevelReason.RESET, effects, FocusReason.RESET)
        }
    }

    /** DBG `focus` or the startup default: instant at L0, a recenter at a cap or while a transition runs. */
    private fun setFocus(state: GlobeViewState, focus: LatLon, reason: FocusReason, effects: MutableList<GlobeEffect>): GlobeViewState {
        if (state.level > 0 || state.transitioning) return recenter(state, focus, reason, effects)
        val to = clamp(focus, 0)
        effects += stopFlight(state)
        effects += GlobeEffect.Emit(GlobeEvents.focus(to, reason))
        return state.copy(focus = to, flight = null)
    }

    private fun setReduceMotion(
        state: GlobeViewState,
        action: GlobeAction.SetReduceMotion,
        effects: MutableList<GlobeEffect>,
    ): GlobeViewState {
        val flight = state.flight
        val landed =
            if (action.on && flight != null) {
                effects += GlobeEffect.StopAnimation
                effects += GlobeEffect.Emit(GlobeEvents.focus(flight.focus, flight.reason))
                state.copy(focus = flight.focus, flight = null)
            } else {
                state
            }
        val still = if (action.on) stopSpin(landed, action.nowMs, SpinReason.SETTING, effects) else landed
        return still.copy(reduceMotion = action.on)
    }

    /** The transition that the app finished lands, unless a newer one replaced it. */
    private fun transitionDone(
        state: GlobeViewState,
        action: GlobeAction.TransitionDone,
        effects: MutableList<GlobeEffect>,
    ): GlobeViewState {
        val transition = state.transition
        if (transition == null || transition.level != action.level || transition.focus != action.focus) return state
        transition.focusReason?.let { effects += GlobeEffect.Emit(GlobeEvents.focus(transition.focus, it)) }
        return state.copy(transition = null)
    }

    /**
     * A level change (FR-12), centered on [target] clamped to the new level's latitude limit. It dismisses an open
     * list and logs `globe_level`; with a [focusReason] it also logs `globe_focus` once it lands. A route hides when
     * the view leaves the Globe level and shows again when it returns (FR-17).
     */
    private fun changeLevel(
        state: GlobeViewState,
        level: Int,
        target: LatLon,
        reason: LevelReason,
        effects: MutableList<GlobeEffect>,
        focusReason: FocusReason? = null,
    ): GlobeViewState {
        val focus = clamp(target, level)
        val closed = dismiss(state, "level", effects)
        effects += GlobeEffect.Emit(GlobeEvents.level(state.level, level, focus, reason))
        val route = state.route
        if (route != null && state.level == 0 && level > 0) effects += GlobeEffect.Emit(GlobeEvents.routeHidden(HIDDEN_LEVEL))
        if (route != null && state.level > 0 && level == 0) effects += GlobeEffect.Emit(GlobeEvents.routeShown(route))
        return transition(closed, level, focus, focusReason, effects)
    }

    /**
     * A recenter at the current level (FR-11): `globe_focus` with [reason] once it lands. A target the view already
     * has, or is already going to, starts nothing.
     */
    private fun recenter(state: GlobeViewState, target: LatLon, reason: FocusReason, effects: MutableList<GlobeEffect>): GlobeViewState {
        val focus = clamp(target, state.level)
        if (focus == state.focus) {
            if (!state.transitioning) effects += GlobeEffect.Emit(GlobeEvents.focus(focus, reason))
            return state
        }
        return transition(state, state.level, focus, reason, effects)
    }

    /** The view goes to [level] at [focus] now; the app builds it (instantly with reduce motion) and confirms. */
    private fun transition(
        state: GlobeViewState,
        level: Int,
        focus: LatLon,
        focusReason: FocusReason?,
        effects: MutableList<GlobeEffect>,
    ): GlobeViewState {
        effects += stopFlight(state)
        effects += GlobeEffect.Rebuild(level, focus, instant = state.reduceMotion)
        return state.copy(level = level, focus = focus, flight = null, transition = Transition(level, focus, focusReason))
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

    /**
     * FR-11's cap pan: the drag (dx, dy), clamped to PAN_MAX_FRAC of the caps' half width, brings the lat/lon shown at
     * cap point (−dx, −dy) to the center, so the content follows the hand.
     */
    private fun panned(focus: LatLon, level: Int, dx: Double, dy: Double): LatLon {
        val length = hypot(dx, dy)
        val max = GlobeConfig.PAN_MAX_FRAC * geometry.displayHalfWM
        val k = if (length > max) max / length else 1.0
        val radius = LevelSpecs[level].surfaceRadiusM(geometry)
        val x = -dx * k / radius
        val y = -dy * k / radius
        return GlobeMath.latLonAtView(focus, Vec3(x, y, sqrt(1 - x * x - y * y)))
    }

    /** A user interaction at [nowMs]: the spin stops where it's drawn, and the idle timer restarts (FR-11, FR-16). */
    private fun interact(state: GlobeViewState, nowMs: Long, effects: MutableList<GlobeEffect>): GlobeViewState =
        stopSpin(state, nowMs, SpinReason.INTERACTION, effects).copy(lastInteractionMs = nowMs)

    /** The spin stops and the globe rests where it's drawn at [nowMs]. */
    private fun stopSpin(state: GlobeViewState, nowMs: Long, reason: SpinReason, effects: MutableList<GlobeEffect>): GlobeViewState =
        if (state.spinning) spinOff(state.copy(focus = AutoSpin.focusAt(state, nowMs)), reason, effects) else state

    /** The spin stops at the focus the caller set (or replaces). */
    private fun spinOff(state: GlobeViewState, reason: SpinReason, effects: MutableList<GlobeEffect>): GlobeViewState {
        if (!state.spinning) return state
        effects += GlobeEffect.Emit(GlobeEvents.spin(on = false, reason))
        return state.copy(spinStartMs = null)
    }

    private fun clamp(focus: LatLon, level: Int): LatLon = GlobeMath.clampFocus(focus, LevelSpecs[level].focusLatLimitDeg)

    private fun stopFlight(state: GlobeViewState): List<GlobeEffect> =
        if (state.flight != null) listOf(GlobeEffect.StopAnimation) else emptyList()

    private fun dismissed(reason: String) = GlobeEffect.Emit(evt("candidate_list_dismissed", "reason" to reason))

    private companion object {
        const val HIDDEN_LEVEL = "level"
        const val HIDDEN_CLEARED = "cleared"
    }
}
