package com.uaybalam.globehop.platform

import androidx.compose.runtime.Composable
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.platform.resize.VolumeBasePanelType
import com.uaybalam.globehop.ecs.GlobeHandle

/** A debug broadcast command (`DBG <cmd> [arg]`), handled exactly like a UI intent (TECH-03). */
data class DebugCommand(val cmd: String, val arg: String?)

/**
 * Where a window opens next to SearchWindow: SettingsWindow on its left (SP-03, D28) and the fares window on its right
 * (D28), or, in debug builds for the emulator's fixed camera, above it or at the system's default spot (DBG
 * `settings_spot`, `fares_spot`).
 */
enum class WindowSpot { LEFT, RIGHT, ABOVE, DEFAULT }

/**
 * Debug-only extension points (TECH-03). `app/src/debug` installs the receiver, probes and fakes; `app/src/release`
 * installs a no-op, so release builds contain none of the probe code.
 */
interface DebugHooks {
    fun install(container: AppContainer)

    /**
     * Where SettingsWindow opens next. DBG `settings_spot above|default` moves it from beside SearchWindow, where the
     * emulator's fixed camera can't see it, for screenshots. Always LEFT in release builds (D28).
     */
    val settingsSpot: WindowSpot

    /** Where the fares window opens next (D28); DBG `fares_spot` moves it the same way. Always RIGHT in release builds. */
    val faresSpot: WindowSpot

    /**
     * GlobeVolume's base panel when it next opens (zoom-3d): DBG `base_panel none|default` tells the system's panel
     * apart from the globe on the emulator. Null, the system's default, in release builds.
     */
    val globeBasePanel: VolumeBasePanelType?

    /** Declares debug-only containers (Phase 1: `webprobe`). */
    fun declareContainers(scope: SpatialAppScope)

    /** The globe was built and attached. Main thread. */
    fun onGlobeAssembled(globe: GlobeHandle)

    /** The globe is about to be torn down. Main thread. */
    fun onGlobeDisposed()

    /**
     * SearchWindow's debug slot (row 1): it hosts the probe UI that DBG commands open (`probe_dates`). It shows nothing
     * otherwise; the Phase 1 probe chips are gone (2026-10-26).
     */
    @Composable
    fun SearchProbes()

    /** Drawn inside the From field's box: the popup probe anchors to it (SP-07). */
    @Composable
    fun FromFieldProbe()
}
