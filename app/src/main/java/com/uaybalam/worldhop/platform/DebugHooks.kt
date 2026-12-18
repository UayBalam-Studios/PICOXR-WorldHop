package com.uaybalam.worldhop.platform

import androidx.compose.runtime.Composable
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.uaybalam.worldhop.ecs.GlobeHandle

/** A debug broadcast command (`DBG <cmd> [arg]`), handled exactly like a UI intent (TECH-03). */
data class DebugCommand(val cmd: String, val arg: String?)

/**
 * Where a window opens next to the globe, the launch window since D41: SettingsWindow on its left, and the fares window
 * (D28), the Trips window (D30), the landmark shelf or its preview (D43) on its right, Chupi's perch (D50) on its left,
 * or, in debug builds for the emulator's fixed camera, elsewhere (DBG `settings_spot`, `fares_spot`, `trips_spot`,
 * `shelf_spot`, `preview_spot`, `perch_spot`).
 */
enum class WindowSpot { LEFT, RIGHT, ABOVE, BELOW, DEFAULT }

/**
 * Debug-only extension points (TECH-03). `app/src/debug` installs the receiver, probes and fakes; `app/src/release`
 * installs a no-op, so release builds contain none of the probe code.
 */
interface DebugHooks {
    fun install(container: AppContainer)

    /**
     * Where SettingsWindow opens next. DBG `settings_spot below|default` moves it from beside the globe, where the
     * emulator's fixed camera may not see it, for screenshots. Always LEFT in release builds (D41).
     */
    val settingsSpot: WindowSpot

    /** Where the fares window opens next (D28); DBG `fares_spot` moves it the same way. Always RIGHT in release builds. */
    val faresSpot: WindowSpot

    /** Where the Trips window opens next (D30); DBG `trips_spot` moves it the same way. Always RIGHT in release builds. */
    val tripsSpot: WindowSpot

    /** Where the landmark shelf opens next (D43); DBG `shelf_spot` moves it the same way. Always RIGHT in release builds. */
    val shelfSpot: WindowSpot

    /** Where a landmark's preview opens next (D43); DBG `preview_spot` moves it. Always RIGHT in release builds. */
    val previewSpot: WindowSpot

    /** Where Chupi's picks window opens next (D56); DBG `picks_spot` moves it. Always RIGHT in release builds. */
    val picksSpot: WindowSpot

    /** Where Chupi's perch window opens next (D50); DBG `perch_spot` moves it. Always LEFT in release builds. */
    val perchSpot: WindowSpot

    /** Declares debug-only containers (Phase 1: `webprobe`). */
    fun declareContainers(scope: SpatialAppScope)

    /** The globe was built and attached. Main thread. */
    fun onGlobeAssembled(globe: GlobeHandle)

    /** The globe is about to be torn down. Main thread. */
    fun onGlobeDisposed()

    /**
     * The search dock's debug slot (D41): it hosts the probe UI that DBG commands open (`probe_dates`). It shows nothing
     * otherwise; the Phase 1 probe chips are gone (2026-10-26).
     */
    @Composable
    fun SearchProbes()

    /** Drawn inside the From field's box: the popup probe anchors to it (SP-07). */
    @Composable
    fun FromFieldProbe()
}
