package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.DefaultFocus
import com.uaybalam.globehop.core.globe.FocusReason
import com.uaybalam.globehop.core.globe.GlobeAction
import com.uaybalam.globehop.core.globe.GlobeEffect
import com.uaybalam.globehop.core.globe.GlobeMessage
import com.uaybalam.globehop.core.globe.GlobePicker
import com.uaybalam.globehop.core.globe.GlobeReducer
import com.uaybalam.globehop.core.globe.GlobeResult
import com.uaybalam.globehop.core.globe.GlobeViewState
import com.uaybalam.globehop.core.globe.OrientationAnimator
import com.uaybalam.globehop.core.globe.Route
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Locale

/** Runs fly-tos while GlobeVolume is open: GlobeViewModel, through FrameDriver (FR-11, TECH-08). Main thread. */
interface FlightRunner {
    val isFlying: Boolean

    /** Starts [animator]; when it lands, the runner dispatches [GlobeAction.AnimationDone]. */
    fun start(animator: OrientationAnimator)

    /** Stops the flight where it is and returns the focus it shows. */
    fun stop(): LatLon
}

/** Runs level transitions while GlobeVolume is open: GlobeViewModel's LevelDirector (FR-12). Main thread. */
interface LevelRunner {
    /** Builds and shows [rebuild]'s level; the runner dispatches [GlobeAction.TransitionDone] once it lands. */
    fun rebuild(rebuild: GlobeEffect.Rebuild)

    /** Refreshes the shown cap's detail patch at [refresh]'s focus; nothing waits for it (zoom-3d). */
    fun refresh(refresh: GlobeEffect.RefreshDetail)
}

/**
 * The app-scoped globe (§5.3, SP-09) behind GlobeReducer: the level and focus survive GlobeVolume closing and
 * reopening. Selections go to [trip]; one-line messages go to SearchWindow through [messages]. Main thread.
 *
 * A fly-to runs in [runner] and a level transition in [levels] while the volume is open; with no volume, both land
 * at once. Before any interaction that stops a flight, the session settles the focus where the globe is drawn, so
 * a pinch or a new fly-to starts from what the user sees (the idle spin settles in the reducer, from the time). The
 * reducer follows the Settings reduce-motion and auto-rotate switches (FR-16, FR-20).
 */
class GlobeSession(
    private val trip: TripRepository,
    settings: StateFlow<AppSettings>,
    private val clock: Clock,
    private val scope: CoroutineScope,
) {
    private val _view = MutableStateFlow(GlobeViewState())
    val view: StateFlow<GlobeViewState> = _view.asStateFlow()

    private val _open = MutableStateFlow(false)
    val open: StateFlow<Boolean> = _open.asStateFlow()

    private val _ready = MutableStateFlow(false)

    /** The open volume's globe is built and drawn (`globe_ready`); the first-flight tour's welcome waits for it (D44). */
    val ready: StateFlow<Boolean> = _ready.asStateFlow()

    /** DBG `frame_probe`: FrameDriver turns λ0 at SPIN_DEG_PER_S (the Phase 1 per-frame path probe). */
    private val _frameProbe = MutableStateFlow(false)
    val frameProbe: StateFlow<Boolean> = _frameProbe.asStateFlow()

    private val _messages = MutableSharedFlow<GlobeMessage>(extraBufferCapacity = MESSAGE_BUFFER)
    val messages: SharedFlow<GlobeMessage> = _messages

    private var reducer = GlobeReducer(picker = null)

    /** Picking for the loaded airports; null until they're ready. */
    var picker: GlobePicker? = null
        private set

    /**
     * The markers' lift on the terrain globe, for picking (D46, GlobeViewModel): kept here and handed to the picker,
     * whichever is ready first.
     */
    var pickLift: ((LatLon, Int) -> Double)? = null
        set(value) {
            field = value
            picker?.lift = value
        }

    var runner: FlightRunner? = null

    /** The open volume's level runner; set by GlobeViewModel once the Globe level is built. */
    var levels: LevelRunner? = null
        private set

    init {
        scope.launch {
            settings.map { it.reduceMotion }.distinctUntilChanged().collect {
                dispatch(GlobeAction.SetReduceMotion(it, clock.uptimeMs()))
            }
        }
        scope.launch {
            settings.map { it.autoRotate }.distinctUntilChanged().collect {
                dispatch(GlobeAction.SetAutoRotate(it, clock.uptimeMs()))
            }
        }
    }

    fun attachLevels(runner: LevelRunner) {
        levels = runner
    }

    /** The volume closed: a transition still in flight lands where it was going, as it would with no volume. */
    fun detachLevels(runner: LevelRunner) {
        if (levels !== runner) return
        levels = null
        _view.value.transition?.let { dispatch(GlobeAction.TransitionDone(it.level, it.focus)) }
    }

    fun dispatch(action: GlobeAction) {
        val running = runner
        if (running != null && running.isFlying) {
            if (action is GlobeAction.SetReduceMotion) {
                // The reducer lands the flight at its target; the runner just stops drawing it.
                if (action.on) running.stop()
            } else if (action.interruptsFlight()) {
                apply(reducer.reduce(_view.value, GlobeAction.Settle(running.stop())))
            }
        }
        apply(reducer.reduce(_view.value, action))
    }

    fun setOpen(open: Boolean) {
        _open.value = open
    }

    fun setReady(ready: Boolean) {
        _ready.value = ready
    }

    /** A first-flight tour card shows or goes (D44): the idle spin holds still meanwhile (`spin state=off reason=tour`). */
    fun holdSpin(held: Boolean) = dispatch(GlobeAction.HoldSpin(held, clock.uptimeMs()))

    fun setFrameProbe(on: Boolean) {
        _frameProbe.value = on
    }

    /** Records where a per-frame motion that bypasses the reducer (the frame probe) ended, without an EVT. */
    fun settleFocus(focus: LatLon) = dispatch(GlobeAction.Settle(focus))

    /**
     * The airports loaded and the trip was restored (AppContainer's startup): picking starts, and the globe faces the
     * restored From airport (SP-09) or the locale country (FR-21), unless the user has already moved it. From then
     * on the trip's From and To drive the route (FR-17), starting with the restored pair.
     */
    fun onAirportsReady(index: AirportIndex) {
        val loaded = GlobePicker(index).apply { lift = pickLift }
        picker = loaded
        reducer = GlobeReducer(loaded)
        if (_view.value.lastInteractionMs == 0L) {
            val from = trip.state.value.from?.let(index::get)
            val focus = from?.latLon ?: DefaultFocus.forCountry(index, Locale.getDefault().country)
            dispatch(GlobeAction.SetFocus(focus, FocusReason.DEFAULT))
        }
        // FR-17: the trip's From and To make the route, from the restored pair on.
        scope.launch {
            trip.state.map { it.from to it.to }.distinctUntilChanged().collect { (from, to) ->
                dispatch(GlobeAction.SetRoute(from?.let(index::get), to?.let(index::get), clock.uptimeMs()))
            }
        }
    }

    private fun apply(result: GlobeResult) {
        _view.value = result.state
        for (effect in result.effects) {
            when (effect) {
                is GlobeEffect.Emit -> GhLog.evt(effect.evt)
                is GlobeEffect.SelectAirport -> trip.dispatch(TripAction.SelectAirport(effect.iata, null, effect.source))
                is GlobeEffect.Animate -> {
                    val running = runner
                    if (running != null) running.start(OrientationAnimator(effect.from, effect.to)) else dispatch(GlobeAction.AnimationDone)
                }
                GlobeEffect.StopAnimation -> runner?.takeIf { it.isFlying }?.stop()
                is GlobeEffect.Rebuild -> levels?.rebuild(effect) ?: dispatch(GlobeAction.TransitionDone(effect.level, effect.focus))
                // With no volume there's no patch to refresh.
                is GlobeEffect.RefreshDetail -> levels?.refresh(effect)
                is GlobeEffect.ShowMessage -> _messages.tryEmit(effect.message)
            }
        }
    }

    private fun GlobeAction.interruptsFlight(): Boolean =
        when (this) {
            // Selecting one airport sends its fly-to, then the trip sends SetRoute: only a new route (its own fly-to or
            // level change) replaces the flight; an incomplete or cleared pair leaves it running (FR-11, FR-17).
            is GlobeAction.SetRoute -> Route.between(from, to)?.let { !it.sameAirports(_view.value.route) } ?: false
            else ->
                this !is GlobeAction.AnimationDone &&
                    this !is GlobeAction.Settle &&
                    this !is GlobeAction.DragUpdate &&
                    this !is GlobeAction.Tick &&
                    this !is GlobeAction.TransitionDone &&
                    this !is GlobeAction.SetAutoRotate &&
                    this !is GlobeAction.HoldSpin
        }

    private companion object {
        const val MESSAGE_BUFFER = 4
    }
}
