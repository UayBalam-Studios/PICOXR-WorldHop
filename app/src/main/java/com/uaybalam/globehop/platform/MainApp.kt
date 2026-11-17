package com.uaybalam.globehop.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.Placement
import com.pico.spatial.ui.foundation.dsl.PlacementContext
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.ui.stage.LandmarksStage
import com.uaybalam.globehop.ui.theme.GlobeHopTheme
import com.uaybalam.globehop.ui.volumes.globe.GlobeRoot
import com.uaybalam.globehop.ui.windows.fares.FaresWindow
import com.uaybalam.globehop.ui.windows.settings.SettingsWindow
import com.uaybalam.globehop.ui.windows.trips.TripsWindow

/**
 * Declares GlobeHop's containers (§5.4): the globe, the launch window since D41, with the search dock and the controls
 * column as its Augments; SettingsWindow, the fares window (D28), the Trips window (D30), the landmarks Stage (D37), and
 * debug-only windows.
 */
fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        val container = (context.applicationContext as GlobeHopApp).container

        // The globe (SP-02, D41): id, Volumetric, GlobeConfig.VOLUME_M in meters, ContentSize, fixed scale, gravity
        // alignment and no glass are on the launcher in AndroidManifest.xml. zoom-3d: its side follows the zoom level
        // (AppContainer.globeVolumeM), pinned by the constraints (min = max), in dp from the SDK's own meter converter
        // (no fixed dp-per-meter ratio), and capped at the system's MAX_VOLUME_DP.
        DefaultWindowContainer {
            AppRoot(container) {
                val volumeM by container.globeVolumeM.collectAsStateWithLifecycle()
                val wanted = LocalPhysicalLengthConverter.current.lengthToDp(volumeM, LengthUnit.Meters)
                val side = minOf(wanted, GlobeConfig.MAX_VOLUME_DP.dp)
                LaunchedEffect(wanted) {
                    if (wanted > side) GhLog.evt("globe_volume_clamped", "dp" to wanted.value, "max_dp" to GlobeConfig.MAX_VOLUME_DP)
                }
                GlobeRoot(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = side,
                            maxWidth = side,
                            minHeight = side,
                            maxHeight = side,
                            minDepth = side,
                            maxDepth = side,
                        )
                )
            }
        }

        // SettingsWindow (SP-03, UI-09): left of the globe (D41), past the controls column, since the fares and Trips
        // windows take its right; debug builds can move it into the emulator's view.
        WindowContainer(
            id = ContainerIds.SETTINGS,
            form = Form.Planar,
            defaultSize = WindowContainerSize(width = UiConfig.SETTINGS_WIDTH, height = UiConfig.SETTINGS_HEIGHT),
            resizeType = ContainerResizeType.ContentSize,
            placement = { beside(container.debugHooks.settingsSpot) },
            enableMaterialBackground = false,
        ) {
            AppRoot(container) {
                SettingsWindow(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = UiConfig.SETTINGS_WIDTH,
                            maxWidth = UiConfig.SETTINGS_WIDTH,
                            minHeight = UiConfig.SETTINGS_HEIGHT,
                            maxHeight = UiConfig.SETTINGS_HEIGHT,
                        )
                )
            }
        }

        // The fares window (D28): right of the globe (D41), opened by Search; debug builds can move it into the
        // emulator's view.
        WindowContainer(
            id = ContainerIds.FARES,
            form = Form.Planar,
            defaultSize = WindowContainerSize(width = UiConfig.FARES_WIDTH, height = UiConfig.FARES_HEIGHT),
            resizeType = ContainerResizeType.ContentSize,
            placement = { beside(container.debugHooks.faresSpot) },
            enableMaterialBackground = false,
        ) {
            AppRoot(container) {
                FaresWindow(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = UiConfig.FARES_WIDTH,
                            maxWidth = UiConfig.FARES_WIDTH,
                            minHeight = UiConfig.FARES_HEIGHT,
                            maxHeight = UiConfig.FARES_HEIGHT,
                        )
                )
            }
        }

        // The Trips window (D30, SP-20): the saved trips, in the fares window's place right of the globe; opening either
        // closes the other. Debug builds can move it into the emulator's view.
        WindowContainer(
            id = ContainerIds.TRIPS,
            form = Form.Planar,
            defaultSize = WindowContainerSize(width = UiConfig.TRIPS_WIDTH, height = UiConfig.TRIPS_HEIGHT),
            resizeType = ContainerResizeType.ContentSize,
            placement = { beside(container.debugHooks.tripsSpot) },
            enableMaterialBackground = false,
        ) {
            AppRoot(container) {
                TripsWindow(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = UiConfig.TRIPS_WIDTH,
                            maxWidth = UiConfig.TRIPS_WIDTH,
                            minHeight = UiConfig.TRIPS_HEIGHT,
                            maxHeight = UiConfig.TRIPS_HEIGHT,
                        )
                )
            }
        }

        // The landmarks Stage (D37): a trip's landmarks in the room. LandmarkDirector opens it in the Mixed style while the
        // Trips window shows a trip whose destination has some, which puts the app in Full Space.
        Stage(id = ContainerIds.LANDMARKS) {
            AppRoot(container) { LandmarksStage() }
        }

        container.debugHooks.declareContainers(this)
    }

/**
 * A window's spot next to the globe ([WindowSpot], D41); the system's default when the globe isn't there. The controls
 * column sits inside the globe's volume, in front of the sphere (GlobeLayout), so a window beside the volume clears it.
 */
private fun PlacementContext.beside(spot: WindowSpot): Placement {
    val globe = containers.firstOrNull { it.id == ContainerIds.GLOBE } ?: return Placement.none()
    return when (spot) {
        WindowSpot.LEFT -> Placement.left(globe)
        WindowSpot.RIGHT -> Placement.right(globe)
        WindowSpot.ABOVE -> Placement.top(globe)
        WindowSpot.BELOW -> Placement.bottom(globe)
        WindowSpot.DEFAULT -> Placement.none()
    }
}

/**
 * Every container's root: the app container for its composables and the GlobeHop theme (D3), [dark] for the windows'
 * dark panels (D34).
 */
@Composable
fun AppRoot(container: AppContainer, dark: Boolean = true, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppContainer provides container) { GlobeHopTheme(dark = dark, content = content) }
}
