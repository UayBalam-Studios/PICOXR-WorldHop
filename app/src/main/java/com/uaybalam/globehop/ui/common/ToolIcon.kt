package com.uaybalam.globehop.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.IconButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.ui.theme.GlobeHopColors

/**
 * A 56 dp icon button with the mockups' neutral fill: the controls column's buttons (D41), Swap, and the Trips
 * window's tools. [description] overrides the [label] string when the button needs a fuller spoken name.
 */
@Composable
fun ToolIcon(icon: Int, label: Int, enabled: Boolean, description: String? = null, onClick: () -> Unit) {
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
        Icon(painter = painterResource(icon), contentDescription = description ?: stringResource(label))
    }
}

/** A count in a 28 dp round badge, in the brand's badge colors (D33): the saved trips on the Trips button. */
@Composable
fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = UiConfig.TRIPS_COUNT_BADGE, minHeight = UiConfig.TRIPS_COUNT_BADGE)
                .clip(CircleShape)
                .background(GlobeHopColors.badge)
                .padding(horizontal = UiConfig.NEW_BADGE_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = count.toString(), style = PicoTheme.typography.labelLarge, color = GlobeHopColors.onBadge)
    }
}
