package com.uaybalam.globehop.ui.volumes.globe

import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.Entity
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.airports.DefaultFocus
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.globe.GlobeAction
import com.uaybalam.globehop.core.globe.GlobeEvents
import com.uaybalam.globehop.core.globe.GlobeViewState
import com.uaybalam.globehop.core.globe.OrientationAnimator
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.domain.FlightRunner
import com.uaybalam.globehop.ecs.DotsAssembler
import com.uaybalam.globehop.ecs.FrameDriver
import com.uaybalam.globehop.ecs.GestureSink
import com.uaybalam.globehop.ecs.GlobeAssembler
import com.uaybalam.globehop.ecs.GlobeGestures
import com.uaybalam.globehop.ecs.LabelAssembler
import com.uaybalam.globehop.ecs.PinAssembler
import com.uaybalam.globehop.ecs.TapSample
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.DebugCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * GlobeVolume's state holder (one per open volume). It builds the Globe level with its dots, pins and labels, and
 * keeps them in step with the trip and the Settings label size; it's the sink for the globe's gestures (taps pick,
 * drags rotate live) and the session's [FlightRunner] (fly-tos run through FrameDriver). DBG `tap`, `pick_list`,
 * `cancel_list`, `drag` and `reset_view` arrive here like UI intents (TECH-03). Main thread.
 */
class GlobeViewModel(private val app: AppContainer) : GestureSink, FlightRunner {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val session = app.globeSession
    private val geometry = GlobeGeometry()
    private val assembler = GlobeAssembler(geometry, app.basemapSource)
    private val dots = DotsAssembler(geometry)
    private val pins = PinAssembler(geometry)
    private val labels = LabelAssembler(app.app, geometry)
    val gestures = GlobeGestures { this }

    val view: StateFlow<GlobeViewState> = session.view
    val active: Flow<Field> = app.tripRepository.state.map { it.active }.distinctUntilChanged()

    private var dragX = 0.0
    private var dragY = 0.0
    private var shownMarkers: Pair<String?, String?>? = null
    private var shownScale: LabelScale? = null
    private var dotTriangles = 0
    private var labelTriangles = 0

    private var flight: OrientationAnimator? = null
    private var flightStartMs = 0L
    private val orientation = DoubleArray(QUAT_SIZE)

    private var frameProbeFrom: LatLon? = null
    private var frameProbeStartMs = 0L
    private val ticker = FrameDriver.Ticker { nowMs -> tick(nowMs) }

    /** From the SpatialView's `initial`: build (after the airports, ≤ 300 ms), attach, then follow the session. */
    fun attach(content: SpatialViewContent) {
        gestures.content = content
        scope.launch {
            val airports = app.airports.state.first { it !is AirportsState.Loading }
            val stats = assembler.build(content, session.view.value.focus)
            var triangles = stats.triangles
            if (airports is AirportsState.Ready) {
                val trip = app.tripRepository.state.value
                triangles += showMarkers(airports.index, trip.from, trip.to, app.settings.state.value.labelScale)
            }
            GhLog.evt(
                "globe_ready",
                "level" to session.view.value.level,
                "ms" to app.containers.msSinceGlobeRequest(),
                "tris" to triangles,
                "textures" to stats.textures,
            )
            session.runner = this@GlobeViewModel
            app.debugHooks.onGlobeAssembled(assembler)
            launch {
                session.view.map { it.focus }.distinctUntilChanged().collect { focus ->
                    if (flight == null && frameProbeFrom == null) assembler.applyFocus(focus)
                }
            }
            if (airports is AirportsState.Ready) {
                launch {
                    val airportPair = app.tripRepository.state.map { it.from to it.to }.distinctUntilChanged()
                    val scale = app.settings.state.map { it.labelScale }.distinctUntilChanged()
                    combine(airportPair, scale, ::Pair).collect { (pair, labelScale) ->
                        showMarkers(airports.index, pair.first, pair.second, labelScale)
                    }
                }
            }
            launch { session.frameProbe.collect(::setFrameProbe) }
            launch { app.debugCommands.collect(::onDebugCommand) }
        }
    }

    fun isGlobeEntity(entity: Entity): Boolean = assembler.contains(entity)

    /** The toolbar's Pick segment (D-13, FR-03). */
    fun onPick(field: Field) = app.tripRepository.dispatch(TripAction.SetActive(field))

    /** The toolbar's Reset: fly to From, or to the default focus (UI-07). */
    fun onReset() {
        val index = (app.airports.state.value as? AirportsState.Ready)?.index ?: return
        val from = app.tripRepository.state.value.from?.let(index::get)
        val target = from?.latLon ?: DefaultFocus.forCountry(index, Locale.getDefault().country)
        session.dispatch(GlobeAction.Reset(target, now()))
    }

    /** A row of the candidate list (UI-08); [index] is 0-based. */
    fun onChooseCandidate(index: Int) = session.dispatch(GlobeAction.ChooseCandidate(index, now()))

    fun onCancelCandidates() = session.dispatch(GlobeAction.DismissCandidates(reason = "cancel"))

    fun dispose() {
        if (flight != null) session.dispatch(GlobeAction.Settle(stop()))
        if (session.runner === this) session.runner = null
        setFrameProbe(false)
        FrameDriver.ticker = null
        scope.cancel()
        if (assembler.isBuilt) app.debugHooks.onGlobeDisposed()
        labels.dispose()
        pins.dispose()
        dots.dispose()
        assembler.dispose()
    }

    // GestureSink: the globe's raw gestures (GlobeGestures, TAP_SPACE from Phase 1).

    override fun onTap(sample: TapSample) {
        sample.volume?.let(::tapAt)
    }

    override fun onDragStart() {
        settle()
        dragX = 0.0
        dragY = 0.0
        session.dispatch(GlobeAction.DragStart(now()))
    }

    override fun onDrag(dxPx: Float, dyPx: Float, dzPx: Float, dxM: Double, dyM: Double, dzM: Double) {
        dragX += dxM
        dragY += dyM
        session.dispatch(GlobeAction.DragUpdate(dragX, dragY))
    }

    override fun onDragEnd(cancelled: Boolean) = session.dispatch(GlobeAction.DragEnd(dragX, dragY, now()))

    /** Zooming arrives in Phase 4. */
    override fun onScaleStart() = Unit

    override fun onScale(ratio: Float) = Unit

    override fun onScaleEnd(cancelled: Boolean) = Unit

    // FlightRunner: fly-tos through FrameDriver (FR-11, TECH-08).

    override val isFlying: Boolean get() = flight != null

    override fun start(animator: OrientationAnimator) {
        flight = animator
        flightStartMs = now()
        updateTicker()
    }

    override fun stop(): LatLon {
        val running = flight ?: return session.view.value.focus
        val shown = running.focusAt(now() - flightStartMs)
        flight = null
        assembler.applyFocus(shown)
        updateTicker()
        return shown
    }

    /** Sends a tap at [hit] (volume meters) through the picker, from where the globe is drawn now. */
    private fun tapAt(hit: Vec3) {
        val picker = session.picker ?: return
        settle()
        session.dispatch(GlobeAction.TapAt(picker.latLonAt(hit, session.view.value.focus), now()))
    }

    /** A running flight stops where it's drawn, so the next interaction starts from what the user sees. */
    private fun settle() {
        if (flight != null) session.dispatch(GlobeAction.Settle(stop()))
    }

    /** Rebuilds the dots without From and To, moves the pins, and redraws the labels; returns their triangles. */
    /**
     * Rebuilds the dots without From and To and moves the pins when the airports change, and redraws the labels when
     * the airports or [labelScale] change (UI-13); returns their triangles.
     */
    private suspend fun showMarkers(index: AirportIndex, from: String?, to: String?, labelScale: LabelScale): Int {
        val pair = from to to
        if (pair == shownMarkers && labelScale == shownScale) return dotTriangles + labelTriangles
        val fromAirport = from?.let(index::get)
        val toAirport = to?.let(index::get)
        if (pair != shownMarkers) {
            shownMarkers = pair
            dotTriangles = dots.show(assembler, index, setOfNotNull(from, to))
            pins.show(assembler, fromAirport, toAirport)
        }
        shownScale = labelScale
        labelTriangles = labels.show(assembler, fromAirport, toAirport, labelScale.factor)
        return dotTriangles + labelTriangles
    }

    private fun tick(nowMs: Long) {
        val running = flight
        if (running != null) {
            val landed = running.sampleInto(nowMs - flightStartMs, orientation)
            assembler.applyOrientation(orientation)
            if (landed) {
                flight = null
                assembler.applyFocus(running.to)
                updateTicker()
                session.dispatch(GlobeAction.AnimationDone)
            }
        }
        frameProbeFrom?.let { from ->
            val lon = from.lon + GlobeConfig.SPIN_DEG_PER_S * (nowMs - frameProbeStartMs) / MS_PER_S
            assembler.applyFocus(LatLon(from.lat, GlobeMath.wrap180(lon)))
        }
    }

    private fun updateTicker() {
        val wanted = if (flight != null || frameProbeFrom != null) ticker else null
        if (FrameDriver.ticker !== wanted) FrameDriver.ticker = wanted
    }

    /** DBG `frame_probe` (Phase 1): λ0 advances at SPIN_DEG_PER_S from where the probe started. */
    private fun setFrameProbe(on: Boolean) {
        if (on && frameProbeFrom == null) {
            settle()
            frameProbeFrom = assembler.shownFocus
            frameProbeStartMs = now()
            updateTicker()
        } else if (!on && frameProbeFrom != null) {
            frameProbeFrom = null
            updateTicker()
            session.settleFocus(assembler.shownFocus)
        }
    }

    private fun onDebugCommand(command: DebugCommand) {
        val arg = command.arg?.trim()
        when (command.cmd) {
            "tap" -> numbers(arg, 2)?.let { (lat, lon) -> debugTap(LatLon(lat, lon)) }
            "pick_list" -> arg?.toIntOrNull()?.let { onChooseCandidate(it - 1) }
            "cancel_list" -> onCancelCandidates()
            "drag" ->
                numbers(arg, 2)?.let { (dx, dy) ->
                    onDragStart()
                    onDrag(0f, 0f, 0f, dx, dy, 0.0)
                    onDragEnd(cancelled = false)
                }
            "reset_view" -> onReset()
        }
    }

    /** DBG `tap "lat lon"`: the surface point that shows it, through the real tap path, or `result=invisible`. */
    private fun debugTap(at: LatLon) {
        val picker = session.picker ?: return
        settle()
        val point = picker.surfacePoint(at, session.view.value.focus)
        if (point == null) {
            GhLog.evt(GlobeEvents.pick(at, session.view.value.level, 0, "invisible"))
        } else {
            tapAt(point)
        }
    }

    private fun numbers(arg: String?, count: Int): List<Double>? =
        arg?.split(' ', ',')?.filter { it.isNotBlank() }?.mapNotNull { it.toDoubleOrNull() }?.takeIf { it.size == count }

    private fun now(): Long = android.os.SystemClock.uptimeMillis()

    private companion object {
        const val MS_PER_S = 1000.0
        const val QUAT_SIZE = 4
    }
}
