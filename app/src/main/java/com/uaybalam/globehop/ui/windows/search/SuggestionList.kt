package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.PopupProperties
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.SpatialPopup
import com.pico.spatial.ui.design.windows.popup.HorizontalPlacement
import com.pico.spatial.ui.design.windows.popup.VerticalPlacement
import com.pico.spatial.ui.design.windows.rememberSpatialPopupPositionProvider
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Suggestion
import com.uaybalam.globehop.ui.common.AirportRow
import com.uaybalam.globehop.ui.theme.OnSystemGlass

/**
 * The suggestion popup (UI-02, SP-07 POPUP): a SpatialPopup under the field with up to 6 airport rows, or the
 * no-match row. Its column scrolls, because the popup's height is capped (about 280 dp on the emulator, CLAUDE.md).
 * The popup is on PICO's own glass, so it keeps the native colors (D34).
 *
 * SpatialPopup is focusable by default (6.1.9's `PopupProperties(focusable = true, …)`), so its window took the key
 * focus from the field as soon as the first suggestions showed, and only the first key reached the field. This one
 * isn't focusable; a tap outside it still closes it.
 */
@Composable
fun SuggestionList(query: String, suggestions: List<Suggestion>, onChoose: (Int) -> Unit, onDismiss: () -> Unit) {
    OnSystemGlass {
        SpatialPopup(
            onDismissRequest = onDismiss,
            popupPositionProvider =
                rememberSpatialPopupPositionProvider(
                    horizontalPlacement = HorizontalPlacement.alignStart(),
                    verticalPlacement = VerticalPlacement.below(offset = UiConfig.POPUP_OFFSET),
                ),
            properties = PopupProperties(focusable = false, clippingEnabled = false),
        ) {
            Column(modifier = Modifier.width(UiConfig.SUGGESTIONS_WIDTH).verticalScroll(rememberScrollState())) {
                if (suggestions.isEmpty()) {
                    ListItem(headlineContent = { Text(text = stringResource(R.string.no_matches, query)) })
                }
                suggestions.forEachIndexed { i, suggestion ->
                    AirportRow(airport = suggestion.airport, modifier = Modifier.clickable { onChoose(i) })
                }
            }
        }
    }
}
