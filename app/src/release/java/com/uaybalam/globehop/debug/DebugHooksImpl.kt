package com.uaybalam.globehop.debug

import android.app.Application
import androidx.compose.runtime.Composable
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.uaybalam.globehop.ecs.GestureSink
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.DebugHooks

/** Release builds: no receiver, no probes, no debug containers (TECH-03). */
@Suppress("UNUSED_PARAMETER")
class DebugHooksImpl(app: Application) : DebugHooks {
    override val gestureSink: GestureSink = GestureSink.None

    override fun install(container: AppContainer) = Unit

    override fun declareContainers(scope: SpatialAppScope) = Unit

    override fun onGlobeAssembled(globe: GlobeHandle) = Unit

    override fun onGlobeDisposed() = Unit

    @Composable
    override fun SearchProbes() = Unit

    @Composable
    override fun FromFieldProbe() = Unit

    @Composable
    override fun ToolbarProbes() = Unit
}
