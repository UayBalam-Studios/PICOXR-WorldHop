package com.uaybalam.globehop.platform

import android.app.Application
import android.content.Context
import com.pico.spatial.ui.platform.containers.closeWindowContainer
import com.pico.spatial.ui.platform.containers.openWindowContainer
import com.uaybalam.globehop.domain.GlobeSession
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Opens and closes GlobeVolume, SettingsWindow, the fares window (D28) and the debug WebView window through the Context
 * container API, so UI intents and DBG commands share one path, and emits their EVTs (SP-02, SP-03, SP-09). Each
 * container is opened with its id as the tag, which keeps a single instance. Main thread.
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

    private var globeCloseReason: String? = null
    private var globeRequestedAtMs: Long? = null

    fun openGlobe(reason: String, context: Context? = null) {
        GhLog.evt("globe_open_requested", "reason" to reason)
        globeRequestedAtMs = clock.elapsedRealtimeMs()
        (context ?: context()).openWindowContainer(ContainerIds.GLOBE, ContainerIds.GLOBE)
    }

    fun closeGlobe(reason: String) {
        if (!session.open.value) return
        globeCloseReason = reason
        context().closeWindowContainer(ContainerIds.GLOBE, ContainerIds.GLOBE)
    }

    /** Milliseconds since the last `globe_open_requested`, for `globe_opened` and `globe_ready` (PERF-02). */
    fun msSinceGlobeRequest(): Long? = globeRequestedAtMs?.let { clock.elapsedRealtimeMs() - it }

    fun onGlobeShown() = session.setOpen(true)

    /** GlobeVolume's content left composition: closed by us (debug), by the user, or by the system. */
    fun onGlobeGone() {
        val reason = globeCloseReason ?: REASON_USER
        globeCloseReason = null
        session.setOpen(false)
        GhLog.evt("globe_closed", "reason" to reason)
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

    /** The fares window (D28), beside SearchWindow; Search flights opens it again while it shows, which keeps it. */
    fun openFares(reason: String, context: Context? = null) {
        if (!_faresOpen.value) faresOpenReason = reason
        (context ?: context()).openWindowContainer(ContainerIds.FARES, ContainerIds.FARES)
    }

    fun closeFares(reason: String) {
        if (!_faresOpen.value) return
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

    /** Debug builds only: the WebView probe window (Phase 1). */
    fun openWebProbe() = context().openWindowContainer(ContainerIds.WEBPROBE, ContainerIds.WEBPROBE)

    /** The current Activity when there is one (container and link calls), else the Application. */
    fun context(): Context = activities.contextOr(app)

    private companion object {
        const val REASON_USER = "user"
        const val REASON_SYSTEM = "system"
    }
}
