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
 * Opens and closes GlobeVolume, SettingsWindow and the debug WebView window through the Context container API, so
 * UI intents and DBG commands share one path, and emits their EVTs (SP-02, SP-03, SP-09). Each container is opened
 * with its id as the tag, which keeps a single instance. Main thread.
 */
class ContainerController(
    private val app: Application,
    private val activities: ActivityTracker,
    private val session: GlobeSession,
    private val clock: Clock,
) {
    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen: StateFlow<Boolean> = _settingsOpen.asStateFlow()

    private var globeCloseReason: String? = null
    private var globeRequestedAtMs: Long? = null

    fun openGlobe(reason: String, context: Context? = null) {
        GhLog.evt("globe_open_requested", "reason" to reason)
        globeRequestedAtMs = clock.elapsedRealtimeMs()
        (context ?: context()).openWindowContainer(ContainerIds.GLOBE, ContainerIds.GLOBE)
    }

    fun closeGlobe(reason: String) {
        if (!session.state.value.open) return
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

    /** Debug builds only: the WebView probe window (Phase 1). */
    fun openWebProbe() = context().openWindowContainer(ContainerIds.WEBPROBE, ContainerIds.WEBPROBE)

    /** The current Activity when there is one (container and link calls), else the Application. */
    fun context(): Context = activities.contextOr(app)

    private companion object {
        const val REASON_USER = "user"
    }
}
