package com.uaybalam.globehop.platform

import android.annotation.SuppressLint
import android.app.Application
import android.provider.Settings
import androidx.compose.runtime.staticCompositionLocalOf
import com.uaybalam.globehop.BuildConfig
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.companion.quota.GateUrl
import com.uaybalam.globehop.core.companion.quota.HeadsetId
import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.config.DestinationConfig
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.finder.GuideLines
import com.uaybalam.globehop.core.globe.GlobeAction
import com.uaybalam.globehop.core.globe.LevelReason
import com.uaybalam.globehop.data.airports.AirportSource
import com.uaybalam.globehop.data.airports.AssetAirportRepository
import com.uaybalam.globehop.data.basemap.SelectedBasemap
import com.uaybalam.globehop.data.companion.ChatSource
import com.uaybalam.globehop.data.companion.ChupiGate
import com.uaybalam.globehop.data.companion.GateChatSource
import com.uaybalam.globehop.data.companion.NetworkChupiGate
import com.uaybalam.globehop.data.destination.NetworkDestinationSource
import com.uaybalam.globehop.data.destination.PhotoCache
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.data.destination.SerpApiPlacesSource
import com.uaybalam.globehop.data.destination.WikivoyageSource
import com.uaybalam.globehop.data.fares.LogoCache
import com.uaybalam.globehop.data.fares.SerpApiFareSource
import com.uaybalam.globehop.data.finder.AssetFinderGuide
import com.uaybalam.globehop.data.itinerary.ClaudePlanner
import com.uaybalam.globehop.data.itinerary.GuideItinerarySource
import com.uaybalam.globehop.data.itinerary.ItinerarySource
import com.uaybalam.globehop.data.itinerary.NetworkItinerarySource
import com.uaybalam.globehop.data.itinerary.PlanCapture
import com.uaybalam.globehop.data.itinerary.PromptLayerSource
import com.uaybalam.globehop.data.landmarks.AssetLandmarkRepository
import com.uaybalam.globehop.data.landmarks.LandmarkSource
import com.uaybalam.globehop.data.landmarks.LandmarkThumbnails
import com.uaybalam.globehop.data.links.ExternalLinkOpener
import com.uaybalam.globehop.data.links.LinkOpener
import com.uaybalam.globehop.data.store.FileDestinationStore
import com.uaybalam.globehop.data.store.FileItineraryStore
import com.uaybalam.globehop.data.store.FileRecentsStore
import com.uaybalam.globehop.data.store.FileSavedTripsStore
import com.uaybalam.globehop.data.store.FileTripStore
import com.uaybalam.globehop.data.store.PrefsSettingsStore
import com.uaybalam.globehop.data.store.PrefsTourStore
import com.uaybalam.globehop.debug.DebugHooksImpl
import com.uaybalam.globehop.domain.ChupiChat
import com.uaybalam.globehop.domain.CompanionSession
import com.uaybalam.globehop.domain.DatesSession
import com.uaybalam.globehop.domain.DestinationRepository
import com.uaybalam.globehop.domain.FareRepository
import com.uaybalam.globehop.domain.FinderSession
import com.uaybalam.globehop.domain.GlobeSession
import com.uaybalam.globehop.domain.ItineraryRepository
import com.uaybalam.globehop.domain.LandmarkDirector
import com.uaybalam.globehop.domain.RecentsRepository
import com.uaybalam.globehop.domain.SavedTripsRepository
import com.uaybalam.globehop.domain.SearchCoordinator
import com.uaybalam.globehop.domain.SettingsRepository
import com.uaybalam.globehop.domain.ShelfSession
import com.uaybalam.globehop.domain.TourSession
import com.uaybalam.globehop.domain.TripRepository
import com.uaybalam.globehop.domain.TripsSession
import com.uaybalam.globehop.ecs.CompanionAudio
import com.uaybalam.globehop.ecs.FadeMaterial
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.ecs.MaterialBundle
import com.uaybalam.globehop.ecs.OceanTuning
import com.uaybalam.globehop.ecs.ReliefTuning
import com.uaybalam.globehop.ecs.SharpTextures
import com.uaybalam.globehop.ecs.SurfaceMaterial
import com.uaybalam.globehop.log.GhLog
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** App-scoped dependencies, created in [GlobeHopApp.onCreate] (§5.3, constructor injection). */
class AppContainer(val app: Application) {
    val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val clock = AppClock()

    /** The UI's language and the headset's region (D59), read once: a change of either restarts World Hop. */
    val locale: AppLocale = AppLocale.read(app)
    val activities = ActivityTracker().also { app.registerActivityLifecycleCallbacks(it) }

    /** Starts loading the bundled airports at once, on Dispatchers.IO (FR-01). */
    val airports = AssetAirportRepository(AirportSource { app.assets.open(it) }, mainScope, clock)

    /** Phase 3's memory (FR-19, FR-20, DATA-03–DATA-06): each starts reading its file or prefs on Dispatchers.IO. */
    val settings = SettingsRepository(PrefsSettingsStore(app), mainScope)

    /**
     * Live services (D57): off (offline mode, the default) the app makes no network request at all; NetworkGate follows
     * it, and so do Search (Save plan), the Trips window and Plan my trip. False until the settings are read.
     */
    val live: StateFlow<Boolean> = settings.state.map { it.liveServices }.stateIn(mainScope, SharingStarted.Eagerly, false)
    val recents = RecentsRepository(FileRecentsStore { app.filesDir }, mainScope, clock)
    val tripRepository = TripRepository(FileTripStore { app.filesDir }, mainScope, clock)

    /** The date panel (UI-04), shown over the window on the globe's right. */
    val dates = DatesSession(tripRepository)

    val globeSession = GlobeSession(tripRepository, settings.state, clock, mainScope, region = { locale.region })
    val containers = ContainerController(app, activities, globeSession, clock)

    /** Settings → Language and a change of the headset's language restart World Hop (D59). */
    val restart = AppRestart(this)

    /** The sharp globe when bundled, else NASA's t0, else the placeholder (FR-18, D48); DBG `basemap` switches it. */
    val basemapSource = SelectedBasemap(app.assets)

    /** The sharp globe's textures (D48), loaded once at startup and kept: the globe waits for them. */
    val sharpTextures = SharpTextures(app.assets) { basemapSource.sharpImagery to basemapSource.sharpRelief }

    /** GlobeVolume's side in meters (zoom-3d): each zoom level's (GlobeViewModel), or DBG `volume`'s. */
    val globeVolumeM = MutableStateFlow(GlobeConfig.VOLUME_M.toFloat())

    /**
     * The globe closed (D41: it's the launch window, and the app's windows went with it): the session goes back to the
     * Globe level and the volume to its size, so a launch in this same process opens as the manifest declares. Main
     * thread.
     */
    fun onGlobeClosed() {
        globeSession.dispatch(GlobeAction.SetLevel(0, LevelReason.RESET, clock.uptimeMs()))
        globeVolumeM.value = GlobeConfig.VOLUME_M.toFloat()
    }

    /** Fares from SerpApi's Google Flights API (D27), off when the build has no key. Debug builds swap in a fake. */
    val fares =
        FareRepository(
            trip = tripRepository,
            clock = clock,
            scope = mainScope,
            source = BuildConfig.SERPAPI_API_KEY.takeIf { it.isNotEmpty() }?.let(::SerpApiFareSource),
            locale = { locale.locale },
            live = { live.value },
        )

    /** Airline logos for the fares window (D28), kept in memory and in the app's cache directory. */
    val logos = LogoCache(cacheDir = { app.cacheDir }, clock = clock, scope = mainScope)

    /** Saved trips (D30): saved_trips.json, read on Dispatchers.IO at startup, and what the Trips window shows. */
    val savedTrips = SavedTripsRepository(FileSavedTripsStore { app.filesDir }, mainScope, clock)
    val tripsSession = TripsSession(savedTrips, mainScope)

    /**
     * A saved trip's destination (D31): About from Wikivoyage, and Things to do from SerpApi's Google Maps engine with
     * the fares' key, each kept in filesDir/destinations. Debug builds swap in a fake (DBG `destination`).
     */
    val destinations =
        DestinationRepository(
            store = FileDestinationStore { app.filesDir },
            scope = mainScope,
            clock = clock,
            fares = fares,
            source =
                NetworkDestinationSource(
                    WikivoyageSource(String.format(Locale.ROOT, DestinationConfig.USER_AGENT_FORMAT, BuildConfig.VERSION_NAME)),
                    SerpApiPlacesSource(BuildConfig.SERPAPI_API_KEY),
                ),
            live = { live.value },
        )

    /** Debug builds (DBG `plan_capture`): where the planner copies PromptLayer's and Claude's answers. Read at each request. */
    @Volatile var planCapture: PlanCapture? = null

    /**
     * Offline Plan my trip (D57): plans from Chupi's ideas for the guide's place, made on the headset. The planner while
     * Live services is off, or on without the Claude keys.
     */
    val guidePlanner = GuideItinerarySource(currentGuide = { finderGuide.guide.value }, lines = { guideLines })

    /** The offline planner's own lines in the UI's language (D59). */
    private val guideLines: GuideLines by lazy {
        GuideLines(
            freeDay = app.getString(R.string.guide_free_day),
            checkIn = app.getString(R.string.guide_check_in),
            checkOut = app.getString(R.string.guide_check_out),
            checkOutNote = app.getString(R.string.guide_check_out_note),
            breakfastAnywhere = app.getString(R.string.guide_breakfast_anywhere),
            lunchIn = app.getString(R.string.guide_lunch_in),
            lunchAnywhere = app.getString(R.string.guide_lunch_anywhere),
            dinnerIn = app.getString(R.string.guide_dinner_in),
        )
    }

    /**
     * Plan my trip (D38): Claude writes a saved trip's plan from a prompt kept in PromptLayer, and the plans are kept in
     * filesDir/itineraries. The source follows Live services (D57, [onLiveChanged]): Claude with both keys and Live
     * services on, else Chupi's guide. Debug builds swap in a fake (DBG `plan`).
     */
    val itineraries =
        ItineraryRepository(
            store = FileItineraryStore { app.filesDir },
            destinations = destinations,
            scope = mainScope,
            clock = clock,
            source = guidePlanner,
            language = { locale.tag },
        )

    /** The planner over the network, when the build has both keys (D38); DBG `plan real` asks for a new one. */
    fun networkPlanner(): ItinerarySource? {
        val claudeKey = BuildConfig.ANTHROPIC_API_KEY.takeIf { it.isNotEmpty() } ?: return null
        val promptKey = BuildConfig.PROMPTLAYER_API_KEY.takeIf { it.isNotEmpty() } ?: return null
        val prompts =
            PromptLayerSource(
                apiKey = promptKey,
                name = BuildConfig.PROMPTLAYER_PROMPT_NAME.ifEmpty { ItineraryConfig.DEFAULT_PROMPT_NAME },
                label = BuildConfig.PROMPTLAYER_PROMPT_LABEL.ifEmpty { ItineraryConfig.DEFAULT_PROMPT_LABEL },
                clock = clock,
                capture = { planCapture },
            )
        return NetworkItinerarySource(prompts, ClaudePlanner(claudeKey) { planCapture })
    }

    /**
     * This headset's ID for Chupi's gate (D53): HeadsetId of the ANDROID_ID, which Clear data and a reinstall keep, read
     * once on the gate's IO thread. The raw value never leaves the headset.
     */
    @Volatile private var cachedHeadsetId: String? = null

    @SuppressLint("HardwareIds") // Fraud prevention: one headset's 3 questions a day, which a reinstall mustn't reset.
    private fun headsetId(): String? =
        cachedHeadsetId ?: HeadsetId.of(Settings.Secure.getString(app.contentResolver, Settings.Secure.ANDROID_ID))?.also { cachedHeadsetId = it }

    /** World Hop's gate for Chupi (D53, D54, server/chupi-gate): `.env`'s CHUPI_GATE_URL, https only; null without. */
    private val gateBase: String? = GateUrl.parse(BuildConfig.CHUPI_GATE_URL)

    private val gateUserAgent: String = String.format(Locale.ROOT, DestinationConfig.USER_AGENT_FORMAT, BuildConfig.VERSION_NAME)

    /**
     * Chupi's answers (D54): through World Hop's gate, which counts each question and asks Claude with its own keys and
     * the prompt from PromptLayer. The app holds no key for Chupi. Null without the gate, and Chupi can't chat; DBG
     * `chupi_chat_source real` asks for a new one.
     */
    fun companionChat(): ChatSource? = gateBase?.let { GateChatSource(it, gateUserAgent, ::headsetId) }

    /**
     * What counts Chupi's questions (D53): World Hop's gate, 3 in any 24 hours per headset on its own clock. Null without
     * it, and the box says questions open soon.
     */
    fun chupiGate(): ChupiGate? = gateBase?.let { NetworkChupiGate(it, gateUserAgent, ::headsetId) }

    /** The destination's photos (FR-45): About's banner and the place cards. Debug builds swap in the bundled fakes. */
    var photos: PhotoLoader = PhotoCache(cacheDir = { app.cacheDir }, clock = clock, scope = mainScope)

    /** The browser hand-off (FR-07). Debug builds swap in FakeLinkOpener with DBG `link_opener fake`. */
    var linkOpener: LinkOpener = ExternalLinkOpener()
    val searchCoordinator =
        SearchCoordinator(
            tripRepository,
            recents,
            settings.state,
            clock,
            fares,
            containers,
            savedTrips,
            tripsSession,
            mainScope,
            opener = { linkOpener },
            live = { live.value },
            locale = { locale.locale },
        )

    /** DBG commands from the debug receiver; ViewModels treat them like UI intents (TECH-03). */
    val debugCommands = MutableSharedFlow<DebugCommand>(extraBufferCapacity = DEBUG_COMMAND_BUFFER)

    /** The globe's Shader Graph materials (D42, D45): globe_materials.bundle, opened once. */
    val materialBundle = MaterialBundle()

    /** The airport markers' fade (D42): MarkerFade from the prebuilt editor bundle, loaded once at startup. */
    val fade = FadeMaterial(materialBundle)

    /** The oceans as drawn now (D47): OceanConfig's default preset until a debug command changes it. */
    val ocean = OceanTuning()

    /** The globe's surface (D45): GlobeSurface's instances and the ocean ramp, loaded once at startup; its oceans (D47). */
    val surface = SurfaceMaterial(materialBundle, ocean)

    /** The relief as drawn now (D45): ReliefConfig's values until a debug command changes one. */
    val relief = ReliefTuning()

    /** Trip landmarks (D37): the bundled manifest, and what the room shows while the Trips window shows a trip. */
    val landmarks = AssetLandmarkRepository(LandmarkSource { app.assets.open(it) }, mainScope, clock, locale.ui)

    /** The shelf's landmark pictures (D43), bundled beside the manifest. */
    val thumbnails: PhotoLoader = LandmarkThumbnails(LandmarkSource { app.assets.open(it) })

    /** The landmark shelf's state (D43): its filter, its search and what the preview shows. */
    val shelf =
        ShelfSession(landmarks.shelf, landmarks.loaded, containers, globeSession, airports.state, tripRepository, clock, debugCommands, mainScope)
    val landmarkDirector = LandmarkDirector(landmarks.catalog, settings.state, containers, savedTrips, tripsSession, debugCommands, mainScope)

    /** The first-flight tour (D44): its record in `globehop_prefs`, and the card it shows by the globe. */
    val tour =
        TourSession(
            store = PrefsTourStore(app),
            trip = tripRepository,
            recents = recents,
            savedTrips = savedTrips,
            airports = airports.state,
            globe = globeSession,
            search = searchCoordinator,
            fares = fares,
            containers = containers,
            shelf = shelf,
            trips = tripsSession,
            settings = settings.state,
            clock = clock,
            debugCommands = debugCommands,
            scope = mainScope,
        )

    /** The built globe's entities (GlobeViewModel sets it once assembled, null once torn down), for the room to find it (D50). */
    val globe = MutableStateFlow<GlobeHandle?>(null)

    /** The globe's container is in the foreground (its lifecycle's start and stop). */
    val globeForeground = MutableStateFlow(false)

    /** Chupi's voice (D50): the C2 bank, played from Chupi in the room. */
    val companionAudio = CompanionAudio(app.assets)

    /**
     * Chupi's chat (D50 C4; its daily questions, D53, D54): the box over the perch window, Claude answering with the
     * prompt in PromptLayer, 3 questions in any 24 hours by [chupiGate]'s count. Debug builds swap in fakes that make no
     * request (DBG `chupi_chat_source`, `chupi_gate`).
     */
    val chupiChat =
        ChupiChat(
            source = if (ChupiChatConfig.CHAT_ON) companionChat() else null,
            gate = if (ChupiChatConfig.CHAT_ON) chupiGate() else null,
            clock = clock,
            scope = mainScope,
        )

    /** Chupi's built-in guide (D56): `assets/finder/places.json`, checked against the airports and the shelf. */
    val finderGuide =
        AssetFinderGuide(LandmarkSource { app.assets.open(it) }, airports.state, landmarks.shelf, landmarks.loaded, mainScope, clock, locale.ui)

    /** Chupi's offline trip finder (D56): the questionnaire in Chupi's box, the picks window, Set up this trip. */
    val finder =
        FinderSession(
            guide = finderGuide.guide,
            airports = airports.state,
            airportSearch = { airports.search },
            landmarks = landmarks.shelf,
            shelf = shelf,
            trip = tripRepository,
            recents = recents,
            containers = containers,
            globeSession = globeSession,
            search = searchCoordinator,
            chat = chupiChat,
            tourCard = tour.card,
            walkthrough = tour.running,
            dates = dates,
            clock = clock,
            debugCommands = debugCommands,
            scope = mainScope,
            region = { locale.region },
            ui = { locale.ui },
        )

    /** Chupi, the hummingbird companion (D50, C3; its chat, C4): in the room Stage while Settings' switch is on. */
    val companion =
        CompanionSession(
            settings = settings,
            containers = containers,
            globeSession = globeSession,
            globe = globe,
            globeForeground = globeForeground,
            trip = tripRepository.state,
            fares = fares.state,
            savedTripAdded = tripsSession.newId,
            previewShown = shelf.preview.map { it?.landmarkId },
            tourShowing = tour.card.map { it != null },
            // After the walk-through's Done the box stays open as the chat, or (offline, D56) only with picks to see again.
            tourDone = { tour.endedByDone && (ChupiChatConfig.CHAT_ON || finder.state.value.hasPicks) },
            walkthrough = tour.running,
            debugCommands = debugCommands,
            audio = companionAudio,
            chat = chupiChat,
            scope = mainScope,
        )
    val debugHooks: DebugHooks = DebugHooksImpl(app)

    /** The globe, the launch window since D41, emits `launch_window_shown` once per process start (SP-02). */
    var launchHandled = false

    /**
     * Startup, called after the debug hooks are installed (a debug build may fix today's date): the fares start
     * following the trip, and the fares window closes when they're cleared (D27, D28); the saved trip is restored as
     * soon as trip.json is read (FR-19); once the airports load, codes they lack are cleared and the globe faces the
     * From airport or the default focus (SP-09, FR-21). After a clean saved-trips read, the plans of trips no longer
     * saved go (D38).
     */
    fun start() {
        GhLog.evt(
            "app_locale",
            "ui" to locale.ui.code,
            "region" to (locale.region ?: "-"),
            "tag" to locale.tag,
            "choice" to restart.choice().code,
            "system" to restart.systemLocales().joinToString(",").ifEmpty { "-" },
        )
        mainScope.launch { live.collect(::onLiveChanged) }
        sharpTextures.start(mainScope)
        mainScope.launch { fade.load() }
        mainScope.launch { surface.load(withContext(Dispatchers.IO) { basemapSource.terrain?.rampStops.orEmpty() }) }
        fares.start()
        landmarkDirector.start()
        shelf.start()
        tour.start()
        companion.start()
        finder.openBox = { companion.openBox(FinderSession.REASON_FINDER) }
        finder.searchNow = { searchCoordinator.search(app, SearchCoordinator.PLAN_CHUPI) }
        finder.start()
        mainScope.launch { fares.cleared.collect(containers::closeFares) }
        mainScope.launch {
            if (savedTrips.readCleanly()) itineraries.prune(savedTrips.items.value.map { it.id }.toSet())
        }
        mainScope.launch {
            tripRepository.restore()
            val ready = airports.state.first { it !is AirportsState.Loading } as? AirportsState.Ready ?: return@launch
            tripRepository.dropUnknownAirports(ready.index)
            globeSession.onAirportsReady(ready.index)
        }
    }

    /** What the stores still have to write, written (D59): World Hop is about to restart. */
    suspend fun flushStores() {
        tripRepository.flush()
        savedTrips.flush()
        recents.flush()
        itineraries.flush()
    }

    /** Live services turned [on] or off (D57), and at startup once the settings are read: the gate, then the windows. */
    private fun onLiveChanged(on: Boolean) {
        NetworkGate.allowed = on
        GhLog.evt("live_services", "on" to on)
        if (!on) containers.closeFares(REASON_OFFLINE)
        itineraries.use(if (on) networkPlanner() ?: guidePlanner else guidePlanner)
    }

    private companion object {
        const val DEBUG_COMMAND_BUFFER = 32
        const val REASON_OFFLINE = "offline"
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }
