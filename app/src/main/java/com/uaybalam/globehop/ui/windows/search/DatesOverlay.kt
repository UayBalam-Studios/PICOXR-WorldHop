package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.globe.TourLayout
import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.domain.DatesSession
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.DatesSpot
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.platform.RightSpot
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.volumes.globe.anchorIn

/**
 * The date panel over [spot]'s window, the one on the globe's right (the human, 2026-11-29): an Augment of that window, so
 * it goes wherever the window is moved, DATES_PANEL_LIFT in front of it (PICO's depth for an Augment before its window). In
 * the middle of the landmark shelf, the preview or the results; at the left of Trips, which is far wider, so it stays near
 * the globe. Each of those windows calls this; it shows in the one that's there.
 */
@Composable
fun DatesOverWindow(spot: RightSpot) {
    val app = LocalAppContainer.current
    val open by app.dates.open.collectAsStateWithLifecycle()
    if (!open || datesSpot(app) != spot) return
    val left = spot == RightSpot.TRIPS
    Augment(
        // A window's plane is at z 0; a volume's front at z 1.
        anchor = NormalizedPoint3D(if (left) 0f else HALF, HALF, if (spot == RightSpot.PREVIEW) 1f else 0f),
        alignment = if (left) AugmentContentAlignment.CenterLeft else AugmentContentAlignment.Center,
        offset = DpOffset3D(if (left) UiConfig.DATES_PANEL_INSET else 0.dp, 0.dp, UiConfig.DATES_PANEL_LIFT),
        cornerRadius = UiConfig.DATES_PANEL_CORNER,
        enableMaterialBackground = false,
        focusable = false,
    ) {
        Dates(app, at = spot.code)
    }
}

/**
 * The date panel beside the globe while no window is on its right: where the walk-through's cards sit (`:core`'s
 * TourLayout), off the globe at the Globe level, drawn at DOCK_SCALE like the globe's other Augments.
 */
@Composable
fun DatesBesideGlobe(level: Int, volumeM: Double) {
    val app = LocalAppContainer.current
    val open by app.dates.open.collectAsStateWithLifecycle()
    if (!open || datesSpot(app) != null) return
    val converter = LocalPhysicalLengthConverter.current
    fun meters(dp: Dp): Double = converter.dpToLength(scaled(dp), LengthUnit.Meters).toDouble()
    val layout = remember { TourLayout() }
    Augment(
        anchor = layout.beside(level, meters(UiConfig.DATES_PANEL_WIDTH)).point.anchorIn(volumeM),
        alignment = AugmentContentAlignment.CenterLeft,
        offset = DpOffset3D(0.dp, 0.dp, 0.dp),
        cornerRadius = scaled(UiConfig.DATES_PANEL_CORNER),
        enableMaterialBackground = false,
        focusable = false,
    ) {
        DockScaled { Dates(app, at = AT_GLOBE) }
    }
}

/** The window on the globe's right the panel shows over, or null when there's none. */
@Composable
private fun datesSpot(app: AppContainer): RightSpot? {
    val fares by app.containers.faresOpen.collectAsStateWithLifecycle()
    val trips by app.containers.tripsOpen.collectAsStateWithLifecycle()
    val shelf by app.containers.shelfOpen.collectAsStateWithLifecycle()
    val preview by app.containers.previewOpen.collectAsStateWithLifecycle()
    val picks by app.containers.picksOpen.collectAsStateWithLifecycle()
    return DatesSpot.over(
        buildSet {
            if (fares) add(RightSpot.FARES)
            if (trips) add(RightSpot.TRIPS)
            if (shelf) add(RightSpot.SHELF)
            if (preview) add(RightSpot.PREVIEW)
            if (picks) add(RightSpot.PICKS)
        },
    )
}

@Composable
private fun Dates(app: AppContainer, at: String) {
    val trip by app.tripRepository.state.collectAsStateWithLifecycle()
    LaunchedEffect(at) { GhLog.evt("dates_shown", "at" to at) }
    Box(modifier = Modifier.probeContainerSize(PROBE)) {
        DatesPanel(
            trip = trip,
            today = app.clock.today(),
            commands = app.dates.commands,
            onTripType = { app.tripRepository.dispatch(TripAction.SetTripType(it)) },
            onPassengers = { app.tripRepository.dispatch(TripAction.SetPassengers(it)) },
            onCancel = { app.dates.close(DatesSession.REASON_CANCEL) },
            onConfirm = app.dates::confirm,
        )
    }
}

private const val HALF = 0.5f
private const val AT_GLOBE = "globe"
private const val PROBE = "dates"
