package com.uaybalam.globehop.ui.windows.fares

import android.content.Context
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.data.fares.LogoCache
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.DebugCommand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * The fares window's state holder (D28): the fares and settings from the app-scoped repositories, the logos, and the
 * row and fallback actions, which go through SearchCoordinator like Search flights. DBG `fare_open <n>` and
 * `fares_close` arrive here like UI intents (TECH-03). Main thread.
 */
class FaresViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val fares: StateFlow<FareState> = app.fares.state
    val settings: StateFlow<AppSettings> = app.settings.state
    val logos: LogoCache = app.logos

    fun start() {
        scope.launch { app.debugCommands.collect(::onDebugCommand) }
    }

    fun dispose() = scope.cancel()

    /** Row [index], 0-based: that flight on Google Flights (`fare_opened`). */
    fun onFare(context: Context, index: Int) = app.searchCoordinator.openFare(context, index)

    /** No fares, or a failure: the trip on the Settings provider's site. */
    fun onOpenInBrowser(context: Context) = app.searchCoordinator.openInBrowser(context)

    private fun onDebugCommand(command: DebugCommand) {
        when (command.cmd) {
            "fare_open" -> command.arg?.trim()?.toIntOrNull()?.let { onFare(app.containers.context(), it - 1) }
            "fares_close" -> app.containers.closeFares(reason = REASON_DEBUG)
        }
    }

    private companion object {
        const val REASON_DEBUG = "debug"
    }
}
