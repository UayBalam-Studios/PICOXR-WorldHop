package com.uaybalam.globehop.platform

import android.app.Application
import androidx.compose.runtime.staticCompositionLocalOf
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.data.basemap.PlaceholderBasemap
import com.uaybalam.globehop.data.links.ExternalLinkOpener
import com.uaybalam.globehop.data.links.LinkOpener
import com.uaybalam.globehop.debug.DebugHooksImpl
import com.uaybalam.globehop.domain.GlobeSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow

/** App-scoped dependencies, created in [GlobeHopApp.onCreate] (§5.3, constructor injection). */
class AppContainer(val app: Application) {
    val mainScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val clock: Clock = SystemClock
    val activities = ActivityTracker().also { app.registerActivityLifecycleCallbacks(it) }
    val globeSession = GlobeSession()
    val containers = ContainerController(app, activities, globeSession, clock)
    val basemapSource: BasemapSource = PlaceholderBasemap()
    val linkOpener: LinkOpener = ExternalLinkOpener()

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
