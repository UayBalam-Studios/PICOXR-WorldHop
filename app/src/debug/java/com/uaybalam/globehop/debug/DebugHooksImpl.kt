package com.uaybalam.globehop.debug

import android.app.Application
import android.os.Process
import android.os.StrictMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.core.ecs.OpacityControllerComponent
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.companion.quota.QuotaTrouble
import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.L10nConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.SearchConfig
import com.uaybalam.globehop.core.globe.FocusReason
import com.uaybalam.globehop.core.globe.GlobeAction
import com.uaybalam.globehop.core.globe.LevelReason
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.keys.ApiKind
import com.uaybalam.globehop.core.keys.KeySlot
import com.uaybalam.globehop.core.l10n.LanguageChoice
import com.uaybalam.globehop.core.landmarks.GlobeRing
import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.log.LatLonValue
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.data.companion.ChatSource
import com.uaybalam.globehop.data.companion.ChupiGate
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.data.itinerary.ItinerarySource
import com.uaybalam.globehop.data.links.LinkOpener
import com.uaybalam.globehop.debug.probes.BlendProbe
import com.uaybalam.globehop.debug.probes.ChupiProbe
import com.uaybalam.globehop.debug.probes.ChupiProbeStage
import com.uaybalam.globehop.debug.probes.FadeProbe
import com.uaybalam.globehop.debug.probes.FromFieldPopup
import com.uaybalam.globehop.debug.probes.NetworkProbe
import com.uaybalam.globehop.debug.probes.ProbeState
import com.uaybalam.globehop.debug.probes.SearchProbeHosts
import com.uaybalam.globehop.debug.probes.runBrowserProbe
import com.uaybalam.globehop.domain.ChupiChat
import com.uaybalam.globehop.domain.CompanionSession
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.FinderSession
import com.uaybalam.globehop.domain.PlanState
import com.uaybalam.globehop.domain.SearchStatus
import com.uaybalam.globehop.ecs.GlobeAssembler
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.AppRoot
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.DebugCommand
import com.uaybalam.globehop.platform.DebugHooks
import com.uaybalam.globehop.platform.WindowSpot
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeParseException
import java.util.Locale
import kotlinx.coroutines.launch

/**
 * Debug builds: StrictMode (TECH-09), the DBG commands that aren't UI intents (§5.7), the fakes (FakeLinkOpener,
 * FakeFareSource, FakeDestinationSource with AssetPhotoLoader, FakeItinerarySource, the fixed date) and the Phase 1 probes (the 2D probes, BlendProbe, hover, the WebView window). The search, globe
 * and recent-search commands go to the ViewModels, which treat them like UI intents (TECH-03). Phase 3's settings
 * commands and `clear_recents` call the repositories the Settings window uses, since that window is usually closed.
 * TapProbe and its markers are no longer installed; the code stays in `probes/`.
 */
class DebugHooksImpl(private val app: Application) : DebugHooks {
    private val settings = DebugSettings(app)
    private val probes = ProbeState()
    private val blendProbe = BlendProbe(app.getString(R.string.probe_blend_label))
    private val fadeProbe by lazy { FadeProbe(app, container.mainScope) }
    private val chupiProbe by lazy { ChupiProbe(app, container, container.mainScope) }

    /** D55 step 0: how PICO OS reports the connection (DBG `probe_network`). */
    private val networkProbe by lazy { NetworkProbe(app) }
    private val fakeLinks = FakeLinkOpener()
    private val fakeFares = FakeFareSource()
    private val fakeDestination = FakeDestinationSource()
    private val fakePlanner = FakeItinerarySource()
    private val fakeChat = FakeChupiChat()

    /** D53: the gate without the network; the fake chat counts a question on it as it takes one, as the gate will. */
    /** D53: the gate without the network; as a QuestionCounter it counts each question ChupiChat takes, as the gate will. */
    private val fakeGate by lazy { FakeChupiGate(container.clock) }
    private lateinit var realPhotos: PhotoLoader
    private lateinit var assetPhotos: PhotoLoader
    private lateinit var container: AppContainer
    private lateinit var realLinks: LinkOpener
    private var globe: GlobeHandle? = null
    private var hoverOn = false

    /** DBG `settings_spot left|right|above|below|default` (not persisted); read when SettingsWindow next opens. */
    override var settingsSpot = WindowSpot.LEFT
        private set

    /** DBG `fares_spot left|right|above|below|default` (D28, not persisted); read when the fares window next opens. */
    override var faresSpot = WindowSpot.RIGHT
        private set

    /** DBG `trips_spot left|right|above|below|default` (D30, not persisted); read when the Trips window next opens. */
    override var tripsSpot = WindowSpot.RIGHT
        private set

    /** DBG `shelf_spot left|right|above|below|default` (D43, not persisted); read when the shelf next opens. */
    override var shelfSpot = WindowSpot.RIGHT
        private set

    /** DBG `preview_spot left|right|above|below|default` (D43, not persisted); read when a preview next opens. */
    override var previewSpot = WindowSpot.RIGHT

    /** DBG `picks_spot left|right|above|below|default` (D56, not persisted); read when Chupi's picks next open. */
    override var picksSpot = WindowSpot.RIGHT
        private set

    /** DBG `perch_spot left|right|above|below|default` (D50, not persisted); read when Chupi's perch next opens. */
    override var perchSpot = WindowSpot.LEFT
        private set

    override fun install(container: AppContainer) {
        this.container = container
        realLinks = container.linkOpener
        realPhotos = container.photos
        assetPhotos = AssetPhotoLoader(app.assets, container.clock, realPhotos)
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectDiskReads().detectDiskWrites().penaltyLog().build())
        StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectLeakedClosableObjects().penaltyLog().build())
        GhLog.evt("debug_probe_results", "count" to settings.probeResults().size)
        if (settings.fakeLinks) container.linkOpener = fakeLinks
        container.clock.fixedToday = settings.today
        GhLog.evt("debug_settings", "link_opener" to if (settings.fakeLinks) FAKE else REAL, "today" to container.clock.fixedToday)
        container.mainScope.launch { container.debugCommands.collect(::handle) }
    }

    override fun declareContainers(scope: SpatialAppScope) =
        with(scope) {
            WindowContainer(
                id = ContainerIds.WEBPROBE,
                form = Form.Planar,
                defaultSize = WindowContainerSize(width = WEBPROBE_WIDTH, height = WEBPROBE_HEIGHT),
                resizeType = ContainerResizeType.ContentSize,
            ) {
                AppRoot(container) {
                    WebProbeWindow(
                        modifier =
                            Modifier.windowConstraints(
                                minWidth = WEBPROBE_WIDTH,
                                maxWidth = WEBPROBE_WIDTH,
                                minHeight = WEBPROBE_HEIGHT,
                                maxHeight = WEBPROBE_HEIGHT,
                            )
                    )
                }
            }
            // D47 C0: the Chupi probes' room Stage (DBG `probe_chupi open`).
            Stage(id = ChupiProbe.STAGE_ID) { AppRoot(container) { ChupiProbeStage(chupiProbe) } }
        }

    override fun onGlobeAssembled(globe: GlobeHandle) {
        this.globe = globe
        if (hoverOn) setHover(true)
    }

    override fun onGlobeDisposed() {
        blendProbe.remove()
        fadeProbe.remove()
        globe = null
    }

    @Composable
    override fun SearchProbes() = SearchProbeHosts(probes)

    @Composable
    override fun FromFieldProbe() = FromFieldPopup(probes)

    private fun handle(command: DebugCommand) {
        val c = container
        val arg = command.arg?.trim()
        when (command.cmd) {
            "close_globe" -> c.containers.closeGlobe(reason = "debug")
            "open_settings" -> c.containers.openSettings()
            "close_settings" -> c.containers.closeSettings()
            "trips_close" -> c.containers.closeTrips(reason = "debug")
            "trips_seed" -> seedTrips()
            "trips_clear" -> {
                c.savedTrips.replaceAll(emptyList())
                GhLog.evt("saved_trips_cleared")
            }
            "fake_fare_shift" ->
                arg?.toIntOrNull()?.let {
                    fakeFares.shift = it
                    GhLog.evt("debug_fares", "action" to "shift", "value" to it)
                } ?: ignored(command)
            "focus" ->
                parseLatLon(arg)?.let { c.globeSession.dispatch(GlobeAction.SetFocus(it, FocusReason.DEBUG)) } ?: ignored(command)
            "level" ->
                arg?.toIntOrNull()?.takeIf { it in 0..LevelSpecs.MAX_LEVEL }?.let {
                    c.globeSession.dispatch(GlobeAction.SetLevel(it, LevelReason.DEBUG, c.clock.uptimeMs()))
                } ?: ignored(command)
            "frame_probe" -> c.globeSession.setFrameProbe(arg == ON)
            "today" -> setToday(arg) ?: ignored(command)
            "link_opener" -> setLinkOpener(arg) ?: ignored(command)
            "fares" -> setFares(arg) ?: ignored(command)
            "destination" -> setDestination(arg) ?: ignored(command)
            "plan" -> setPlanner(arg) ?: ignored(command)
            "plan_capture" ->
                onOff(arg)?.let { on ->
                    container.planCapture = if (on) FilePlanCapture(java.io.File(app.cacheDir, PLAN_CAPTURE_DIR), container.clock) else null
                    GhLog.evt("debug_plan", "action" to "capture", "value" to arg)
                } ?: ignored(command)
            "plan_fail" ->
                PlanFailure.of(arg.orEmpty())?.let {
                    fakePlanner.failNext = it
                    GhLog.evt("debug_plan", "action" to "fail", "reason" to it.code)
                } ?: ignored(command)
            "provider" -> PROVIDERS[arg]?.let(c.settings::setProvider) ?: ignored(command)
            "reduce_motion" -> onOff(arg)?.let(c.settings::setReduceMotion) ?: ignored(command)
            "auto_rotate" -> onOff(arg)?.let(c.settings::setAutoRotate) ?: ignored(command)
            "landmarks" -> onOff(arg)?.let(c.settings::setLandmarks) ?: ignored(command)
            "chupi" -> onOff(arg)?.let(c.settings::setChupi) ?: ignored(command)
            "chupi_sounds" -> onOff(arg)?.let(c.settings::setChupiSounds) ?: ignored(command)
            // D60: like Settings' switch, `live on` needs both API keys (add made-up ones with the provider's `api_key`).
            "live" ->
                when (val on = onOff(arg)) {
                    null -> ignored(command)
                    true ->
                        if (c.apiKeys.state.value.liveReady) {
                            c.settings.setLiveServices(true)
                        } else {
                            GhLog.evt("debug_cmd_refused", "cmd" to command.cmd, "arg" to arg, "reason" to "no_keys")
                        }
                    false -> c.settings.setLiveServices(on)
                }
            // D59: Settings → Language without its dialog; World Hop restarts in the choice.
            "language" ->
                when (val choice = LanguageChoice.fromCode(arg.orEmpty())) {
                    null -> ignored(command)
                    LanguageChoice.ZH_HANS ->
                        if (L10nConfig.ZH_ENABLED) {
                            c.restart.choose(choice, "debug")
                        } else {
                            GhLog.evt("debug_cmd_refused", "cmd" to command.cmd, "arg" to arg.orEmpty(), "reason" to "zh_off")
                        }
                    else -> c.restart.choose(choice, "debug")
                }
            // D56: the AI chat is switched off; a debug build can't turn its source or its gate back on.
            "chupi_chat_source", "chupi_gate" ->
                if (!ChupiChatConfig.CHAT_ON) {
                    GhLog.evt("debug_cmd_refused", "cmd" to command.cmd, "arg" to arg, "reason" to "chat_off")
                } else if (command.cmd == "chupi_chat_source") {
                    setChatSource(arg) ?: ignored(command)
                } else {
                    setGate(arg) ?: ignored(command)
                }
            "chupi_chat_fail" ->
                PlanFailure.of(arg.orEmpty())?.let {
                    fakeChat.failNext = it
                    GhLog.evt("debug_chupi_chat", "action" to "fail", "reason" to it.code)
                } ?: ignored(command)
            "chupi_gate_used" ->
                arg?.trim()?.split(' ')?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }?.let { parts ->
                    val n = parts[0].toIntOrNull() ?: return@let null
                    val waitMin = parts.getOrNull(1)?.let { it.toLongOrNull() ?: return@let null }
                    fakeGate.setUsed(n, waitMin)
                    GhLog.evt("debug_chupi_gate", "action" to "used", "value" to n, "wait_min" to (waitMin ?: -1L))
                    c.chupiChat.checkQuota(ChupiChat.REASON_DEBUG)
                } ?: ignored(command)
            "chupi_gate_open" ->
                onOff(arg)?.let { on ->
                    fakeGate.open = on
                    GhLog.evt("debug_chupi_gate", "action" to "open", "value" to on)
                    c.chupiChat.checkQuota(ChupiChat.REASON_DEBUG)
                } ?: ignored(command)
            "chupi_gate_paused" ->
                onOff(arg)?.let { on ->
                    fakeGate.paused = on
                    GhLog.evt("debug_chupi_gate", "action" to "paused", "value" to on)
                    c.chupiChat.checkQuota(ChupiChat.REASON_DEBUG)
                } ?: ignored(command)
            "chupi_gate_fail" -> {
                val trouble = QuotaTrouble.entries.firstOrNull { it.code == arg }
                if (trouble == null && arg != NONE) {
                    ignored(command)
                } else {
                    fakeGate.fail = trouble
                    GhLog.evt("debug_chupi_gate", "action" to "fail", "value" to arg)
                    c.chupiChat.checkQuota(ChupiChat.REASON_DEBUG)
                }
            }
            "chupi_quota_check" -> c.chupiChat.checkQuota(ChupiChat.REASON_DEBUG)
            in CompanionSession.COMMANDS -> Unit
            in FinderSession.COMMANDS -> Unit
            "label_scale" -> LabelScale.parse(arg)?.let(c.settings::setLabelScale) ?: ignored(command)
            "units" -> UNITS[arg]?.let(c.settings::setUnits) ?: ignored(command)
            "clear_recents" -> c.recents.clear()
            "kill_now" -> Process.killProcess(Process.myPid())
            "settings_spot" -> spot(arg)?.let { settingsSpot = it } ?: ignored(command)
            "fares_spot" -> spot(arg)?.let { faresSpot = it } ?: ignored(command)
            "trips_spot" -> spot(arg)?.let { tripsSpot = it } ?: ignored(command)
            "shelf_spot" -> spot(arg)?.let { shelfSpot = it } ?: ignored(command)
            "preview_spot" -> spot(arg)?.let { previewSpot = it } ?: ignored(command)
            "picks_spot" -> spot(arg)?.let { picksSpot = it } ?: ignored(command)
            "perch_spot" -> spot(arg)?.let { perchSpot = it } ?: ignored(command)
            in VIEW_MODEL_COMMANDS -> Unit
            "probe_browser" -> runBrowserProbe(c.containers.context(), realLinks)
            "probe_webview" -> c.containers.openWebProbe()
            "probe_dates" -> probes.dates.value = true
            "probe_popup" -> probes.popup.value = true
            "probe_blend" -> blendProbe.toggle(globe)
            "probe_fade" -> fadeProbe.command(arg, globe, c.fade, (c.airports.state.value as? AirportsState.Ready)?.index)
            "probe_hover" -> setHover(arg == ON)
            "probe_chupi" -> chupiProbe.command(arg, globe)
            "probe_network" -> networkProbe.command(arg, c.containers.context()) ?: ignored(command)
            "probe_opacity" -> probeOpacity(arg) ?: ignored(command)
            "volume" ->
                arg?.toFloatOrNull()?.takeIf { it > 0f }?.let { meters ->
                    c.globeVolumeM.value = meters
                    GhLog.evt("debug_volume", "m" to meters)
                } ?: ignored(command)
            "probe_result" -> recordProbeResult(arg) ?: ignored(command)
            "dump_state" -> dumpState()
            // D60: a key comes only through DebugCommandProvider, from the shell, and never reaches this flow or a log.
            DebugCommandProvider.CMD_API_KEY -> GhLog.evt("debug_cmd_refused", "cmd" to command.cmd, "reason" to "provider_only")
            "api_key_clear" -> ApiKind.fromCode(arg.orEmpty())?.let { kind -> c.mainScope.launch { c.apiKeys.remove(kind) } } ?: ignored(command)
            "api_key_check" -> ApiKind.fromCode(arg.orEmpty())?.let { kind -> c.mainScope.launch { c.apiKeys.check(kind) } } ?: ignored(command)
            "key_check" -> setKeyCheck(arg) ?: ignored(command)
            else -> ignored(command)
        }
    }

    /**
     * Phase 4's fade probe on L0Group: `probe_opacity <0..1>` changes an OpacityControllerComponent's `opacity` in
     * place (adding one at 1.0 first), `probe_opacity "new <0..1>"` removes it and sets a fresh one (the samples'
     * way), and `probe_opacity off` removes it. A see-through globe after an in-place change means crossfades can
     * animate without allocating (FR-12).
     */
    private fun probeOpacity(arg: String?): Unit? {
        val group = globe?.l0Group ?: return null
        val parts = arg?.split(' ')?.filter { it.isNotBlank() } ?: return null
        if (parts == listOf(OFF)) {
            group.components.remove(OpacityControllerComponent::class.java)
            GhLog.evt("probe_opacity", "mode" to "off")
            return Unit
        }
        val fresh = parts.size == 2 && parts[0] == "new"
        val value = parts.last().toFloatOrNull()?.coerceIn(0f, 1f) ?: return null
        val mode =
            if (fresh) {
                group.components.remove(OpacityControllerComponent::class.java)
                group.components.set(OpacityControllerComponent(value))
                "new"
            } else {
                val existing = group.components[OpacityControllerComponent::class.java]
                val component = existing ?: OpacityControllerComponent(1f).also { group.components.set(it) }
                component.opacity = value
                if (existing == null) "added_then_in_place" else "in_place"
            }
        GhLog.evt("probe_opacity", "mode" to mode, "opacity" to value)
        return Unit
    }

    private fun setHover(on: Boolean) {
        hoverOn = on
        val group = globe?.l0Group ?: return
        if (on) {
            group.components.set(HoverEffectComponent())
        } else {
            group.components.remove(HoverEffectComponent::class.java)
        }
        GhLog.evt("probe_hover", "on" to on)
    }

    /** `probe_result "key=value"`: a human probe answer, kept in `globehop_debug`. */
    private fun recordProbeResult(arg: String?): Unit? {
        val parts = arg?.split('=', limit = 2)?.takeIf { it.size == 2 && it[0].isNotBlank() } ?: return null
        settings.putProbeResult(parts[0].trim(), parts[1].trim())
        GhLog.evt("probe_result", "key" to parts[0].trim(), "value" to parts[1].trim())
        return Unit
    }

    /** `today "YYYY-MM-DD"` fixes the debug clock's date; `today off` returns to the device's (persisted). */
    private fun setToday(arg: String?): Unit? {
        val date =
            when (arg) {
                null, "" -> return null
                OFF -> null
                else ->
                    try {
                        LocalDate.parse(arg)
                    } catch (e: DateTimeParseException) {
                        return null
                    }
            }
        container.clock.fixedToday = date
        settings.today = date
        return Unit
    }

    /** `link_opener fake|real` swaps the browser hand-off for FakeLinkOpener and back (persisted). */
    private fun setLinkOpener(arg: String?): Unit? {
        val fake =
            when (arg) {
                FAKE -> true
                REAL -> false
                else -> return null
            }
        container.linkOpener = if (fake) fakeLinks else realLinks
        settings.fakeLinks = fake
        return Unit
    }

    private fun spot(arg: String?): WindowSpot? = WindowSpot.entries.firstOrNull { it.name.equals(arg, ignoreCase = true) }

    /** DBG `trips_seed`: TripSeeds' three trips join the saved ones (each once), newest first. */
    private fun seedTrips() {
        val saved = container.savedTrips.items.value
        val seeds = TripSeeds.seeds(ZoneId.systemDefault()).filter { seed -> saved.none { it.id == seed.id } }
        container.savedTrips.replaceAll((saved + seeds).sortedByDescending { it.savedAtEpochMs })
    }

    private fun onOff(arg: String?): Boolean? =
        when (arg) {
            ON -> true
            OFF -> false
            else -> null
        }

    /** `state …` (§5.7): the trip, the status reason, the globe, the settings and recents, and the probe switches. */
    private fun dumpState() {
        val c = container
        val trip = c.tripRepository.state.value
        val view = c.globeSession.view.value
        val prefs = c.settings.state.value
        val trips = c.savedTrips.items.value
        val selectedPlan = c.tripsSession.selected(trips)?.let { c.itineraries.states.value[it.id] }
        GhLog.evt(
            "state",
            "from" to trip.from,
            "to" to trip.to,
            "active" to trip.active,
            "trip" to trip.tripType,
            "pax" to trip.passengers,
            "dep" to trip.departure,
            "ret" to trip.returnDate,
            "status" to SearchStatus.of(c.airports.state.value, c.searchCoordinator.check(), c.tripRepository.datesPassed.value).code,
            "level" to view.level,
            "lat" to LatLonValue(view.focus.lat),
            "lon" to LatLonValue(view.focus.lon),
            "anim" to view.animating,
            "transitioning" to view.transitioning,
            "spin" to view.spinning,
            "coast" to view.coasting,
            "route" to view.routeShown,
            "candidates" to (view.candidates?.airports?.size ?: 0),
            "toolbar_mode" to GlobeConfig.TOOLBAR_MODE,
            "suggest_mode" to SearchConfig.SUGGEST_MODE,
            "provider" to prefs.effectiveProvider(),
            "auto_rotate" to prefs.autoRotate,
            "reduce_motion" to prefs.reduceMotion,
            "label_scale" to prefs.labelScale.code,
            "units" to prefs.effectiveUnits(Locale.getDefault().country),
            "recents" to c.recents.items.value.size,
            "today" to c.clock.today(),
            "frame_probe" to c.globeSession.frameProbe.value,
            "hover" to hoverOn,
            "blend" to blendProbe.isOn,
            "probe_fade" to fadeProbe.isOn,
            "probe_network" to networkProbe.isOn,
            "fade" to (c.fade.material != null),
            "relief" to if (!c.relief.on) "off" else if (c.surface.available) "on" else "unlit",
            "imagery" to ((globe as? GlobeAssembler)?.sources?.first ?: "-"),
            "relief_source" to ((globe as? GlobeAssembler)?.sources?.second ?: "-"),
            "ocean" to oceanState(c),
            "ocean_preset" to c.ocean.preset,
            "fares" to fareCode(c.fares.state.value),
            "fare_lowest" to (c.fares.state.value as? FareState.Ready)?.result?.cheapest,
            "fares_window" to if (c.containers.faresOpen.value) "open" else "closed",
            "saved_trips" to trips.size,
            "trips_window" to if (c.containers.tripsOpen.value) "open" else "closed",
            "trip_selected" to (trips.indexOfFirst { it.id == c.tripsSession.selectedId.value }.takeIf { it >= 0 }?.plus(1) ?: "-"),
            "trip_new" to (c.tripsSession.newId.value ?: "-"),
            "trip_tab" to c.tripsSession.tab.value.code,
            "destination" to (c.destinations.source?.name ?: OFF),
            "landmarks" to prefs.landmarks,
            "room_stage" to if (c.containers.roomOpen.value) "open" else "closed",
            "room_wanted" to c.containers.roomWanted.value.joinToString(",") { it.code }.ifEmpty { "-" },
            "chupi" to prefs.chupi,
            "chupi_sounds" to prefs.chupiSounds,
            "live" to prefs.liveServices,
            "key_serpapi" to keyCode(c.apiKeys.state.value.slot(ApiKind.SERPAPI)),
            "key_anthropic" to keyCode(c.apiKeys.state.value.slot(ApiKind.ANTHROPIC)),
            "key_check_serpapi" to (c.apiKeys.state.value.slot(ApiKind.SERPAPI).check?.code ?: "-"),
            "key_check_anthropic" to (c.apiKeys.state.value.slot(ApiKind.ANTHROPIC).check?.code ?: "-"),
            "key_check_source" to if (c.keyCheckOverride != null) FAKE else REAL,
            "lang" to c.locale.ui.code,
            "region" to (c.locale.region ?: "-"),
            "app_locales" to c.restart.appLocales().joinToString(",").ifEmpty { "-" },
            "system_locales" to c.restart.systemLocales().joinToString(",").ifEmpty { "-" },
            "chupi_presence" to c.companion.presence.value.presence.code,
            "chupi_absence" to (c.companion.presence.value.absence?.code ?: "-"),
            "walkthrough" to c.tour.running.value,
            "chupi_dismissed" to c.companion.state.value.dismissed,
            "chupi_shown" to c.companion.state.value.shown,
            "chupi_at" to c.companion.state.value.at.name.lowercase(),
            "chupi_pose" to c.companion.state.value.pose.name.lowercase(),
            "chupi_loop" to c.companion.state.value.loop.id,
            "chupi_guiding" to c.companion.state.value.guiding,
            "chupi_in_perch" to c.companion.inPerch,
            "chupi_chat" to if (!c.chupiChat.ui.value.open) "closed" else if (c.chupiChat.ui.value.guide) "guide" else "open",
            "chupi_chat_source" to (c.chupiChat.source?.name ?: OFF),
            "chupi_turns" to c.chupiChat.turns,
            "chupi_answering" to c.chupiChat.ui.value.waiting,
            "chupi_gate" to (c.chupiChat.gate?.name ?: ChupiChat.NO_GATE),
            "chupi_quota" to c.chupiChat.ui.value.quota.line.code,
            "chupi_quota_left" to (c.chupiChat.ui.value.quota.left ?: -1),
            "chupi_can_ask" to c.chupiChat.ui.value.canAsk,
            "perch_window" to if (c.containers.perchOpen.value) "open" else "closed",
            "landmarks_shown" to (c.landmarkDirector.shown.value?.iata ?: "-"),
            "shelf" to if (c.containers.shelfOpen.value) "open" else "closed",
            "shelf_region" to (c.shelf.region.value?.code ?: "all"),
            "shelf_query" to c.shelf.query.value.length,
            // The grid's first visible card, 1-based like DBG shelf_scroll: Back restores it.
            "shelf_scroll" to c.shelf.scrollIndex + 1,
            "preview" to if (c.containers.previewOpen.value) "open" else "closed",
            "preview_landmark" to (c.shelf.preview.value?.landmarkId ?: "-"),
            "preview_airport" to (c.shelf.preview.value?.airport ?: "-"),
            "ring" to
                (
                    GlobeRing.of(c.shelf.preview.value, c.landmarks.shelf.value, trip.from, trip.to)?.iata
                        ?: c.finder.ring.value?.iata?.takeIf { it != trip.from && it != trip.to }
                        ?: "-"
                ),
            "finder" to c.finder.state.value.stage.code,
            "finder_step" to c.finder.state.value.step,
            "finder_typing_from" to c.finder.state.value.typingFrom,
            "finder_picks" to (c.finder.state.value.shown.joinToString(",") { it.place.id }.ifEmpty { "-" }),
            "finder_guide" to (c.finderGuide.guide.value?.places?.size ?: 0),
            "picks_window" to if (c.containers.picksOpen.value) "open" else "closed",
            "plan" to (c.itineraries.source?.name ?: OFF),
            "plan_state" to planCode(selectedPlan),
            "plan_days" to (selectedPlan?.let { (it as? PlanState.Ready)?.itinerary?.days?.size } ?: "-"),
            "plan_stops" to ((selectedPlan as? PlanState.Ready)?.itinerary?.stopCount ?: "-"),
            "plan_edited" to ((selectedPlan as? PlanState.Ready)?.itinerary?.let { it.editedAtEpochMs != null } ?: "-"),
            "tour_record" to (c.tour.state.value.record?.code ?: "-"),
            "tour_card" to (c.tour.card.value?.code ?: "-"),
        )
    }

    private fun planCode(state: PlanState?): String =
        when (state) {
            null -> "-"
            PlanState.Loading -> "loading"
            PlanState.Empty -> "empty"
            is PlanState.Planning -> "planning"
            is PlanState.Ready -> if (state.failure != null) "ready_failed_" + state.failure.code else "ready"
            is PlanState.Failed -> "failed_" + state.failure.code
        }

    /**
     * DBG `chupi_chat_source fake|fake slow|real|off` (D50 C4): FakeChupiChat, quick or slow to its first word, the
     * answers through World Hop's gate again (when the build has its URL, D54), or none. Not persisted; each choice
     * starts a new conversation. Any source answers only while the gate's count leaves a question free (D53).
     */
    private fun setChatSource(arg: String?): Unit? {
        val c = container
        val source: ChatSource? =
            when (arg) {
                FAKE -> fakeChat.also { it.slow = false }
                FAKE_SLOW -> fakeChat.also { it.slow = true }
                REAL -> c.companionChat()
                OFF -> null
                else -> return null
            }
        c.chupiChat.use(source)
        GhLog.evt("debug_chupi_chat", "action" to arg, "source" to (source?.name ?: OFF))
        return Unit
    }

    /**
     * DBG `chupi_gate fake|real|off` (D53): FakeChupiGate (no network; it takes questions, unlike this stage's gate),
     * the build's gate again (none without CHUPI_GATE_URL), or none. Not persisted; the count is asked for again.
     */
    private fun setGate(arg: String?): Unit? {
        val c = container
        val gate: ChupiGate? =
            when (arg) {
                FAKE -> fakeGate
                REAL -> c.chupiGate()
                OFF -> null
                else -> return null
            }
        c.chupiChat.useGate(gate)
        GhLog.evt("debug_chupi_gate", "action" to arg, "gate" to (gate?.name ?: ChupiChat.NO_GATE))
        return Unit
    }

    /**
     * DBG `plan fake|fake slow|real|off` (D38): FakeItinerarySource, quick or after SLOW_MS, the planner over the
     * network again (with the user's Anthropic key, D60), or none. Not persisted; each choice forgets the plans in memory.
     */
    private fun setPlanner(arg: String?): Unit? {
        val c = container
        val planner: ItinerarySource? =
            when (arg) {
                FAKE -> fakePlanner.also { it.slow = false }
                FAKE_SLOW -> fakePlanner.also { it.slow = true }
                REAL -> c.networkPlanner()
                OFF -> null
                else -> return null
            }
        c.itineraries.use(planner)
        GhLog.evt("debug_plan", "action" to arg, "source" to (planner?.name ?: OFF))
        return Unit
    }

    /**
     * DBG `fares fake|real|off|refresh` (D27, D28): the made-up fares, SerpApi again with the user's key (none without
     * one, D60), none (Search opens the browser), or the last search again past the cache.
     */
    private fun setFares(arg: String?): Unit? {
        when (arg) {
            FAKE -> container.fares.use(fakeFares)
            REAL -> container.fares.use(container.serpFareSource())
            OFF -> container.fares.use(null)
            REFRESH -> container.fares.refresh()
            else -> return null
        }
        GhLog.evt("debug_fares", "action" to arg)
        return Unit
    }

    /**
     * DBG `destination fake|real|off|refresh` (D31, DATA-22): FakeDestinationSource with the bundled photos, Wikivoyage
     * and SerpApi again, no details, or the stored details dropped so they load again. Not persisted.
     */
    private fun setDestination(arg: String?): Unit? {
        val c = container
        when (arg) {
            FAKE -> {
                c.destinations.use(fakeDestination)
                c.photos = assetPhotos
            }
            REAL -> {
                c.destinations.use(c.destinationSource())
                c.photos = realPhotos
            }
            OFF -> {
                c.destinations.use(null)
                c.photos = realPhotos
            }
            REFRESH -> c.destinations.clear()
            else -> return null
        }
        GhLog.evt("debug_destination", "action" to arg)
        return Unit
    }

    /** `dump_state`'s `ocean` (D47): unlit without GlobeSurface, off, a probe, still with Reduce motion, or on. */
    private fun oceanState(c: AppContainer): String =
        when {
            !c.relief.on || !c.surface.available -> "unlit"
            !c.ocean.on -> "off"
            c.ocean.probe != null -> "probe" + c.ocean.probe
            c.globeSession.view.value.reduceMotion -> "still"
            else -> "on"
        }

    private fun fareCode(state: FareState): String =
        when (state) {
            FareState.Off -> "off"
            FareState.Idle -> "idle"
            is FareState.Loading -> "loading"
            is FareState.Ready -> "ready"
            is FareState.Failed -> "failed_" + state.failure.code
        }

    private fun ignored(command: DebugCommand) = GhLog.evt("debug_cmd_ignored", "cmd" to command.cmd, "arg" to command.arg)

    /** DBG `key_check fake|real` (D60): FakeKeyChecker answers the keys' checks without a request, or the services again. */
    private fun setKeyCheck(arg: String?): Unit? {
        container.keyCheckOverride =
            when (arg) {
                FAKE -> FakeKeyChecker()
                REAL -> null
                else -> return null
            }
        GhLog.evt("debug_key_check", "source" to arg)
        return Unit
    }

    /** `dump_state`'s key fields (D60): set, none or unreadable, never a character of the key. */
    private fun keyCode(slot: KeySlot): String =
        when {
            slot.set -> "set"
            slot.unreadable -> "unreadable"
            else -> "none"
        }

    private fun parseLatLon(arg: String?): LatLon? {
        val parts = arg?.split(' ', ',')?.filter { it.isNotBlank() } ?: return null
        val lat = parts.getOrNull(0)?.toDoubleOrNull() ?: return null
        val lon = parts.getOrNull(1)?.toDoubleOrNull() ?: return null
        return LatLon(lat, lon)
    }

    private companion object {
        const val ON = "on"
        const val OFF = "off"
        const val FAKE = "fake"
        const val REAL = "real"
        const val REFRESH = "refresh"
        const val FAKE_SLOW = "fake slow"

        /** DBG `plan_capture on`: `cacheDir/plan_capture/` (FilePlanCapture). */
        const val PLAN_CAPTURE_DIR = "plan_capture"

        /** DBG `chupi_gate_fail none`: checks answer again. */
        const val NONE = "none"

        /**
         * §5.7's rows that SearchViewModel, GlobeViewModel, SettingsViewModel and FaresViewModel handle as UI intents,
         * plus the debug additions `field_focus`, `settings_scroll`, `settings_clear`, `fare_open` and `fares_close`,
         * and the saved trips' (D30, D31, D36, D38): FaresViewModel's `save_fare`, SearchViewModel's `trips`, and
         * TripsViewModel's `trip_*`, `places_filter`, `place_open` and `plan_*` but `plan_fail` (D39's edits included);
         * and the first-flight tour's (D44): TourSession's `tour` and `tour_record`, SettingsViewModel's
         * `settings_replay_tour`; and the relief's (D45): GlobeViewModel's `relief`, `relief_shade`, `relief_rise`,
         * `relief_light` and `terrain_at`.
         */
        val VIEW_MODEL_COMMANDS =
            setOf(
                "field", "field_focus", "type", "suggest", "clear", "swap", "trip", "pax", "dates", "dates_panel", "search", "recent", "recents",
                "tap", "pick_list", "cancel_list", "drag", "fling", "dots_fade_ms", "reset_view", "zoom", "zoom_here", "scale", "fade", "fade_band", "settings_scroll", "key_sheet", "key_draft", "key_save", "key_remove", "key_reveal",
                "settings_clear", "fare_open", "fares_close", "save_fare", "trips", "trip_select", "trip_note", "trip_refresh",
                "trip_delete", "trip_undo", "plan_saved_undo", "trip_book", "trip_tab", "places_filter", "place_open",
                "landmarks_show", "shelf", "shelf_region", "shelf_search", "shelf_scroll", "shelf_card", "preview_landmark",
                "preview_airport", "preview_turn", "preview_destination", "preview_back", "plan_run", "plan_cancel", "plan_days", "plan_page", "plan_open", "plan_clear",
                "plan_move", "plan_remove", "plan_add", "plan_undo", "plan_drag", "plan_drag_over", "plan_drag_drop",
                "plan_drag_end", "plan_add_open", "plan_add_close", "plan_again", "plan_edit_state",
                "tour", "tour_record", "settings_replay_tour", "relief", "relief_shade", "relief_rise", "relief_light", "terrain_at",
                "ocean", "ocean_preset", "ocean_param", "ocean_probe", "ocean_glint", "basemap", "relief_data_srgb", "ocean_ramp_probe", "polar_bias",
            )

        /** DBG `provider google|kayak|skyscanner` and `units km|mi` (§5.7, Phase 3). */
        val PROVIDERS =
            mapOf("google" to FlightProvider.GOOGLE_FLIGHTS, "kayak" to FlightProvider.KAYAK, "skyscanner" to FlightProvider.SKYSCANNER)
        val UNITS = mapOf("km" to DistanceUnit.KM, "mi" to DistanceUnit.MI)
    }
}
