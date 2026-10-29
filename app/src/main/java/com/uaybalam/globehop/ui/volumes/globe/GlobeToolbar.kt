package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.IconButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.VerticalDivider
import com.pico.spatial.ui.design.windows.Toolbar
import com.pico.spatial.ui.design.windows.ToolbarDefaults
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.globe.CandidateList
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.ui.theme.GlobeHopColors

/**
 * GlobeToolbar (UI-07), a system Toolbar under the volume (SP-04 TOOLBAR mode), laid out as in 07_globe_pick and
 * 08_globe_region: zoom out, the level name, zoom in | Pick From/To | Reset. − and + step one level (FR-12); each
 * is disabled at its end of the range and while a level change or recenter runs (FR-10 busy). The Pick segment
 * shows and sets the active field (D-13); Reset returns to the Globe level facing From or the default focus. The
 * candidate list opens above the Pick segment (SP-07). Debug builds append the Phase 1 3D probe buttons. Its glass is
 * off for the mockups' dark tint (D34), through the Toolbar's own content configuration.
 */
@Composable
fun GlobeToolbar(
    level: Int,
    transitioning: Boolean,
    active: Field,
    candidates: CandidateList?,
    onZoomOut: () -> Unit,
    onZoomIn: () -> Unit,
    onPick: (Field) -> Unit,
    onReset: () -> Unit,
    onChoose: (Int) -> Unit,
    onZoomInHere: () -> Unit,
    onCancel: () -> Unit,
) {
    Toolbar(
        contentConfiguration =
            ToolbarDefaults.contentConfiguration(enableMaterial = false, backgroundColor = GlobeHopColors.popupPanel),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
            ToolbarIcon(icon = R.drawable.ic_gh_minus, label = R.string.zoom_out, enabled = !transitioning && level > 0, onClick = onZoomOut)
            Text(
                text = stringResource(levelNames[level]),
                modifier = Modifier.width(UiConfig.LEVEL_NAME_WIDTH),
                textAlign = TextAlign.Center,
                style = PicoTheme.typography.titleSmall,
            )
            ToolbarIcon(
                icon = R.drawable.ic_gh_plus,
                label = R.string.zoom_in,
                enabled = !transitioning && level < LevelSpecs.MAX_LEVEL,
                onClick = onZoomIn,
            )
        }
        VerticalDivider(modifier = Modifier.height(UiConfig.TOOLBAR_DIVIDER_HEIGHT))
        Box {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.TOOLBAR_GAP)) {
                Text(
                    text = stringResource(R.string.pick),
                    style = PicoTheme.typography.labelLarge,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
                val segmentColors =
                    SegmentControlDefaults.colors(
                        selectedItemBackgroundColor = GlobeHopColors.segmentSelected,
                        selectedItemContentColor = GlobeHopColors.onSegmentSelected,
                    )
                SegmentControl {
                    for (field in Field.entries) {
                        SegmentItem(
                            selected = active == field,
                            onClick = { onPick(field) },
                            modifier = Modifier.width(UiConfig.SEGMENT_ITEM_WIDTH),
                            colors = segmentColors,
                            title = { Text(text = stringResource(if (field == Field.FROM) R.string.from else R.string.to)) },
                        )
                    }
                }
            }
            if (candidates != null) CandidateListPopup(candidates, transitioning, onChoose, onZoomInHere, onCancel)
        }
        VerticalDivider(modifier = Modifier.height(UiConfig.TOOLBAR_DIVIDER_HEIGHT))
        ToolbarIcon(icon = R.drawable.ic_gh_reset, label = R.string.reset_view, enabled = true, onClick = onReset)
    }
}

/** A 56 dp toolbar icon button with the mockups' neutral fill (UI-07). */
@Composable
private fun ToolbarIcon(icon: Int, label: Int, enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        size = IconButtonDefaults.iconButtonSize(UiConfig.MIN_TARGET),
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
    ) {
        Icon(painter = painterResource(icon), contentDescription = stringResource(label))
    }
}

private val levelNames = listOf(R.string.level_0, R.string.level_1, R.string.level_2, R.string.level_3)
