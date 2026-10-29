package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.AlertDialog
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.OnSystemGlass

/**
 * UI-06 / F6: no app took the link. Copy link (primary) puts it on the clipboard; Close dismisses. The dialog is on
 * PICO's own glass, so it keeps the native colors (D34).
 */
@Composable
fun BrowserFailureDialog(onCopyLink: () -> Unit, onClose: () -> Unit) {
    OnSystemGlass {
        AlertDialog(
            onDismissRequest = onClose,
            title = { Text(text = stringResource(R.string.browser_failed_title)) },
            content = { Text(text = stringResource(R.string.browser_failed_body)) },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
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
            },
        )
    }
}
