package com.uaybalam.worldhop.ui.windows.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.fares.FareFormat
import com.uaybalam.worldhop.core.links.FlightProvider
import com.uaybalam.worldhop.core.trip.BlockReason
import com.uaybalam.worldhop.domain.FareState
import com.uaybalam.worldhop.domain.SearchStatus
import com.uaybalam.worldhop.platform.LocalAppLocale
import com.uaybalam.worldhop.ui.common.nameRes
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.darkPanel
import java.util.Locale

/**
 * What the hint pill says (D41): the sentence, its [kind] for the `hint` EVT, and its icon: a [warning], the check when
 * [ready] (or a destination set), or the [landmark] columns for the shelf's prompt (D43).
 */
data class HintLine(val text: String, val kind: String, val warning: Boolean, val ready: Boolean, val landmark: Boolean = false) {
    /**
     * Whether the pill shows while a first-flight tour card does (D44): the card says what to do next, so only a warning
     * (the same airport twice, dates that passed) still shows.
     */
    fun shownWithTour(touring: Boolean): Boolean = !touring || warning
}

/**
 * The trip's status (UI-05), the dock's hint since D41: what's missing, in FR-04's order, or Ready. After a recent
 * search whose dates had passed, FR-19's line replaces "Choose your dates." When Ready with fares on, it follows the
 * [fares] of the last Search (D27, D28): "Finding fares…", then the cheapest fare and Google's price level; with fares
 * off, it names the Settings provider that Search opens. While the airports load, there's nothing to say yet. With
 * To chosen first, it names [cityName] of it and asks for From (board 24); with the shelf showing and no airport yet,
 * it points at the shelf (board 21). Offline ([live] false, D57), Ready says what Save plan does.
 */
@Composable
fun statusHint(status: SearchStatus, provider: FlightProvider, fares: FareState, live: Boolean, cityName: (String) -> String): HintLine? =
    when (status) {
        SearchStatus.Loading -> null
        SearchStatus.ShelfPrompt -> HintLine(stringResource(R.string.status_shelf_prompt), "shelf_prompt", warning = false, ready = false, landmark = true)
        is SearchStatus.DestinationSet ->
            HintLine(stringResource(R.string.status_destination_set, cityName(status.to)), "destination_set", warning = false, ready = true)
        SearchStatus.DataFailed -> HintLine(stringResource(R.string.data_failed), "data_failed", warning = true, ready = false)
        SearchStatus.Ready ->
            if (!live) {
                HintLine(stringResource(R.string.status_ready_offline), "ready_offline", warning = false, ready = true)
            } else {
                val failed = fares is FareState.Failed
                HintLine(readyLine(stringResource(provider.nameRes()), fares), fareKind(fares), warning = failed, ready = !failed)
            }
        SearchStatus.DatesPassed -> HintLine(stringResource(R.string.dates_passed), "dates_passed", warning = true, ready = false)
        is SearchStatus.Blocked ->
            HintLine(
                stringResource(
                    when (status.reason) {
                        BlockReason.NO_FROM -> R.string.status_no_from
                        BlockReason.NO_TO -> R.string.status_no_to
                        BlockReason.SAME_AIRPORT -> R.string.status_same_airport
                        BlockReason.NO_DEPARTURE -> R.string.status_no_departure
                        BlockReason.DEPARTURE_PAST -> R.string.status_departure_past
                        BlockReason.TOO_FAR_AHEAD -> R.string.status_too_far_ahead
                        BlockReason.NO_RETURN -> R.string.status_no_return
                        BlockReason.RETURN_BEFORE_DEPARTURE -> R.string.status_return_before_departure
                    },
                ),
                kind = "blocked_" + status.reason.name.lowercase(Locale.ROOT),
                // A trip still missing its airports or dates isn't wrong yet: only the conflicts warn.
                warning = status.reason in WARNING_REASONS,
                ready = false,
            )
    }

private val WARNING_REASONS =
    setOf(BlockReason.SAME_AIRPORT, BlockReason.DEPARTURE_PAST, BlockReason.TOO_FAR_AHEAD, BlockReason.RETURN_BEFORE_DEPARTURE)

private fun fareKind(fares: FareState): String =
    when (fares) {
        FareState.Off -> "ready"
        FareState.Idle -> "ready_fares"
        is FareState.Loading -> "finding"
        is FareState.Failed -> "fares_failed"
        is FareState.Ready -> "fares"
    }

/**
 * The hint pill (D41, docs/ui/mockups/V2Dock): one line above the dock, a coral warning for a conflict, the check
 * when the trip is ready, its tint the dock's popup panel.
 */
@Composable
fun HintPill(text: String, warning: Boolean, ready: Boolean, landmark: Boolean = false) {
    Row(
        modifier =
            Modifier.height(UiConfig.DOCK_HINT_HEIGHT)
                .darkPanel(UiConfig.DOCK_HINT_HEIGHT / 2, GlobeHopColors.popupPanel)
                .padding(start = UiConfig.DOCK_HINT_PADDING_START, end = UiConfig.DOCK_HINT_PADDING_END),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            warning -> HintIcon(R.drawable.ic_gh_warning, PicoTheme.colorScheme.error)
            ready -> HintIcon(R.drawable.ic_gh_check, GlobeHopColors.activeField)
            landmark -> HintIcon(R.drawable.ic_gh_landmark, GlobeHopColors.activeField)
        }
        Text(text = text, style = PicoTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HintIcon(icon: Int, tint: androidx.compose.ui.graphics.Color) {
    Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(UiConfig.DOCK_HINT_ICON), tint = tint)
}

/**
 * Ready: with fares on (D28), what Search flights does, then the search's progress and its cheapest fare; with fares
 * off, that Search opens the Settings provider in the browser.
 */
@Composable
private fun readyLine(provider: String, fares: FareState): String =
    when (fares) {
        FareState.Off -> stringResource(R.string.status_ready, provider)
        FareState.Idle -> stringResource(R.string.status_ready_fares)
        is FareState.Loading -> stringResource(R.string.status_finding)
        is FareState.Failed -> stringResource(R.string.status_fares_failed)
        is FareState.Ready -> {
            val cheapest = fares.result.cheapest
            val level = fares.result.priceLevel
            when {
                cheapest == null -> stringResource(R.string.status_fares_none)
                level == null -> stringResource(R.string.status_fares, FareFormat.money(cheapest, fares.query.currency, LocalAppLocale.current.locale))
                else ->
                    stringResource(
                        R.string.status_fares_level,
                        FareFormat.money(cheapest, fares.query.currency, LocalAppLocale.current.locale),
                        stringResource(level.nameRes()),
                    )
            }
        }
    }
