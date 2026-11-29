package com.uaybalam.globehop.ui.volumes.globe

import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.Entity
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.airports.DefaultFocus
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.fares.FareFormat
import com.uaybalam.globehop.core.globe.AutoSpin
import com.uaybalam.globehop.core.globe.Coast
import com.uaybalam.globehop.core.globe.DotsVeil
import com.uaybalam.globehop.core.globe.DragVelocity
import com.uaybalam.globehop.core.globe.GlobeAction
import com.uaybalam.globehop.core.globe.GlobeEffect
import com.uaybalam.globehop.core.globe.GlobeEvents
import com.uaybalam.globehop.core.globe.GlobeViewState
import com.uaybalam.globehop.core.globe.MarkerFade
import com.uaybalam.globehop.core.globe.OrientationAnimator
import com.uaybalam.globehop.core.globe.Route
import com.uaybalam.globehop.core.globe.ZoomGeometry
import com.uaybalam.globehop.core.landmarks.GlobeRing
import com.uaybalam.globehop.core.landmarks.PreviewSelection
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.math.Geo
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.terrain.PolarBias
import com.uaybalam.globehop.core.terrain.TerrainCode
import com.uaybalam.globehop.core.config.OceanConfig
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.ocean.OceanClock
import com.uaybalam.globehop.core.ocean.OceanLook
import com.uaybalam.globehop.core.mesh.RouteArcBuilder
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.FlightRunner
import com.uaybalam.globehop.domain.LevelRunner
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.ecs.FrameDriver
import com.uaybalam.globehop.ecs.LayerInputs
import com.uaybalam.globehop.ecs.MarkerAtlas
import com.uaybalam.globehop.ecs.MarkerLayer
import com.uaybalam.globehop.ecs.MarkerLift
import com.uaybalam.globehop.ecs.MeshFactory
import com.uaybalam.globehop.ecs.GestureSink
import com.uaybalam.globehop.ecs.GlobeAssembler
import com.uaybalam.globehop.ecs.GlobeGestures
import com.uaybalam.globehop.ecs.LevelMarkers
import com.uaybalam.globehop.ecs.MarkerFrame
import com.uaybalam.globehop.ecs.RingMarker
import com.uaybalam.globehop.ecs.RouteAssembler
import com.uaybalam.globehop.ecs.RouteMarker
import com.uaybalam.globehop.ecs.TapSample
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.DebugCommand
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.cos

/**
 * GlobeVolume's state holder (one per open volume). It builds the globe with L0's markers (since D48 on the sharp
 * globe's textures, equally sharp everywhere at every level), runs the session's level transitions through
 * [LevelDirector] (the globe grows to each level's sphere, zoom-3d), shows the route at the Globe level through [RouteAssembler]
 * (FR-17), and keeps every level's markers in step with the trip, the ring and the Settings label size and units.
 * Each level's markers (D42) are its [MarkerLayer] (every airport's dot and the IATA labels over the whole sphere,
 * faded by the shared MarkerFade material) and its [LevelMarkers] (pins, ring, trip labels), under the level's marker
 * root: the Globe level's are built before `globe_ready`, the others in the background after it, and a level's are
 * rebuilt only when the trip, the ring or the label size changes. DBG `fade on|off` swaps in the unfaded fallback, and
 * `fade_band "<level> <inner> <outer>"` tunes a band live. It's the sink for the
 * globe's gestures (taps pick, drags turn the globe live at every level, two-hand scales zoom) and the session's
 * [FlightRunner]; FrameDriver runs fly-tos, the idle spin (FR-16), a flick's coast, the growth, crossfades, the arc's
 * growth and the plane. An idle timer sends Tick while the volume is in the foreground. Since 2026-11-26 a drag let go
 * with the hand still moving coasts on ([DragVelocity] measures the hand, the session's [Coast] turns the globe), and
 * every level's dots and IATA labels fade out while the user turns the globe and back in once it rests ([DotsVeil]);
 * nothing in the app mentions either, so people find them by playing (the human's request). DBG `fling <deg/s>` lets
 * one go, and `dots_fade_ms "<out> <in>"` retimes the dots' fades.
 * DBG `tap`, `pick_list`, `cancel_list`, `drag`, `reset_view`, `zoom`, `zoom_here` and `scale` arrive here like UI
 * intents (TECH-03), and `basemap sharp|t0|placeholder` switches the globe's textures live (D48). Main thread.
 */
class GlobeViewModel(private val app: AppContainer) : GestureSink, FlightRunner {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val session = app.globeSession
    private val geometry = GlobeGeometry()
    private val assembler =
        GlobeAssembler(geometry, app.basemapSource, app.fade, { app.basemapSource.terrain }, app.surface, app.relief, app.sharpTextures) {
            app.basemapSource.prefersSharp
        }
    private val zoom = ZoomGeometry(geometry)
    private val director =
        LevelDirector(
            scope = scope,
            globe = assembler,
            zoom = zoom,
            clock = ::now,
            layers = object : LevelLayers {
                override fun root(level: Int): Entity = assembler.markerRoot(level)

                override suspend fun prepare(level: Int) = showMarkers(level, REASON_LEVEL)

                override fun counts(level: Int): LevelCounts = markerCounts(level)

                override fun onShown(level: Int) = applyBand(level)
            },
            onAnimationChanged = ::updateTicker,
            onGrowing = { routeChanged.tryEmit(Unit) },
            onVolume = ::setVolume,
            onDone = { level, focus -> session.dispatch(GlobeAction.TransitionDone(level, focus)) },
        )
    private val levelRunner =
        object : LevelRunner {
            override fun rebuild(rebuild: GlobeEffect.Rebuild) = director.request(rebuild)
        }
    val gestures = GlobeGestures { this }

    val view: StateFlow<GlobeViewState> = session.view

    private var index: AirportIndex? = null
    private var hemisphereTriangles = 0

    /** D42: each level's dots and IATA labels, and its pins, ring and trip labels; the atlas and materials they share. */
    private val layers = arrayOfNulls<MarkerLayer>(LevelSpecs.ALL.size)
    private val tripMarkers = arrayOfNulls<LevelMarkers>(LevelSpecs.ALL.size)
    private var atlas: MarkerAtlas? = null
    private var fallback: UnlitMaterial? = null
    private var fadeOn = true
    private val bandOverrides = HashMap<Int, Pair<Double, Double>>()

    /** What every level's markers follow; null until the airports load. */
    private var markerInputs: MarkerInputs? = null
    private val routes = RouteAssembler(geometry)

    /** Asks for the route to follow the session and the globe's scale; [syncRoute] runs one request at a time. */
    private val routeChanged = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    private var dragX = 0.0
    private var dragY = 0.0
    private var scaleFactor = 1.0
    private val dragVelocity = DragVelocity()

    /** The dots' fade while the user turns the globe; [dotsFading] while it runs, so the ticker does. */
    private val dotsVeil = DotsVeil()
    private var dotsFading = false

    private var flight: OrientationAnimator? = null
    private var flightStartMs = 0L
    private val orientation = DoubleArray(QUAT_SIZE)

    private var frameProbeFrom: LatLon? = null
    private var frameProbeStartMs = 0L
    private val ticker = FrameDriver.Ticker { nowMs -> tick(nowMs) }

    /** The oceans' wave trains, warp and gain (D47); [oceanMoving] while they animate, so the ticker runs. */
    private val ocean = OceanClock(app.ocean.look)
    private val wavePhases = DoubleArray(app.ocean.look.trains.size)
    private val warpOffset = DoubleArray(AXES)
    private var oceanMoving = false

    /** When the volume opened or came back to the foreground; null in the background, where nothing spins. */
    private val foregroundSinceMs = MutableStateFlow<Long?>(now())

    /** From the SpatialView's `initial`: build (after the airports, ≤ 300 ms), attach, then follow the session. */
    fun attach(content: SpatialViewContent) {
        gestures.content = content
        scope.launch {
            val airports = app.airports.state.first { it !is AirportsState.Loading }
            val start = session.view.value
            // The marker atlas draws off the main thread while the sphere builds (D42).
            val drawing = (airports as? AirportsState.Ready)?.let { ready -> async(Dispatchers.Default) { drawAtlas(ready.index) } }
            val stats = assembler.build(content, start.focus)
            hemisphereTriangles = stats.triangles
            applyLift()
            var triangles = stats.triangles
            if (airports is AirportsState.Ready && drawing != null) {
                index = airports.index
                prepareMarkers(airports.index, drawing.await())
                val trip = app.tripRepository.state.value
                val route = session.view.value.route?.let { routeMarker(it, units(), app.fares.state.value) }
                markerInputs = MarkerInputs(trip.from to trip.to, app.settings.state.value.labelScale, route, currentRing())
                applyBand(0)
                showMarkers(0, REASON_FIRST)
                triangles = markerCounts(0).triangles
            }
            GhLog.evt(
                "globe_ready",
                "level" to session.view.value.level,
                "ms" to app.containers.msSinceGlobeCreated(),
                "tris" to triangles,
                "textures" to stats.textures,
                "imagery" to stats.imagery,
                "relief" to stats.relief,
            )
            session.runner = this@GlobeViewModel
            session.attachLevels(levelRunner)
            session.setReady(true)
            syncOcean(REASON_READY)
            app.debugHooks.onGlobeAssembled(assembler)
            app.globe.value = assembler
            // The level survives the volume closing (SP-09): a cap level is grown again at once.
            val shown = session.view.value
            if (shown.level > 0) director.request(GlobeEffect.Rebuild(shown.level, shown.focus, instant = true))
            launch {
                // Drags turn the globe live at every level (zoom-3d). A transition's growth turns it itself.
                session.view.map { it.focus }.distinctUntilChanged().collect { focus ->
                    val idle = flight == null && frameProbeFrom == null && !director.growing && !session.view.value.transitioning
                    if (idle) assembler.applyFocus(focus)
                }
            }
            launch { session.view.map { it.spinning }.distinctUntilChanged().collect { updateTicker() } }
            launch { session.view.map { it.coasting }.distinctUntilChanged().collect { updateTicker() } }
            launch { session.view.map { it.turning }.distinctUntilChanged().collect(::veilDots) }
            launch { session.view.map { it.reduceMotion }.distinctUntilChanged().collect { syncOcean(REASON_REDUCE_MOTION) } }
            launch { idleTimer() }
            launch { prebuildMarkers() }
            launch { routeChanged.collect { syncRoute() } }
            launch {
                session.view.map { Triple(it.route, it.routeShown, it.reduceMotion) }.distinctUntilChanged().collect {
                    routeChanged.tryEmit(Unit)
                }
            }
            launch {
                val airportPair = app.tripRepository.state.map { it.from to it.to }.distinctUntilChanged()
                val scale = app.settings.state.map { it.labelScale }.distinctUntilChanged()
                val units = app.settings.state.map { it.effectiveUnits(Locale.getDefault().country) }.distinctUntilChanged()
                val currentRoute = session.view.map { it.route }.distinctUntilChanged()
                val routeLabel =
                    combine(currentRoute, units, app.fares.state) { route, unit, fares -> route?.let { routeMarker(it, unit, fares) } }
                combine(airportPair, scale, routeLabel, ringMarkers(airportPair), ::MarkerInputs).collect { inputs ->
                    if (inputs == markerInputs) return@collect
                    markerInputs = inputs
                    // The shown level follows at once; the others catch up when they show (LevelLayers.prepare).
                    showMarkers(session.view.value.level, REASON_TRIP)
                }
            }
            launch { session.frameProbe.collect(::setFrameProbe) }
            launch { app.debugCommands.collect(::onDebugCommand) }
        }
    }

    fun isGlobeEntity(entity: Entity): Boolean = assembler.contains(entity)

    /** The controls column's Reset: the Globe level facing From, or the default focus (UI-07, FR-12). */
    fun onReset() {
        val index = (app.airports.state.value as? AirportsState.Ready)?.index ?: return
        val from = app.tripRepository.state.value.from?.let(index::get)
        val target = from?.latLon ?: DefaultFocus.forCountry(index, Locale.getDefault().country)
        session.dispatch(GlobeAction.Reset(target, now()))
    }

    /** The controls column's + and − (UI-07). */
    fun onZoomIn() = session.dispatch(GlobeAction.ZoomIn(now()))

    fun onZoomOut() = session.dispatch(GlobeAction.ZoomOut(now()))

    /** A row of the candidate list (UI-08); [index] is 0-based. */
    fun onChooseCandidate(index: Int) = session.dispatch(GlobeAction.ChooseCandidate(index, now()))

    /** The list's "Zoom in here" (UI-08). */
    fun onZoomInHere() = session.dispatch(GlobeAction.ZoomInHere(now()))

    fun onCancelCandidates() = session.dispatch(GlobeAction.DismissCandidates(reason = "cancel", nowMs = now()))

    /** The volume went to the background: the spin stops, and the idle timer waits for the foreground (SP-09). */
    fun onBackground() {
        foregroundSinceMs.value = null
        app.globeForeground.value = false
        session.dispatch(GlobeAction.Pause(now()))
        syncOcean(REASON_BACKGROUND)
    }

    fun onForeground() {
        foregroundSinceMs.value = now()
        syncOcean(REASON_FOREGROUND)
        app.globeForeground.value = true
    }

    fun dispose() {
        // The session settles a running flight through this runner first; Pause stops the spin.
        session.dispatch(GlobeAction.Pause(now()))
        if (session.runner === this) session.runner = null
        session.detachLevels(levelRunner)
        session.setReady(false)
        setFrameProbe(false)
        FrameDriver.ticker = null
        scope.cancel()
        director.dispose()
        if (app.globe.value === assembler) app.globe.value = null
        if (assembler.isBuilt) app.debugHooks.onGlobeDisposed()
        routes.dispose()
        layers.forEach { it?.dispose() }
        tripMarkers.forEach { it?.dispose() }
        fallback?.let { runCatching { it.close() } }
        atlas?.dispose()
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
        val nowMs = now()
        dragVelocity.start(nowMs)
        session.dispatch(GlobeAction.DragStart(nowMs))
    }

    override fun onDrag(dxPx: Float, dyPx: Float, dzPx: Float, dxM: Double, dyM: Double, dzM: Double) {
        dragX += dxM
        dragY += dyM
        dragVelocity.add(now(), dragX)
        session.dispatch(GlobeAction.DragUpdate(dragX, dragY))
    }

    /** The globe rests where the drag left it, or coasts on when the hand let go still moving (a cancelled drag doesn't). */
    override fun onDragEnd(cancelled: Boolean) {
        val nowMs = now()
        val speed = if (cancelled) 0.0 else dragVelocity.speedAt(nowMs, dragX)
        session.dispatch(GlobeAction.DragEnd(dragX, dragY, nowMs, speed))
    }

    override fun onScaleStart() {
        settle()
        scaleFactor = 1.0
    }

    override fun onScale(ratio: Float) {
        scaleFactor *= ratio
    }

    /** The scale gesture's ratios multiply into one factor (FR-12); a cancelled gesture zooms nothing. */
    override fun onScaleEnd(cancelled: Boolean) {
        if (!cancelled) session.dispatch(GlobeAction.ScaleEnd(scaleFactor, now()))
    }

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
        val nowMs = now()
        val shown = session.view.value
        session.dispatch(GlobeAction.TapAt(picker.latLonAt(hit, AutoSpin.focusAt(shown, nowMs)), nowMs))
    }

    /** A running flight stops where it's drawn, so the next interaction starts from what the user sees. */
    private fun settle() {
        if (flight != null) session.dispatch(GlobeAction.Settle(stop()))
    }

    /**
     * The markers' shared pieces (D42): the atlas (off the main thread) and its global texture, MarkerFade (waiting for
     * the startup load, about a second on the emulator) with the atlas set, the unfaded fallback, and each level's
     * layer and trip markers under its root.
     */
    private suspend fun prepareMarkers(index: AirportIndex, built: MarkerAtlas) {
        val texture = MeshFactory.offMain { built.createTexture() }
        atlas = built
        if (app.fade.load() != null) app.fade.setAtlas(texture)
        fallback = UnlitMaterial.create(BlendingMode.TRANSPARENT).apply {
            setBaseColorTexture(texture)
            toGlobal()
        }
        for (level in LevelSpecs.ALL.indices) {
            layers[level] = MarkerLayer(app.app, level, geometry)
            tripMarkers[level] = LevelMarkers(app.app, geometry, MarkerFrame(assembler.markerRoot(level), level), index)
        }
    }

    /** The marker atlas for every character of [index]'s IATA codes. Off the main thread. */
    private fun drawAtlas(index: AirportIndex): MarkerAtlas = MarkerAtlas.build(app.app, index.airports.flatMapTo(HashSet()) { it.iata.toList() })

    /** Brings [level]'s markers up to [markerInputs]; each part rebuilds only when its inputs changed. */
    private suspend fun showMarkers(level: Int, reason: String) {
        val inputs = markerInputs ?: return
        val shownIndex = index ?: return
        val shownAtlas = atlas ?: return
        val (from, to) = inputs.airports
        val lift = markerLift()
        tripMarkers[level]?.show(from, to, inputs.labelScale, inputs.route.takeIf { level == 0 }, inputs.ring, lift)
        layers[level]?.show(assembler.markerRoot(level), shownIndex, shownAtlas, markerMaterial(), LayerInputs(from, to, inputs.ring, inputs.labelScale), reason, lift)
    }

    /** Every level's markers stand on the terrain globe (D46): the rise and the smoothed world terrain it's built from. */
    private fun markerLift(): MarkerLift = MarkerLift(app.relief.rise, assembler.heights)

    /**
     * Hands the terrain globe's lift to picking (a pinch on a raised dot, GlobePicker) and to the route's ends (in the
     * globe frame, on the L0 sphere), new each time, so both drop what they kept for the old rise (D46).
     */
    private fun applyLift() {
        val lift = markerLift()
        session.pickLift = { at, level -> lift.dotLiftM(at, level, geometry) }
        routes.lift = { at -> lift.dotLiftM(at, 0, geometry) }
        routeChanged.tryEmit(Unit)
    }

    /** After `globe_ready`, the other levels' markers build in the background, so a first zoom never waits for them. */
    private suspend fun prebuildMarkers() {
        for (level in 1..LevelSpecs.MAX_LEVEL) showMarkers(level, REASON_PREBUILD)
    }

    /** MarkerFade, or the unfaded fallback when it failed to load or DBG `fade off` asked for it. */
    private fun markerMaterial(): Material = app.fade.material?.takeIf { fadeOn } ?: checkNotNull(fallback)

    /** [level]'s fade band: LevelSpec's disc fractions, or DBG `fade_band`'s, as angles on the level's sphere. */
    private fun applyBand(level: Int) {
        val override = bandOverrides[level]
        val inner = override?.let { MarkerFade.angleForDisc(level, it.first) } ?: MarkerFade.innerDeg(level)
        val outer = override?.let { MarkerFade.angleForDisc(level, it.second) } ?: MarkerFade.outerDeg(level)
        app.fade.setBand(cos(Math.toRadians(inner)).toFloat(), cos(Math.toRadians(outer)).toFloat())
    }

    /** What every level's markers follow: From and To, the Settings label size, L0's route label and the ring. */
    private data class MarkerInputs(
        val airports: Pair<String?, String?>,
        val labelScale: LabelScale,
        val route: RouteMarker?,
        val ring: RingMarker?,
    )

    /**
     * The ring around the landmark preview's airport (D43, board 22): it follows the shelf's preview and the trip's
     * [airports] (none on From or To, whose pins mark them), and logs `globe_ring iata|none` when it changes.
     */
    private fun ringMarkers(airports: Flow<Pair<String?, String?>>): Flow<RingMarker?> {
        var logged: GlobeRing? = null
        return combine(app.shelf.preview, app.landmarks.shelf, airports, app.finder.ring) { selection, catalog, (from, to), finder ->
            ring(selection, catalog, from, to, finder)
        }.distinctUntilChanged()
            .onEach { ring ->
                if (ring != logged) {
                    GhLog.evt("globe_ring", "iata" to (ring?.iata ?: NO_RING))
                    logged = ring
                }
            }.map { it?.let(::ringMarker) }
    }

    private fun currentRing(): RingMarker? {
        val trip = app.tripRepository.state.value
        return ring(app.shelf.preview.value, app.landmarks.shelf.value, trip.from, trip.to, app.finder.ring.value)?.let(::ringMarker)
    }

    /**
     * The landmark preview's ring, else Chupi's for a pick without a landmark (D56); neither on the trip's From or To,
     * whose pins mark them.
     */
    private fun ring(selection: PreviewSelection?, catalog: ShelfCatalog?, from: String?, to: String?, finder: GlobeRing?): GlobeRing? =
        GlobeRing.of(selection, catalog, from, to) ?: finder?.takeIf { it.iata != from && it.iata != to }

    /** The ring's chip (boards 22–23): "Seattle · SEA", or "Los Angeles · 5 airports" for a city with several. */
    private fun ringMarker(ring: GlobeRing): RingMarker {
        val text =
            if (ring.airports > 1) {
                app.app.resources.getQuantityString(R.plurals.ring_label_airports, ring.airports, ring.city, ring.airports)
            } else {
                app.app.getString(R.string.ring_label, ring.city, ring.iata)
            }
        return RingMarker(ring.iata, text)
    }

    /**
     * The route (FR-17) at every level of the growing globe (zoom-3d), sized for the globe's scale: it steps aside
     * while the globe grows and comes back, grown again, when it lands. A cleared field removes it.
     */
    private suspend fun syncRoute() {
        val shown = session.view.value
        val route = shown.route
        when {
            route == null -> routes.clear()
            director.growing || !shown.routeShown -> routes.hide()
            else -> routes.show(assembler, route, shown.reduceMotion, ::now, assembler.shownPose.scale)
        }
        updateTicker()
    }

    /**
     * The route's label (FR-17, FR-22): "TIJ → CUN · 3,235 km" in [unit], over the arc's midpoint, and across the arc
     * the trip's cheapest fare once [fares] has it for these two airports (D27).
     */
    private fun routeMarker(route: Route, unit: DistanceUnit, fares: FareState): RouteMarker {
        val number = Geo.formatNumber(route.km, unit, Locale.getDefault())
        val distance = app.app.getString(if (unit == DistanceUnit.MI) R.string.mi else R.string.km, number)
        val text = app.app.getString(R.string.route_label, route.from.iata, route.to.iata, distance)
        return RouteMarker(text, route.midpoint, RouteArcBuilder.heightM(route.km, geometry), fareText(route, fares))
    }

    private fun fareText(route: Route, fares: FareState): String? {
        val ready = fares as? FareState.Ready ?: return null
        val trip = ready.query.link
        if (trip.from != route.from.iata || trip.to != route.to.iata) return null
        val cheapest = ready.result.cheapest ?: return null
        return app.app.getString(R.string.route_price, FareFormat.money(cheapest, ready.query.currency, Locale.getDefault()))
    }

    private fun units(): DistanceUnit = app.settings.state.value.effectiveUnits(Locale.getDefault().country)

    /** GlobeVolume's side during level changes (zoom-3d); AppContainer.onGlobeClosed resets it when the globe closes. */
    private fun setVolume(sideM: Double) {
        val side = sideM.toFloat()
        if (app.globeVolumeM.value == side) return
        app.globeVolumeM.value = side
        GhLog.evt("globe_volume", "m" to sideM)
    }

    /** What [level] shows (the globe and the level's markers), for `globe_level_ready` and `globe_ready`. */
    private fun markerCounts(level: Int): LevelCounts {
        val layer = layers[level]
        val trip = tripMarkers[level]
        // The one globe shows at every level (D48: there's no detail patch counted instead at the close levels).
        return LevelCounts(hemisphereTriangles + (layer?.triangles ?: 0) + (trip?.triangles ?: 0), layer?.dots ?: 0, (layer?.labels ?: 0) + (trip?.labelCount ?: 0))
    }

    /** FR-16's idle check: Tick when the spin may start, IDLE_BEFORE_SPIN_MS after the last interaction or showing. */
    private suspend fun idleTimer() {
        combine(session.view, foregroundSinceMs) { view, since -> since?.let { AutoSpin.startAtMs(view, it) } }
            .distinctUntilChanged()
            .collectLatest { atMs ->
                if (atMs == null) return@collectLatest
                delay((atMs - now()).coerceAtLeast(0L))
                session.dispatch(GlobeAction.Tick(now()))
            }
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
        val shown = session.view.value
        val spinStartMs = shown.spinStartMs
        if (spinStartMs != null && flight == null && shown.level == 0) {
            GlobeMath.orientationInto(shown.focus.lat, AutoSpin.lonAt(shown.focus.lon, spinStartMs, nowMs), orientation)
            assembler.applyOrientation(orientation)
        }
        val coast = shown.coast
        if (coast != null && flight == null) {
            GlobeMath.orientationInto(shown.focus.lat, coast.lonAt(shown.focus.lon, nowMs), orientation)
            assembler.applyOrientation(orientation)
            if (coast.done(nowMs)) session.dispatch(GlobeAction.CoastDone(nowMs))
        }
        if (dotsFading) {
            applyDots(nowMs)
            if (!dotsVeil.fading(nowMs)) {
                dotsFading = false
                updateTicker()
            }
        }
        frameProbeFrom?.let { from ->
            val lon = from.lon + GlobeConfig.SPIN_DEG_PER_S * (nowMs - frameProbeStartMs) / MS_PER_S
            assembler.applyFocus(LatLon(from.lat, GlobeMath.wrap180(lon)))
        }
        director.tick(nowMs)
        routes.tick(nowMs)
        if (oceanMoving) stepOcean(nowMs)
    }

    /** One step of the oceans' drift (D47), after anything that turned the globe this frame. */
    private fun stepOcean(nowMs: Long) {
        ocean.advance(nowMs)
        ocean.phasesInto(wavePhases)
        ocean.warpOffsetInto(warpOffset)
        app.surface.setWaves(wavePhases, warpOffset)
    }

    /** Why the oceans hold still now (D47), or null when they can move. */
    private fun oceanStill(): String? =
        when {
            !app.ocean.on -> REASON_OCEAN
            !app.relief.on || assembler.surfaceMaterial == null -> REASON_RELIEF
            session.view.value.reduceMotion -> REASON_REDUCE_MOTION
            foregroundSinceMs.value == null -> REASON_BACKGROUND
            else -> null
        }

    /**
     * Starts or stops the oceans' motion after [trigger] (D47): `ocean_motion state reason` on a change. Stopping
     * pauses the clock, so the ripples hold still where they are and pick up from there.
     */
    private fun syncOcean(trigger: String) {
        if (!assembler.isBuilt) return
        val still = oceanStill()
        val moving = still == null
        if (moving == oceanMoving) return
        oceanMoving = moving
        if (!moving) ocean.pause()
        GhLog.evt("ocean_motion", "state" to if (moving) "on" else "off", "reason" to (still ?: trigger))
        updateTicker()
    }

    /**
     * The dots hide while the user turns the globe ([turning]: a drag or its coast) and show once it rests, fading over
     * DOTS_FADE_OUT_MS and DOTS_FADE_IN_MS, at once with reduce motion: `dots_fade state=out|in` on each change.
     */
    private fun veilDots(turning: Boolean) {
        val nowMs = now()
        if (!dotsVeil.set(turning, nowMs, instant = session.view.value.reduceMotion)) return
        GhLog.evt("dots_fade", "state" to if (turning) "out" else "in")
        dotsFading = dotsVeil.fading(nowMs)
        applyDots(nowMs)
        updateTicker()
    }

    /** Every level's dots and IATA labels at the veil's opacity; the trip's pins, ring and labels keep theirs. */
    private fun applyDots(nowMs: Long) {
        val alpha = dotsVeil.alphaAt(nowMs).toFloat()
        layers.forEach { it?.setOpacity(alpha) }
    }

    private fun updateTicker() {
        val shown = session.view.value
        val moving =
            flight != null || frameProbeFrom != null || shown.spinning || shown.coasting || dotsFading || director.animating ||
                routes.animating || oceanMoving
        val wanted = if (moving) ticker else null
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
            "fling" -> arg?.toDoubleOrNull()?.let(::debugFling)
            "dots_fade_ms" ->
                numbers(arg, 2)?.takeIf { (out, back) -> out >= 0 && back >= 0 }?.let { (out, back) ->
                    dotsVeil.outMs = out.toLong()
                    dotsVeil.inMs = back.toLong()
                    GhLog.evt("debug_dots_fade_ms", "out" to dotsVeil.outMs, "in" to dotsVeil.inMs)
                }
            "reset_view" -> onReset()
            "zoom" ->
                when (arg) {
                    "in" -> onZoomIn()
                    "out" -> onZoomOut()
                }
            "zoom_here" -> onZoomInHere()
            "scale" ->
                arg?.toFloatOrNull()?.let { factor ->
                    onScaleStart()
                    onScale(factor)
                    onScaleEnd(cancelled = false)
                }
            "fade" -> setFade(arg)
            "fade_band" -> setFadeBand(arg)
            "relief" -> setRelief(arg)
            "relief_shade" -> setReliefShade(arg)
            "relief_rise" -> setReliefRise(arg)
            "relief_light" -> setReliefLight(arg)
            "terrain_at" -> numbers(arg, 2)?.let { (lat, lon) -> logTerrainAt(LatLon(lat, lon)) }
            "ocean" -> setOcean(arg)
            "ocean_preset" -> setOceanPreset(arg)
            "ocean_param" -> setOceanParam(arg)
            "ocean_probe" -> setOceanProbe(arg)
            "ocean_glint" -> logGlint()
            "basemap" -> setBasemap(arg)
            "ocean_ramp_probe" -> {
                val parts = arg?.split(' ')?.filter { it.isNotBlank() }.orEmpty()
                val on = parts.firstOrNull() == "on"
                val lo = parts.getOrNull(1)?.toIntOrNull() ?: 0
                val hi = parts.getOrNull(2)?.toIntOrNull() ?: 255
                app.surface.setRampProbe(on, lo, hi)
                GhLog.evt("debug_ocean_ramp_probe", "state" to if (on) "on" else "off", "lo" to lo, "hi" to hi)
            }
            "polar_bias" -> setPolarBias(arg)
            "relief_data_srgb" ->
                when (arg) {
                    "0", "1" -> {
                        assembler.setDataSrgb(arg == "1")
                        GhLog.evt("debug_relief_data_srgb", "value" to arg)
                    }
                }
        }
    }

    /**
     * DBG `polar_bias "<from_deg> <max_mips>"|off|default` (2026-11-26): the surface's polar mip bias, live, for
     * before/after looks at the North Pole (`debug_polar_bias from_deg max bias_89`).
     */
    private fun setPolarBias(arg: String?) {
        val (fromDeg, maxMips) =
            when (arg) {
                "off" -> ReliefConfig.POLAR_BIAS_FROM_DEG to 0.0
                "default" -> ReliefConfig.POLAR_BIAS_FROM_DEG to ReliefConfig.POLAR_BIAS_MAX
                else -> numbers(arg, 2)?.let { (from, max) -> from to max } ?: return
            }
        if (fromDeg !in 0.0..POLAR_FROM_MAX_DEG || maxMips < 0.0) return
        app.surface.setPolarBias(fromDeg, maxMips)
        GhLog.evt("debug_polar_bias", "from_deg" to fromDeg, "max" to maxMips, "bias_89" to PolarBias.at(POLAR_PROBE_DEG, fromDeg, maxMips))
    }

    /** DBG `ocean on|off` (D47): the material's ocean branch on or off, the relief kept, for before/after captures. */
    private fun setOcean(arg: String?) {
        app.ocean.on =
            when (arg) {
                "on" -> true
                "off" -> false
                else -> return
            }
        app.surface.setOceanMode()
        GhLog.evt("debug_ocean", "state" to if (app.ocean.on) "on" else "off")
        syncOcean(REASON_DEBUG)
    }

    /** DBG `ocean_preset today` (D47): OceanConfig's presets. */
    private fun setOceanPreset(arg: String?) {
        val name = arg ?: return
        val look = OceanConfig.PRESETS[name] ?: return
        app.ocean.preset = name
        app.ocean.look = look
        ocean.use(look)
        app.surface.setOceanLook()
        GhLog.evt("debug_ocean_preset", "name" to name)
    }

    /** DBG `ocean_param "<name> <value…>"` (D47): one of the look's values, live (wave_size in metres, three numbers for the glint colour). */
    private fun setOceanParam(arg: String?) {
        val parts = arg?.split(' ', ',')?.filter { it.isNotBlank() } ?: return
        val name = parts.firstOrNull() ?: return
        val values = parts.drop(1).map { it.toDoubleOrNull() ?: return }
        val look = app.ocean.look.with(name, values) ?: return
        app.ocean.look = look
        app.ocean.preset = PRESET_CUSTOM
        ocean.use(look)
        app.surface.setOceanLook()
        GhLog.evt("debug_ocean_param", "name" to name, "value" to values.joinToString(" "))
    }

    /** DBG `ocean_probe 2–5|off` (D47): a probe tap instead of the surface (tools/globe_materials/README.md). */
    private fun setOceanProbe(arg: String?) {
        app.ocean.probe =
            when {
                arg == "off" -> null
                arg?.toIntOrNull() in OceanConfig.PROBES -> arg?.toIntOrNull()
                else -> return
            }
        app.surface.setOceanMode()
        GhLog.evt("debug_ocean_probe", "mode" to (app.ocean.probe ?: "off"))
    }

    /** DBG `ocean_glint` (D47): where the glint's centre is, so a capture can park a marker in it with DBG `focus`. */
    private fun logGlint() {
        val at = assembler.glintAt()
        GhLog.evt("ocean_glint", "lat" to at.lat, "lon" to at.lon, "level" to session.view.value.level)
    }

    /**
     * DBG `relief_rise <x>` (D46): the whole globe's rise, × the true heights (ReliefConfig.RISE's is 40); a level
     * before it (`"3 15"`, D45's form) is ignored. The terrain globe builds again; every level's markers stand on the
     * new terrain when they next show, the shown level's at once.
     */
    private fun setReliefRise(arg: String?) {
        val value = arg?.split(' ', ',')?.filter { it.isNotBlank() }?.lastOrNull()?.toDoubleOrNull() ?: return
        if (value < 0) return
        app.relief.rise = value
        GhLog.evt("debug_relief_rise", "value" to value)
        scope.launch {
            assembler.setRise(value) ?: return@launch
            applyLift()
            showMarkers(session.view.value.level, REASON_LIFT)
        }
    }

    /** DBG `terrain_at "<lat> <lon>"` (D45): the world grid's code and height there, and the lift at the level shown. */
    private fun logTerrainAt(at: LatLon) {
        val world = assembler.heights?.world ?: return
        val code = world.code(world.xIndex(kotlin.math.floor(world.column(at.lon) + 0.5).toInt()), kotlin.math.floor(world.row(at.lat) + 0.5).toInt().coerceIn(0, world.height - 1))
        val level = session.view.value.level
        GhLog.evt(
            "terrain_at",
            "lat" to at.lat,
            "lon" to at.lon,
            "code" to code,
            "meters" to "%.0f".format(java.util.Locale.ROOT, TerrainCode.meters(code)),
            "wet" to "%.2f".format(java.util.Locale.ROOT, OceanLook.wet(code.toDouble())),
            "westerly" to "%.2f".format(java.util.Locale.ROOT, OceanLook.westerly(at.lat)),
            "level" to level,
            "lift_mm" to "%.2f".format(java.util.Locale.ROOT, markerLift().dotLiftM(at, level, geometry) * MM_PER_M),
        )
    }

    /** DBG `relief on|off` (D45): the globe wears GlobeSurface, or the unlit fallback, for before/after captures. */
    private fun setRelief(arg: String?) {
        val on =
            when (arg) {
                "on" -> true
                "off" -> false
                else -> return
            }
        app.relief.on = on
        assembler.setRelief(on)
        GhLog.evt("debug_relief", "state" to if (on && assembler.surfaceMaterial != null) "on" else "off")
        syncOcean(REASON_RELIEF)
    }

    /**
     * DBG `relief_shade "<level> <x>"` (D45): a level's slope strength, live. On the sharp relief (D48) it's per level
     * (ReliefConfig.SHADE_SHARP's are 125, 62.5, 50, 50); on t0's it's one strength for every level (150), whatever
     * the level given.
     */
    private fun setReliefShade(arg: String?) {
        val (level, value) = numbers(arg, 2) ?: return
        val shown = level.toInt()
        if (shown !in LevelSpecs.ALL.indices || value < 0) return
        val sharp = assembler.reliefSharp
        if (sharp) app.relief.shade.perLevel[shown] = value else app.relief.shade.world = value
        assembler.refreshShade()
        GhLog.evt("debug_relief_shade", "level" to shown, "value" to value, "relief" to if (sharp) "sharp" else "t0")
    }

    /**
     * DBG `basemap sharp|t0|placeholder` (D48): the sharp globe's textures, or t0's (or the placeholder's imagery with
     * t0's relief), live, for before/after captures. `basemap_selected source imagery relief`.
     */
    private fun setBasemap(arg: String?) {
        val name = arg ?: return
        if (!app.basemapSource.use(name)) {
            GhLog.evt("basemap_selected", "source" to name, "result" to "refused")
            return
        }
        scope.launch {
            val (imagery, relief) = assembler.useSource(app.basemapSource.prefersSharp) ?: return@launch
            GhLog.evt("basemap_selected", "source" to name, "imagery" to imagery, "relief" to relief)
        }
    }

    /** DBG `relief_light "<x> <y> <z>"` (D45): the light in the view frame (x right, y up, z toward you), normalized. */
    private fun setReliefLight(arg: String?) {
        val (x, y, z) = numbers(arg, 3) ?: return
        val light = Vec3(x, y, z)
        if (light.length() == 0.0) return
        app.relief.light = light.normalized()
        assembler.setLight(assembler.shownFocus)
        GhLog.evt("debug_relief_light", "x" to app.relief.light.x, "y" to app.relief.light.y, "z" to app.relief.light.z)
    }

    /** DBG `fade on|off` (D42): every built layer swaps to MarkerFade or to the unfaded fallback. */
    private fun setFade(arg: String?) {
        val on =
            when (arg) {
                "on" -> true
                "off" -> false
                else -> return
            }
        fadeOn = on
        val material = markerMaterial()
        layers.forEach { it?.setMaterial(material) }
        GhLog.evt("debug_fade", "state" to if (on && app.fade.material != null) "on" else "off")
    }

    /**
     * DBG `fade_band "<level> <inner> <outer>"` (D42): a band to tune by eye, as fractions of the visible disc's radius,
     * 0 ≤ inner < outer ≤ 1 (LevelSpec's are 0.53 and 0.733 at the zoom levels).
     */
    private fun setFadeBand(arg: String?) {
        val parts = arg?.split(Regex("\\s+"))?.mapNotNull { it.toDoubleOrNull() } ?: return
        if (parts.size != FADE_BAND_ARGS) return
        val level = parts[0].toInt()
        val inner = parts[1]
        val outer = parts[2]
        if (level !in LevelSpecs.ALL.indices || inner < 0 || outer > 1 || inner >= outer) return
        bandOverrides[level] = inner to outer
        if (level == session.view.value.level) applyBand(level)
        GhLog.evt(
            "debug_fade_band",
            "level" to level,
            "inner" to inner,
            "outer" to outer,
            "inner_deg" to MarkerFade.angleForDisc(level, inner),
            "outer_deg" to MarkerFade.angleForDisc(level, outer),
        )
    }

    /** DBG `tap "lat lon"`: the surface point that shows it, through the real tap path, or `result=invisible`. */
    private fun debugTap(at: LatLon) {
        val picker = session.picker ?: return
        settle()
        val shown = session.view.value
        val point = picker.surfacePoint(at, AutoSpin.focusAt(shown, now()), shown.level)
        if (point == null) {
            GhLog.evt(GlobeEvents.pick(at, shown.level, 0, "invisible"))
        } else {
            tapAt(point)
        }
    }

    /**
     * DBG `fling <deg/s>`: a drag let go at the hand speed that coasts at [degPerS] on the shown level's sphere (+ turns
     * the focus east), under COAST_MIN_DEG_PER_S none, as a real flick would (`debug_fling deg_s`).
     */
    private fun debugFling(degPerS: Double) {
        GhLog.evt("debug_fling", "deg_s" to degPerS)
        settle()
        val nowMs = now()
        session.dispatch(GlobeAction.DragStart(nowMs))
        session.dispatch(GlobeAction.DragEnd(0.0, 0.0, nowMs, Coast.handSpeedFor(degPerS, session.view.value.level, geometry)))
    }

    private fun numbers(arg: String?, count: Int): List<Double>? =
        arg?.split(' ', ',')?.filter { it.isNotBlank() }?.mapNotNull { it.toDoubleOrNull() }?.takeIf { it.size == count }

    private fun now(): Long = app.clock.uptimeMs()

    private companion object {
        const val MS_PER_S = 1000.0
        const val QUAT_SIZE = 4
        const val AXES = 3
        const val PRESET_CUSTOM = "custom"
        const val REASON_READY = "ready"
        const val REASON_REDUCE_MOTION = "reduce_motion"
        const val REASON_BACKGROUND = "background"
        const val REASON_FOREGROUND = "foreground"
        const val REASON_OCEAN = "ocean"
        const val REASON_RELIEF = "relief"
        const val REASON_DEBUG = "debug"
        const val NO_RING = "none"
        const val REASON_FIRST = "first"
        const val REASON_PREBUILD = "prebuild"
        const val REASON_LEVEL = "level"
        const val REASON_TRIP = "trip"
        const val REASON_LIFT = "lift"
        const val MM_PER_M = 1000.0
        const val FADE_BAND_ARGS = 3
        const val POLAR_FROM_MAX_DEG = 89.9
        const val POLAR_PROBE_DEG = 89.0
    }
}
