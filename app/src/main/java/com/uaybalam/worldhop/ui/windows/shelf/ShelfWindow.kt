package com.uaybalam.worldhop.ui.windows.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.ChipsDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.landmarks.Landmark
import com.uaybalam.worldhop.core.landmarks.LandmarkShelf
import com.uaybalam.worldhop.core.landmarks.ShelfCard
import com.uaybalam.worldhop.core.landmarks.ShelfRegion
import com.uaybalam.worldhop.data.destination.PhotoLoader
import com.uaybalam.worldhop.data.landmarks.LandmarkThumbnails
import com.uaybalam.worldhop.platform.ContainerIds
import com.uaybalam.worldhop.platform.LocalAppContainer
import com.uaybalam.worldhop.platform.RightSpot
import com.uaybalam.worldhop.ui.common.ContainerLifecycle
import com.uaybalam.worldhop.ui.common.ToolIcon
import com.uaybalam.worldhop.ui.common.probeContainerSize
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.GlobeHopFonts
import com.uaybalam.worldhop.ui.theme.darkPanel
import com.uaybalam.worldhop.ui.theme.fadingEdges
import com.uaybalam.worldhop.ui.windows.search.DatesOverWindow
import com.uaybalam.worldhop.ui.windows.trips.Notice
import com.uaybalam.worldhop.ui.windows.trips.Photo
import com.uaybalam.worldhop.ui.windows.trips.listSeparator

/**
 * The landmark shelf, "Pick a destination" (D43, board 21; two columns since D51, boards 35 and 39): a planar window
 * right of the globe, in the fares and Trips windows' place. Its header counts the landmarks and cities and opens a
 * search over every region; the region filter shows All and the regions that have cities; the grid has a card per city
 * (its first landmark's picture, name and city, the plane and "LAX +4", and small pictures of its other landmarks), or a
 * card per matching landmark while searching. A card opens its landmark in the preview (ShelfSession). Back from the
 * preview finds the region, the search and the scroll position as they were; any other open starts at All.
 */
@Composable
fun ShelfWindow(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val session = app.shelf
    val start = remember { session.beginShow() }
    val catalog by app.landmarks.shelf.collectAsStateWithLifecycle()
    val region by session.region.collectAsStateWithLifecycle()
    val query by session.query.collectAsStateWithLifecycle()
    val searching by session.searching.collectAsStateWithLifecycle()
    val grid = rememberLazyGridState(start.index, start.offset)
    ContainerLifecycle(container = ContainerIds.SHELF, onShown = app.containers::onShelfShown, onGone = app.containers::onShelfGone)
    DatesOverWindow(RightSpot.SHELF)
    LaunchedEffect(grid) {
        snapshotFlow { grid.firstVisibleItemIndex to grid.firstVisibleItemScrollOffset }.collect { (index, offset) ->
            session.scrollIndex = index
            session.scrollOffset = offset
        }
    }
    LaunchedEffect(grid) { session.scrollRequests.collect { grid.scrollToItem(it) } }

    val shelf = catalog
    val cards = remember(shelf, region, query) { shelf?.let { LandmarkShelf.cards(it, region, query) }.orEmpty() }
    Column(
        modifier = modifier.fillMaxSize().darkPanel().probeContainerSize(ContainerIds.SHELF).padding(UiConfig.SHELF_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.SHELF_GAP),
    ) {
        if (searching) {
            SearchHeader(query = query, onQuery = session::setQuery, onClose = { session.setSearching(false) })
        } else {
            TitleHeader(
                landmarks = shelf?.landmarkCount ?: 0,
                cities = shelf?.cities?.size ?: 0,
                enabled = shelf != null,
                onSearch = { session.setSearching(true) },
            )
            if (shelf != null) RegionChips(LandmarkShelf.regions(shelf), region, session::setRegion)
        }
        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            when {
                shelf == null -> Notice(stringResource(R.string.shelf_off))
                cards.isEmpty() -> Notice(stringResource(R.string.shelf_no_match, query.trim()))
                else ->
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(UiConfig.SHELF_COLUMNS),
                        state = grid,
                        modifier = Modifier.fillMaxSize().fadingEdges(grid, UiConfig.SHELF_FADE),
                        horizontalArrangement = Arrangement.spacedBy(UiConfig.SHELF_GRID_GAP),
                        verticalArrangement = Arrangement.spacedBy(UiConfig.SHELF_GRID_GAP),
                    ) {
                        items(cards, key = { it.city.id + "/" + it.landmark.id }) { card ->
                            CityCard(card = card, photos = app.thumbnails, onClick = { session.onCard(card) })
                        }
                    }
            }
        }
    }
}

/** "Pick a destination", the count line and the search button (board 39). */
@Composable
private fun TitleHeader(landmarks: Int, cities: Int, enabled: Boolean, onSearch: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = UiConfig.SHELF_HEADER_INSET),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.SHELF_HEADER_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.shelf_title), style = PicoTheme.typography.titleLarge)
            Text(
                text = pluralStringResource(R.plurals.shelf_count, cities, landmarks, cities),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        ToolIcon(icon = R.drawable.ic_gh_search, label = R.string.shelf_search, enabled = enabled, onClick = onSearch)
    }
}

/** The search field in the header's place, which a search covers every region from. */
@Composable
private fun SearchHeader(query: String, onQuery: (String) -> Unit, onClose: () -> Unit) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(focus) { focus.requestFocus() }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.SHELF_HEADER_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchField(
            value = query,
            onValueChange = onQuery,
            onSearch = {},
            placeholder = { Text(text = stringResource(R.string.shelf_search)) },
            modifier = Modifier.weight(1f).focusRequester(focus),
        )
        ToolIcon(icon = R.drawable.ic_gh_clear, label = R.string.shelf_search_close, enabled = true, onClick = onClose)
    }
}

/**
 * All, then the regions that have cities (board 21), single choice. Chips sized to their labels: SegmentControl shares
 * its width equally, which doesn't fit "Middle East" beside "All". They scroll if more regions come.
 */
@Composable
private fun RegionChips(regions: List<ShelfRegion>, selected: ShelfRegion?, onSelect: (ShelfRegion?) -> Unit) {
    Row(
        modifier =
            Modifier.clip(RoundedCornerShape(UiConfig.SHELF_REGION_CORNER))
                .background(GlobeHopColors.panelFill)
                .horizontalScroll(rememberScrollState())
                .padding(UiConfig.SHELF_REGION_PADDING),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.SHELF_REGION_GAP),
    ) {
        RegionChip(stringResource(R.string.shelf_region_all), selected == null) { onSelect(null) }
        for (region in regions) RegionChip(stringResource(region.label()), selected == region) { onSelect(region) }
    }
}

@Composable
private fun RegionChip(label: String, on: Boolean, onClick: () -> Unit) {
    ToggleableChip(
        label = { Text(text = label, style = PicoTheme.typography.labelLarge, maxLines = 1) },
        isToggleOn = on,
        onClick = onClick,
        chipSize = ChipsDefaults.chipSize(height = UiConfig.SHELF_REGION_HEIGHT),
        colors =
            ChipsDefaults.toggleableChipColors(
                contentColor = PicoTheme.colorScheme.labelPrimary,
                backgroundColor = Color.Transparent,
                activeContentColor = GlobeHopColors.onSegmentSelected,
                activeBackgroundColor = GlobeHopColors.segmentSelected,
            ),
    )
}

/**
 * A city's card (board 39): its landmark's picture, name and city, then a foot with the plane and "LAX +4" on the left
 * and small pictures of the city's other landmarks on the right. The card is one target: a pinch opens its own
 * landmark, and its label names the others ("See Eiffel Tower in 3D. Also here: Arc de Triomphe, Notre Dame.").
 */
@Composable
private fun CityCard(card: ShelfCard, photos: PhotoLoader, onClick: () -> Unit) {
    val city = card.city
    val others = card.others
    val label =
        if (others.isEmpty()) {
            stringResource(R.string.shelf_card_open, card.landmark.shownName)
        } else {
            stringResource(R.string.shelf_card_open_others, card.landmark.shownName, others.joinToString(listSeparator()) { it.shownName })
        }
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .height(UiConfig.SHELF_CARD_HEIGHT)
                .clip(RoundedCornerShape(UiConfig.SHELF_CARD_CORNER))
                .spatialHoverEffect()
                .background(GlobeHopColors.panelCard)
                .clickable(onClickLabel = label, role = Role.Button, onClick = onClick)
                .padding(UiConfig.SHELF_CARD_PADDING),
    ) {
        Photo(
            url = LandmarkThumbnails.urlFor(card.landmark.model),
            photos = photos,
            modifier =
                Modifier.fillMaxWidth()
                    .height(UiConfig.SHELF_THUMB_HEIGHT)
                    .clip(RoundedCornerShape(UiConfig.SHELF_THUMB_CORNER))
                    .background(GlobeHopColors.panelCard),
            contentScale = ContentScale.Fit,
            placeholder = false,
        )
        Text(
            text = card.landmark.shownName,
            style = PicoTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = UiConfig.SHELF_CARD_NAME_TOP),
        )
        Text(
            text = city.shownName,
            style = PicoTheme.typography.bodyMedium,
            color = PicoTheme.colorScheme.labelSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxWidth().height(UiConfig.SHELF_FOOT_HEIGHT),
            horizontalArrangement = Arrangement.spacedBy(UiConfig.SHELF_FOOT_GAP),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(UiConfig.SHELF_FLY_GAP),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_gh_plane),
                    contentDescription = null,
                    tint = GlobeHopColors.activeField,
                    modifier = Modifier.size(UiConfig.SHELF_PLANE_ICON),
                )
                Text(text = city.primary.iata, style = PicoTheme.typography.labelLarge, fontFamily = GlobeHopFonts.mono, maxLines = 1)
                if (card.moreAirports > 0) {
                    Text(
                        text = stringResource(R.string.shelf_more_airports, card.moreAirports),
                        style = PicoTheme.typography.labelMedium,
                        color = PicoTheme.colorScheme.labelSecondary,
                        maxLines = 1,
                    )
                }
            }
            OtherLandmarks(others = others, photos = photos)
        }
    }
}

/**
 * The city's other landmarks as small overlapping circles, the first on the left and on top (board 39): at most
 * SHELF_STACK_MAX, the last showing "+N" when there are more. Each circle's picture sits on a ring of the panel's dark
 * colour (borders aren't allowed, D34), which parts it from the circle it covers; the card's own colour is translucent
 * and wouldn't hide it. Decorative and smaller than MIN_TARGET: the card's label names them, and a pinch anywhere on the
 * card opens the card's own landmark.
 */
@Composable
private fun OtherLandmarks(others: List<Landmark>, photos: PhotoLoader) {
    if (others.isEmpty()) return
    val shown = if (others.size > UiConfig.SHELF_STACK_MAX) others.take(UiConfig.SHELF_STACK_MAX - 1) else others
    val more = others.size - shown.size
    val slots = shown.size + if (more > 0) 1 else 0
    val step = UiConfig.SHELF_STACK_SIZE - UiConfig.SHELF_STACK_OVERLAP
    Box(modifier = Modifier.clearAndSetSemantics {}) {
        // Drawn right to left, so each circle lies over its right-hand neighbour.
        for (slot in slots - 1 downTo 0) {
            Box(
                modifier =
                    Modifier.padding(start = step * slot)
                        .size(UiConfig.SHELF_STACK_SIZE)
                        .clip(CircleShape)
                        .background(GlobeHopColors.popupPanel)
                        .padding(UiConfig.SHELF_STACK_RING)
                        .clip(CircleShape)
                        .background(GlobeHopColors.panelFillStrong),
                contentAlignment = Alignment.Center,
            ) {
                if (slot < shown.size) {
                    Photo(
                        url = LandmarkThumbnails.urlFor(shown[slot].model),
                        photos = photos,
                        modifier = Modifier.fillMaxSize(),
                        placeholder = false,
                    )
                } else {
                    Text(text = stringResource(R.string.shelf_more_landmarks, more), style = PicoTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
    }
}

/** The filter's label for [this]. */
fun ShelfRegion.label(): Int =
    when (this) {
        ShelfRegion.AMERICAS -> R.string.shelf_region_americas
        ShelfRegion.EUROPE -> R.string.shelf_region_europe
        ShelfRegion.ASIA -> R.string.shelf_region_asia
        ShelfRegion.MIDDLE_EAST -> R.string.shelf_region_middle_east
        ShelfRegion.AFRICA -> R.string.shelf_region_africa
        ShelfRegion.OCEANIA -> R.string.shelf_region_oceania
    }

/** Between the other landmarks' names in a card's label. */
