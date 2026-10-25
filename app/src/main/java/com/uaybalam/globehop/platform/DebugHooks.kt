package com.uaybalam.globehop.platform

import androidx.compose.runtime.Composable
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.uaybalam.globehop.ecs.GestureSink
import com.uaybalam.globehop.ecs.GlobeHandle

/** A debug broadcast command (`DBG <cmd> [arg]`), handled exactly like a UI intent (TECH-03). */
data class DebugCommand(val cmd: String, val arg: String?)

/**
 * Debug-only extension points (TECH-03). `app/src/debug` installs the receiver, probes and fakes; `app/src/release`
 * installs a no-op, so release builds contain none of the probe code.
 */
interface DebugHooks {
    fun install(container: AppContainer)

    /** Declares debug-only containers (Phase 1: `webprobe`). */
    fun declareContainers(scope: SpatialAppScope)

    /** Where the globe's raw gestures go (Phase 1: TapProbe). */
    val gestureSink: GestureSink

    /** The globe was built and attached. Main thread. */
    fun onGlobeAssembled(globe: GlobeHandle)

    /** The globe is about to be torn down. Main thread. */
    fun onGlobeDisposed()

    /** SearchWindow's debug slot, in row 1 before the Recent button (UI-01). */
    @Composable
    fun SearchProbes()

    /** Drawn inside the From field's box: the popup probe anchors to it (SP-07). */
    @Composable
    fun FromFieldProbe()

    /** GlobeToolbar's debug slot, after the Reset button (UI-07). */
    @Composable
    fun ToolbarProbes()
}
