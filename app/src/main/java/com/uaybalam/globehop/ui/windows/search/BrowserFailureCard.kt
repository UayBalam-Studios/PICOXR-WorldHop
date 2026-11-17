package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.darkPanel

/**
 * UI-06 / F6: no app took the link. Copy link (primary) puts it on the clipboard; Close dismisses. Since D41 it's a card
 * above the dock, in the panels' Augment: a dialog centers on its window, which for the globe is inside the sphere
 * (knowledge base `spatial-design_foundation_component_presentation_dialog-alert.md`).
 */
@Composable
fun BrowserFailureCard(onCopyLink: () -> Unit, onClose: () -> Unit) {
    Column(
        modifier =
            Modifier.width(UiConfig.DOCK_CARD_WIDTH)
                .darkPanel(UiConfig.DATES_PANEL_CORNER, GlobeHopColors.popupPanel)
                .padding(UiConfig.DATES_PANEL_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.DATES_PANEL_GAP),
    ) {
        Text(text = stringResource(R.string.browser_failed_title), style = PicoTheme.typography.titleLarge)
        Text(text = stringResource(R.string.browser_failed_body), style = PicoTheme.typography.bodyLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP, Alignment.End),
        ) {
            Button(onClick = onClose) { Text(text = stringResource(R.string.close)) }
            Button(
                onClick = onCopyLink,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = GlobeHopColors.action,
                        contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                    ),
            ) {
                Text(text = stringResource(R.string.copy_link))
            }
        }
    }
}
