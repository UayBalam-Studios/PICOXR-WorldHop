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
 * Opens and closes SettingsWindow, the fares window (D28), the Trips window (D30) and the debug WebView window through
 * the Context container API, so UI intents and DBG commands share one path, and emits their EVTs (SP-03, SP-09, SP-20).
 * Each is opened with its id as the tag, which keeps a single instance. The fares and Trips windows share their spot
 * right of the globe: opening either closes the other. The globe is the launch window since D41: the system opens it,
 * and closing it closes the others. The landmarks Stage (D37) opens in the Mixed style, which puts the app in Full Space
 * while it lasts. Main thread.
 */
class ContainerController(
    private val app: Application,
    private val activities: ActivityTracker,
    private val session: GlobeSession,
    private val clock: Clock,
) {
    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen: StateFlow<Boolean> = _settingsOpen.asStateFlow()

    private val _faresOpen = MutableStateFlow(false)
    val faresOpen: StateFlow<Boolean> = _faresOpen.asStateFlow()
    private var faresOpenReason: String? = null
    private var faresCloseReason: String? = null

    private val _tripsOpen = MutableStateFlow(false)
    val tripsOpen: StateFlow<Boolean> = _tripsOpen.asStateFlow()
    private var tripsOpenReason: String? = null
    private var tripsCloseReason: String? = null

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
        closeFares(REASON_GLOBE)
        closeTrips(REASON_GLOBE)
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
     * The fares window (D28), right of the globe, in the Trips window's place (`trips_window … reason=search`); Search
     * flights opens it again while it shows, which keeps it.
     */
    fun openFares(reason: String, context: Context? = null) {
        closeTrips(REASON_SEARCH)
        if (!_faresOpen.value) faresOpenReason = reason
        (context ?: context()).openWindowContainer(ContainerIds.FARES, ContainerIds.FARES)
    }

    /** Closes the fares window with [reason]; a close already on its way keeps its own reason. */
    fun closeFares(reason: String) {
        if (!_faresOpen.value || faresCloseReason != null) return
        faresCloseReason = reason
        context().closeWindowContainer(ContainerIds.FARES, ContainerIds.FARES)
    }

    fun onFaresShown() {
        _faresOpen.value = true
        GhLog.evt("fares_window", "state" to "open", "reason" to (faresOpenReason ?: REASON_SYSTEM))
        faresOpenReason = null
    }

    /** The fares window's content left composition: closed by us (trip change, debug), by the user or the system. */
    fun onFaresGone() {
        _faresOpen.value = false
        GhLog.evt("fares_window", "state" to "closed", "reason" to (faresCloseReason ?: REASON_USER))
        faresCloseReason = null
    }

    /** The Trips window (D30), in the fares window's place, which closes (`fares_window … reason=trips`). */
    fun openTrips(reason: String, context: Context? = null) {
        closeFares(REASON_TRIPS)
        if (!_tripsOpen.value) tripsOpenReason = reason
        (context ?: context()).openWindowContainer(ContainerIds.TRIPS, ContainerIds.TRIPS)
    }

    /** Closes the Trips window with [reason]; a close already on its way keeps its own reason. */
    fun closeTrips(reason: String) {
        if (!_tripsOpen.value || tripsCloseReason != null) return
        tripsCloseReason = reason
        context().closeWindowContainer(ContainerIds.TRIPS, ContainerIds.TRIPS)
    }

    /** The controls column's Trips button (UI-30, D41): it opens the Trips window, or closes it while it shows. */
    fun toggleTrips(context: Context? = null) {
        if (_tripsOpen.value) closeTrips(REASON_BUTTON) else openTrips(REASON_BUTTON, context)
    }

    fun onTripsShown() {
        _tripsOpen.value = true
        GhLog.evt("trips_window", "state" to "open", "reason" to (tripsOpenReason ?: REASON_SYSTEM))
        tripsOpenReason = null
    }

    /** The Trips window's content left composition: closed by us (search, debug), by the user or by the system. */
    fun onTripsGone() {
        _tripsOpen.value = false
        GhLog.evt("trips_window", "state" to "closed", "reason" to (tripsCloseReason ?: REASON_USER))
        tripsCloseReason = null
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
        const val REASON_USER = "user"
        const val REASON_SYSTEM = "system"
        const val REASON_SEARCH = "search"
        const val REASON_TRIPS = "trips"
        const val REASON_BUTTON = "button"
        const val REASON_GLOBE = "globe"
    }
}
