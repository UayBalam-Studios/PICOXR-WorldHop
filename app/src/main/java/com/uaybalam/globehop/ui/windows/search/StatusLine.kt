package com.uaybalam.globehop.ui.windows.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.fares.FareFormat
import com.uaybalam.globehop.core.fares.PriceLevel
import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.trip.BlockReason
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.SearchStatus
import com.uaybalam.globehop.ui.common.nameRes
import java.util.Locale

/**
 * The status line (UI-05): what's missing, in FR-04's order, or Ready with the Settings provider's name. After a
 * recent search whose dates had passed, FR-19's line replaces "Choose your dates." When Ready, it leads with the
 * [fares] (D27): "Finding fares…" while they load, then the cheapest fare and Google's price level.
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

/** Ready, led by the fares when they're loading or loaded; plain Ready when they're off or failed. */
@Composable
private fun readyLine(provider: String, fares: FareState): String {
    if (fares is FareState.Loading) return stringResource(R.string.status_ready_finding, provider)
    val ready = fares as? FareState.Ready ?: return stringResource(R.string.status_ready, provider)
    val cheapest = ready.result.cheapest ?: return stringResource(R.string.status_ready, provider)
    val money = FareFormat.money(cheapest, ready.query.currency, Locale.getDefault())
    val level = ready.result.priceLevel ?: return stringResource(R.string.status_ready_fare, money, provider)
    return stringResource(R.string.status_ready_fare_level, money, stringResource(levelRes(level)), provider)
}

private fun levelRes(level: PriceLevel): Int =
    when (level) {
        PriceLevel.LOW -> R.string.fare_level_low
        PriceLevel.TYPICAL -> R.string.fare_level_typical
        PriceLevel.HIGH -> R.string.fare_level_high
    }
