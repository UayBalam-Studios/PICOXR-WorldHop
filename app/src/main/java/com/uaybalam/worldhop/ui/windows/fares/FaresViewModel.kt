package com.uaybalam.worldhop.ui.windows.fares

import android.content.Context
import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.core.settings.AppSettings
import com.uaybalam.worldhop.data.fares.LogoCache
import com.uaybalam.worldhop.domain.FareState
import com.uaybalam.worldhop.platform.AppContainer
import com.uaybalam.worldhop.platform.DebugCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * The fares window's state holder (D28): the fares, settings and saved trips from the app-scoped repositories, the
 * logos, and the row, Save and fallback actions, which go through SearchCoordinator like Search flights. DBG
 * `fare_open <n>`, `save_fare <n>` and `fares_close` arrive here like UI intents (TECH-03). Main thread.
 */
class FaresViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val fares: StateFlow<FareState> = app.fares.state
    val settings: StateFlow<AppSettings> = app.settings.state
    val savedTrips: StateFlow<List<SavedTrip>> = app.savedTrips.items
    val logos: LogoCache = app.logos

    /** Save was refused because this many trips are saved (FR-32). */
    val saveRefused: SharedFlow<Int> = app.searchCoordinator.saveRefused

    fun start() {
        scope.launch { app.debugCommands.collect(::onDebugCommand) }
    }

    fun dispose() = scope.cancel()

    /** Row [index], 0-based: that flight on Google Flights (`fare_opened`). */
    fun onFare(context: Context, index: Int) = app.searchCoordinator.openFare(context, index)

    /** No fares, or a failure: the trip on the Settings provider's site. */
    fun onOpenInBrowser(context: Context) = app.searchCoordinator.openInBrowser(context)

    /** Row [index]'s Save, 0-based (FR-32): the Trips window then takes this window's place. */
    fun onSave(context: Context, index: Int) = app.searchCoordinator.saveFare(context, index)

    /** A saved row's filled bookmark (UI-31): its trip in the Trips window. */
    fun onOpenSaved(context: Context, id: String) = app.searchCoordinator.openSaved(context, id)

    private fun onDebugCommand(command: DebugCommand) {
        when (command.cmd) {
            "fare_open" -> command.arg?.trim()?.toIntOrNull()?.let { onFare(app.containers.context(), it - 1) }
            "save_fare" -> command.arg?.trim()?.toIntOrNull()?.let { onSave(app.containers.context(), it - 1) }
            "fares_close" -> app.containers.closeFares(reason = REASON_DEBUG)
        }
    }

    private companion object {
        const val REASON_DEBUG = "debug"
    }
}
