package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.darkPanel
import com.uaybalam.globehop.ui.windows.search.DockScaled
import com.uaybalam.globehop.ui.windows.search.scaled

/**
 * The trip title above the globe (D51, boards 34–38; the client's "a text above the Earth that says Plan your Trip"):
 * a dark pill with the plane in a Jaguar Cobalt circle, "Plan your trip" until the trip has a To, then "Plan your trip
 * to Seattle" with the city in Cobalt Light. An Augment of the globe like the dock, its bottom at [anchor] (`:core`'s
 * GlobeLayout.titleBottom), not focusable, glass off, drawn at DOCK_SCALE. Logs `trip_title city` when it changes.
 */
@Composable
fun TripTitleAugment(anchor: NormalizedPoint3D, city: String?) {
    LaunchedEffect(city) { GhLog.evt("trip_title", "city" to city) }
    Augment(
        anchor = anchor,
        alignment = AugmentContentAlignment.BottomCenter,
        offset = DpOffset3D(0.dp, 0.dp, 0.dp),
        cornerRadius = scaled(UiConfig.TITLE_HEIGHT / 2),
        enableMaterialBackground = false,
        focusable = false,
    ) {
        DockScaled {
            val plain = stringResource(R.string.globe_title)
            val withCity = city?.let { stringResource(R.string.globe_title_to, it) }
            val text =
                buildAnnotatedString {
                    if (city == null || withCity == null) {
                        append(plain)
                    } else {
                        // The city in Cobalt Light, wherever the translation puts it.
                        val at = withCity.lastIndexOf(city)
                        if (at < 0) {
                            append(withCity)
                        } else {
                            append(withCity.substring(0, at))
                            withStyle(SpanStyle(color = GlobeHopColors.activeField)) { append(city) }
                            append(withCity.substring(at + city.length))
                        }
                    }
                }
            Row(
                modifier =
                    Modifier.height(UiConfig.TITLE_HEIGHT)
                        .darkPanel(UiConfig.TITLE_HEIGHT / 2)
                        .probeContainerSize(PROBE)
                        .padding(start = UiConfig.TITLE_PADDING_START, end = UiConfig.TITLE_PADDING_END)
                        .semantics { heading() },
                horizontalArrangement = Arrangement.spacedBy(UiConfig.TITLE_GAP),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(UiConfig.TITLE_ICON).clip(CircleShape).background(GlobeHopColors.action),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_gh_plane),
                        contentDescription = null,
                        modifier = Modifier.size(UiConfig.TITLE_GLYPH),
                        tint = PicoTheme.colorScheme.labelPrimaryLight,
                    )
                }
                Text(text = text, style = PicoTheme.typography.headlineLarge, maxLines = 1)
            }
        }
    }
}

private const val PROBE = "trip_title"
