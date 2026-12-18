package com.uaybalam.worldhop.ui.windows.fares

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.CircularProgressIndicator
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.IconButtonDefaults
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.LocalSnackbarHostState
import com.pico.spatial.ui.design.windows.SnackbarDuration
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.fares.FareFormat
import com.uaybalam.worldhop.core.fares.FareOption
import com.uaybalam.worldhop.core.fares.FareQuery
import com.uaybalam.worldhop.core.fares.FareResult
import com.uaybalam.worldhop.core.saved.SavedTrips
import com.uaybalam.worldhop.core.trip.TripType
import com.uaybalam.worldhop.data.fares.FareFailure
import com.uaybalam.worldhop.data.fares.LogoCache
import com.uaybalam.worldhop.domain.FareState
import com.uaybalam.worldhop.platform.ContainerIds
import com.uaybalam.worldhop.platform.LocalAppContainer
import com.uaybalam.worldhop.platform.LocalAppLocale
import com.uaybalam.worldhop.platform.RightSpot
import com.uaybalam.worldhop.ui.common.ContainerLifecycle
import com.uaybalam.worldhop.ui.common.nameRes
import com.uaybalam.worldhop.ui.common.probeContainerSize
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.GlobeHopFonts
import com.uaybalam.worldhop.ui.theme.darkPanel
import com.uaybalam.worldhop.ui.theme.showBrand
import com.uaybalam.worldhop.ui.windows.search.DatesOverWindow
import com.uaybalam.worldhop.ui.windows.trips.listSeparator
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * The fares window (D28), right of SearchWindow and opened by Search flights: the route, the trip type and its
 * cheapest fare, then one row per itinerary with its airline's logo (LogoCache). A row opens that itinerary on Google
 * Flights: a round trip's outbound with its return flights, or a one-way trip's booking page. While the search runs it
 * shows progress; with no fares or a failure it offers the Settings provider's site instead. The window draws the
 * mockups' dark panel instead of PICO's glass (D34).
 */
@Composable
fun FaresWindow(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val viewModel = remember { FaresViewModel(app) }
    DisposableEffect(viewModel) {
        viewModel.start()
        onDispose { viewModel.dispose() }
    }
    val fares by viewModel.fares.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val savedTrips by viewModel.savedTrips.collectAsStateWithLifecycle()
    val locale = LocalAppLocale.current.locale
    val provider = stringResource(settings.effectiveProvider().nameRes())

    ContainerLifecycle(container = ContainerIds.FARES, onShown = app.containers::onFaresShown, onGone = app.containers::onFaresGone)
    DatesOverWindow(RightSpot.FARES)
    // FR-32: a full list refuses Save, and this window says so.
    val snack = LocalSnackbarHostState.current
    val resources = LocalResources.current
    LaunchedEffect(viewModel) {
        viewModel.saveRefused.collect { count ->
            val message = resources.getQuantityString(R.plurals.trips_full, count, count)
            snack.showBrand(message = message, duration = SnackbarDuration.custom(UiConfig.TRIPS_MESSAGE_MS))
        }
    }

    Column(
        modifier = modifier.fillMaxSize().darkPanel().probeContainerSize(ContainerIds.FARES).padding(UiConfig.FARES_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.FARES_GAP),
    ) {
        when (val state = fares) {
            is FareState.Loading -> FaresHeader(state.query, stringResource(R.string.fares_finding), loading = true)
            is FareState.Ready -> {
                FaresHeader(state.query, title(state.query, state.result, locale), loading = false)
                if (state.result.options.isEmpty()) {
                    Fallback(stringResource(R.string.fares_none_detail), provider) { viewModel.onOpenInBrowser(context) }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        itemsIndexed(state.result.options) { index, option ->
                            val saved = SavedTrips.find(savedTrips, state.query, option)
                            FareRow(
                                option = option,
                                currency = state.query.currency,
                                locale = locale,
                                logos = viewModel.logos,
                                saved = saved != null,
                                onOpen = { viewModel.onFare(context, index) },
                                onSave = {
                                    if (saved != null) {
                                        viewModel.onOpenSaved(context, saved.id)
                                    } else {
                                        viewModel.onSave(context, index)
                                    }
                                },
                            )
                        }
                    }
                }
            }
            is FareState.Failed -> {
                FaresHeader(state.query, stringResource(R.string.fares_failed), loading = false)
                Fallback(stringResource(failureRes(state.failure)), provider) { viewModel.onOpenInBrowser(context) }
            }
            FareState.Idle, FareState.Off -> Text(text = stringResource(R.string.fares_idle), style = PicoTheme.typography.bodyLarge)
        }
    }
}

/** "LAX → KUL · Round-trip prices" over the title, with a progress indicator while the search runs. */
@Composable
private fun FaresHeader(query: FareQuery, title: String, loading: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            val trip = query.link
            val tripType = stringResource(if (trip.tripType == TripType.ROUND_TRIP) R.string.fares_round_trip else R.string.fares_one_way)
            Text(text = stringResource(R.string.fares_caption, trip.from, trip.to, tripType), style = PicoTheme.typography.bodySmall)
            Text(text = title, style = PicoTheme.typography.titleLarge)
        }
        if (loading) CircularProgressIndicator(modifier = Modifier.size(UiConfig.ICON))
    }
}

/** "From $2,963, a low price", or "No fares found". */
@Composable
private fun title(query: FareQuery, result: FareResult, locale: Locale): String {
    val cheapest = result.cheapest ?: return stringResource(R.string.fares_none)
    val money = FareFormat.money(cheapest, query.currency, locale)
    val level = result.priceLevel ?: return stringResource(R.string.fares_from, money)
    return stringResource(R.string.fares_from_level, money, stringResource(level.nameRes()))
}

/** Why there's nothing to list, and a way to the trip on the Settings provider's site. */
@Composable
private fun Fallback(message: String, provider: String, onOpen: () -> Unit) {
    Text(text = message, style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary)
    Button(
        onClick = onOpen,
        shape = RoundedCornerShape(UiConfig.FIELD_CORNER),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
    ) {
        Text(text = stringResource(R.string.fares_open_provider, provider))
    }
}

private fun failureRes(failure: FareFailure): Int =
    when (failure) {
        FareFailure.UNAUTHORIZED -> R.string.fares_failed_key
        FareFailure.RATE_LIMITED -> R.string.fares_failed_limit
        FareFailure.TIMEOUT, FareFailure.OFFLINE -> R.string.fares_failed_network
        FareFailure.HTTP, FareFailure.PARSE, FareFailure.API -> R.string.fares_failed_service
    }

/**
 * One itinerary: its logo, "Volaris · Nonstop", "8:05 AM – 2:40 PM · 3 h 35 m" over its flight numbers in DM Mono (D3),
 * then "$142" and Save (UI-31); a click on the row opens the flight. The flight numbers tell apart look-alike
 * itineraries, which Google lists separately when only a connecting flight differs. The price is set like the
 * mockups' (PickFlights, a trip card): the title role in the primary label, not the ListItem's dim trailing text.
 */
@Composable
private fun FareRow(
    option: FareOption,
    currency: String,
    locale: Locale,
    logos: LogoCache,
    saved: Boolean,
    onOpen: () -> Unit,
    onSave: () -> Unit,
) {
    val stops =
        if (option.stops == 0) {
            stringResource(R.string.fare_nonstop)
        } else {
            pluralStringResource(R.plurals.fare_stops, option.stops, option.stops)
        }
    val openLabel = stringResource(R.string.fare_open)
    ListItem(
        headlineContent = {
            Text(
                text = stringResource(R.string.fare_row_headline, option.airlines.joinToString(listSeparator()), stops),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = Modifier.fillMaxWidth().clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen),
        supportingContent = {
            Column {
                Text(text = schedule(option, locale), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (option.flightNumbers.isNotEmpty()) {
                    Text(text = flightNumbers(option), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        },
        leadingContent = { FareLogo(option.logoUrl, logos) },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                option.price?.let {
                    Text(
                        text = FareFormat.money(it, currency, locale),
                        style = PicoTheme.typography.titleSmall,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )
                }
                SaveButton(saved, onSave)
            }
        },
    )
}

/** UI-31: the outline bookmark saves the row; a saved row's filled one, in the accent, opens its trip. */
@Composable
private fun SaveButton(saved: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        size = IconButtonDefaults.iconButtonSize(UiConfig.MIN_TARGET),
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
    ) {
        if (saved) {
            Icon(
                painter = painterResource(R.drawable.ic_gh_bookmark_filled),
                contentDescription = stringResource(R.string.saved_open),
                tint = GlobeHopColors.activeField,
            )
        } else {
            Icon(painter = painterResource(R.drawable.ic_gh_bookmark), contentDescription = stringResource(R.string.save_trip))
        }
    }
}

/** "AM 179, AF 175, AF 1886" in DM Mono, like the IATA codes elsewhere (D3); the Trips window shows them too. */
internal fun flightNumbers(option: FareOption): AnnotatedString =
    buildAnnotatedString {
        withStyle(SpanStyle(fontFamily = GlobeHopFonts.mono)) { append(option.flightNumbers.joinToString(", ")) }
    }

/**
 * The airline's logo once LogoCache has it; a blank of the same size until then, or when there's none. The Trips
 * window's Flights card shows it too.
 */
@Composable
internal fun FareLogo(url: String?, logos: LogoCache) {
    val logo by produceState(initialValue = url?.let(logos::cached), url) { value = url?.let { logos.load(it) } }
    val bitmap = logo
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.size(UiConfig.FARE_LOGO))
    } else {
        Spacer(modifier = Modifier.size(UiConfig.FARE_LOGO))
    }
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
