package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.globe.CandidateList
import com.uaybalam.globehop.ui.common.AirportRow
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.darkPanel

/**
 * "Which airport?" (UI-08, D-12): up to 5 airports nearest the pinch, in distance order, then a footer as in
 * 08_globe_region: "Zoom in here" (one level in, centered on the pinch; not at Close-up, and disabled while a level
 * change runs) and Cancel. Choosing a row selects that airport into the active field. Since D41 it's a dark panel above
 * the dock, in the panels' Augment, near the field it fills; it was a popup over the globe toolbar's Pick segment.
 */
@Composable
fun CandidateListPanel(
    list: CandidateList,
    transitioning: Boolean,
    onChoose: (Int) -> Unit,
    onZoomInHere: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier =
            Modifier.width(UiConfig.CANDIDATES_WIDTH)
                .darkPanel(UiConfig.DOCK_LIST_CORNER, GlobeHopColors.popupPanel)
                .padding(UiConfig.DOCK_LIST_PADDING),
    ) {
        Text(
            text = stringResource(R.string.which_airport),
            modifier = Modifier.padding(UiConfig.ITEM_GAP),
            style = PicoTheme.typography.titleSmall,
        )
        list.airports.forEachIndexed { i, airport ->
            AirportRow(airport = airport, modifier = Modifier.clickable { onChoose(i) })
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = UiConfig.ITEM_GAP))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (list.zoomable) Arrangement.SpaceBetween else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (list.zoomable) {
                Button(
                    onClick = onZoomInHere,
                    enabled = !transitioning,
                    leadingIcon = { Icon(painter = painterResource(R.drawable.ic_gh_zoom_in_here), contentDescription = null) },
                ) {
                    Text(text = stringResource(R.string.zoom_in_here))
                }
            }
            Button(onClick = onCancel) { Text(text = stringResource(R.string.cancel)) }
        }
    }
}
