package com.uaybalam.worldhop.ui.volumes.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.ChipsDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialDragGesture
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.pico.spatial.ui.platform.LengthUnit
import com.pico.spatial.ui.platform.LocalPhysicalLengthConverter
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.finder.BestTime
import com.uaybalam.worldhop.core.finder.FinderAction
import com.uaybalam.worldhop.core.finder.FinderState
import com.uaybalam.worldhop.core.finder.RangeStyle
import com.uaybalam.worldhop.core.finder.TripLength
import com.uaybalam.worldhop.core.landmarks.Landmark
import com.uaybalam.worldhop.core.landmarks.PreviewSelection
import com.uaybalam.worldhop.core.landmarks.ShelfCity
import com.uaybalam.worldhop.data.landmarks.LandmarkThumbnails
import com.uaybalam.worldhop.platform.ContainerIds
import com.uaybalam.worldhop.platform.LocalAppContainer
import com.uaybalam.worldhop.platform.LocalAppLocale
import com.uaybalam.worldhop.platform.RightSpot
import com.uaybalam.worldhop.ui.common.ContainerLifecycle
import com.uaybalam.worldhop.ui.common.DateChoices
import com.uaybalam.worldhop.ui.common.MonthBars
import com.uaybalam.worldhop.ui.common.ToolIcon
import com.uaybalam.worldhop.ui.common.TourButton
import com.uaybalam.worldhop.ui.common.datesText
import com.uaybalam.worldhop.ui.common.probeContainerSize
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.GlobeHopFonts
import com.uaybalam.worldhop.ui.theme.darkPanel
import com.uaybalam.worldhop.ui.windows.search.DatesOverWindow
import com.uaybalam.worldhop.ui.windows.trips.PATTERN_DAY
import com.uaybalam.worldhop.ui.windows.trips.PATTERN_SHORT_DAY
import com.uaybalam.worldhop.ui.windows.trips.Photo
import com.uaybalam.worldhop.ui.windows.trips.dotSeparator
import com.uaybalam.worldhop.ui.windows.trips.rememberDatePattern

/**
 * A landmark's 3D preview (D43, boards 22–23, docs/ui/mockups/V2LmPreview, V2LmAirports): a fixed-scale volume in the
 * shelf's place right of the globe, the knowledge base's "Welcome to PICO OS 6" pattern. The model stands on its stand
 * and turns with a pinch and drag on it; "Pinch and drag to turn it" sits above the volume, and the card hangs under
 * it: Back, the landmark, its place line and fact, "More in …" and "Fly into" when the city has more than one, and Set
 * as destination, which reads "Your destination" once the trip's To is that airport. Place in my room is hidden this
 * round (the human's choice, 2026-11-17).
 */
@Composable
fun PreviewVolume(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val converter = LocalPhysicalLengthConverter.current
    val viewModel = remember { PreviewViewModel(app) }
    ContainerLifecycle(
        container = ContainerIds.PREVIEW,
        onShown = app.containers::onPreviewShown,
        onGone = {
            viewModel.dispose()
            app.containers.onPreviewGone()
            app.shelf.onPreviewGone()
        },
    )
    val target = remember(viewModel) { TargetEntity.hit(viewModel.prop.pivot) }
    Box(modifier = modifier.fillMaxSize().probeContainerSize(ContainerIds.PREVIEW)) {
        SpatialView(
            modifier =
                Modifier.fillMaxSize().pointerInput(viewModel) {
                    detectSpatialDragGesture(
                        context,
                        target,
                        onDragStart = { _, _ -> },
                        onDragEnd = { viewModel.onDragEnd() },
                        onDragCancel = { viewModel.onDragEnd() },
                    ) {
                        viewModel.onDrag(converter.dpToLength(with(density) { it.dragAmount.x.toDp() }, LengthUnit.Meters).toDouble())
                    }
                },
            initial = { content, _ -> viewModel.attach(content) },
        )
    }

    DatesOverWindow(RightSpot.PREVIEW)
    val load by viewModel.load.collectAsStateWithLifecycle()
    Augment(
        anchor = NormalizedPoint3D(HALF, 0f, 1f),
        alignment = AugmentContentAlignment.BottomCenter,
        offset = DpOffset3D(0.dp, -previewScaled(UiConfig.PREVIEW_PILL_GAP), 0.dp),
        cornerRadius = previewScaled(UiConfig.PREVIEW_PILL_HEIGHT / 2),
        enableMaterialBackground = false,
        focusable = false,
    ) {
        PreviewScaled { TurnPill(load) }
    }

    val catalog by app.landmarks.shelf.collectAsStateWithLifecycle()
    val selection by app.shelf.preview.collectAsStateWithLifecycle()
    val shown = selection
    val city = shown?.let { catalog?.city(it.cityId) }
    val landmark = shown?.let { catalog?.landmark(it.landmarkId) }
    if (shown != null && city != null && landmark != null) {
        Augment(
            anchor = NormalizedPoint3D(HALF, 1f, 1f),
            alignment = AugmentContentAlignment.TopCenter,
            offset = DpOffset3D(0.dp, previewScaled(UiConfig.PREVIEW_CARD_GAP), 0.dp),
            cornerRadius = previewScaled(UiConfig.PREVIEW_CARD_CORNER),
            enableMaterialBackground = false,
            focusable = false,
        ) {
            PreviewScaled { PreviewCard(city = city, landmark = landmark, selection = shown, fact = catalog?.fact(landmark.id)) }
        }
    }
}

/** "Pinch and drag to turn it" over the volume, or why there's nothing to turn yet. */
@Composable
private fun TurnPill(load: PreviewLoad) {
    Row(
        modifier =
            Modifier.height(UiConfig.PREVIEW_PILL_HEIGHT)
                .darkPanel(UiConfig.PREVIEW_PILL_HEIGHT / 2)
                .probeContainerSize(PILL_PROBE)
                .padding(start = UiConfig.PREVIEW_PILL_PADDING_START, end = UiConfig.PREVIEW_PILL_PADDING_END),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (load == PreviewLoad.READY) {
            Icon(painter = painterResource(R.drawable.ic_gh_turn), contentDescription = null, modifier = Modifier.size(UiConfig.DOCK_HINT_ICON))
        }
        Text(
            text =
                stringResource(
                    when (load) {
                        PreviewLoad.LOADING -> R.string.preview_loading
                        PreviewLoad.READY -> R.string.preview_turn
                        PreviewLoad.FAILED -> R.string.preview_failed
                    },
                ),
            style = PicoTheme.typography.bodyMedium,
            maxLines = 1,
        )
    }
}

/** The card under the volume (boards 22–23). */
@Composable
private fun PreviewCard(city: ShelfCity, landmark: Landmark, selection: PreviewSelection, fact: String?) {
    val app = LocalAppContainer.current
    val trip by app.tripRepository.state.collectAsStateWithLifecycle()
    val airports by app.airports.state.collectAsStateWithLifecycle()
    val fromPicks by app.shelf.fromPicks.collectAsStateWithLifecycle()
    val finder by app.finder.state.collectAsStateWithLifecycle()
    // Opened from Chupi's picks (D56, board 7): the pick's best months, Chupi's dates and Set up this trip.
    val pick = finder.detail?.takeIf { fromPicks && it.place.shelf == city.id }
    Column(
        modifier =
            Modifier.width(UiConfig.PREVIEW_CARD_WIDTH)
                .darkPanel(UiConfig.PREVIEW_CARD_CORNER)
                .probeContainerSize(CARD_PROBE)
                .padding(
                    start = UiConfig.PREVIEW_CARD_PADDING_H,
                    end = UiConfig.PREVIEW_CARD_PADDING_H,
                    top = UiConfig.PREVIEW_CARD_PADDING_TOP,
                    bottom = UiConfig.PREVIEW_CARD_PADDING_BOTTOM,
                ),
        verticalArrangement = Arrangement.spacedBy(UiConfig.PREVIEW_CARD_SPACING),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.PREVIEW_TITLE_GAP), verticalAlignment = Alignment.CenterVertically) {
            ToolIcon(
                icon = R.drawable.ic_gh_chevron_left,
                label = if (fromPicks) R.string.finder_back_to_picks else R.string.preview_back,
                enabled = true,
                onClick = app.shelf::back,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = landmark.shownName, style = PicoTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(text = city.shownPlace, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary, maxLines = 1)
            }
            if (city.airports.size == 1) CodeChip(city.primary.iata)
        }
        fact?.let { Text(text = it, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary) }
        if (city.landmarks.size > 1) {
            Section(stringResource(R.string.preview_more, city.shownName)) {
                for (row in city.landmarks.chunked(MORE_COLUMNS)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.PREVIEW_CARD_SPACING)) {
                        for (other in row) {
                            MoreChip(other, selected = other.id == landmark.id, modifier = Modifier.weight(1f)) { app.shelf.selectLandmark(other.id) }
                        }
                        if (row.size < MORE_COLUMNS) Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        if (city.airports.size > 1) {
            Section(stringResource(R.string.preview_fly_into)) {
                for (row in city.airports.chunked(UiConfig.PREVIEW_AIRPORT_COLUMNS)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                        for (airport in row) {
                            val label = airport.shownLabel.ifBlank { (airports as? AirportsState.Ready)?.index?.get(airport.iata)?.nameIn(LocalAppLocale.current.ui).orEmpty() }
                            AirportChip(airport.iata, label, on = airport.iata == selection.airport) { app.shelf.selectAirport(airport.iata) }
                        }
                    }
                }
            }
        }
        if (pick != null && trip.to != selection.airport) {
            ChupisDates(pick.place.months, pick.place.name, finder)
        } else {
            DestinationButton(
                set = trip.to == selection.airport,
                iata = selection.airport.takeIf { city.airports.size > 1 },
                onClick = app.shelf::setDestination,
            )
        }
    }
}

/** A pick's best months, Chupi's dates and Set up this trip (D56, board 7), in place of Set as destination. */
@Composable
private fun ChupisDates(months: List<Int>, name: String, state: FinderState) {
    val app = LocalAppContainer.current
    val locale = LocalAppLocale.current.locale
    val days = rememberDatePattern(locale, PATTERN_DAY)
    val short = rememberDatePattern(locale, PATTERN_SHORT_DAY)
    val length = state.answers.length ?: TripLength.WEEK
    Section(stringResource(R.string.picks_best_time) + dotSeparator() + BestTime.text(months, locale, RangeStyle.of(LocalAppLocale.current.ui))) {
        MonthBars(months, if (state.answers.anyTime) emptySet() else state.answers.months, name, locale)
    }
    Section(stringResource(R.string.picks_dates_title) + dotSeparator() + pluralStringResource(R.plurals.picks_nights, length.nights, length.nights)) {
        DateChoices(state.options, state.option, days) { app.finder.dispatch(FinderAction.PickOption(it)) }
    }
    state.chosenOption?.let { option ->
        TourButton(stringResource(R.string.finder_set_up, datesText(option, short)), primary = true, modifier = Modifier.fillMaxWidth()) {
            app.finder.dispatch(FinderAction.SetUp)
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.PREVIEW_SECTION_GAP)) {
        Text(text = title, style = PicoTheme.typography.labelSmall, color = PicoTheme.colorScheme.labelSecondary)
        content()
    }
}

/** The city's one airport code, in DM Mono, beside the title (board 22). */
@Composable
private fun CodeChip(iata: String) {
    Box(
        modifier =
            Modifier.height(UiConfig.PREVIEW_CODE_HEIGHT)
                .clip(RoundedCornerShape(UiConfig.PREVIEW_CODE_HEIGHT / 2))
                .background(GlobeHopColors.panelFill)
                .padding(horizontal = UiConfig.PREVIEW_CODE_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = iata, style = PicoTheme.typography.bodySmall, fontFamily = GlobeHopFonts.mono)
    }
}

/** One of the city's landmarks under "More in …" (board 23): its picture and name, the shown one selected. */
@Composable
private fun MoreChip(landmark: Landmark, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val app = LocalAppContainer.current
    Row(
        modifier =
            modifier
                .height(UiConfig.PREVIEW_MORE_HEIGHT)
                .clip(RoundedCornerShape(UiConfig.PREVIEW_MORE_CORNER))
                .spatialHoverEffect()
                .background(if (selected) GlobeHopColors.selectedFill else GlobeHopColors.panelFill)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(start = UiConfig.PREVIEW_MORE_PADDING_START, end = UiConfig.PREVIEW_MORE_PADDING_END),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Photo(
            url = LandmarkThumbnails.urlFor(landmark.model),
            photos = app.thumbnails,
            modifier = Modifier.size(UiConfig.PREVIEW_MORE_THUMB),
            contentScale = ContentScale.Fit,
            placeholder = false,
        )
        Text(text = landmark.shownName, style = PicoTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** One of the city's airports under "Fly into" (board 23): "LAX Los Angeles Intl", the chosen one white. */
@Composable
private fun AirportChip(iata: String, label: String, on: Boolean, onClick: () -> Unit) {
    ToggleableChip(
        label = {
            Text(
                text =
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontFamily = GlobeHopFonts.mono)) { append(iata) }
                        if (label.isNotBlank()) append(" $label")
                    },
                style = PicoTheme.typography.labelLarge,
                maxLines = 1,
            )
        },
        isToggleOn = on,
        onClick = onClick,
        chipSize = ChipsDefaults.chipSize(height = UiConfig.PREVIEW_AIRPORT_HEIGHT),
        colors =
            ChipsDefaults.toggleableChipColors(
                contentColor = PicoTheme.colorScheme.labelPrimary,
                backgroundColor = GlobeHopColors.panelFill,
                activeContentColor = GlobeHopColors.onSegmentSelected,
                activeBackgroundColor = GlobeHopColors.segmentSelected,
            ),
    )
}

/**
 * Set as destination (boards 22–24): cobalt with the pin, "Set LAX as destination" when the city has several
 * airports; white with the check, "Your destination", once the trip's To is that airport.
 */
@Composable
private fun DestinationButton(set: Boolean, iata: String?, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        size = ButtonDefaults.buttonSize(height = UiConfig.PREVIEW_BUTTON_HEIGHT),
        shape = RoundedCornerShape(UiConfig.PREVIEW_BUTTON_CORNER),
        colors =
            if (set) {
                ButtonDefaults.buttonColors(containerColor = GlobeHopColors.segmentSelected, contentColor = GlobeHopColors.onSegmentSelected)
            } else {
                ButtonDefaults.buttonColors(containerColor = GlobeHopColors.action, contentColor = PicoTheme.colorScheme.labelPrimaryLight)
            },
        leadingIcon = {
            Icon(
                painter = painterResource(if (set) R.drawable.ic_gh_check else R.drawable.ic_gh_pin),
                contentDescription = null,
                modifier = Modifier.size(UiConfig.SMALL_ICON),
            )
        },
    ) {
        Text(
            text =
                when {
                    set -> stringResource(R.string.preview_your_destination)
                    iata != null -> stringResource(R.string.preview_set_destination_at, iata)
                    else -> stringResource(R.string.preview_set_destination)
                },
            maxLines = 1,
        )
    }
}

/** The preview's Augments at UiConfig.PREVIEW_AUGMENT_SCALE (a fixed-scale volume's Augments draw at 0.8 mm a dp). */
@Composable
private fun PreviewScaled(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density * UiConfig.PREVIEW_AUGMENT_SCALE, density.fontScale), content = content)
}

/** A size passed to the system outside [PreviewScaled] (an Augment's corner or offset), at the same scale. */
private fun previewScaled(size: Dp): Dp = size * UiConfig.PREVIEW_AUGMENT_SCALE

private const val HALF = 0.5f
private const val MORE_COLUMNS = 2
private const val PILL_PROBE = "preview_pill"
private const val CARD_PROBE = "preview_card"
