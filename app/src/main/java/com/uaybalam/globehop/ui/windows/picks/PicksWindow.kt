package com.uaybalam.globehop.ui.windows.picks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.AirportsState
import com.uaybalam.globehop.core.config.FinderConfig
import com.uaybalam.globehop.core.finder.BestTime
import com.uaybalam.globehop.core.finder.FinderAction
import com.uaybalam.globehop.core.finder.FinderAnswers
import com.uaybalam.globehop.core.finder.FinderStage
import com.uaybalam.globehop.core.finder.FinderState
import com.uaybalam.globehop.core.finder.Scored
import com.uaybalam.globehop.core.finder.TripLength
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.math.Geo
import com.uaybalam.globehop.data.landmarks.LandmarkThumbnails
import com.uaybalam.globehop.domain.FinderSession
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.platform.RightSpot
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.DateChoices
import com.uaybalam.globehop.ui.common.MonthBars
import com.uaybalam.globehop.ui.common.ToolIcon
import com.uaybalam.globehop.ui.common.TourButton
import com.uaybalam.globehop.ui.common.datesText
import com.uaybalam.globehop.ui.common.fitWindowHeight
import com.uaybalam.globehop.ui.common.label
import com.uaybalam.globehop.ui.common.picksTitle
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.GlobeHopFonts
import com.uaybalam.globehop.ui.theme.darkPanel
import com.uaybalam.globehop.ui.windows.search.DatesOverWindow
import com.uaybalam.globehop.ui.windows.trips.Notice
import com.uaybalam.globehop.ui.windows.trips.PATTERN_DAY
import com.uaybalam.globehop.ui.windows.trips.PATTERN_SHORT_DAY
import com.uaybalam.globehop.ui.windows.trips.Photo
import com.uaybalam.globehop.ui.windows.trips.rememberDatePattern
import java.time.Month
import java.util.Locale

/**
 * Chupi's picks (D56, board 6): a planar window right of the globe, in the shelf's place, opened when the four questions
 * are answered. "Picked by Chupi" over a title from your months, your answers as small chips, a card per pick (its
 * landmark's picture, or "Shown on the globe" for a place without one; its name, country and distance; its pitch; its
 * best months as bars, yours lit), and the line saying the picks come from the built-in guide. A card is Tell me about.
 * For a place without a landmark, its details show here too (board 7's dates without the 3D): the bars, Chupi's dates
 * and Set up this trip. Nothing here touches the network.
 *
 * The window is as tall as what it shows (the human, 2026-11-29): [onHeight] gets the content's height
 * ([fitWindowHeight]) for the window's constraints, so the details with one or two dates, or fewer picks, don't sit
 * over empty panel; past PICKS_HEIGHT the list scrolls.
 */
@Composable
fun PicksWindow(onHeight: (Dp) -> Unit, modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val finder = app.finder
    val state by finder.state.collectAsStateWithLifecycle()
    val shelf by app.landmarks.shelf.collectAsStateWithLifecycle()
    val airports by app.airports.state.collectAsStateWithLifecycle()
    val settings by app.settings.state.collectAsStateWithLifecycle()
    ContainerLifecycle(container = ContainerIds.PICKS, onShown = app.containers::onPicksShown, onGone = app.containers::onPicksGone)
    DatesOverWindow(RightSpot.PICKS)
    val locale = Locale.getDefault()
    val units = settings.effectiveUnits(locale.country)
    val from = (airports as? AirportsState.Ready)?.index?.get(state.answers.from.orEmpty())
    val northern = (from?.lat ?: 0.0) >= 0.0
    val detail = state.detail?.takeIf { state.stage == FinderStage.DETAIL && it.place.shelf == null }
    Box(modifier = modifier.fillMaxSize().darkPanel().probeContainerSize(ContainerIds.PICKS)) {
        Column(
            modifier =
                Modifier.fitWindowHeight(ContainerIds.PICKS, UiConfig.PICKS_MIN_HEIGHT, UiConfig.PICKS_HEIGHT, UiConfig.PICKS_FIT_WAIT_MS, onHeight)
                    .fillMaxWidth()
                    .padding(UiConfig.PICKS_PADDING),
            verticalArrangement = Arrangement.spacedBy(UiConfig.PICKS_GAP),
        ) {
            PicksContent(detail, state, finder, shelf, units, locale, northern)
        }
    }
}

/** The picks, or a place's details; each part as tall as it needs, the list scrolling past the window's cap. */
@Composable
private fun ColumnScope.PicksContent(
    detail: Scored?,
    state: FinderState,
    finder: FinderSession,
    shelf: ShelfCatalog?,
    units: DistanceUnit,
    locale: Locale,
    northern: Boolean,
) {
    if (detail != null) {
        Detail(detail, state, finder, units, locale)
    } else {
        Header(title = picksTitle(state.answers, northern, locale), onEdit = { finder.dispatch(FinderAction.Edit) })
        Answers(state.answers, locale)
        Column(
            modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(UiConfig.PICKS_CARD_GAP),
        ) {
            if (state.shown.isEmpty()) Notice(stringResource(R.string.picks_none))
            state.shown.forEachIndexed { i, pick ->
                PickCard(pick, best = i == 0, yours = yourMonths(state.answers), shelf = shelf, units = units, locale = locale) {
                    finder.dispatch(FinderAction.Tell(i))
                }
            }
        }
        Text(text = stringResource(R.string.picks_footnote), style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
    }
}

@Composable
private fun Header(title: String, onEdit: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(start = UiConfig.PICKS_HEADER_INSET), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = stringResource(R.string.picks_label).uppercase(Locale.getDefault()), style = PicoTheme.typography.labelMedium, color = GlobeHopColors.tourLabel)
            Text(text = title, style = PicoTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        TourButton(stringResource(R.string.picks_edit), primary = false, onClick = onEdit)
    }
}

/** Your answers as small chips, wrapping as board 6 draws them: From, who's coming, how far, the styles, the weather, the months, the length. */
@Composable
private fun Answers(answers: FinderAnswers, locale: Locale) {
    val chips =
        buildList {
            answers.from?.let { add(stringResource(R.string.picks_from, it)) }
            answers.company?.let { add(stringResource(it.label())) }
            answers.reach?.let { add(stringResource(it.label())) }
            if (answers.styles.isNotEmpty()) add(answers.styles.sortedBy { it.ordinal }.map { stringResource(it.label()) }.joinToString(LIST_GAP))
            answers.weather?.let { add(stringResource(it.label())) }
            if (answers.anyTime) {
                add(stringResource(R.string.finder_any_time))
            } else if (answers.months.isNotEmpty()) {
                add(BestTime.text(List(Month.entries.size) { if (Month.of(it + 1) in answers.months) FinderConfig.MAX_SCORE else 0 }, locale))
            }
            answers.length?.let { add(stringResource(it.label())) }
        }
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.FINDER_GROUP_GAP),
        verticalArrangement = Arrangement.spacedBy(UiConfig.FINDER_GROUP_GAP),
    ) {
        for (chip in chips) {
            Box(
                modifier =
                    Modifier.height(UiConfig.PICKS_ANSWER_HEIGHT)
                        .clip(RoundedCornerShape(UiConfig.PICKS_ANSWER_CORNER))
                        .background(GlobeHopColors.panelFill)
                        .padding(horizontal = UiConfig.PICKS_ANSWER_PADDING),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = chip,
                    style = PicoTheme.typography.labelMedium,
                    color = PicoTheme.colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** A pick (board 6): the best match on Eye Indigo's fill, the others on the card fill. */
@Composable
private fun PickCard(pick: Scored, best: Boolean, yours: Set<Month>, shelf: ShelfCatalog?, units: DistanceUnit, locale: Locale, onClick: () -> Unit) {
    val app = LocalAppContainer.current
    val place = pick.place
    val label = stringResource(R.string.picks_open, place.name)
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(UiConfig.PICKS_CARD_CORNER))
                .spatialHoverEffect()
                .background(if (best) GlobeHopColors.bestMatch else GlobeHopColors.panelCard)
                .clickable(onClickLabel = label, role = Role.Button, onClick = onClick)
                .padding(UiConfig.PICKS_CARD_PADDING),
        horizontalArrangement = Arrangement.spacedBy(UiConfig.PICKS_GAP),
    ) {
        val landmark = place.shelf?.let { shelf?.city(it)?.lead }
        Box(
            modifier =
                Modifier.width(UiConfig.PICKS_PICTURE_WIDTH)
                    .height(UiConfig.PICKS_CARD_HEIGHT)
                    .clip(RoundedCornerShape(UiConfig.PICKS_PICTURE_CORNER))
                    .background(if (landmark != null) GlobeHopColors.panelCard else GlobeHopColors.globeTile),
            contentAlignment = Alignment.Center,
        ) {
            if (landmark != null) {
                Photo(
                    url = LandmarkThumbnails.urlFor(landmark.model),
                    photos = app.thumbnails,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                    placeholder = false,
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_gh_globe),
                        contentDescription = null,
                        tint = GlobeHopColors.activeField,
                        modifier = Modifier.size(UiConfig.PICKS_GLOBE_ICON),
                    )
                    Text(text = stringResource(R.string.picks_on_globe), style = PicoTheme.typography.labelSmall, color = PicoTheme.colorScheme.labelSecondary)
                }
            }
        }
        Column(modifier = Modifier.weight(1f).height(UiConfig.PICKS_CARD_HEIGHT), verticalArrangement = Arrangement.spacedBy(UiConfig.FINDER_GROUP_GAP)) {
            if (best) Text(text = stringResource(R.string.picks_best_match), style = PicoTheme.typography.labelSmall, color = GlobeHopColors.activeField)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = place.name, style = PicoTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = stringResource(R.string.picks_place_line, place.country, Geo.format(pick.km, units, locale)),
                        style = PicoTheme.typography.bodySmall,
                        color = PicoTheme.colorScheme.labelSecondary,
                        maxLines = 1,
                    )
                }
                Code(place.iata)
            }
            Text(text = place.pitch, style = PicoTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            BestTimeLine(place.months, locale)
            MonthBars(place.months, yours, place.name, locale)
        }
    }
}

/** A place without a landmark's details (board 7 without the 3D): Back, its name, its best months and Chupi's dates. */
@Composable
private fun ColumnScope.Detail(pick: Scored, state: FinderState, finder: FinderSession, units: DistanceUnit, locale: Locale) {
    val place = pick.place
    val days = rememberDatePattern(locale, PATTERN_DAY)
    val short = rememberDatePattern(locale, PATTERN_SHORT_DAY)
    val length = state.answers.length ?: TripLength.WEEK
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        ToolIcon(icon = R.drawable.ic_gh_chevron_left, label = R.string.picks_back, enabled = true) { finder.dispatch(FinderAction.Back) }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = place.name, style = PicoTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                text = stringResource(R.string.picks_place_line, place.country, Geo.format(pick.km, units, locale)),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
        Code(place.iata)
    }
    Column(
        modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(UiConfig.PICKS_GAP),
    ) {
        Text(text = place.pitch, style = PicoTheme.typography.bodyMedium)
        BestTimeLine(place.months, locale)
        MonthBars(place.months, yourMonths(state.answers), place.name, locale)
        Text(
            text = stringResource(R.string.picks_dates_title) + LIST_GAP + pluralStringResource(R.plurals.picks_nights, length.nights, length.nights),
            style = PicoTheme.typography.titleSmall,
        )
        DateChoices(state.options, state.option, days) { finder.dispatch(FinderAction.PickOption(it)) }
    }
    state.chosenOption?.let { option ->
        TourButton(stringResource(R.string.finder_set_up, datesText(option, short)), primary = true, modifier = Modifier.fillMaxWidth()) {
            finder.dispatch(FinderAction.SetUp)
        }
    }
}

@Composable
private fun BestTimeLine(months: List<Int>, locale: Locale) {
    Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP), verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(R.string.picks_best_time).uppercase(locale), style = PicoTheme.typography.labelSmall, color = GlobeHopColors.tourLabel)
        Text(text = BestTime.text(months, locale), style = PicoTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun Code(iata: String) {
    Box(
        modifier =
            Modifier.height(UiConfig.PICKS_CODE_HEIGHT)
                .clip(RoundedCornerShape(UiConfig.PICKS_CODE_HEIGHT / 2))
                .background(GlobeHopColors.panelFillLight)
                .padding(horizontal = UiConfig.PICKS_CODE_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = iata, style = PicoTheme.typography.labelMedium, fontFamily = GlobeHopFonts.mono)
    }
}

/** The months to light: none for any time. */
private fun yourMonths(answers: FinderAnswers): Set<Month> = if (answers.anyTime) emptySet() else answers.months

private const val LIST_GAP = " · "
