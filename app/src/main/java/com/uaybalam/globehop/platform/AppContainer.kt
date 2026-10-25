package com.uaybalam.globehop.platform

import android.app.Application
import androidx.compose.runtime.staticCompositionLocalOf
import com.uaybalam.globehop.data.airports.AirportSource
import com.uaybalam.globehop.data.airports.AssetAirportRepository
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.data.basemap.PlaceholderBasemap
import com.uaybalam.globehop.data.links.ExternalLinkOpener
import com.uaybalam.globehop.data.links.LinkOpener
import com.uaybalam.globehop.debug.DebugHooksImpl
import com.uaybalam.globehop.domain.GlobeSession
import com.uaybalam.globehop.domain.SearchCoordinator
import com.uaybalam.globehop.domain.TripRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow

/** App-scoped dependencies, created in [GlobeHopApp.onCreate] (§5.3, constructor injection). */
class AppContainer(val app: Application) {
    val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val clock = AppClock()
    val activities = ActivityTracker().also { app.registerActivityLifecycleCallbacks(it) }

    /** Starts loading the bundled airports at once, on Dispatchers.IO (FR-01). */
    val airports = AssetAirportRepository(AirportSource { app.assets.open(it) }, mainScope, clock)
    val tripRepository = TripRepository()
    val globeSession = GlobeSession(tripRepository, airports.state, mainScope)
    val containers = ContainerController(app, activities, globeSession, clock)
    val basemapSource: BasemapSource = PlaceholderBasemap()

    /** The browser hand-off (FR-07). Debug builds swap in FakeLinkOpener with DBG `link_opener fake`. */
    var linkOpener: LinkOpener = ExternalLinkOpener()
    val searchCoordinator = SearchCoordinator(tripRepository, clock) { linkOpener }

    /** DBG commands from the debug receiver; ViewModels treat them like UI intents (TECH-03). */
    val debugCommands = MutableSharedFlow<DebugCommand>(extraBufferCapacity = DEBUG_COMMAND_BUFFER)
    val debugHooks: DebugHooks = DebugHooksImpl(app)

    /** SearchWindow emits `launch_window_shown` and opens the globe once per process start (SP-02). */
    var launchHandled = false

    private companion object {
        const val DEBUG_COMMAND_BUFFER = 32
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> { error("AppContainer not provided") }
