package com.uaybalam.worldhop.ui.common

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.ChipsDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.config.FinderConfig
import com.uaybalam.worldhop.core.finder.BestTime
import com.uaybalam.worldhop.core.finder.Company
import com.uaybalam.worldhop.core.finder.DateOption
import com.uaybalam.worldhop.core.finder.FinderAnswers
import com.uaybalam.worldhop.core.finder.MonthPart
import com.uaybalam.worldhop.core.finder.RangeStyle
import com.uaybalam.worldhop.core.finder.Reach
import com.uaybalam.worldhop.core.finder.Season
import com.uaybalam.worldhop.core.finder.TripLength
import com.uaybalam.worldhop.core.finder.TripStyle
import com.uaybalam.worldhop.core.finder.WeatherWish
import com.uaybalam.worldhop.platform.LocalAppLocale
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** "BEST TIME Mar – May, Oct – Nov" (boards 6–7): a guide place's great months, in the picks and Chupi's guide card (D57). */
@Composable
fun BestTimeLine(months: List<Int>, locale: Locale) {
    Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP), verticalAlignment = Alignment.CenterVertically) {
        Text(text = stringResource(R.string.picks_best_time).uppercase(locale), style = PicoTheme.typography.labelSmall, color = GlobeHopColors.tourLabel)
        Text(text = BestTime.text(months, locale, RangeStyle.of(LocalAppLocale.current.ui)), style = PicoTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * A pick's months as bars (D56, boards 6–7): a column per month, its bar as tall as the month is good (0–3), your months
 * on a tint with their letter in white. Read out as one line: [name]'s best months, then that yours are highlighted.
 */
@Composable
fun MonthBars(months: List<Int>, yours: Set<Month>, name: String, locale: Locale, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.picks_months_label, name, BestTime.text(months, locale, RangeStyle.of(LocalAppLocale.current.ui)))
    Row(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(UiConfig.MONTH_BAR_GAP),
    ) {
        for (month in Month.entries) {
            val mine = month in yours
            val level = months.getOrNull(month.ordinal)?.coerceIn(0, FinderConfig.MAX_SCORE) ?: 0
            Column(
                modifier =
                    Modifier.weight(1f)
                        .height(UiConfig.MONTH_COLUMN_HEIGHT)
                        .clip(RoundedCornerShape(UiConfig.MONTH_COLUMN_CORNER))
                        .background(if (mine) GlobeHopColors.monthYours else Color.Transparent),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(UiConfig.MONTH_BAR_GAP, Alignment.Bottom),
            ) {
                Box(
                    modifier =
                        Modifier.width(UiConfig.MONTH_BAR_WIDTH)
                            .height(UiConfig.MONTH_BARS[level])
                            .clip(RoundedCornerShape(UiConfig.MONTH_BAR_CORNER))
                            .background(GlobeHopColors.monthBars[level]),
                )
                Text(
                    text = month.getDisplayName(TextStyle.NARROW, locale),
                    style = PicoTheme.typography.labelSmall,
                    fontWeight = if (mine) FontWeight.Bold else null,
                    color = if (mine) GlobeHopColors.onPanel else PicoTheme.colorScheme.labelSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

/** A finder chip (D56): SpatialUI's ToggleableChip, picked in Bone with Jaguar Cobalt as the shelf's region chips. */
@Composable
fun FinderChip(label: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    ToggleableChip(
        label = { Text(text = label, style = PicoTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        isToggleOn = on,
        onClick = onClick,
        modifier = modifier,
        chipSize = ChipsDefaults.chipSize(height = UiConfig.FINDER_CHIP_HEIGHT),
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
 * Chupi's dates for a pick (board 7): a row per stay, the chosen one tinted, each with what peaks then (else the first
 * is "The best fit for your months", or "The next good time" past them, and the others "Another good time") and, on the
 * first, "Chupi's pick".
 */
@Composable
fun DateChoices(options: List<DateOption>, chosen: Int, days: DateTimeFormatter, onPick: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        options.forEachIndexed { i, option ->
            val selected = i == chosen
            val why =
                option.peak?.let { stringResource(R.string.picks_dates_peak, it.what.replaceFirstChar { c -> c.titlecase(LocalAppLocale.current.locale) }) }
                    ?: when {
                        i > 0 -> stringResource(R.string.picks_dates_other)
                        option.outsideMonths -> stringResource(R.string.picks_dates_next)
                        else -> stringResource(R.string.picks_dates_best)
                    }
            Row(
                modifier =
                    Modifier.fillMaxWidth()
                        .heightIn(min = UiConfig.PICKS_DATE_ROW_HEIGHT)
                        .clip(RoundedCornerShape(UiConfig.PICKS_DATE_CORNER))
                        .spatialHoverEffect()
                        .background(if (selected) GlobeHopColors.bestMatch else GlobeHopColors.panelCard)
                        .selectable(selected = selected, role = Role.RadioButton, onClick = { onPick(i) })
                        .padding(horizontal = UiConfig.PICKS_CARD_PADDING),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = datesText(option, days), style = PicoTheme.typography.titleSmall, maxLines = 1)
                    Text(text = why, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary, maxLines = 1)
                }
                if (i == 0) {
                    Text(text = stringResource(R.string.picks_dates_chupis), style = PicoTheme.typography.labelMedium, color = GlobeHopColors.activeField)
                }
            }
        }
    }
}

/** "Sat, Mar 27 – Sat, Apr 3". */
@Composable
fun datesText(option: DateOption, days: DateTimeFormatter): String =
    stringResource(R.string.finder_dates_range, days.format(option.departure), days.format(option.returnDate))

/** [month]'s full name, as in "the blossoms peak in late March". */
fun monthName(month: Month, locale: Locale): String = month.getDisplayName(TextStyle.FULL, locale)

@StringRes
fun MonthPart.label(): Int =
    when (this) {
        MonthPart.EARLY -> R.string.finder_part_early
        MonthPart.MID -> R.string.finder_part_mid
        MonthPart.LATE -> R.string.finder_part_late
    }

@StringRes
fun Company.label(): Int =
    when (this) {
        Company.SOLO -> R.string.finder_who_solo
        Company.COUPLE -> R.string.finder_who_couple
        Company.FAMILY -> R.string.finder_who_family
        Company.FRIENDS -> R.string.finder_who_friends
    }

@StringRes
fun Reach.label(): Int =
    when (this) {
        Reach.SHORT -> R.string.finder_reach_short
        Reach.MID -> R.string.finder_reach_mid
        Reach.ANYWHERE -> R.string.finder_reach_any
    }

@StringRes
fun TripStyle.label(): Int =
    when (this) {
        TripStyle.BEACHES -> R.string.finder_style_beaches
        TripStyle.CITIES -> R.string.finder_style_cities
        TripStyle.NATURE -> R.string.finder_style_nature
        TripStyle.FOOD -> R.string.finder_style_food
        TripStyle.HISTORY -> R.string.finder_style_history
        TripStyle.SNOW -> R.string.finder_style_snow
    }

@StringRes
fun WeatherWish.label(): Int =
    when (this) {
        WeatherWish.WARM -> R.string.finder_weather_warm
        WeatherWish.MILD -> R.string.finder_weather_mild
        WeatherWish.COOL -> R.string.finder_weather_cool
        WeatherWish.ANY -> R.string.finder_weather_any
    }

@StringRes
fun TripLength.label(): Int =
    when (this) {
        TripLength.LONG_WEEKEND -> R.string.finder_length_weekend
        TripLength.WEEK -> R.string.finder_length_week
        TripLength.TWO_WEEKS -> R.string.finder_length_two_weeks
    }

@StringRes
private fun Season.label(): Int =
    when (this) {
        Season.SPRING -> R.string.picks_season_spring
        Season.SUMMER -> R.string.picks_season_summer
        Season.AUTUMN -> R.string.picks_season_autumn
        Season.WINTER -> R.string.picks_season_winter
    }

/** The picks' title (board 6): "Where to go this spring", "Where to go in Jun – Jul", or "Where to go" for any time. */
@Composable
fun picksTitle(answers: FinderAnswers, northern: Boolean, locale: Locale): String {
    if (answers.anyTime || answers.months.isEmpty()) return stringResource(R.string.picks_title)
    val season = Season.of(answers.months, northern)
    if (season != null) return stringResource(R.string.picks_title_season, stringResource(season.label()))
    val months = List(Month.entries.size) { if (Month.of(it + 1) in answers.months) FinderConfig.MAX_SCORE else 0 }
    return stringResource(R.string.picks_title_months, BestTime.text(months, locale, RangeStyle.of(LocalAppLocale.current.ui)))
}
