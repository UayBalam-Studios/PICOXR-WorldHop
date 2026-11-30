package com.uaybalam.globehop.ui.windows.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.CircularProgressIndicator
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.ListItemDefaults
import com.pico.spatial.ui.design.LocalDisableAlpha
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.ScrollIndicator
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlColors
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField
import com.pico.spatial.ui.design.VerticalDivider
import com.pico.spatial.ui.design.itemContentPadding
import com.pico.spatial.ui.design.menu.Menu
import com.pico.spatial.ui.design.menu.MenuItem
import com.pico.spatial.ui.design.textStyle
import com.pico.spatial.ui.design.windows.LocalSnackbarHostState
import com.pico.spatial.ui.design.windows.SnackbarDuration
import com.pico.spatial.ui.design.windows.SnackbarResult
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.SavedTripsConfig
import com.uaybalam.globehop.core.destination.About
import com.uaybalam.globehop.core.destination.FromAirport
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.destination.PlaceCategory
import com.uaybalam.globehop.core.destination.PlaceFilter
import com.uaybalam.globehop.core.fares.FareFormat
import com.uaybalam.globehop.core.fares.FareOption
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.saved.ArrivalClock
import com.uaybalam.globehop.core.saved.CountryCurrency
import com.uaybalam.globehop.core.saved.PriceLine
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.saved.TripNights
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.domain.DestinationState
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.TripsMessage
import com.uaybalam.globehop.domain.TripsTab
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.platform.LocalAppLocale
import com.uaybalam.globehop.platform.RightSpot
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.ToolIcon
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.GlobeHopFonts
import com.uaybalam.globehop.ui.theme.OnSystemGlass
import com.uaybalam.globehop.ui.theme.darkPanel
import com.uaybalam.globehop.ui.theme.fadingEdges
import com.uaybalam.globehop.ui.theme.showBrand
import com.uaybalam.globehop.ui.windows.fares.FareLogo
import com.uaybalam.globehop.ui.windows.fares.flightNumbers
import com.uaybalam.globehop.ui.windows.search.DatesOverWindow
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Currency
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * The Trips window (D30, D31, D38, SP-20, UI-32 to UI-40; docs/ui/12, 13 and 15): the saved trips in a sidebar, newest
 * first, beside the selected trip. Its header has the route, dates and price with Book and More, over the Overview,
 * Things to do and Plan my trip tabs: Overview has the Flights card, Notes, About and When you land, Things to do the
 * places near the destination airport, and Plan my trip the AI's day-by-day plan (PlanTab). It takes the fares window's place right of SearchWindow. The window keeps the system glass (no
 * root background); the cards use the Settings groups' surface.
 */
@Composable
fun TripsWindow(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val viewModel = remember { TripsViewModel(app) }
    DisposableEffect(viewModel) {
        viewModel.start()
        onDispose { viewModel.dispose() }
    }
    val trips by viewModel.trips.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedId.collectAsStateWithLifecycle()
    val newId by viewModel.newId.collectAsStateWithLifecycle()
    val airports by viewModel.airports.collectAsStateWithLifecycle()
    val fares by viewModel.fares.collectAsStateWithLifecycle()
    // "Saved just now" turns into "Saved today" after JUST_SAVED_MS, so the time moves on once a minute.
    val nowMs by produceState(viewModel.clock.nowEpochMs()) {
        while (true) {
            delay(SavedTripsConfig.JUST_SAVED_MS)
            value = viewModel.clock.nowEpochMs()
        }
    }
    val index = (airports as? AirportsState.Ready)?.index
    val selected = trips.firstOrNull { it.id == selectedId } ?: trips.firstOrNull()
    val today = viewModel.clock.today()

    ContainerLifecycle(
        container = ContainerIds.TRIPS,
        onShown = app.containers::onTripsShown,
        onGone = {
            viewModel.onWindowGone()
            app.containers.onTripsGone()
        },
    )
    TripsMessages(viewModel)
    DatesOverWindow(RightSpot.TRIPS)

    Row(modifier = modifier.fillMaxSize().darkPanel().probeContainerSize(ContainerIds.TRIPS)) {
        Sidebar(trips, selected?.id, newId, index, today, nowMs, viewModel::onSelect)
        VerticalDivider(modifier = Modifier.fillMaxHeight())
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            if (selected == null) {
                EmptyDetail()
            } else {
                TripDetail(selected, index, viewModel, faresOn = fares != FareState.Off)
            }
        }
    }
}

/**
 * UI-36: the window's messages as the brand's toasts (D33). "Trip deleted" and offline mode's "Plan saved to your trips"
 * (D57, board 53) offer Undo for UNDO_MS; the others show for TRIPS_MESSAGE_MS. A plan edit's "Moved to Day 2" and
 * "Stop removed" (D39) offer Undo for UNDO_MS too.
 */
@Composable
private fun TripsMessages(viewModel: TripsViewModel) {
    val snack = LocalSnackbarHostState.current
    val resources = LocalResources.current
    val locale = LocalAppLocale.current.locale
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            val text =
                when (message) {
                    TripsMessage.AlreadySaved -> resources.getString(R.string.trip_already)
                    TripsMessage.Deleted -> resources.getString(R.string.trip_deleted)
                    is TripsMessage.PriceChecked ->
                        resources.getString(R.string.price_checked, FareFormat.money(message.price, message.currency, locale))
                    is TripsMessage.NotListed ->
                        message.cheapest?.let {
                            resources.getString(R.string.price_not_listed_from, FareFormat.money(it, message.currency, locale))
                        } ?: resources.getString(R.string.price_not_listed)
                    TripsMessage.CheckFailed -> resources.getString(R.string.price_check_failed)
                    is TripsMessage.PlanSaved -> resources.getString(R.string.plan_saved)
                    is TripsMessage.Full -> resources.getQuantityString(R.plurals.trips_full, message.max, message.max)
                }
            if (message == TripsMessage.Deleted || message is TripsMessage.PlanSaved) {
                val result =
                    snack.showBrand(
                        message = text,
                        icon = R.drawable.ic_gh_check,
                        action = resources.getString(R.string.undo),
                        duration = SnackbarDuration.custom(SavedTripsConfig.UNDO_MS),
                    )
                if (result == SnackbarResult.ActionPerformed) {
                    if (message is TripsMessage.PlanSaved) viewModel.onUndoPlan(message.id) else viewModel.onUndo()
                }
            } else {
                snack.showBrand(message = text, duration = SnackbarDuration.custom(UiConfig.TRIPS_MESSAGE_MS))
            }
        }
    }
    // D39: an edit's toast replaces the one before it, so its Undo is always the latest edit's; Plan again clears it.
    LaunchedEffect(viewModel) {
        viewModel.planEditor.toasts.collectLatest { toast ->
            snack.dismiss()
            val (text, editId) =
                when (toast) {
                    is PlanToast.Moved -> resources.getString(R.string.plan_moved, toast.day) to toast.editId
                    is PlanToast.Removed -> resources.getString(R.string.plan_removed) to toast.editId
                    PlanToast.Dismiss -> return@collectLatest
                }
            val result =
                snack.showBrand(
                    message = text,
                    icon = R.drawable.ic_gh_check,
                    action = resources.getString(R.string.undo),
                    duration = SnackbarDuration.custom(SavedTripsConfig.UNDO_MS),
                )
            if (result == SnackbarResult.ActionPerformed) viewModel.planEditor.onUndo(editId)
        }
    }
}

/** UI-32's sidebar: "Trips" and the count over the cards (UI-33), which scroll past what fits. */
@Composable
private fun Sidebar(
    trips: List<SavedTrip>,
    selectedId: String?,
    newId: String?,
    index: AirportIndex?,
    today: LocalDate,
    nowMs: Long,
    onSelect: (String) -> Unit,
) {
    Column(
        modifier =
            Modifier.width(UiConfig.TRIPS_SIDEBAR_WIDTH)
                .fillMaxHeight()
                .padding(
                    start = UiConfig.TRIPS_SIDEBAR_SIDE,
                    end = UiConfig.TRIPS_SIDEBAR_SIDE,
                    top = UiConfig.TRIPS_SIDEBAR_TOP,
                    bottom = UiConfig.TRIPS_SIDEBAR_SIDE,
                ),
    ) {
        Row(
            modifier =
                Modifier.padding(
                    start = UiConfig.TRIPS_HEADING_SIDE,
                    end = UiConfig.TRIPS_HEADING_SIDE,
                    top = UiConfig.TRIPS_HEADING_TOP,
                    bottom = UiConfig.TRIPS_HEADING_BOTTOM,
                ),
            horizontalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_HEADING_GAP),
        ) {
            Text(text = stringResource(R.string.trips), style = PicoTheme.typography.titleLarge, modifier = Modifier.alignByBaseline())
            Text(
                text = pluralStringResource(R.plurals.trips_count, trips.size, trips.size),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.alignByBaseline(),
            )
        }
        if (trips.isEmpty()) {
            Text(
                text = stringResource(R.string.trips_empty),
                style = PicoTheme.typography.bodyLarge,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.padding(horizontal = UiConfig.TRIPS_HEADING_SIDE),
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(UiConfig.TRIP_CARD_GAP)) {
                items(trips, key = { it.id }) { trip ->
                    TripCard(trip, trip.id == selectedId, trip.id == newId, index, today, nowMs) { onSelect(trip.id) }
                }
            }
        }
    }
}

/**
 * One saved trip (UI-33): "TIJ → SJD" in DM Mono with the New chip, the cities and the dates, and at the end the price
 * over its FR-34 line. The selected card takes the brand's selected fill (D33).
 */
@Composable
private fun TripCard(
    trip: SavedTrip,
    selected: Boolean,
    isNew: Boolean,
    index: AirportIndex?,
    today: LocalDate,
    nowMs: Long,
    onSelect: () -> Unit,
) {
    val link = trip.query.link
    val locale = LocalAppLocale.current.locale
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.TRIP_CARD_GAP)) {
                Text(text = mono(stringResource(R.string.trip_title, link.from, link.to)), style = PicoTheme.typography.titleSmall)
                if (isNew) NewBadge()
            }
        },
        modifier =
            Modifier.fillMaxWidth()
                .semantics { this.selected = selected }
                .clickable(role = Role.Tab, onClick = onSelect),
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(UiConfig.TRIP_CARD_LINE_GAP)) {
                Text(
                    text = stringResource(R.string.trip_title, city(index, link.from), city(index, link.to)),
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = tripDates(trip, locale), style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelPrimary)
            }
        },
        trailingContent = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(UiConfig.TRIP_CARD_LINE_GAP)) {
                if (trip.isPlan) PlanChip()
                trip.price?.let {
                    Text(
                        text = FareFormat.money(it, trip.query.currency, locale),
                        style = PicoTheme.typography.titleSmall,
                        color = PicoTheme.colorScheme.labelPrimary,
                    )
                }
                Text(
                    text = priceLine(PriceLine.of(trip, nowMs, today, ZoneId.systemDefault()), trip.query.currency, today, locale),
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            }
        },
        colors =
            ListItemDefaults.listItemColors(
                backgroundColor = if (selected) GlobeHopColors.selectedFill else PicoTheme.colorScheme.fillTertiary,
            ),
        padding = PaddingValues(horizontal = UiConfig.TRIP_CARD_PADDING_H, vertical = UiConfig.TRIP_CARD_PADDING_V),
        shape = RoundedCornerShape(UiConfig.TRIP_CARD_CORNER),
    )
}

/** FR-33's "New" chip on the trip Save just added, in the brand's badge colors (D33). */
@Composable
private fun NewBadge() {
    Text(
        text = stringResource(R.string.trip_new),
        style = PicoTheme.typography.labelSmall,
        color = GlobeHopColors.onBadge,
        modifier =
            Modifier.clip(RoundedCornerShape(UiConfig.NEW_BADGE_CORNER))
                .background(GlobeHopColors.badge)
                .padding(horizontal = UiConfig.NEW_BADGE_PADDING),
    )
}

/** UI-35's empty detail pane. */
@Composable
private fun EmptyDetail() {
    Box(modifier = Modifier.fillMaxSize().padding(UiConfig.TRIPS_DETAIL_PADDING), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.trips_empty_detail),
            style = PicoTheme.typography.bodyLarge,
            color = PicoTheme.colorScheme.labelSecondary,
        )
    }
}

/**
 * The selected trip (UI-32, UI-34, UI-37): the header with Book and More, the tab row, and Overview's Flights, Notes,
 * About and When you land cards, or Things to do's places.
 */
@Composable
private fun TripDetail(trip: SavedTrip, index: AirportIndex?, viewModel: TripsViewModel, faresOn: Boolean) {
    val context = LocalContext.current
    val locale = LocalAppLocale.current.locale
    val link = trip.query.link
    val fromCity = city(index, link.from)
    val canBook = viewModel.canBook(trip)
    val tab by viewModel.tab.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val destinations by viewModel.destinations.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val destination = destinations[viewModel.destinationKey(trip)] ?: DestinationState()
    val units = settings.effectiveUnits(LocalAppLocale.current.region)
    val airport = index?.get(link.to)
    val live by viewModel.live.collectAsStateWithLifecycle()
    val guide by viewModel.guide.collectAsStateWithLifecycle()
    val shelf by viewModel.shelf.collectAsStateWithLifecycle()
    val placesOff by viewModel.placesOff.collectAsStateWithLifecycle()
    val guidePlace = guide?.placeAt(link.to)
    // Offline (D57): Things to do is a live service, so its tab goes, and a chosen one shows Overview.
    val tabs = if (live) TripsTab.entries else OFFLINE_TABS
    val shownTab = if (tab in tabs) tab else TripsTab.OVERVIEW
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(start = UiConfig.TRIPS_DETAIL_PADDING, end = UiConfig.TRIPS_HEADER_END, top = UiConfig.TRIPS_HEADER_TOP),
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.trip_title, fromCity, city(index, link.to)),
                    style = PicoTheme.typography.headlineLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(text = subtitle(trip, locale), style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary)
            }
            // A plan's Book is in its Flights card (D57, board 53).
            if (!trip.isPlan) BookButton(enabled = canBook) { viewModel.onBook(context) }
            MoreMenu(viewModel, canRefresh = faresOn && canBook && live && !trip.isPlan)
        }
        // Things to do's filter offers only the categories the trip's places are in, as many as fit beside the tabs
        // (UI-40). A chosen one this trip doesn't offer shows as All.
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val ranked = remember(destination.places) { PlaceCategory.ranked(destination.places) }
            val room = maxWidth - UiConfig.TRIPS_DETAIL_PADDING * 2 - tabsWidth(tabs.size) - UiConfig.TRIPS_FILTER_GAP
            val filters = rememberPlaceFilterRow(ranked, room)
            val shown = if (filter.category == null || filter.category in filters.categories) filter else PlaceFilter.ALL
            if (shownTab == TripsTab.THINGS && destination.places.isNotEmpty()) {
                LaunchedEffect(link.to, ranked, filters) { viewModel.onCategoriesShown(link.to, ranked, filters.categories) }
            }
            Column(modifier = Modifier.fillMaxSize()) {
                TabRow(shownTab, tabs, shown, filters, viewModel::onTab, viewModel::onFilter)
                val body =
                    Modifier.fillMaxSize()
                        .padding(
                            start = UiConfig.TRIPS_DETAIL_PADDING,
                            end = UiConfig.TRIPS_DETAIL_PADDING,
                            top = UiConfig.TRIPS_BODY_TOP,
                            bottom = UiConfig.TRIPS_BODY_BOTTOM,
                        )
                when (shownTab) {
                    TripsTab.OVERVIEW ->
                        Row(modifier = body, horizontalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_SECTION_GAP)) {
                            Column(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_SECTION_GAP),
                            ) {
                                if (trip.isPlan) {
                                    PlanFlightsCard(trip, index, canBook, locale) { viewModel.onBook(context) }
                                } else {
                                    FlightsCard(trip, viewModel, locale)
                                }
                                NotesCard(trip, viewModel, locale, Modifier.weight(1f))
                            }
                            // A long summary or name can make this column taller than the window; it scrolls then.
                            Column(
                                modifier = Modifier.width(UiConfig.TRIPS_RIGHT_COLUMN).fillMaxHeight().verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_SECTION_GAP),
                            ) {
                                if (live) {
                                    AboutCard(trip, airport, destination, viewModel.photos)
                                    WhenYouLandCard(trip, airport, destination.about, fromCity, units, locale)
                                } else {
                                    // Offline (D57): Chupi's guide in About's place, and its weather.
                                    val start = link.departure
                                    val end = link.returnDate ?: start
                                    guidePlace?.let { GuideCard(it, shelf, viewModel.thumbnails, tripMonths(start, end), locale) }
                                    val weather = guidePlace?.let { guideWeather(it, start, end, units, locale) }
                                    WhenYouLandCard(trip, airport, null, fromCity, units, locale, weather)
                                }
                            }
                        }
                    TripsTab.PLAN ->
                        PlanTab(
                            trip = trip,
                            index = index,
                            viewModel = viewModel,
                            units = units,
                            locale = locale,
                            modifier = Modifier.fillMaxSize(),
                        )
                    TripsTab.THINGS ->
                        ThingsToDo(
                            iata = link.to,
                            airport = airport,
                            state = destination,
                            filter = shown,
                            placesOff = placesOff,
                            units = units,
                            locale = locale,
                            photos = viewModel.photos,
                            onOpen = { viewModel.onOpenPlace(context, it) },
                            modifier = body,
                        )
                }
            }
        }
    }
}

/** Book (FR-39): a 56 dp pill with the link-out arrow; disabled once the dates have passed. */
@Composable
private fun BookButton(enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
        trailingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_gh_arrow_up_right),
                contentDescription = null,
                modifier = Modifier.size(UiConfig.SMALL_ICON),
            )
        },
    ) {
        Text(text = stringResource(R.string.book))
    }
}

/** More (FR-37, FR-38): Refresh price, and Delete trip, which a first tap arms ("Tap again to delete"). */
@Composable
private fun MoreMenu(viewModel: TripsViewModel, canRefresh: Boolean) {
    val open by viewModel.menuOpen.collectAsStateWithLifecycle()
    val armed by viewModel.deleteArmed.collectAsStateWithLifecycle()
    // The Menu anchors to this Box, which holds only the icon (the knowledge base's anchor rule).
    Box {
        ToolIcon(icon = R.drawable.ic_gh_more, label = R.string.more_options, enabled = true, onClick = viewModel::onMore)
        if (open) OnSystemGlass {
            Menu(onDismissRequest = viewModel::onMenuDismiss) {
                MenuItem(
                    title = { Text(text = stringResource(R.string.refresh_price)) },
                    modifier = Modifier.alpha(if (canRefresh) 1f else LocalDisableAlpha.current),
                    onClick = if (canRefresh) ({ viewModel.onRefresh() }) else null,
                )
                MenuItem(
                    title = { Text(text = stringResource(if (armed) R.string.tap_again_delete else R.string.delete_trip)) },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_gh_trash),
                            contentDescription = null,
                            tint = if (armed) GlobeHopColors.activeField else PicoTheme.colorScheme.labelPrimary,
                        )
                    },
                    onClick = viewModel::onDelete,
                )
            }
        }
    }
}

/**
 * The Flights card (UI-34): the outbound with its logo, local times, airlines, stops, duration and flight numbers. A
 * round trip adds the return date and where to pick the return flight (D30).
 */
@Composable
private fun FlightsCard(trip: SavedTrip, viewModel: TripsViewModel, locale: Locale) {
    val link = trip.query.link
    val fare = trip.fare ?: return
    val day = rememberDatePattern(locale, PATTERN_DAY)
    Section(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.departing, (fare.departure?.toLocalDate() ?: link.departure).format(day)),
            style = PicoTheme.typography.labelLarge,
            color = PicoTheme.colorScheme.labelSecondary,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_CARD_GAP)) {
            FareLogo(fare.logoUrl, viewModel.logos)
            Column {
                Text(text = flightTimes(fare, locale), style = PicoTheme.typography.titleSmall)
                Text(text = flightDetail(fare, link.from, link.to), style = PicoTheme.typography.bodySmall)
                if (fare.flightNumbers.isNotEmpty()) Text(text = flightNumbers(fare), style = PicoTheme.typography.bodySmall)
            }
        }
        val returnDate = link.returnDate
        if (link.tripType == TripType.ROUND_TRIP && returnDate != null) {
            HorizontalDivider()
            Text(
                text = stringResource(R.string.returning, returnDate.format(day)),
                style = PicoTheme.typography.labelLarge,
                color = PicoTheme.colorScheme.labelSecondary,
            )
            Text(
                text = stringResource(R.string.return_on_google),
                style = PicoTheme.typography.bodyLarge,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
    }
}

/** The Notes card (FR-36): "Notes", when it was edited, and a multi-line field that fills the card. */
@Composable
private fun NotesCard(trip: SavedTrip, viewModel: TripsViewModel, locale: Locale, modifier: Modifier) {
    val note by viewModel.note.collectAsStateWithLifecycle()
    val shortDay = rememberDatePattern(locale, PATTERN_SHORT_DAY)
    Section(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.notes),
                style = PicoTheme.typography.labelLarge,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.weight(1f),
            )
            trip.noteEditedEpochMs?.let {
                Text(
                    text = stringResource(R.string.notes_edited, dateOf(it).format(shortDay)),
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            }
        }
        TextField(
            value = note,
            onValueChange = viewModel::onNoteChange,
            modifier = Modifier.fillMaxWidth().weight(1f),
            placeholder = { Text(text = stringResource(R.string.notes_hint)) },
            singleLine = false,
        )
    }
}

/**
 * The When you land card (UI-34, UI-39, FR-35, FR-42): the local time against the origin's, how far the guide's place
 * is from the airport, and the destination's money. Offline (D57) it has no About, and Chupi's guide gives [weather].
 */
@Composable
private fun WhenYouLandCard(
    trip: SavedTrip,
    airport: Airport?,
    about: About?,
    fromCity: String,
    units: DistanceUnit,
    locale: Locale,
    weather: String? = null,
) {
    val offset = trip.fare?.let(ArrivalClock::offsetMinutes)
    val km = if (airport != null && about != null) FromAirport.km(LatLon(airport.lat, airport.lon), about) else null
    val money = airport?.countryCode?.let(CountryCurrency::code)
    Section(modifier = Modifier.fillMaxWidth(), gap = UiConfig.TRIPS_ROW_GAP) {
        Text(text = stringResource(R.string.when_you_land), style = PicoTheme.typography.titleSmall)
        offset?.let { Fact(stringResource(R.string.local_time), localTime(it, fromCity)) }
        weather?.let {
            val short = rememberDatePattern(locale, PATTERN_SHORT_DAY)
            val link = trip.query.link
            val dates = stringResource(R.string.finder_dates_range, link.departure.format(short), (link.returnDate ?: link.departure).format(short))
            Fact(stringResource(R.string.guide_weather, dates), it)
        }
        if (about != null && km != null) {
            val distance = distanceText(km, units, locale)
            Fact(stringResource(R.string.from_airport), stringResource(R.string.from_airport_value, about.title, distance))
        }
        money?.let { code ->
            val name = runCatching { Currency.getInstance(code).getDisplayName(locale) }.getOrDefault(code)
            Fact(stringResource(R.string.money), stringResource(R.string.money_value, name, code))
        }
    }
}

/** One When you land row: a caption over its value. */
@Composable
private fun Fact(caption: String, value: String) {
    Column {
        Text(text = caption, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
        Text(text = value, style = PicoTheme.typography.bodyLarge)
    }
}

/** A card on the Settings groups' surface (UI-32): corner 24, padding 20 / 22. */
@Composable
internal fun Section(
    modifier: Modifier = Modifier,
    gap: Dp = UiConfig.TRIPS_CARD_GAP,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .clip(RoundedCornerShape(UiConfig.TRIPS_CARD_CORNER))
                .background(PicoTheme.colorScheme.fillTertiary)
                .padding(horizontal = UiConfig.TRIPS_CARD_PADDING_H, vertical = UiConfig.TRIPS_CARD_PADDING_V),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content,
    )
}

/** The tabs' SegmentControl: [count] tabs and its gaps. */
private fun tabsWidth(count: Int): Dp = segmentsWidth(List(count) { UiConfig.TRIPS_TAB_WIDTH })

/** Offline mode's tabs (D57): no Things to do. */
private val OFFLINE_TABS = listOf(TripsTab.OVERVIEW, TripsTab.PLAN)

/** The months a stay from [start] to [end] touches, to light in Chupi's guide card. */
private fun tripMonths(start: LocalDate, end: LocalDate): Set<Month> =
    generateSequence(start.withDayOfMonth(1)) { it.plusMonths(1) }.takeWhile { !it.isAfter(end) }.map { it.month }.toSet()

/**
 * UI-37's tab row: Overview | Things to do, and on Things to do the filters at its end (UI-40): All, then [filters]'
 * categories, as wide as the widest label needs. Each control is as wide as its segments: left to itself, a
 * SegmentControl fills the row, and it shares its width equally among its items.
 */
@Composable
private fun TabRow(
    tab: TripsTab,
    tabs: List<TripsTab>,
    filter: PlaceFilter,
    filters: PlaceFilterRow,
    onTab: (TripsTab) -> Unit,
    onFilter: (PlaceFilter) -> Unit,
) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(start = UiConfig.TRIPS_DETAIL_PADDING, end = UiConfig.TRIPS_DETAIL_PADDING, top = UiConfig.TRIPS_TAB_ROW_TOP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val tabColors =
            SegmentControlDefaults.colors(
                selectedItemBackgroundColor = GlobeHopColors.segmentSelected,
                selectedItemContentColor = GlobeHopColors.onSegmentSelected,
            )
        val tabWidths = List(tabs.size) { UiConfig.TRIPS_TAB_WIDTH }
        Segments(tabWidths) {
            for (each in tabs) {
                Segment(each == tab, stringResource(each.label()), UiConfig.TRIPS_TAB_WIDTH, tabColors) { onTab(each) }
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        if (tab == TripsTab.THINGS && filters.categories.isNotEmpty()) {
            val filterColors =
                SegmentControlDefaults.colors(
                    selectedItemBackgroundColor = GlobeHopColors.filterSelected,
                    selectedItemContentColor = PicoTheme.colorScheme.labelPrimaryLight,
                )
            val padding = PaddingValues(horizontal = UiConfig.PLACE_FILTER_PADDING_H)
            val each = filters.filters
            Segments(List(each.size) { filters.itemWidth }) {
                for (item in each) {
                    Segment(item == filter, stringResource(item.label()), filters.itemWidth, filterColors, padding, placeFilterStyle()) {
                        onFilter(item)
                    }
                }
            }
        }
    }
}

/** A SegmentControl's width for segments of [widths]: theirs, its gaps and its padding. */
private fun segmentsWidth(widths: List<Dp>): Dp =
    widths.fold(SegmentControlDefaults.ContainerPadding * 2) { sum, width -> sum + width } + SegmentControlDefaults.ItemSpace * (widths.size - 1)

/** A SegmentControl as wide as its segments of [widths]. */
@Composable
private fun Segments(widths: List<Dp>, segments: @Composable RowScope.() -> Unit) {
    SegmentControl(modifier = Modifier.width(segmentsWidth(widths)), content = segments)
}

/**
 * One 56 dp segment. The tabs take the selected segment's colors, as in Settings; the filters the brand's selected
 * filter (13_trips_things, D33), and the [contentPadding] and [textStyle] their widths were measured with.
 */
@Composable
private fun RowScope.Segment(
    selected: Boolean,
    label: String,
    width: Dp,
    colors: SegmentControlColors,
    contentPadding: PaddingValues = SegmentControlDefaults.Small.itemContentPadding(),
    textStyle: TextStyle = SegmentControlDefaults.Small.textStyle(),
    onClick: () -> Unit,
) {
    SegmentItem(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.width(width).height(UiConfig.MIN_TARGET),
        textStyle = textStyle,
        colors = colors,
        title = { Text(text = label, maxLines = 1) },
        contentPadding = contentPadding,
    )
}

/**
 * Wikivoyage's summary in a box about six lines tall that scrolls when the summary is longer (the human's request,
 * 2026-11-03; it was cut at four lines with an ellipsis). The column around it scrolls too: a drag on the summary
 * scrolls the summary first. While there's more above or below, that edge fades out, so the text shows it scrolls.
 */
@Composable
private fun AboutSummary(text: String) {
    val scroll = rememberScrollState()
    Box(modifier = Modifier.fillMaxWidth().heightIn(max = UiConfig.ABOUT_SUMMARY_MAX_HEIGHT)) {
        Text(
            text = text,
            style = PicoTheme.typography.bodyLargeMultiline,
            modifier =
                Modifier.fillMaxWidth()
                    .fadingEdges(scroll, UiConfig.ABOUT_SUMMARY_FADE)
                    .verticalScroll(scroll)
                    .padding(end = UiConfig.SCROLL_INDICATOR_GAP),
        )
        ScrollIndicator(state = scroll, orientation = Orientation.Vertical)
    }
}

/**
 * The About card (UI-38): the city photo from the fares search, the name and country, and Wikivoyage's summary with its
 * credit. A progress indicator shows while About loads; without a summary the card has the photo and name, and with
 * neither there's no card.
 */
@Composable
private fun AboutCard(trip: SavedTrip, airport: Airport?, state: DestinationState, photos: PhotoLoader) {
    val about = state.about
    val imageUrl = trip.destination?.imageUrl
    if (about == null && imageUrl == null && !state.aboutLoading) return
    // In Chinese the airport's own Chinese names come first: a trip saved in English keeps Google's English city (D59).
    val language = LocalAppLocale.current.ui
    val zhCity = airport?.local?.displayCity?.takeIf { language.cjk }
    val name = zhCity ?: trip.destination?.city ?: about?.title ?: airport?.displayCity ?: trip.query.link.to
    val country = airport?.countryIn(language)?.takeIf { language.cjk } ?: trip.destination?.country ?: airport?.countryName
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(UiConfig.TRIPS_CARD_CORNER))
                .background(PicoTheme.colorScheme.fillTertiary),
    ) {
        imageUrl?.let { Photo(it, photos, Modifier.fillMaxWidth().height(UiConfig.TRIPS_BANNER_HEIGHT)) }
        Column(
            modifier = Modifier.padding(horizontal = UiConfig.TRIPS_CARD_PADDING_H, vertical = UiConfig.TRIPS_CARD_PADDING_V),
            verticalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_ROW_GAP),
        ) {
            Column {
                Text(text = name, style = PicoTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                country?.let { Text(text = it, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary) }
            }
            if (about != null) {
                AboutSummary(about.extract)
                Text(
                    text = about.attribution ?: stringResource(R.string.about_attribution),
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            } else if (state.aboutLoading) {
                CircularProgressIndicator(modifier = Modifier.size(UiConfig.ICON))
            }
        }
    }
}

/**
 * Things to do (UI-40): the places near [iata]'s airport as a grid of photo cards, filtered, over their credit; or why
 * there are none to show. The filter only offers categories with places, so a filtered grid is never empty.
 */
@Composable
private fun ThingsToDo(
    iata: String,
    airport: Airport?,
    state: DestinationState,
    filter: PlaceFilter,
    placesOff: Boolean,
    units: DistanceUnit,
    locale: Locale,
    photos: PhotoLoader,
    onOpen: (Place) -> Unit,
    modifier: Modifier,
) {
    val shown = filter.apply(state.places)
    Column(modifier = modifier) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when {
                shown.isNotEmpty() ->
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(UiConfig.PLACE_COLUMNS),
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(UiConfig.PLACE_GRID_GAP),
                        horizontalArrangement = Arrangement.spacedBy(UiConfig.PLACE_GRID_GAP),
                    ) {
                        items(shown) { place -> PlaceCard(place, airport, units, locale, photos) { onOpen(place) } }
                    }
                state.placesLoaded -> Notice(stringResource(R.string.places_none, iata))
                placesOff -> Notice(stringResource(R.string.places_off))
                state.placesFailed -> Notice(stringResource(R.string.places_failed))
                else -> CircularProgressIndicator()
            }
        }
        if (state.places.isNotEmpty()) {
            Text(
                text = stringResource(R.string.places_footer, iata),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.padding(top = UiConfig.PLACE_GRID_GAP),
            )
        }
    }
}

/**
 * One place (UI-40): its photo, its name with the link-out arrow, its kind and distance from the airport, and its
 * rating. Every line keeps its height, so a row's cards line up. The card opens the place on Google Maps (D36), with
 * PICO's hover highlight.
 */
@Composable
private fun PlaceCard(
    place: Place,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    photos: PhotoLoader,
    onOpen: () -> Unit,
) {
    val openLabel = stringResource(R.string.place_open)
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(UiConfig.PLACE_CARD_CORNER))
                .spatialHoverEffect()
                .background(PicoTheme.colorScheme.fillTertiary)
                .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onOpen),
    ) {
        val photo = Modifier.fillMaxWidth().height(UiConfig.PLACE_IMAGE_HEIGHT)
        val url = place.photoUrl
        if (url != null) Photo(url, photos, photo) else Box(modifier = photo.background(PicoTheme.colorScheme.fillSecondary))
        Column(
            modifier = Modifier.padding(horizontal = UiConfig.PLACE_CARD_PADDING_H, vertical = UiConfig.PLACE_CARD_PADDING_V),
            verticalArrangement = Arrangement.spacedBy(UiConfig.PLACE_CARD_LINE_GAP),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                Text(
                    text = place.title,
                    style = PicoTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(R.drawable.ic_gh_arrow_up_right),
                    contentDescription = null,
                    tint = PicoTheme.colorScheme.labelSecondary,
                    modifier = Modifier.size(UiConfig.SMALL_ICON),
                )
            }
            Text(
                text = placeMeta(place, airport, units, locale),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = placeRating(place, locale), style = PicoTheme.typography.bodySmall, maxLines = 1)
        }
    }
}

/** "Landmark · 36 km": the place's kind and its distance from the airport, or whichever is known. */
@Composable
private fun placeMeta(place: Place, airport: Airport?, units: DistanceUnit, locale: Locale): String =
    joinMeta(place.type, placeDistance(place, airport, units, locale))

/** "★ 4.8 (21,034)", the reviews grouped as the locale does; blank without a rating. */
@Composable
private fun placeRating(place: Place, locale: Locale): String {
    val rating = place.rating ?: return ""
    val value = String.format(locale, RATING_FORMAT, rating)
    val reviews = place.reviews ?: return stringResource(R.string.place_rating_only, value)
    return stringResource(R.string.place_rating, value, NumberFormat.getIntegerInstance(locale).format(reviews))
}

private fun TripsTab.label(): Int =
    when (this) {
        TripsTab.OVERVIEW -> R.string.tab_overview
        TripsTab.THINGS -> R.string.tab_things
        TripsTab.PLAN -> R.string.tab_plan
    }

/** "Wed, Dec 9 – Wed, Dec 16 · 7 nights · 1 passenger · $214 USD round trip", or the one-way form. */
@Composable
private fun subtitle(trip: SavedTrip, locale: Locale): String {
    val link = trip.query.link
    val day = rememberDatePattern(locale, PATTERN_DAY)
    val passengers = pluralStringResource(R.plurals.passengers_n, link.passengers, link.passengers)
    val money = trip.price?.let { FareFormat.money(it, trip.query.currency, locale) }
    val returnDate = link.returnDate
    val nights = TripNights.of(link)
    return if (returnDate != null && nights != null) {
        val price = money?.let { stringResource(R.string.trip_price_round, it) } ?: noPrice(trip)
        stringResource(
            R.string.trip_subtitle_round,
            link.departure.format(day),
            returnDate.format(day),
            pluralStringResource(R.plurals.trip_nights, nights, nights),
            passengers,
            price,
        )
    } else {
        val price = money?.let { stringResource(R.string.trip_price_oneway, it) } ?: noPrice(trip)
        stringResource(R.string.trip_subtitle_oneway, link.departure.format(day), passengers, price)
    }
}

/** "Saved as a plan" for a plan (D57), else "No price". */
@Composable
private fun noPrice(trip: SavedTrip): String = stringResource(if (trip.isPlan) R.string.trip_price_plan else R.string.trip_price_none)

/** "Wed, Dec 9 – Wed, Dec 16", or "Wed, Dec 9 · One way". */
@Composable
internal fun tripDates(trip: SavedTrip, locale: Locale): String {
    val link = trip.query.link
    val day = rememberDatePattern(locale, PATTERN_DAY)
    val returnDate = link.returnDate
    return if (link.tripType == TripType.ROUND_TRIP && returnDate != null) {
        stringResource(R.string.trip_dates_round, link.departure.format(day), returnDate.format(day))
    } else {
        stringResource(R.string.trip_dates_oneway, link.departure.format(day))
    }
}

/** UI-33's price line (FR-34). */
@Composable
private fun priceLine(line: PriceLine, currency: String, today: LocalDate, locale: Locale): String {
    val shortDay = rememberDatePattern(locale, PATTERN_SHORT_DAY)
    return when (line) {
        PriceLine.DatesPassed -> stringResource(R.string.line_dates_passed)
        PriceLine.NoPrice -> stringResource(R.string.line_no_price)
        is PriceLine.NotListed -> stringResource(R.string.line_not_listed, line.checkDate.format(shortDay))
        PriceLine.JustSaved -> stringResource(R.string.line_just_saved)
        is PriceLine.SavedOn ->
            if (line.saveDate == today) {
                stringResource(R.string.line_saved_today)
            } else {
                stringResource(R.string.line_saved_on, line.saveDate.format(shortDay))
            }
        is PriceLine.Down -> stringResource(R.string.line_down, FareFormat.money(line.amount, currency, locale), line.since.format(shortDay))
        is PriceLine.Up -> stringResource(R.string.line_up, FareFormat.money(line.amount, currency, locale), line.since.format(shortDay))
        is PriceLine.Same -> stringResource(R.string.line_same, line.since.format(shortDay))
    }
}

/** "7:00 AM → 9:50 AM", with " +1" when it lands a day later. */
@Composable
private fun flightTimes(fare: FareOption, locale: Locale): String {
    val clock = remember(locale) { DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale) }
    val departure = fare.departure ?: return ""
    val arrival = fare.arrival ?: return departure.format(clock)
    val days = ChronoUnit.DAYS.between(departure.toLocalDate(), arrival.toLocalDate()).toInt()
    return if (days > 0) {
        stringResource(R.string.flight_times_next_day, departure.format(clock), arrival.format(clock), days)
    } else {
        stringResource(R.string.flight_times, departure.format(clock), arrival.format(clock))
    }
}

/** "Volaris · Nonstop · 1 h 50 m · TIJ → SJD"; the stops name the connecting airports. */
@Composable
private fun flightDetail(fare: FareOption, from: String, to: String): String {
    val connections = fare.segments.dropLast(1).mapNotNull { it.to }
    val stops =
        when {
            fare.stops == 0 -> stringResource(R.string.fare_nonstop)
            connections.isNotEmpty() -> pluralStringResource(R.plurals.stops_in, fare.stops, fare.stops, connections.joinToString(", "))
            else -> pluralStringResource(R.plurals.fare_stops, fare.stops, fare.stops)
        }
    val hours = fare.minutes / MINUTES_PER_HOUR
    val duration =
        if (hours > 0) {
            stringResource(R.string.fare_duration_hm, hours, fare.minutes % MINUTES_PER_HOUR)
        } else {
            stringResource(R.string.fare_duration_m, fare.minutes)
        }
    return stringResource(R.string.flight_detail, fare.airlines.joinToString(listSeparator()), stops, duration, from, to)
}

/** "1 hour ahead of Tijuana", "1 h 30 m behind Tijuana" or "Same time as Tijuana". */
@Composable
private fun localTime(offsetMinutes: Int, fromCity: String): String {
    val hours = abs(offsetMinutes) / MINUTES_PER_HOUR
    val minutes = abs(offsetMinutes) % MINUTES_PER_HOUR
    val ahead = offsetMinutes > 0
    return when {
        offsetMinutes == 0 -> stringResource(R.string.local_same, fromCity)
        minutes == 0 -> pluralStringResource(if (ahead) R.plurals.local_ahead_h else R.plurals.local_behind_h, hours, hours, fromCity)
        else -> stringResource(if (ahead) R.string.local_ahead_hm else R.string.local_behind_hm, hours, minutes, fromCity)
    }
}

private fun dateOf(epochMs: Long): LocalDate = Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).toLocalDate()

/** The airport's city, or its IATA code while the airports load. */
@Composable
private fun city(index: AirportIndex?, iata: String): String = index?.get(iata)?.cityIn(LocalAppLocale.current.ui) ?: iata

private fun mono(text: String): AnnotatedString =
    buildAnnotatedString { withStyle(SpanStyle(fontFamily = GlobeHopFonts.mono)) { append(text) } }

private const val MINUTES_PER_HOUR = 60
private const val RATING_FORMAT = "%.1f"
