package com.uaybalam.globehop.ui.windows.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.probeContainerSize

/** SettingsWindow (SP-03): a placeholder until Phase 3 builds UI-09. Keeps the system glass. */
@Composable
fun SettingsWindow(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    ContainerLifecycle(
        container = ContainerIds.SETTINGS,
        onShown = app.containers::onSettingsShown,
        onGone = app.containers::onSettingsGone,
    )
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .probeContainerSize(ContainerIds.SETTINGS)
                .padding(UiConfig.SETTINGS_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.SETTINGS_GAP),
    ) {
        Text(
            text = stringResource(R.string.settings),
            style = PicoTheme.typography.headlineLarge,
            color = PicoTheme.colorScheme.labelPrimary,
        )
        Text(
            text = stringResource(R.string.settings_placeholder),
            style = PicoTheme.typography.bodyLarge,
            color = PicoTheme.colorScheme.labelSecondary,
        )
    }
}
