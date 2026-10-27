package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.CircularProgressIndicator
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.Subwindow
import com.pico.spatial.ui.design.windows.SubwindowPlacement
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.fares.FareFormat
import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.FareResult
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.domain.FareState
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The fares beside SearchWindow (D27): a Subwindow on its left (360 dp wide, the bar's height; SettingsWindow opens on
 * the right, and the emulator put the default placement there too) while the trip is ready and fares are loading or
 * loaded. The header names the trip type and its cheapest
 * fare; each row is one itinerary: airline and stops, times and duration, then its price. Rows only inform: Search
 * flights books.
 */
@Composable
fun FaresPanel(fares: FareState) {
    val query =
        when (fares) {
            is FareState.Loading -> fares.query
            is FareState.Ready -> fares.query
            else -> return
        }
    val result = (fares as? FareState.Ready)?.result
    val locale = Locale.getDefault()
    Subwindow(placement = SubwindowPlacement.Left) {
        Column(
            modifier = Modifier.fillMaxSize().padding(UiConfig.FARES_PADDING),
            verticalArrangement = Arrangement.spacedBy(UiConfig.FARES_GAP),
        ) {
            FaresHeader(query, result, locale)
            if (result != null) {
                LazyColumn { items(result.options) { FareRow(it, query.currency, locale) } }
            }
        }
    }
}

@Composable
private fun FaresHeader(query: FareQuery, result: FareResult?, locale: Locale) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            val tripType = if (query.link.tripType == TripType.ROUND_TRIP) R.string.fares_round_trip else R.string.fares_one_way
            Text(text = stringResource(tripType), style = PicoTheme.typography.bodySmall)
            val cheapest = result?.cheapest
            Text(
                text =
                    when {
                        result == null -> stringResource(R.string.fares_finding)
                        cheapest == null -> stringResource(R.string.fares_none)
                        else -> stringResource(R.string.fares_from, FareFormat.money(cheapest, query.currency, locale))
                    },
                style = PicoTheme.typography.titleLarge,
            )
        }
        if (result == null) CircularProgressIndicator(modifier = Modifier.size(UiConfig.ICON))
    }
}

/** One itinerary: "Volaris · Nonstop", "8:05 AM – 2:40 PM · 3 h 35 m", "$142". */
@Composable
private fun FareRow(option: FareOption, currency: String, locale: Locale) {
    val stops =
        if (option.stops == 0) {
            stringResource(R.string.fare_nonstop)
        } else {
            pluralStringResource(R.plurals.fare_stops, option.stops, option.stops)
        }
    ListItem(
        headlineContent = {
            Text(
                text = stringResource(R.string.fare_row_headline, option.airlines.joinToString(", "), stops),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = { Text(text = schedule(option, locale), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        trailingContent = { option.price?.let { Text(text = FareFormat.money(it, currency, locale)) } },
    )
}

/** The local departure and arrival times, "+1" when it lands a day later, and the trip's length. */
@Composable
private fun schedule(option: FareOption, locale: Locale): String {
    val clock = remember(locale) { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale) }
    val hours = option.minutes / MINUTES_PER_HOUR
    val duration =
        if (hours > 0) {
            stringResource(R.string.fare_duration_hm, hours, option.minutes % MINUTES_PER_HOUR)
        } else {
            stringResource(R.string.fare_duration_m, option.minutes)
        }
    val departure = option.departure ?: return duration
    val arrival = option.arrival ?: return duration
    val days = ChronoUnit.DAYS.between(departure.toLocalDate(), arrival.toLocalDate()).toInt()
    val times =
        if (days > 0) {
            stringResource(R.string.fare_times_next_day, departure.format(clock), arrival.format(clock), days)
        } else {
            stringResource(R.string.fare_times, departure.format(clock), arrival.format(clock))
        }
    return stringResource(R.string.fare_row_supporting, times, duration)
}

private const val MINUTES_PER_HOUR = 60
