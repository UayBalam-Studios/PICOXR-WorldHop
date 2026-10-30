package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonChip
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.ChipsDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.IconButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.menu.Menu
import com.pico.spatial.ui.design.menu.MenuItem
import com.pico.spatial.ui.design.windows.LocalSnackbarHostState
import com.pico.spatial.ui.design.windows.SnackbarDuration
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.TripConfig
import com.uaybalam.globehop.core.globe.GlobeMessage
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.SearchStatus
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.showBrand
import com.uaybalam.globehop.ui.theme.OnSystemGlass
import com.uaybalam.globehop.ui.theme.darkPanel
import kotlinx.coroutines.launch

/**
 * SearchWindow (SP-01, UI-01–UI-06, UI-10), laid out as in docs/ui/02–06: the trip-type and passenger menus, the
 * recent searches, the airport fields with their suggestions, swap, the dates, Search flights, the status line and,
 * while GlobeVolume is closed, the "Show globe" button. The date buttons open the date panel (DatesPanel), and the
 * rest of the bar is disabled while it's open. With fares on, Search flights shows them in the fares window to the
 * bar's right (D28); without, it opens the browser. It reads the app-scoped trip, so a globe pick shows here at once.
 * One-line messages, the globe's included, show as snacks here (SP-07). Its glass is off, and it draws the mockups'
 * dark panel (D34).
 */
@Composable
fun SearchWindow(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val viewModel = remember { SearchViewModel(app) }
    DisposableEffect(viewModel) {
        viewModel.start()
        onDispose { viewModel.dispose() }
    }
    val trip by viewModel.trip.collectAsStateWithLifecycle()
    val airports by viewModel.airports.collectAsStateWithLifecycle()
    val typing by viewModel.typing.collectAsStateWithLifecycle()
    val globeOpen by viewModel.globeOpen.collectAsStateWithLifecycle()
    val failedUrl by viewModel.failedUrl.collectAsStateWithLifecycle()
    val recents by viewModel.recents.collectAsStateWithLifecycle()
    val recentsOpen by viewModel.recentsOpen.collectAsStateWithLifecycle()
    val savedTrips by viewModel.savedTrips.collectAsStateWithLifecycle()
    val savedTripsLoaded by viewModel.savedTripsLoaded.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val datesPassed by viewModel.datesPassed.collectAsStateWithLifecycle()
    val datesOpen by viewModel.datesOpen.collectAsStateWithLifecycle()
    val fares by viewModel.fares.collectAsStateWithLifecycle()
    val status = viewModel.status(trip, airports, datesPassed)
    val loaded = airports is AirportsState.Ready
    val idle = !datesOpen

    ContainerLifecycle(container = ContainerIds.SEARCH)
    LaunchedEffect(Unit) { viewModel.onFirstComposition(context) }
    GlobeMessages(viewModel)
    val fieldFocus = remember { Field.entries.associateWith { FocusRequester() } }
    LaunchedEffect(viewModel) { viewModel.focusRequests.collect { fieldFocus.getValue(it).requestFocus() } }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .darkPanel()
                .probeContainerSize(ContainerIds.SEARCH)
                .padding(UiConfig.SEARCH_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.ROW_GAP),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(UiConfig.ROW1_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        ) {
            TripTypeChip(trip.tripType, enabled = idle, onSelect = viewModel::onTripType)
            PassengersChip(trip.passengers, enabled = idle, onSelect = viewModel::onPassengers)
            Spacer(modifier = Modifier.weight(1f))
            app.debugHooks.SearchProbes()
            TripsPill(count = savedTrips.size, enabled = idle && savedTripsLoaded) { viewModel.onTrips(context) }
            RecentMenu(
                recents = recents,
                open = recentsOpen,
                enabled = loaded && idle,
                onOpen = viewModel::onRecentsOpen,
                onDismiss = viewModel::onRecentsDismiss,
                onChoose = viewModel::onRecentChosen,
            )
            ToolIcon(icon = R.drawable.ic_gh_settings, label = R.string.settings, enabled = idle) {
                viewModel.onSettings(context)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(UiConfig.ROW2_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        ) {
            for (field in Field.entries) {
                if (field == Field.TO) {
                    ToolIcon(icon = R.drawable.ic_gh_swap, label = R.string.swap, enabled = loaded && idle, onClick = viewModel::onSwap)
                }
                val airport = viewModel.airport(trip.airport(field))
                val editing = typing?.takeIf { it.field == field }
                val text =
                    editing?.query
                        ?: airport?.let { stringResource(R.string.airport_display, it.displayCity, it.iata) }
                        ?: ""
                AirportField(
                    text = text,
                    hint =
                        stringResource(
                            when {
                                !loaded && airports is AirportsState.Loading -> R.string.loading_airports
                                field == Field.FROM -> R.string.from_hint
                                else -> R.string.to_hint
                            },
                        ),
                    active = trip.active == field,
                    enabled = loaded && idle,
                    showClear = text.isNotEmpty() || airport != null,
                    onFocusChange = { viewModel.onFieldFocus(field, it) },
                    onTextChange = { viewModel.onQueryChange(field, it) },
                    onClear = { viewModel.onClear(field) },
                    onImeSearch = { viewModel.onImeSearch(field) },
                    focusRequester = fieldFocus.getValue(field),
                ) {
                    val suggestions = editing?.suggestions
                    if (editing != null && suggestions != null && editing.query.isNotBlank()) {
                        SuggestionList(editing.query, suggestions, viewModel::onSuggestionChosen, viewModel::onSuggestionsDismissed)
                    }
                    if (field == Field.FROM) app.debugHooks.FromFieldProbe()
                }
            }
            GroupGap()
            DatesButtonRow(
                trip = trip,
                today = app.clock.today(),
                enabled = idle,
                open = datesOpen,
                commands = viewModel.datesPanelCommands,
                onOpen = viewModel::onOpenDates,
                onCancel = { viewModel.onCloseDates(reason = "cancel") },
                onDates = viewModel::onConfirmDates,
            )
            GroupGap()
            SearchFlightsButton(ready = status == SearchStatus.Ready, enabled = idle, external = fares is FareState.Off) {
                viewModel.onSearch(context)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(UiConfig.ROW3_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusLine(status, settings.effectiveProvider(), fares, modifier = Modifier.weight(1f))
            if (!globeOpen) ShowGlobeButton(enabled = idle) { viewModel.onShowGlobe(context) }
        }
    }

    if (failedUrl != null) {
        val snack = LocalSnackbarHostState.current
        val scope = rememberCoroutineScope()
        val copied = stringResource(R.string.link_copied)
        BrowserFailureDialog(
            onCopyLink = {
                viewModel.onCopyLink(context)
                scope.launch { snack.showBrand(message = copied) }
            },
            onClose = viewModel::onDismissFailure,
        )
    }
}

/** The globe's one-line messages, as snacks in this window (FR-10's "No airports here", 4 s). */
@Composable
private fun GlobeMessages(viewModel: SearchViewModel) {
    val snack = LocalSnackbarHostState.current
    val noAirports = stringResource(R.string.no_airports_here)
    LaunchedEffect(viewModel) {
        viewModel.globeMessages.collect { message ->
            when (message) {
                GlobeMessage.NO_AIRPORTS_HERE ->
                    snack.showBrand(message = noAirports, duration = SnackbarDuration.custom(UiConfig.NO_AIRPORTS_SNACK_MS))
            }
        }
    }
}

/** Trip type (UI-03): a Menu anchored to its chip. */
@Composable
private fun TripTypeChip(tripType: TripType, enabled: Boolean, onSelect: (TripType) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        ButtonChip(
            label = { Text(text = stringResource(tripLabel(tripType))) },
            onClick = { open = true },
            enabled = enabled,
            modifier = Modifier.width(UiConfig.TRIP_TYPE_WIDTH),
            trailingIcon = { ChipIcon(R.drawable.ic_gh_chevron_down) },
            chipSize = ChipsDefaults.chipSize(height = UiConfig.MIN_TARGET),
        )
        if (open) OnSystemGlass {
            Menu(onDismissRequest = { open = false }) {
                for (type in TripType.entries) {
                    MenuItem(
                        title = { Text(text = stringResource(tripLabel(type))) },
                        onClick = {
                            open = false
                            onSelect(type)
                        },
                    )
                }
            }
        }
    }
}

private fun tripLabel(tripType: TripType) = if (tripType == TripType.ROUND_TRIP) R.string.round_trip else R.string.one_way

/** Passengers (UI-03): a person icon and the count; the Menu lists 1–9 passengers. */
@Composable
private fun PassengersChip(count: Int, enabled: Boolean, onSelect: (Int) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    Box {
        ButtonChip(
            label = { Text(text = count.toString()) },
            onClick = { open = true },
            enabled = enabled,
            modifier = Modifier.width(UiConfig.PASSENGERS_WIDTH),
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_gh_person),
                    contentDescription = pluralStringResource(R.plurals.passengers_n, count, count),
                    modifier = Modifier.size(UiConfig.SMALL_ICON),
                )
            },
            trailingIcon = { ChipIcon(R.drawable.ic_gh_chevron_down) },
            chipSize = ChipsDefaults.chipSize(height = UiConfig.MIN_TARGET),
        )
        if (open) OnSystemGlass {
            Menu(onDismissRequest = { open = false }) {
                for (n in TripConfig.MIN_PASSENGERS..TripConfig.MAX_PASSENGERS) {
                    MenuItem(
                        title = { Text(text = pluralStringResource(R.plurals.passengers_n, n, n)) },
                        onClick = {
                            open = false
                            onSelect(n)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ChipIcon(icon: Int) {
    Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
}

/**
 * The Trips pill (UI-30, docs/ui/mockups/FindDates): the bookmark, "Trips" and, once something is saved, the count in a
 * round badge. It opens the Trips window, or closes it while it shows.
 */
@Composable
private fun TripsPill(count: Int, enabled: Boolean, onClick: () -> Unit) {
    val description = stringResource(R.string.trips_cd, count)
    ButtonChip(
        label = { Text(text = stringResource(R.string.trips)) },
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.semantics { contentDescription = description },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_gh_bookmark),
                contentDescription = null,
                modifier = Modifier.size(UiConfig.TRIPS_PILL_ICON),
            )
        },
        trailingIcon = if (count > 0) ({ CountBadge(count, Modifier.padding(start = UiConfig.TRIPS_COUNT_GAP)) }) else null,
        chipSize = ChipsDefaults.chipSize(height = UiConfig.MIN_TARGET),
    )
}

/** The Trips pill's count: a 28 dp round badge in the brand's badge colors (D33). */
@Composable
private fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = UiConfig.TRIPS_COUNT_BADGE, minHeight = UiConfig.TRIPS_COUNT_BADGE)
                .clip(CircleShape)
                .background(GlobeHopColors.badge)
                .padding(horizontal = UiConfig.NEW_BADGE_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = count.toString(), style = PicoTheme.typography.labelLarge, color = GlobeHopColors.onBadge)
    }
}

/** A 56 dp icon button with the mockups' neutral fill: Recent, Settings, Swap. */
@Composable
internal fun ToolIcon(icon: Int, label: Int, enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        size = IconButtonDefaults.iconButtonSize(UiConfig.MIN_TARGET),
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
    ) {
        Icon(painter = painterResource(icon), contentDescription = stringResource(label))
    }
}

/**
 * Search flights (UI-06): the brand's Jaguar Cobalt once the trip is Ready; neutral while disabled. The arrow that
 * marks a link out shows only when Search opens the browser ([external], fares off); with fares on it opens the fares
 * window (D28).
 */
@Composable
private fun SearchFlightsButton(ready: Boolean, enabled: Boolean, external: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = ready && enabled,
        size = ButtonDefaults.buttonSize(width = UiConfig.SEARCH_BUTTON_WIDTH, height = UiConfig.ROW2_HEIGHT),
        shape = RoundedCornerShape(UiConfig.FIELD_CORNER),
        colors =
            if (ready) {
                ButtonDefaults.buttonColors(
                    containerColor = GlobeHopColors.action,
                    contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                )
            } else {
                ButtonDefaults.buttonColors(
                    containerColor = PicoTheme.colorScheme.fillSecondary,
                    contentColor = PicoTheme.colorScheme.labelPrimary,
                )
            },
        trailingIcon =
            if (external) {
                { Icon(painter = painterResource(R.drawable.ic_gh_arrow_up_right), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON)) }
            } else {
                null
            },
    ) {
        Text(text = stringResource(R.string.search_flights))
    }
}

/**
 * "Show globe" (SP-09, UI-01 row 3): reopens GlobeVolume after it was closed. A neutral button with the globe icon, so
 * the way back to the globe is easy to spot.
 */
@Composable
private fun ShowGlobeButton(enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        size = ButtonDefaults.buttonSize(height = UiConfig.ROW3_HEIGHT),
        shape = RoundedCornerShape(UiConfig.FIELD_CORNER),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_gh_globe), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
        },
    ) {
        Text(text = stringResource(R.string.show_globe))
    }
}

/** The 24 dp gaps between the field, date and search groups (UI-01): 8 dp gap + 8 dp spacer + 8 dp gap. */
@Composable
private fun RowScope.GroupGap() {
    Spacer(modifier = Modifier.width(UiConfig.GROUP_GAP - UiConfig.ITEM_GAP * 2))
}
