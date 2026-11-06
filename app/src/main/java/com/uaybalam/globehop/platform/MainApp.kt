package com.uaybalam.globehop.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.Placement
import com.pico.spatial.ui.foundation.dsl.PlacementContext
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.Stage
import com.pico.spatial.ui.foundation.dsl.VolumeAlignment
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.ui.stage.LandmarksStage
import com.uaybalam.globehop.ui.theme.GlobeHopTheme
import com.uaybalam.globehop.ui.volumes.globe.GlobeVolume
import com.uaybalam.globehop.ui.windows.fares.FaresWindow
import com.uaybalam.globehop.ui.windows.search.SearchWindow
import com.uaybalam.globehop.ui.windows.settings.SettingsWindow
import com.uaybalam.globehop.ui.windows.trips.TripsWindow

/**
 * Declares GlobeHop's containers (§5.4): SearchWindow, GlobeVolume, SettingsWindow, the fares window (D28), the Trips
 * window (D30), the landmarks Stage (D37), and debug-only windows.
 */
fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        val container = (context.applicationContext as GlobeHopApp).container

        // SearchWindow (SP-01): id, Planar, 1280×272 dp, ContentSize and the glass (off since D34) are on the launcher
        // in AndroidManifest.xml; the constraints pin it (min = max).
        DefaultWindowContainer {
            AppRoot(container) {
                SearchWindow(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = UiConfig.SEARCH_WIDTH,
                            maxWidth = UiConfig.SEARCH_WIDTH,
                            minHeight = UiConfig.SEARCH_HEIGHT,
                            maxHeight = UiConfig.SEARCH_HEIGHT,
                        )
                )
            }
        }

        // GlobeVolume (SP-02): a cube left of SearchWindow (D29), opened at launch and by "Show globe"; debug builds
        // can move it into the emulator's view. zoom-3d: its side follows the zoom level (AppContainer.globeVolumeM).
        // The properties are read each time it opens, so a volume reopened at a cap opens at that level's size.
        WindowContainer(
            id = ContainerIds.GLOBE,
            form = Form.Volumetric,
            properties = {
                val side = container.globeVolumeAtOpen()
                defaultSize = WindowContainerSize(width = side, height = side, depth = side, unit = LengthUnit.Meters)
                resizeType = ContainerResizeType.ContentSize
                enableMaterialBackground = false
                volumeAlignment = VolumeAlignment.Gravity
                defaultVolumeBasePanelType = container.debugHooks.globeBasePanel
                placement = { beside(container.debugHooks.globeSpot) }
            },
        ) {
            AppRoot(container) {
                // The side in dp from the SDK's own meter converter (no fixed dp-per-meter ratio). zoom-3d: it follows
                // the container's globeVolumeM, so the volume can grow with the globe.
                val volumeM by container.globeVolumeM.collectAsStateWithLifecycle()
                val side = LocalPhysicalLengthConverter.current.lengthToDp(volumeM, LengthUnit.Meters)
                GlobeVolume(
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

        // SettingsWindow (SP-03, UI-09): below SearchWindow, since GlobeVolume takes its left (D29) and the fares
        // window its right (D28); debug builds can move it into the emulator's view.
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

        // The fares window (D28): right of SearchWindow, opened by Search flights; debug builds can move it into the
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

        // The Trips window (D30, SP-20): the saved trips, in the fares window's place right of SearchWindow; opening
        // either closes the other. Debug builds can move it into the emulator's view.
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

/** A container's spot next to SearchWindow ([WindowSpot]); the system's default when SearchWindow isn't there. */
private fun PlacementContext.beside(spot: WindowSpot): Placement {
    val search = containers.firstOrNull { it.id == ContainerIds.SEARCH } ?: return Placement.none()
    return when (spot) {
        WindowSpot.LEFT -> Placement.left(search)
        WindowSpot.RIGHT -> Placement.right(search)
        WindowSpot.ABOVE -> Placement.top(search)
        WindowSpot.BELOW -> Placement.bottom(search)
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
