package com.uaybalam.worldhop.ui.volumes.globe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.globe.GlobeLayout
import com.uaybalam.worldhop.ui.common.probeContainerSize
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.darkPanel
import com.uaybalam.worldhop.ui.windows.search.DockScaled
import com.uaybalam.worldhop.ui.windows.search.scaled

/**
 * The note that Chupi went for a walk (the human, 2026-11-29), while Chupi should be on the scene and isn't: an Augment
 * of the globe beside the controls column, its pointer on Talk to Chupi. [anchor] is the column's (its right edge, at
 * its middle) and [buttonY] how far below that the button's middle is. It goes left of the column, off the globe, where
 * that stays within PICO's 42° (`:core`'s GlobeLayout), else right of it. It isn't focusable, so a field keeps the
 * keyboard, and it blocks nothing. PICO's own tooltip (`Modifier.tooltip`) shows only after a 1.5 s hover, so it can't
 * announce anything. [onShown] hears which side it's on.
 */
@Composable
fun ChupiTipAugment(level: Int, anchor: NormalizedPoint3D, buttonY: Dp, onShown: (left: Boolean) -> Unit) {
    val converter = LocalPhysicalLengthConverter.current
    fun meters(dp: Dp): Double = converter.dpToLength(scaled(dp), LengthUnit.Meters).toDouble()
    val layout = remember { GlobeLayout() }
    val reach = UiConfig.CHUPI_TIP_GAP + UiConfig.TOUR_POINTER_WIDTH + UiConfig.CHUPI_TIP_WIDTH
    val left = layout.noteFitsLeftOfColumn(level, meters(UiConfig.COLUMN_WIDTH), meters(reach))
    LaunchedEffect(left) { onShown(left) }
    // A new side is a new Augment: its alignment is set when it's created.
    key(left) {
        Augment(
            anchor = anchor,
            alignment = if (left) AugmentContentAlignment.CenterRight else AugmentContentAlignment.CenterLeft,
            offset = DpOffset3D(if (left) -scaled(UiConfig.COLUMN_WIDTH + UiConfig.CHUPI_TIP_GAP) else scaled(UiConfig.CHUPI_TIP_GAP), buttonY, 0.dp),
            cornerRadius = scaled(UiConfig.CHUPI_TIP_CORNER),
            enableMaterialBackground = false,
            focusable = false,
        ) {
            DockScaled {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!left) Pointer(POINTS_LEFT)
                    Column(
                        modifier =
                            Modifier.width(UiConfig.CHUPI_TIP_WIDTH)
                                .darkPanel(UiConfig.CHUPI_TIP_CORNER, GlobeHopColors.popupPanel)
                                .probeContainerSize(PROBE)
                                .padding(UiConfig.CHUPI_TIP_PADDING)
                                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                        verticalArrangement = Arrangement.spacedBy(UiConfig.CHUPI_TIP_TEXT_GAP),
                    ) {
                        Text(text = stringResource(R.string.chupi_tip_title), style = PicoTheme.typography.bodyMediumMultiline)
                        Text(
                            text = stringResource(R.string.chupi_tip_body, stringResource(R.string.chupi_button)),
                            style = PicoTheme.typography.bodyMediumMultiline,
                            color = PicoTheme.colorScheme.labelSecondary,
                        )
                    }
                    if (left) Pointer(POINTS_RIGHT)
                }
            }
        }
    }
}

@Composable
private fun Pointer(shape: GenericShape) {
    Box(modifier = Modifier.size(UiConfig.TOUR_POINTER_WIDTH, UiConfig.TOUR_POINTER_HEIGHT).background(GlobeHopColors.popupPanel, shape))
}

private val POINTS_LEFT =
    GenericShape { size, _ ->
        moveTo(size.width, 0f)
        lineTo(0f, size.height / 2)
        lineTo(size.width, size.height)
        close()
    }

private val POINTS_RIGHT =
    GenericShape { size, _ ->
        moveTo(0f, 0f)
        lineTo(size.width, size.height / 2)
        lineTo(0f, size.height)
        close()
    }

private const val PROBE = "chupi_tip"
