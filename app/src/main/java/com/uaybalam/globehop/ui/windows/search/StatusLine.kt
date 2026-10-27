package com.uaybalam.globehop.ui.windows.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.fares.FareFormat
import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.trip.BlockReason
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.SearchStatus
import com.uaybalam.globehop.ui.common.nameRes
import java.util.Locale

/**
 * The status line (UI-05): what's missing, in FR-04's order, or Ready. After a recent search whose dates had passed,
 * FR-19's line replaces "Choose your dates." When Ready with fares on, it follows the [fares] of the last Search
 * (D27, D28): "Finding fares…", then the cheapest fare and Google's price level; with fares off, it names the Settings
 * provider that Search opens.
 */
@Composable
fun StatusLine(status: SearchStatus, provider: FlightProvider, fares: FareState, modifier: Modifier = Modifier) {
    val text =
        when (status) {
            SearchStatus.Loading -> stringResource(R.string.loading_airports)
            SearchStatus.DataFailed -> stringResource(R.string.data_failed)
            SearchStatus.Ready -> readyLine(stringResource(provider.nameRes()), fares)
            SearchStatus.DatesPassed -> stringResource(R.string.dates_passed)
            is SearchStatus.Blocked ->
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
                )
        }
    Text(
        text = text,
        modifier = modifier,
        style = PicoTheme.typography.bodyLarge,
        color = PicoTheme.colorScheme.labelSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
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
                level == null -> stringResource(R.string.status_fares, FareFormat.money(cheapest, fares.query.currency, Locale.getDefault()))
                else ->
                    stringResource(
                        R.string.status_fares_level,
                        FareFormat.money(cheapest, fares.query.currency, Locale.getDefault()),
                        stringResource(level.nameRes()),
                    )
            }
        }
    }
