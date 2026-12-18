package com.uaybalam.worldhop.ui.windows.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField
import com.pico.spatial.ui.design.windows.Sheet
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.keys.ApiKeyText
import com.uaybalam.worldhop.core.keys.ApiKind
import com.uaybalam.worldhop.core.keys.KeySlot
import com.uaybalam.worldhop.core.keys.KeyWarning
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.OnSystemGlass

/**
 * Settings' key sheet (D60): "SerpApi key", with what the key is for, a masked field (Show, Paste), and Get a key, which
 * opens the service's key page in the browser, Remove (two taps, when there's a key) and Save. Save checks the key
 * first while Live services is on; a wrong one stays in the field with a message. A Sheet, not an AlertDialog: PICO's
 * guideline keeps input fields out of dialogs, as for Add a stop. Its glass can't be turned off (OnSystemGlass, D34).
 * The field starts empty every time: a saved key is never shown again.
 */
@Composable
internal fun KeySheet(
    sheet: KeySheetState,
    draft: String,
    slot: KeySlot,
    live: Boolean,
    onDraft: (String) -> Unit,
    onReveal: () -> Unit,
    onPaste: () -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    onGetKey: () -> Unit,
    onDismiss: () -> Unit,
) {
    val service = stringResource(serviceName(sheet.kind))
    OnSystemGlass {
        Sheet(onDismissRequest = onDismiss, title = { Text(text = stringResource(R.string.key_sheet_title, service)) }) {
            Column(modifier = Modifier.width(UiConfig.KEY_SHEET_WIDTH), verticalArrangement = Arrangement.spacedBy(UiConfig.KEY_SHEET_GAP)) {
                Text(
                    text = stringResource(if (sheet.kind == ApiKind.SERPAPI) R.string.key_sheet_serpapi_note else R.string.key_sheet_anthropic_note),
                    style = PicoTheme.typography.bodyMediumMultiline,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                    TextField(
                        value = draft,
                        onValueChange = onDraft,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(text = stringResource(R.string.key_field)) },
                        enabled = !sheet.saving,
                        visualTransformation = if (sheet.reveal) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onSave() }),
                        singleLine = true,
                    )
                    SheetButton(stringResource(if (sheet.reveal) R.string.key_hide else R.string.key_show), enabled = !sheet.saving, onClick = onReveal)
                    SheetButton(stringResource(R.string.key_paste), enabled = !sheet.saving, onClick = onPaste)
                }
                Note(sheet, draft, service, live)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                    SheetButton(stringResource(R.string.key_get), icon = R.drawable.ic_gh_arrow_up_right, onClick = onGetKey)
                    Spacer(modifier = Modifier.weight(1f))
                    if (slot.set) {
                        SheetButton(stringResource(if (sheet.removeArmed) R.string.key_remove_armed else R.string.key_remove), enabled = !sheet.saving, onClick = onRemove)
                    }
                    Button(
                        onClick = onSave,
                        enabled = !sheet.saving && draft.isNotBlank(),
                        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
                        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = GlobeHopColors.action,
                                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                            ),
                        contentPadding = PaddingValues(start = UiConfig.PLAN_BUTTON_START, end = UiConfig.PLAN_BUTTON_END),
                    ) {
                        Text(text = stringResource(if (sheet.saving) R.string.key_checking else R.string.key_save))
                    }
                }
            }
        }
    }
}

/** The line under the field: a refusal's message, else the Anthropic prefix warning, else the offline note. */
@Composable
private fun Note(sheet: KeySheetState, draft: String, service: String, live: Boolean) {
    val warning =
        draft.isNotBlank() && (ApiKeyText.normalize(sheet.kind, draft) as? ApiKeyText.Normalized.Ok)?.warnings?.contains(KeyWarning.NO_ANTHROPIC_PREFIX) == true
    val text =
        when {
            sheet.message != null -> messageText(sheet.message, service)
            warning -> stringResource(R.string.key_warn_prefix)
            !live -> stringResource(R.string.key_sheet_offline)
            else -> return
        }
    Text(
        text = text,
        style = PicoTheme.typography.bodySmall,
        color = if (sheet.message != null) PicoTheme.colorScheme.error else PicoTheme.colorScheme.labelSecondary,
    )
}

@Composable
private fun messageText(message: KeyMessage, service: String): String =
    when (message) {
        KeyMessage.EMPTY -> stringResource(R.string.key_msg_empty)
        KeyMessage.BAD_CHARS -> stringResource(R.string.key_msg_chars)
        KeyMessage.TOO_SHORT -> stringResource(R.string.key_msg_short)
        KeyMessage.TOO_LONG -> stringResource(R.string.key_msg_long)
        KeyMessage.REJECTED -> stringResource(R.string.key_msg_rejected, service)
        KeyMessage.FAILED -> stringResource(R.string.key_msg_failed)
        KeyMessage.NOTHING_TO_PASTE -> stringResource(R.string.key_msg_nothing_to_paste)
    }

/** The service's name, as Settings and the sheet show it. */
internal fun serviceName(kind: ApiKind): Int =
    when (kind) {
        ApiKind.SERPAPI -> R.string.key_serpapi
        ApiKind.ANTHROPIC -> R.string.key_anthropic
    }

/** A secondary pill on the sheet's light glass, as Plan my trip's neutral buttons. */
@Composable
private fun SheetButton(text: String, icon: Int? = null, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
        leadingIcon = icon?.let { id -> { Icon(painter = painterResource(id), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON)) } },
        contentPadding = PaddingValues(start = UiConfig.PLAN_BUTTON_START, end = UiConfig.PLAN_BUTTON_END),
    ) {
        Text(text = text)
    }
}
