package com.uaybalam.globehop.platform

import android.app.Application
import android.content.Context
import com.pico.spatial.ui.platform.containers.OpenStageResult
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeStage
import com.pico.spatial.ui.platform.containers.closeWindowContainer
import com.pico.spatial.ui.platform.containers.openStage
import com.pico.spatial.ui.platform.containers.openWindowContainer
import com.uaybalam.globehop.domain.GlobeSession
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Opens and closes SettingsWindow, the fares window (D28), the Trips window (D30), the landmark shelf and its preview
 * (D43) and the debug WebView window through the Context container API, so UI intents and DBG commands share one path,
 * and emits their EVTs (SP-03, SP-09, SP-20). Each is opened with its id as the tag, which keeps a single instance. The
 * fares, Trips, shelf and preview windows share their place right of the globe, kept by [RightSpots]: opening one
 * closes the others. The globe is the launch window since D41: the system opens it, and closing it closes the others.
 * The landmarks Stage (D37) opens in the Mixed style, which puts the app in Full Space while it lasts. Main thread.
 */
class ContainerController(
    private val app: Application,
    private val activities: ActivityTracker,
    private val session: GlobeSession,
    private val clock: Clock,
) {
    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen: StateFlow<Boolean> = _settingsOpen.asStateFlow()

    private val spots = RightSpots()
    private val shown = RightSpot.entries.associateWith { MutableStateFlow(false) }

    val faresOpen: StateFlow<Boolean> = shown.getValue(RightSpot.FARES).asStateFlow()
    val tripsOpen: StateFlow<Boolean> = shown.getValue(RightSpot.TRIPS).asStateFlow()

    /** The landmark shelf's window shows (D43). */
    val shelfOpen: StateFlow<Boolean> = shown.getValue(RightSpot.SHELF).asStateFlow()

    /** A landmark's preview volume shows (D43). */
    val previewOpen: StateFlow<Boolean> = shown.getValue(RightSpot.PREVIEW).asStateFlow()

    private val _landmarksWanted = MutableStateFlow(false)

    /** The shelf or the preview is asked for or showing (D43): the column's Landmarks button is pressed, even mid-swap. */
    val landmarksWanted: StateFlow<Boolean> = _landmarksWanted.asStateFlow()

    private val _landmarksOpen = MutableStateFlow(false)
    val landmarksOpen: StateFlow<Boolean> = _landmarksOpen.asStateFlow()
    private var landmarksCloseReason: String? = null

    private var globeCloseReason: String? = null
    private var globeCreatedAtMs: Long? = null

    /** Closes the globe, the launch window (D41), which has no tag. The app's other windows close with it. */
    fun closeGlobe(reason: String) {
        if (!session.open.value) return
        globeCloseReason = reason
        context().closeWindowContainer(ContainerIds.GLOBE)
    }

    /** The globe's container was created (its first composition): the base for `globe_opened` and `globe_ready`. */
    fun onGlobeCreated() {
        globeCreatedAtMs = clock.elapsedRealtimeMs()
    }

    /** Milliseconds since the globe's container was created, for `globe_opened` and `globe_ready` (PERF-02). */
    fun msSinceGlobeCreated(): Long? = globeCreatedAtMs?.let { clock.elapsedRealtimeMs() - it }

    fun onGlobeShown() = session.setOpen(true)

    /**
     * GlobeVolume's content left composition: closed by us (debug), by the user, or by the system. The globe is the
     * launch window (D41), so the windows around it close too; the landmarks Stage follows the Trips window.
     */
    fun onGlobeGone() {
        val reason = globeCloseReason ?: REASON_USER
        globeCloseReason = null
        session.setOpen(false)
        GhLog.evt("globe_closed", "reason" to reason)
        run(spots.closeAll(REASON_GLOBE))
        if (_settingsOpen.value) closeSettings()
    }

    fun toggleSettings(context: Context? = null) = if (_settingsOpen.value) closeSettings() else openSettings(context)

    fun openSettings(context: Context? = null) =
        (context ?: context()).openWindowContainer(ContainerIds.SETTINGS, ContainerIds.SETTINGS)

    fun closeSettings() = context().closeWindowContainer(ContainerIds.SETTINGS, ContainerIds.SETTINGS)

    fun onSettingsShown() {
        _settingsOpen.value = true
        GhLog.evt("settings_opened")
    }

    fun onSettingsGone() {
        _settingsOpen.value = false
        GhLog.evt("settings_closed")
    }

    /**
     * The fares window (D28), right of the globe, in the others' place (`trips_window … reason=search`); Search flights
     * opens it again while it shows, which keeps it.
     */
    fun openFares(reason: String, context: Context? = null) = run(spots.open(RightSpot.FARES, reason), context)

    /** Closes the fares window with [reason]; a close already on its way keeps its own reason. */
    fun closeFares(reason: String) = run(spots.close(RightSpot.FARES, reason))

    fun onFaresShown() = onShown(RightSpot.FARES)

    /** The fares window's content left composition: closed by us (trip change, debug), by the user or the system. */
    fun onFaresGone() = onGone(RightSpot.FARES)

    /** The Trips window (D30), in the others' place, which close (`fares_window … reason=trips`). */
    fun openTrips(reason: String, context: Context? = null) = run(spots.open(RightSpot.TRIPS, reason), context)

    /** Closes the Trips window with [reason]; a close already on its way keeps its own reason. */
    fun closeTrips(reason: String) = run(spots.close(RightSpot.TRIPS, reason))

    /** The controls column's Trips button (UI-30, D41): it opens the Trips window, or closes it while it shows. */
    fun toggleTrips(context: Context? = null) {
        if (spots.isWanted(RightSpot.TRIPS)) closeTrips(REASON_BUTTON) else openTrips(REASON_BUTTON, context)
    }

    fun onTripsShown() = onShown(RightSpot.TRIPS)

    /** The Trips window's content left composition: closed by us (search, debug), by the user or by the system. */
    fun onTripsGone() = onGone(RightSpot.TRIPS)

    /** The landmark shelf (D43), in the others' place (`… reason=shelf`). */
    fun openShelf(reason: String, context: Context? = null) = run(spots.open(RightSpot.SHELF, reason), context)

    fun closeShelf(reason: String) = run(spots.close(RightSpot.SHELF, reason))

    /**
     * The start screen (board 21): the shelf opens beside the globe, unless something holds the right side already. The
     * first-flight tour's Skip opens it the same way ([reason] tour, D44).
     */
    fun openShelfAtLaunch(reason: String = REASON_LAUNCH) {
        if (!spots.anyWanted()) openShelf(reason)
    }

    /** Closes every window right of the globe with [reason] (the first-flight tour's replay, D44). */
    fun closeRight(reason: String) = run(spots.closeAll(reason))

    /** The column's Landmarks button (D43): the shelf opens, or the shelf or the preview closes while either shows. */
    fun toggleShelf(context: Context? = null) {
        if (spots.isWanted(RightSpot.SHELF) || spots.isWanted(RightSpot.PREVIEW)) {
            closeShelf(REASON_BUTTON)
            closePreview(REASON_BUTTON)
        } else {
            openShelf(REASON_BUTTON, context)
        }
    }

    fun onShelfShown() = onShown(RightSpot.SHELF)

    fun onShelfGone() = onGone(RightSpot.SHELF)

    /** A landmark's preview (D43), in the shelf's place (`shelf_window … reason=preview`). */
    fun openPreview(reason: String, context: Context? = null) = run(spots.open(RightSpot.PREVIEW, reason), context)

    fun closePreview(reason: String) = run(spots.close(RightSpot.PREVIEW, reason))

    /** The preview is asked for or showing, not on its way out (D43). */
    fun previewWanted(): Boolean = spots.isWanted(RightSpot.PREVIEW)

    fun onPreviewShown() = onShown(RightSpot.PREVIEW)

    fun onPreviewGone() = onGone(RightSpot.PREVIEW)

    private fun onShown(spot: RightSpot) {
        val (event, next) = spots.shown(spot)
        shown.getValue(spot).value = true
        GhLog.evt(spot.evt, "state" to "open", "reason" to event.reason)
        run(next)
    }

    private fun onGone(spot: RightSpot) {
        val (event, next) = spots.gone(spot)
        shown.getValue(spot).value = false
        GhLog.evt(spot.evt, "state" to "closed", "reason" to event.reason)
        run(next)
    }

    private fun run(commands: List<SpotCommand>, context: Context? = null) = commands.forEach { run(it, context) }

    private fun run(command: SpotCommand?, context: Context? = null) {
        when (command) {
            is SpotCommand.Open -> (context ?: context()).openWindowContainer(command.spot.id, command.spot.id)
            is SpotCommand.Close -> context().closeWindowContainer(command.spot.id, command.spot.id)
            null -> Unit
        }
        _landmarksWanted.value = spots.isWanted(RightSpot.SHELF) || spots.isWanted(RightSpot.PREVIEW)
    }

    /**
     * Opens the landmarks Stage (D37) in the Mixed style: passthrough stays on, the props are lit by the room, and the
     * app is in Full Space until it closes. Logs `landmarks_stage state=open result=allowed|not_allowed|error`; true
     * when it's open.
     */
    suspend fun openLandmarks(): Boolean {
        if (_landmarksOpen.value) return true
        when (val result = context().openStage(ContainerIds.LANDMARKS, StageStyle.Mixed)) {
            OpenStageResult.Allowed -> {
                _landmarksOpen.value = true
                GhLog.evt("landmarks_stage", "state" to "open", "result" to "allowed")
            }
            OpenStageResult.NotAllowed -> GhLog.evt("landmarks_stage", "state" to "open", "result" to "not_allowed")
            is OpenStageResult.Error ->
                GhLog.evt("landmarks_stage", "state" to "open", "result" to "error", "code" to result.code, "reason" to result.reason)
        }
        return _landmarksOpen.value
    }

    /** Closes the landmarks Stage with [reason]; a close already on its way keeps its own. */
    suspend fun closeLandmarks(reason: String) {
        if (!_landmarksOpen.value || landmarksCloseReason != null) return
        landmarksCloseReason = reason
        closeStage()
    }

    /** The landmarks Stage was destroyed: closed by us, or by the system (its menu, another app). */
    fun onLandmarksGone() {
        if (!_landmarksOpen.value) return
        _landmarksOpen.value = false
        GhLog.evt("landmarks_stage", "state" to "closed", "reason" to (landmarksCloseReason ?: REASON_SYSTEM))
        landmarksCloseReason = null
    }

    /** Debug builds only: the WebView probe window (Phase 1). */
    fun openWebProbe() = context().openWindowContainer(ContainerIds.WEBPROBE, ContainerIds.WEBPROBE)

    /** The current Activity when there is one (container and link calls), else the Application. */
    fun context(): Context = activities.contextOr(app)

    private companion object {
        const val REASON_SYSTEM = "system"
        const val REASON_USER = "user"
        const val REASON_BUTTON = "button"
        const val REASON_GLOBE = "globe"
        const val REASON_LAUNCH = "launch"
    }
}
