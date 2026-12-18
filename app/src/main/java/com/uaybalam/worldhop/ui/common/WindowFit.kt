package com.uaybalam.worldhop.ui.common

import android.os.SystemClock
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.isSpecified
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.log.GhLog
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A planar window that takes its content's height (the picks window, D56; the human, 2026-11-29: "This screen might
 * need to dynamically change height based on how many entries are in the results"). It goes on the content, inside a
 * root that fills the window.
 *
 * The content is laid out at its own height, from [min] to [max] (past which it must scroll), whatever the window's
 * height is now, and [onHeight] hands that height to the window's `Modifier.windowConstraints` (min = max), which
 * sizes a ContentSize WindowContainer (`WindowContainerConstraintsScope`), as the globe's volume follows its level. The
 * window's root is measured at the window's actual size, which follows a new constraint a few frames later
 * (`globe_volume` → `globe_volume_size`).
 *
 * Until the window has the content's height, the content is drawn transparent: a system window resized to new content
 * shows its old picture scaled into the new size for a few frames (Chupi's box, 2026-11-29), so the scaled frame holds
 * only the window's panel, never squeezed text. If the window hasn't taken the height within [waitMs], the content
 * shows anyway (`window_fit_late`).
 *
 * EVT: `window_fit id want_dp window_dp` (each new height), `window_size id h_dp ms` (the window's height changed;
 * ms since the last ask) and `window_fit_late id want_dp window_dp`.
 */
fun Modifier.fitWindowHeight(id: String, min: Dp, max: Dp, waitMs: Long, onHeight: (Dp) -> Unit): Modifier =
    composed {
        val density = LocalDensity.current
        val fit = remember { WindowFit() }
        var wanted by remember { mutableStateOf(Dp.Unspecified) }
        var late by remember { mutableStateOf(false) }
        LaunchedEffect(wanted) {
            late = false
            if (!wanted.isSpecified) return@LaunchedEffect
            delay(waitMs)
            late = true
            if (!fit.settled) GhLog.evt("window_fit_late", "id" to id, "want_dp" to wanted.rounded(), "window_dp" to density.dp(fit.windowNowPx))
        }
        onSizeChanged { size ->
            // The window's height: this node is as tall as the root that fills the window.
            if (size.height <= 0) return@onSizeChanged
            if (fit.reportedPx > 0 && fit.reportedPx != size.height) {
                GhLog.evt("window_size", "id" to id, "h_dp" to density.dp(size.height), "ms" to SystemClock.uptimeMillis() - fit.askedAtMs)
            }
            fit.reportedPx = size.height
        }
            .layout { measurable, constraints ->
                val maxPx = max.roundToPx()
                val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = maxPx))
                val target = placeable.height.coerceIn(min.roundToPx(), maxPx)
                val window = if (constraints.hasBoundedHeight) constraints.maxHeight else target
                val settled = abs(target - window) <= UiConfig.FIT_TOLERANCE.roundToPx()
                fit.windowNowPx = window
                fit.settled = settled
                layout(placeable.width, window) { placeable.placeWithLayer(0, 0) { alpha = if (settled || late) 1f else 0f } }
            }
            .onSizeChanged { size ->
                // The content's own height, at most max.
                val height = with(density) { size.height.toDp() }.coerceIn(min, max)
                if (wanted.isSpecified && abs((height - wanted).value) <= UiConfig.FIT_TOLERANCE.value) return@onSizeChanged
                GhLog.evt("window_fit", "id" to id, "want_dp" to height.rounded(), "window_dp" to density.dp(fit.windowNowPx))
                fit.askedAtMs = SystemClock.uptimeMillis()
                wanted = height
                onHeight(height)
            }
    }

/** What the layout pass saw last (the window's height now, and whether the content fits it), for the EVTs. */
private class WindowFit {
    var windowNowPx = 0
    var settled = true
    var reportedPx = 0
    var askedAtMs = 0L
}

private fun Dp.rounded(): Int = value.roundToInt()

private fun Density.dp(px: Int): Int = px.toDp().rounded()
