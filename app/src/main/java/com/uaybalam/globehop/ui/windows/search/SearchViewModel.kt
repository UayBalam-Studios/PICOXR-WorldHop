package com.uaybalam.globehop.ui.windows.search

import android.content.Context
import android.os.Process
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * SearchWindow's state holder. Phase 1 is the static probe build: it only tracks whether GlobeVolume is open (for
 * "Show globe") and opens containers. The trip, suggestions and dates arrive in Phase 2.
 */
class SearchViewModel(private val app: AppContainer) {
    val globeOpen: Flow<Boolean> = app.globeSession.state.map { it.open }.distinctUntilChanged()

    /** Once per process start: `launch_window_shown` (PERF-01), then GlobeVolume opens (SP-02). */
    fun onFirstComposition(context: Context) {
        if (app.launchHandled) return
        app.launchHandled = true
        GhLog.evt(
            "launch_window_shown",
            "elapsed_ms" to app.clock.elapsedRealtimeMs() - Process.getStartElapsedRealtime(),
        )
        app.containers.openGlobe(reason = "launch", context = context)
    }

    fun onShowGlobe(context: Context) = app.containers.openGlobe(reason = "button", context = context)

    fun onSettings(context: Context) = app.containers.toggleSettings(context)
}
