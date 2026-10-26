package com.uaybalam.globehop.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.Form
import com.pico.spatial.ui.foundation.dsl.Placement
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.pico.spatial.ui.foundation.dsl.VolumeAlignment
import com.pico.spatial.ui.foundation.dsl.WindowContainer
import com.pico.spatial.ui.foundation.dsl.WindowContainerSize
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.pico.spatial.ui.platform.resize.ContainerResizeType
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.ui.theme.GlobeHopTheme
import com.uaybalam.globehop.ui.volumes.globe.GlobeVolume
import com.uaybalam.globehop.ui.windows.search.SearchWindow
import com.uaybalam.globehop.ui.windows.settings.SettingsWindow

/** Declares GlobeHop's containers (§5.4): SearchWindow, GlobeVolume, SettingsWindow, and debug-only windows. */
fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        val container = (context.applicationContext as GlobeHopApp).container

        // SearchWindow (SP-01): id, Planar, 1280×272 dp, ContentSize and the glass are on the launcher in
        // AndroidManifest.xml; the constraints pin it (min = max).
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

        // GlobeVolume (SP-02): a fixed 0.70 m cube below SearchWindow, opened at launch and by "Show globe".
        WindowContainer(
            id = ContainerIds.GLOBE,
            form = Form.Volumetric,
            defaultSize =
                WindowContainerSize(
                    width = GlobeConfig.VOLUME_M.toFloat(),
                    height = GlobeConfig.VOLUME_M.toFloat(),
                    depth = GlobeConfig.VOLUME_M.toFloat(),
                    unit = LengthUnit.Meters,
                ),
            resizeType = ContainerResizeType.ContentSize,
            enableMaterialBackground = false,
            volumeAlignment = VolumeAlignment.Gravity,
            placement = {
                containers.firstOrNull { it.id == ContainerIds.SEARCH }?.let { Placement.bottom(it) }
                    ?: Placement.none()
            },
        ) {
            AppRoot(container) {
                // Fixed size: the side in dp from the SDK's own meter converter (no fixed dp-per-meter ratio).
                val side = LocalPhysicalLengthConverter.current.lengthToDp(GlobeConfig.VOLUME_M.toFloat(), LengthUnit.Meters)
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

        // SettingsWindow (SP-03, UI-09): beside SearchWindow; debug builds can move it into the emulator's view.
        WindowContainer(
            id = ContainerIds.SETTINGS,
            form = Form.Planar,
            defaultSize = WindowContainerSize(width = UiConfig.SETTINGS_WIDTH, height = UiConfig.SETTINGS_HEIGHT),
            resizeType = ContainerResizeType.ContentSize,
            placement = {
                val search = containers.firstOrNull { it.id == ContainerIds.SEARCH }
                when {
                    search == null || container.debugHooks.settingsSpot == SettingsSpot.DEFAULT -> Placement.none()
                    container.debugHooks.settingsSpot == SettingsSpot.ABOVE -> Placement.top(search)
                    else -> Placement.right(search)
                }
            },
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

        container.debugHooks.declareContainers(this)
    }

/** Every container's root: the app container for its composables and the GlobeHop theme (D3). */
@Composable
fun AppRoot(container: AppContainer, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppContainer provides container) { GlobeHopTheme(content) }
}
