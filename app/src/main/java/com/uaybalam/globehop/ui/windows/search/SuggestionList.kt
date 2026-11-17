package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Suggestion
import com.uaybalam.globehop.ui.common.AirportRow
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.darkPanel

/**
 * The airports matching what's typed (UI-02, D41, docs/ui/mockups/V2Dock "Typing"): up to 6 rows, or the no-match
 * row, above the dock in the panels' Augment (DockPanels). That Augment isn't focusable, so the field keeps the key
 * focus while the list shows, which a focusable SpatialPopup took after the first key (CLAUDE.md). A popup of the
 * 96 dp dock would be cut to about the dock's height, an Augment is as tall as its rows.
 */
@Composable
fun SuggestionList(query: String, suggestions: List<Suggestion>, onChoose: (Int) -> Unit) {
    Column(
        modifier =
            Modifier.width(UiConfig.DOCK_LIST_WIDTH)
                .darkPanel(UiConfig.DOCK_LIST_CORNER, GlobeHopColors.popupPanel)
                .padding(UiConfig.DOCK_LIST_PADDING),
    ) {
        if (suggestions.isEmpty()) {
            ListItem(headlineContent = { Text(text = stringResource(R.string.no_matches, query)) })
        }
        suggestions.forEachIndexed { i, suggestion ->
            AirportRow(airport = suggestion.airport, modifier = Modifier.clickable { onChoose(i) })
        }
    }
}
