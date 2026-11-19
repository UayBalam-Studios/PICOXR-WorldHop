package com.uaybalam.globehop.ui.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.ui.theme.GlobeHopColors

/**
 * The first-flight tour's highlight on a dock control (D44, boards 26–28): a Cobalt Light halo [UiConfig.TOUR_HALO]
 * around it, behind it, with [corner] its own corner. A fill, in place of the boards' outline and glow (verifier R10).
 * Put it before the control's own clip, so the clip doesn't cut it.
 */
fun Modifier.tourHalo(on: Boolean, corner: Dp): Modifier =
    if (!on) {
        this
    } else {
        drawBehind {
            val spread = UiConfig.TOUR_HALO.toPx()
            drawRoundRect(
                color = GlobeHopColors.tourHalo,
                topLeft = Offset(-spread, -spread),
                size = Size(size.width + 2 * spread, size.height + 2 * spread),
                cornerRadius = CornerRadius(corner.toPx() + spread),
            )
        }
    }
