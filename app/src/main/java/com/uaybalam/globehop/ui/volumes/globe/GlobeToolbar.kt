package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.foundation.layout.Arrangement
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
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.theme.GlobeHopColors

/**
 * GlobeToolbar (UI-07), a system Toolbar under the volume (SP-04 TOOLBAR mode), laid out as in 07_globe_pick:
 * zoom out, the level name, zoom in | Pick From/To | Reset. Phase 1 shows it static: zoom arrives in Phase 4,
 * Pick and Reset in Phase 2. Debug builds append the 3D probe buttons.
 */
@Composable
fun GlobeToolbar(level: Int) {
    val app = LocalAppContainer.current
    Toolbar {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
            ToolbarIcon(icon = R.drawable.ic_gh_minus, label = R.string.zoom_out)
            Text(
                text = stringResource(levelNames[level]),
                modifier = Modifier.width(UiConfig.LEVEL_NAME_WIDTH),
                textAlign = TextAlign.Center,
                style = PicoTheme.typography.titleSmall,
            )
            ToolbarIcon(icon = R.drawable.ic_gh_plus, label = R.string.zoom_in)
        }
        VerticalDivider(modifier = Modifier.height(UiConfig.TOOLBAR_DIVIDER_HEIGHT))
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
                SegmentItem(
                    selected = true,
                    onClick = {},
                    modifier = Modifier.width(UiConfig.SEGMENT_ITEM_WIDTH),
                    colors = segmentColors,
                    title = { Text(text = stringResource(R.string.from)) },
                )
                SegmentItem(
                    selected = false,
                    onClick = {},
                    modifier = Modifier.width(UiConfig.SEGMENT_ITEM_WIDTH),
                    colors = segmentColors,
                    title = { Text(text = stringResource(R.string.to)) },
                )
            }
        }
        VerticalDivider(modifier = Modifier.height(UiConfig.TOOLBAR_DIVIDER_HEIGHT))
        ToolbarIcon(icon = R.drawable.ic_gh_reset, label = R.string.reset_view)
        app.debugHooks.ToolbarProbes()
    }
}

/** A 56 dp toolbar icon button with the mockups' neutral fill; disabled until its phase (UI-07). */
@Composable
private fun ToolbarIcon(icon: Int, label: Int) {
    IconButton(
        onClick = {},
        enabled = false,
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
