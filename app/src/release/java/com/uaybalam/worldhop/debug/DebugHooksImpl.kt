package com.uaybalam.worldhop.debug

import android.app.Application
import androidx.compose.runtime.Composable
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.uaybalam.worldhop.ecs.GlobeHandle
import com.uaybalam.worldhop.platform.AppContainer
import com.uaybalam.worldhop.platform.DebugHooks
import com.uaybalam.worldhop.platform.WindowSpot

/** Release builds: no receiver, no probes, no fakes, no debug containers (TECH-03). */
@Suppress("UNUSED_PARAMETER")
class DebugHooksImpl(app: Application) : DebugHooks {
    override fun install(container: AppContainer) = Unit

    override val settingsSpot: WindowSpot = WindowSpot.LEFT

    override val faresSpot: WindowSpot = WindowSpot.RIGHT

    override val tripsSpot: WindowSpot = WindowSpot.RIGHT

    override val shelfSpot: WindowSpot = WindowSpot.RIGHT

    override val previewSpot: WindowSpot = WindowSpot.RIGHT

    override val picksSpot: WindowSpot = WindowSpot.RIGHT

    override val perchSpot: WindowSpot = WindowSpot.LEFT

    override fun declareContainers(scope: SpatialAppScope) = Unit

    override fun onGlobeAssembled(globe: GlobeHandle) = Unit

    override fun onGlobeDisposed() = Unit

    @Composable
    override fun SearchProbes() = Unit

    @Composable
    override fun FromFieldProbe() = Unit
}
