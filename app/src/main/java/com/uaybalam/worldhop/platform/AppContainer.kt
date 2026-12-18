package com.uaybalam.worldhop.platform

import android.annotation.SuppressLint
import android.app.Application
import android.provider.Settings
import androidx.compose.runtime.staticCompositionLocalOf
import com.uaybalam.worldhop.BuildConfig
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.companion.quota.GateUrl
import com.uaybalam.worldhop.core.companion.quota.HeadsetId
import com.uaybalam.worldhop.core.config.ChupiChatConfig
import com.uaybalam.worldhop.core.config.DestinationConfig
import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.finder.GuideLines
import com.uaybalam.worldhop.core.globe.GlobeAction
import com.uaybalam.worldhop.core.globe.LevelReason
import com.uaybalam.worldhop.core.itinerary.BundledPlanPrompt
import com.uaybalam.worldhop.core.keys.ApiKind
import com.uaybalam.worldhop.core.keys.KeyCheckOutcome
import com.uaybalam.worldhop.data.airports.AirportSource
import com.uaybalam.worldhop.data.airports.AssetAirportRepository
import com.uaybalam.worldhop.data.basemap.SelectedBasemap
import com.uaybalam.worldhop.data.companion.ChatSource
import com.uaybalam.worldhop.data.companion.ChupiGate
import com.uaybalam.worldhop.data.companion.GateChatSource
import com.uaybalam.worldhop.data.companion.NetworkChupiGate
import com.uaybalam.worldhop.data.destination.DestinationSource
import com.uaybalam.worldhop.data.destination.NetworkDestinationSource
import com.uaybalam.worldhop.data.destination.PhotoCache
import com.uaybalam.worldhop.data.destination.PhotoLoader
import com.uaybalam.worldhop.data.destination.SerpApiPlacesSource
import com.uaybalam.worldhop.data.destination.WikivoyageSource
import com.uaybalam.worldhop.data.fares.FareSource
import com.uaybalam.worldhop.data.fares.LogoCache
import com.uaybalam.worldhop.data.fares.SerpApiAccountCheck
import com.uaybalam.worldhop.data.fares.SerpApiFareSource
import com.uaybalam.worldhop.data.finder.AssetFinderGuide
import com.uaybalam.worldhop.data.itinerary.ClaudeKeyCheck
import com.uaybalam.worldhop.data.itinerary.ClaudePlanner
import com.uaybalam.worldhop.data.itinerary.GuideItinerarySource
import com.uaybalam.worldhop.data.itinerary.ItinerarySource
import com.uaybalam.worldhop.data.itinerary.NetworkItinerarySource
import com.uaybalam.worldhop.data.itinerary.PlanCapture
import com.uaybalam.worldhop.data.landmarks.AssetLandmarkRepository
import com.uaybalam.worldhop.data.landmarks.LandmarkSource
import com.uaybalam.worldhop.data.landmarks.LandmarkThumbnails
import com.uaybalam.worldhop.data.links.ExternalLinkOpener
import com.uaybalam.worldhop.data.links.LinkOpener
import com.uaybalam.worldhop.data.store.FileDestinationStore
import com.uaybalam.worldhop.data.store.FileItineraryStore
import com.uaybalam.worldhop.data.store.FileRecentsStore
import com.uaybalam.worldhop.data.store.FileSavedTripsStore
import com.uaybalam.worldhop.data.store.FileTripStore
import com.uaybalam.worldhop.data.store.KeystoreCipher
import com.uaybalam.worldhop.data.store.PrefsApiKeyStore
import com.uaybalam.worldhop.data.store.PrefsSettingsStore
import com.uaybalam.worldhop.data.store.PrefsTourStore
import com.uaybalam.worldhop.debug.DebugHooksImpl
import com.uaybalam.worldhop.domain.ApiKeysRepository
import com.uaybalam.worldhop.domain.ChupiChat
import com.uaybalam.worldhop.domain.CompanionSession
import com.uaybalam.worldhop.domain.DatesSession
import com.uaybalam.worldhop.domain.DestinationRepository
import com.uaybalam.worldhop.domain.FareRepository
import com.uaybalam.worldhop.domain.FinderSession
import com.uaybalam.worldhop.domain.GlobeSession
import com.uaybalam.worldhop.domain.ItineraryRepository
import com.uaybalam.worldhop.domain.KeyChecker
import com.uaybalam.worldhop.domain.LandmarkDirector
import com.uaybalam.worldhop.domain.RecentsRepository
import com.uaybalam.worldhop.domain.SavedTripsRepository
import com.uaybalam.worldhop.domain.SearchCoordinator
import com.uaybalam.worldhop.domain.SettingsRepository
import com.uaybalam.worldhop.domain.ShelfSession
import com.uaybalam.worldhop.domain.TourSession
import com.uaybalam.worldhop.domain.TripRepository
import com.uaybalam.worldhop.domain.TripsSession
import com.uaybalam.worldhop.ecs.CompanionAudio
import com.uaybalam.worldhop.ecs.FadeMaterial
import com.uaybalam.worldhop.ecs.GlobeHandle
import com.uaybalam.worldhop.ecs.MaterialBundle
import com.uaybalam.worldhop.ecs.OceanTuning
import com.uaybalam.worldhop.ecs.ReliefTuning
import com.uaybalam.worldhop.ecs.SharpTextures
import com.uaybalam.worldhop.ecs.SurfaceMaterial
import com.uaybalam.worldhop.log.GhLog
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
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

    /** Debug builds (DBG `key_check fake`): answers the keys' checks without a request. Null in release builds. */
    @Volatile var keyCheckOverride: KeyChecker? = null

    /**
     * The user's own API keys (D60): entered in Settings, encrypted with a Keystore key in `globehop_keys`, decrypted
     * once at startup. Each service is rewired when its key changes ([start]); a key's free check needs NetworkGate open.
     */
    val apiKeys =
        ApiKeysRepository(
            store = PrefsApiKeyStore(app),
            cipher = KeystoreCipher(),
            checker =
                object : KeyChecker {
                    override suspend fun check(kind: ApiKind, key: String): KeyCheckOutcome =
                        keyCheckOverride?.check(kind, key)
                            ?: when (kind) {
                                ApiKind.SERPAPI -> SerpApiAccountCheck.check(key)
                                ApiKind.ANTHROPIC -> ClaudeKeyCheck.check(key)
                            }
                },
            scope = mainScope,
            clock = clock,
            online = { NetworkGate.allowed },
        )

    /**
     * Live services (D57): off (offline mode, the default) the app makes no network request at all; NetworkGate follows
     * it, and so do Search (Save plan), the Trips window and Plan my trip. Since D60 it's on only with both API keys
     * added (KeysState.liveReady), so nothing goes out while one is missing, even before the keys are read; [start]
     * switches the setting off then. False until the settings and the keys are read.
     */
    val live: StateFlow<Boolean> =
        combine(settings.state, apiKeys.state) { settings, keys -> settings.liveServices && keys.liveReady }
            .stateIn(mainScope, SharingStarted.Eagerly, false)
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

    /**
     * Fares from SerpApi's Google Flights API (D27) with the user's SerpApi key (D60): off until the keys are read, and
     * without one. Debug builds swap in a fake.
     */
    val fares =
        FareRepository(
            trip = tripRepository,
            clock = clock,
            scope = mainScope,
            source = null,
            locale = { locale.locale },
            live = { live.value },
        )

    /** Airline logos for the fares window (D28), kept in memory and in the app's cache directory. */
    val logos = LogoCache(cacheDir = { app.cacheDir }, clock = clock, scope = mainScope)

    /** Saved trips (D30): saved_trips.json, read on Dispatchers.IO at startup, and what the Trips window shows. */
    val savedTrips = SavedTripsRepository(FileSavedTripsStore { app.filesDir }, mainScope, clock)
    val tripsSession = TripsSession(savedTrips, mainScope)

    private val wikivoyage = WikivoyageSource(String.format(Locale.ROOT, DestinationConfig.USER_AGENT_FORMAT, BuildConfig.VERSION_NAME))

    /**
     * A saved trip's destination (D31): About from Wikivoyage, and Things to do from SerpApi's Google Maps engine with
     * the user's SerpApi key (D60), each kept in filesDir/destinations. Debug builds swap in a fake (DBG `destination`).
     */
    val destinations =
        DestinationRepository(
            store = FileDestinationStore { app.filesDir },
            scope = mainScope,
            clock = clock,
            source = destinationSource(),
            live = { live.value },
        )

    /** The fares' source with the user's SerpApi key (D60), or none; DBG `fares real` asks for it too. */
    fun serpFareSource(): FareSource? = apiKeys.secret(ApiKind.SERPAPI)?.let(::SerpApiFareSource)

    /** Wikivoyage, and SerpApi's places with the user's key when there's one (D60); DBG `destination real` asks for it too. */
    fun destinationSource(): DestinationSource = NetworkDestinationSource(wikivoyage, apiKeys.secret(ApiKind.SERPAPI)?.let(::SerpApiPlacesSource))

    /** Debug builds (DBG `plan_capture`): where the planner copies Claude's answers. Read at each request. */
    @Volatile var planCapture: PlanCapture? = null

    /**
     * Offline Plan my trip (D57): plans from Chupi's ideas for the guide's place, made on the headset. The planner while
     * Live services is off, or on without the user's Anthropic key (D60).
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
     * Plan my trip (D38): Claude writes a saved trip's plan from the prompt kept in the app (BundledPlanPrompt, D60), and
     * the plans are kept in filesDir/itineraries. The source follows Live services (D57) and the user's Anthropic key
     * (D60, [start]): Claude with both, else Chupi's guide. Debug builds swap in a fake (DBG `plan`).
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

    /**
     * The planner over the network (D38): Claude with the user's Anthropic key and the prompt kept in the app (D60), or
     * null without a key; DBG `plan real` asks for a new one.
     */
    fun networkPlanner(): ItinerarySource? {
        val claudeKey = apiKeys.secret(ApiKind.ANTHROPIC) ?: return null
        return NetworkItinerarySource(BundledPlanPrompt.template, ClaudePlanner(claudeKey) { planCapture })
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
        // D60: Live services needs both API keys. On without them (an install from before D60, or a key removed), the
        // setting goes off, and the user turns it on again once both are added.
        mainScope.launch {
            combine(settings.state, apiKeys.state) { settings, keys -> settings.liveServices && keys.loaded && !keys.liveReady }
                .distinctUntilChanged()
                .collect { blocked ->
                    if (blocked) {
                        GhLog.evt("live_services_off", "reason" to REASON_NO_KEYS)
                        settings.setLiveServices(false)
                    }
                }
        }
        // D60: the fares and the places follow the SerpApi key (each save or removal, once the keys are read).
        mainScope.launch {
            apiKeys.state.filter { it.loaded }.map { it.slot(ApiKind.SERPAPI).generation }.distinctUntilChanged().collect { onSerpApiKey() }
        }
        // D60: Plan my trip follows Live services and the Anthropic key: Claude with both, else Chupi's guide.
        mainScope.launch {
            combine(live, apiKeys.state) { on, keys -> if (on && keys.loaded) keys.slot(ApiKind.ANTHROPIC).generation else NO_PLANNER }
                .distinctUntilChanged()
                .collect { planner -> itineraries.use(if (planner != NO_PLANNER) networkPlanner() ?: guidePlanner else guidePlanner) }
        }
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

    /**
     * Live services turned [on] or off (D57), and at startup once the settings are read: the gate first, then the keys
     * waiting for a check (D60), then the windows. The planner follows in [start].
     */
    private fun onLiveChanged(on: Boolean) {
        NetworkGate.allowed = on
        GhLog.evt("live_services", "on" to on)
        apiKeys.onLiveChanged(on)
        if (!on) containers.closeFares(REASON_OFFLINE)
    }

    private var serpApiWired = false

    /**
     * The SerpApi key was read, saved or removed (D60): the fares and the places take it. At startup without one, they
     * stay off (`fares_skipped reason=no_key`).
     */
    private fun onSerpApiKey() {
        val first = !serpApiWired
        serpApiWired = true
        if (first && apiKeys.secret(ApiKind.SERPAPI) == null) return GhLog.evt("fares_skipped", "reason" to REASON_NO_KEY)
        fares.use(serpFareSource(), REASON_KEY)
        destinations.use(destinationSource())
    }

    private companion object {
        const val DEBUG_COMMAND_BUFFER = 32
        const val REASON_OFFLINE = "offline"
        const val REASON_KEY = "key"
        const val REASON_NO_KEY = "no_key"
        const val REASON_NO_KEYS = "no_keys"

        /** No planner over the network: Live services off, or the keys not read yet. */
        const val NO_PLANNER = -1
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }
