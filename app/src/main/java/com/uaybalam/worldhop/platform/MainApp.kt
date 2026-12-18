package com.uaybalam.worldhop.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.pico.spatial.ui.foundation.dsl.WorldScale
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.pico.spatial.ui.platform.resize.VolumeBasePanelType
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.companion.CompanionPlan
import com.uaybalam.worldhop.core.config.CompanionConfig
import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.PreviewConfig
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.ui.stage.RoomStage
import com.uaybalam.worldhop.ui.theme.GlobeHopTheme
import com.uaybalam.worldhop.ui.volumes.globe.GlobeRoot
import com.uaybalam.worldhop.ui.volumes.perch.PerchVolume
import com.uaybalam.worldhop.ui.volumes.preview.PreviewVolume
import com.uaybalam.worldhop.ui.windows.fares.FaresWindow
import com.uaybalam.worldhop.ui.windows.settings.SettingsWindow
import com.uaybalam.worldhop.ui.windows.picks.PicksWindow
import com.uaybalam.worldhop.ui.windows.shelf.ShelfWindow
import com.uaybalam.worldhop.ui.windows.trips.TripsWindow

/**
 * Declares GlobeHop's containers (§5.4): the globe, the launch window since D41, with the search dock and the controls
 * column as its Augments; SettingsWindow, the fares window (D28), the Trips window (D30), the room Stage (D37, D50), and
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
        // windows take its right; above Chupi's perch when that holds the left (D50). Debug builds can move it into the
        // emulator's view.
        WindowContainer(
            id = ContainerIds.SETTINGS,
            form = Form.Planar,
            defaultSize = WindowContainerSize(width = UiConfig.SETTINGS_WIDTH, height = UiConfig.SETTINGS_HEIGHT),
            resizeType = ContainerResizeType.ContentSize,
            placement = { settingsSpot(container.debugHooks.settingsSpot, container.debugHooks.perchSpot) },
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

        // The landmark shelf (D43, board 21): right of the globe, in the fares and Trips windows' place, which it shares
        // with them; it opens at launch. Debug builds can move it into the emulator's view.
        WindowContainer(
            id = ContainerIds.SHELF,
            form = Form.Planar,
            defaultSize = WindowContainerSize(width = UiConfig.SHELF_WIDTH, height = UiConfig.SHELF_HEIGHT),
            resizeType = ContainerResizeType.ContentSize,
            placement = { beside(container.debugHooks.shelfSpot) },
            enableMaterialBackground = false,
        ) {
            AppRoot(container) {
                ShelfWindow(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = UiConfig.SHELF_WIDTH,
                            maxWidth = UiConfig.SHELF_WIDTH,
                            minHeight = UiConfig.SHELF_HEIGHT,
                            maxHeight = UiConfig.SHELF_HEIGHT,
                        )
                )
            }
        }

        // Chupi's picks (D56, board 6): right of the globe in the shelf's place, opened when its questions are answered.
        // It opens at PICKS_HEIGHT, then is as tall as its content (the human, 2026-11-29): PicksWindow measures it and
        // the constraints pin the window to that height (min = max), as the globe's side follows its level.
        WindowContainer(
            id = ContainerIds.PICKS,
            form = Form.Planar,
            defaultSize = WindowContainerSize(width = UiConfig.PICKS_WIDTH, height = UiConfig.PICKS_HEIGHT),
            resizeType = ContainerResizeType.ContentSize,
            placement = { beside(container.debugHooks.picksSpot) },
            enableMaterialBackground = false,
        ) {
            AppRoot(container) {
                var height by remember { mutableStateOf(UiConfig.PICKS_HEIGHT) }
                PicksWindow(
                    onHeight = { height = it },
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = UiConfig.PICKS_WIDTH,
                            maxWidth = UiConfig.PICKS_WIDTH,
                            minHeight = height,
                            maxHeight = height,
                        ),
                )
            }
        }

        // A landmark's 3D preview (D43, boards 22–23): a small fixed-scale volume in the shelf's place, pinned to its size
        // in meters (from the SDK's own converter), its stand on a gravity-aligned floor. Its card and pill are Augments.
        WindowContainer(
            id = ContainerIds.PREVIEW,
            form = Form.Volumetric,
            defaultSize = WindowContainerSize(PreviewConfig.VOLUME_W_M, PreviewConfig.VOLUME_H_M, PreviewConfig.VOLUME_D_M, LengthUnit.Meters),
            resizeType = ContainerResizeType.ContentSize,
            enableMaterialBackground = false,
            volumeAlignment = VolumeAlignment.Gravity,
            defaultVolumeBasePanelType = VolumeBasePanelType.Default,
            placement = { beside(container.debugHooks.previewSpot) },
            worldScale = WorldScale.Fixed,
        ) {
            AppRoot(container) {
                val converter = LocalPhysicalLengthConverter.current
                val width = converter.lengthToDp(PreviewConfig.VOLUME_W_M, LengthUnit.Meters)
                val height = converter.lengthToDp(PreviewConfig.VOLUME_H_M, LengthUnit.Meters)
                val depth = converter.lengthToDp(PreviewConfig.VOLUME_D_M, LengthUnit.Meters)
                PreviewVolume(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = width,
                            maxWidth = width,
                            minHeight = height,
                            maxHeight = height,
                            minDepth = depth,
                            maxDepth = depth,
                        )
                )
            }
        }

        // Chupi's perch (D50, the human's idea 2026-11-22): a small fixed-scale volume like the landmark preview, left of
        // the globe, holding a branch. It opens the first time Chupi goes to rest and stays while Chupi is in the room,
        // so it keeps the spot you move it to; the branch shows only while Chupi rests or heads there.
        WindowContainer(
            id = ContainerIds.PERCH,
            form = Form.Volumetric,
            defaultSize =
                WindowContainerSize(CompanionConfig.PERCH_VOLUME_W_M, CompanionConfig.PERCH_VOLUME_H_M, CompanionConfig.PERCH_VOLUME_D_M, LengthUnit.Meters),
            resizeType = ContainerResizeType.ContentSize,
            enableMaterialBackground = false,
            volumeAlignment = VolumeAlignment.Gravity,
            defaultVolumeBasePanelType = VolumeBasePanelType.Default,
            placement = { perchSpot(container.debugHooks.perchSpot, container.globeVolumeM.value.toDouble()) },
            worldScale = WorldScale.Fixed,
        ) {
            AppRoot(container) {
                val converter = LocalPhysicalLengthConverter.current
                val width = converter.lengthToDp(CompanionConfig.PERCH_VOLUME_W_M, LengthUnit.Meters)
                val height = converter.lengthToDp(CompanionConfig.PERCH_VOLUME_H_M, LengthUnit.Meters)
                val depth = converter.lengthToDp(CompanionConfig.PERCH_VOLUME_D_M, LengthUnit.Meters)
                PerchVolume(
                    modifier =
                        Modifier.windowConstraints(
                            minWidth = width,
                            maxWidth = width,
                            minHeight = height,
                            maxHeight = height,
                            minDepth = depth,
                            maxDepth = depth,
                        )
                )
            }
        }

        // The room Stage (D50; D37's landmarks Stage): a trip's landmarks and Chupi in the room. It opens in the Mixed style
        // while the landmarks (the Trips window shows a trip whose destination has some) or Chupi (its switch) want it,
        // which puts the app in Full Space.
        Stage(id = ContainerIds.ROOM) {
            AppRoot(container) { RoomStage() }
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
 * Chupi's perch window's spot: left of the globe, just far enough out that the globe and its controls column at the
 * level it shows now don't cover Chupi there (CompanionPlan; planned for the deepest level until 2026-11-26, it stood too
 * far from the Globe level's globe). A zoom that grows the globe over it closes it, and it reopens beside the bigger
 * globe. The gap is from the globe's volume as it is now ([volumeM] wide), in its fixed scale's dp (0.8 mm each). Logs
 * `perch_window_spot side gap_m volume_m`. Debug builds' DBG `perch_spot right` mirrors it, with the same gap (D55's
 * probe, 2026-11-27).
 */
private fun PlacementContext.perchSpot(spot: WindowSpot, volumeM: Double): Placement {
    val globe = containers.firstOrNull { it.id == ContainerIds.GLOBE }
    if (globe == null || (spot != WindowSpot.LEFT && spot != WindowSpot.RIGHT)) return beside(spot)
    val gapM = CompanionPlan().perchGapM(volumeM)
    val gap = (gapM / GlobeConfig.EMULATOR_M_PER_DP).dp
    val left = spot == WindowSpot.LEFT
    GhLog.evt("perch_window_spot", "side" to if (left) "left" else "right", "gap_m" to gapM, "volume_m" to volumeM)
    return if (left) Placement.left(globe, gap) else Placement.right(globe, gap)
}

/**
 * SettingsWindow's spot: left of the globe, or above Chupi's perch window when that's open on the left (D50), which
 * would otherwise sit under it. With debug builds' perch on the right, Settings stays left of the globe.
 */
private fun PlacementContext.settingsSpot(spot: WindowSpot, perchSpot: WindowSpot): Placement {
    val perch = containers.firstOrNull { it.id == ContainerIds.PERCH }
    return if (spot == WindowSpot.LEFT && perchSpot == WindowSpot.LEFT && perch != null) Placement.top(perch) else beside(spot)
}

/**
 * Every container's root: the app container for its composables and the GlobeHop theme (D3), [dark] for the windows'
 * dark panels (D34).
 */
@Composable
fun AppRoot(container: AppContainer, dark: Boolean = true, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppContainer provides container, LocalAppLocale provides container.locale) {
        GlobeHopTheme(dark = dark, content = content)
    }
}
