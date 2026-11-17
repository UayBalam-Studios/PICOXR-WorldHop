package com.uaybalam.globehop.ui.windows.shelf

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.ChipsDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.landmarks.LandmarkShelf
import com.uaybalam.globehop.core.landmarks.ShelfCard
import com.uaybalam.globehop.core.landmarks.ShelfRegion
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.data.landmarks.LandmarkThumbnails
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.SmallBadge
import com.uaybalam.globehop.ui.common.ToolIcon
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.GlobeHopFonts
import com.uaybalam.globehop.ui.theme.darkPanel
import com.uaybalam.globehop.ui.theme.fadingEdges
import com.uaybalam.globehop.ui.windows.trips.Notice
import com.uaybalam.globehop.ui.windows.trips.Photo

/**
 * The landmark shelf (D43, board 21, docs/ui/mockups/V2LmStart): a planar window right of the globe, in the fares and
 * Trips windows' place. Its header counts the landmarks and cities and opens a search over every region; the region
 * filter shows All and the regions that have cities; the grid has a card per city (its first landmark's picture and
 * name, "Los Angeles · LAX +4" and a badge for its other landmarks), or a card per matching landmark while searching.
 * A card opens its landmark in the preview (ShelfSession). Back from the preview finds the region, the search and the
 * scroll position as they were; any other open starts at All.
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

/** "Landmarks", the count line and the search button (board 21). */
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

/** A city's card (board 21): its landmark's picture and name, "Seattle · SEA" or "Los Angeles · LAX +4", and "+2". */
@Composable
private fun CityCard(card: ShelfCard, photos: PhotoLoader, onClick: () -> Unit) {
    val city = card.city
    val line =
        buildAnnotatedString {
            append(city.name)
            append(CITY_SEPARATOR)
            withStyle(SpanStyle(fontFamily = GlobeHopFonts.mono)) { append(city.primary.iata) }
            if (card.moreAirports > 0) append(" " + stringResource(R.string.shelf_more_airports, card.moreAirports))
        }
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(UiConfig.SHELF_CARD_HEIGHT)
                .clip(RoundedCornerShape(UiConfig.SHELF_CARD_CORNER))
                .spatialHoverEffect()
                .background(GlobeHopColors.panelCard)
                .clickable(onClickLabel = stringResource(R.string.shelf_card_open, card.landmark.name), role = Role.Button, onClick = onClick),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(UiConfig.SHELF_CARD_PADDING)) {
            Photo(
                url = LandmarkThumbnails.urlFor(card.landmark.model),
                photos = photos,
                modifier = Modifier.fillMaxWidth().height(UiConfig.SHELF_THUMB_HEIGHT),
                contentScale = ContentScale.Fit,
                placeholder = false,
            )
            Text(
                text = card.landmark.name,
                style = PicoTheme.typography.titleSmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = UiConfig.SHELF_CARD_NAME_TOP),
            )
            Text(
                text = line,
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = UiConfig.SHELF_CARD_LINE_TOP),
            )
        }
        if (card.moreLandmarks > 0) {
            SmallBadge(
                text = stringResource(R.string.shelf_more_landmarks, card.moreLandmarks),
                description = pluralStringResource(R.plurals.shelf_more_landmarks_cd, card.moreLandmarks, card.moreLandmarks),
                modifier = Modifier.align(Alignment.TopEnd).padding(UiConfig.SHELF_BADGE_INSET),
            )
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

private const val CITY_SEPARATOR = " · "
