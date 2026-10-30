package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.IconButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.ui.theme.GlobeHopColors

/**
 * An airport field (UI-02): a SearchField with the "on globe" icon in the mockups' accent while it's the active
 * field, the pin otherwise. 6.1.9's SearchField has no trailing slot, so the clear icon is an IconButton over the
 * field's end (D7). SearchField takes a plain String, so focusing a field starts a fresh query (the hint shows) and
 * leaving it empty shows the airport again. [popup] draws inside the field's box, which anchors it (SP-07).
 */
@Composable
fun AirportField(
    text: String,
    hint: String,
    active: Boolean,
    enabled: Boolean,
    showClear: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onTextChange: (String) -> Unit,
    onClear: () -> Unit,
    onImeSearch: () -> Unit,
    focusRequester: FocusRequester,
    popup: @Composable () -> Unit,
) {
    Box(modifier = Modifier.width(UiConfig.FIELD_WIDTH).height(UiConfig.ROW2_HEIGHT)) {
        SearchField(
            value = text,
            onValueChange = onTextChange,
            onSearch = { onImeSearch() },
            modifier = Modifier.fillMaxSize().focusRequester(focusRequester).onFocusChanged { onFocusChange(it.isFocused) },
            placeholder = { Text(text = hint) },
            leadingContent = {
                if (active) {
                    Icon(
                        painter = painterResource(R.drawable.ic_gh_globe),
                        contentDescription = null,
                        tint = GlobeHopColors.activeField,
                    )
                } else {
                    Icon(painter = painterResource(R.drawable.ic_gh_pin), contentDescription = null)
                }
            },
            enabled = enabled,
            cornerRadius = UiConfig.FIELD_CORNER,
        )
        if (showClear && enabled) {
            ClearButton(onClear, Modifier.align(Alignment.CenterEnd).padding(end = UiConfig.ITEM_GAP))
        }
        popup()
    }
}

/** The field's clear icon (UI-02): 56 dp, transparent, in the secondary label color. */
@Composable
private fun ClearButton(onClear: () -> Unit, modifier: Modifier) {
    IconButton(
        onClick = onClear,
        modifier = modifier,
        size = IconButtonDefaults.iconButtonSize(UiConfig.MIN_TARGET),
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = Color.Transparent,
                contentColor = PicoTheme.colorScheme.labelSecondary,
            ),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_gh_clear),
            contentDescription = stringResource(R.string.clear_field),
            modifier = Modifier.size(UiConfig.SMALL_ICON),
        )
    }
}
