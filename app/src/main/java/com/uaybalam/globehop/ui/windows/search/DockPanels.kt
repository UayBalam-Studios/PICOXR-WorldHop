package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.probeContainerSize

/**
 * What shows by the dock (D41), one at a time, in this order: the browser card (no app took a link), the date panel,
 * "Which airport?" ([candidates], from the globe), the airports matching what's typed, the recent searches while a
 * field is focused and empty, else the hint pill (a message, or the trip's status). It's one Augment on the dock's
 * plane, sized to what it holds: a SpatialPopup of the 96 dp dock would be cut to about the dock's height. Since D51 it
 * hangs under the dock, its top just below the dock's bottom ([anchor] is the dock's top), so nothing covers the globe
 * (the human, 2026-11-26: "The planet should look free, and no UI should appear in front"); D41 had it above the dock.
 * It isn't focusable, so a field keeps the keyboard while a list shows; pinches still reach its rows.
 */
@Composable
fun DockPanels(
    viewModel: SearchViewModel,
    anchor: NormalizedPoint3D,
    candidates: (@Composable () -> Unit)?,
    touring: Boolean = false,
) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val trip by viewModel.trip.collectAsStateWithLifecycle()
    val airports by viewModel.airports.collectAsStateWithLifecycle()
    val typing by viewModel.typing.collectAsStateWithLifecycle()
    val recents by viewModel.recents.collectAsStateWithLifecycle()
    val datesOpen by viewModel.datesOpen.collectAsStateWithLifecycle()
    val datesPassed by viewModel.datesPassed.collectAsStateWithLifecycle()
    val failedUrl by viewModel.failedUrl.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val fares by viewModel.fares.collectAsStateWithLifecycle()
    val shelfOpen by app.containers.shelfOpen.collectAsStateWithLifecycle()
    val shelf by app.landmarks.shelf.collectAsStateWithLifecycle()
    val editing = typing
    val suggestions = editing?.suggestions?.takeIf { editing.query.isNotBlank() }
    val recentsField = editing?.field?.takeIf { editing.query.isBlank() && recents.isNotEmpty() && !datesOpen }
    // A landmark city's name is the shelf's (D43): the airport data's isn't a display name (KUL is "Sepang").
    val hint =
        statusHint(viewModel.status(trip, airports, datesPassed, shelfOpen), settings.effectiveProvider(), fares) { iata ->
            shelf?.cityOf(iata)?.name ?: viewModel.airport(iata)?.displayCity ?: iata
        }?.takeIf { it.shownWithTour(touring) }
    val messageText = message?.let { stringResource(if (it == DockMessage.LINK_COPIED) R.string.link_copied else R.string.no_airports_here) }

    val panel: (@Composable () -> Unit)? =
        when {
            failedUrl != null -> {
                { BrowserFailureCard(onCopyLink = { viewModel.onCopyLink(context) }, onClose = viewModel::onDismissFailure) }
            }
            datesOpen -> {
                {
                    DatesPanel(
                        trip = trip,
                        today = app.clock.today(),
                        commands = viewModel.datesPanelCommands,
                        onTripType = viewModel::onTripType,
                        onPassengers = viewModel::onPassengers,
                        onCancel = { viewModel.onCloseDates(reason = "cancel") },
                        onConfirm = viewModel::onConfirmDates,
                    )
                }
            }
            candidates != null -> candidates
            editing != null && suggestions != null -> {
                { SuggestionList(editing.query, suggestions, viewModel::onSuggestionChosen) }
            }
            recentsField != null -> {
                { RecentsPanel(recents, viewModel::onRecentChosen) }
            }
            messageText != null -> {
                { HintPill(text = messageText, warning = false, ready = false) }
            }
            hint != null -> {
                { HintPill(text = hint.text, warning = hint.warning, ready = hint.ready, landmark = hint.landmark) }
            }
            else -> null
        }

    val hintKind =
        when {
            panel == null -> NONE
            failedUrl != null || datesOpen || candidates != null || suggestions != null || recentsField != null -> NONE
            message != null -> "message_" + message?.name?.lowercase()
            else -> hint?.kind ?: NONE
        }
    LaunchedEffect(hintKind) { if (hintKind != NONE) viewModel.onHintShown(hintKind) }
    LaunchedEffect(recentsField) { recentsField?.let { viewModel.onRecentsShown(it, recents.size) } }

    if (panel != null) {
        Augment(
            anchor = anchor,
            alignment = AugmentContentAlignment.TopCenter,
            offset = DpOffset3D(0.dp, scaled(UiConfig.DOCK_HEIGHT + UiConfig.DOCK_PANEL_GAP), 0.dp),
            cornerRadius = scaled(panelCorner(failedUrl != null || datesOpen)),
            enableMaterialBackground = false,
            focusable = false,
        ) {
            DockScaled { Box(modifier = Modifier.probeContainerSize(PANELS_PROBE)) { panel() } }
        }
    }
}

private fun panelCorner(card: Boolean): Dp = if (card) UiConfig.DATES_PANEL_CORNER else UiConfig.DOCK_LIST_CORNER

private const val NONE = "none"
private const val PANELS_PROBE = "dock_panels"
