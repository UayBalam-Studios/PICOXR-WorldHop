package com.uaybalam.worldhop.ui.windows.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.finder.RangeStyle
import com.uaybalam.worldhop.core.trip.RecentSearch
import com.uaybalam.worldhop.platform.LocalAppLocale
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.GlobeHopFonts
import com.uaybalam.worldhop.ui.theme.darkPanel
import com.uaybalam.worldhop.ui.windows.trips.PATTERN_DATE
import com.uaybalam.worldhop.ui.windows.trips.PATTERN_SHORT_DAY
import com.uaybalam.worldhop.ui.windows.trips.rememberDatePattern
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The recent searches (UI-10, D41, docs/ui/mockups/V2Dock "Empty field"): above the dock while a field is focused and
 * empty, up to MAX_RECENTS rows, newest first, each "{FROM} → {TO}" in DM Mono (D3) over "{dates} · {passengers}", then
 * the reminder that a pinch on the globe works too. [onChoose] takes the 0-based row.
 */
@Composable
fun RecentsPanel(recents: List<RecentSearch>, onChoose: (Int) -> Unit) {
    Column(
        modifier =
            Modifier.width(UiConfig.DOCK_LIST_WIDTH)
                .darkPanel(UiConfig.DOCK_LIST_CORNER, GlobeHopColors.popupPanel)
                .padding(UiConfig.DOCK_LIST_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.COLUMN_GAP),
    ) {
        Text(
            text = stringResource(R.string.recent_searches),
            modifier = Modifier.padding(horizontal = UiConfig.ITEM_GAP),
            style = PicoTheme.typography.bodySmall,
            color = PicoTheme.colorScheme.labelSecondary,
        )
        recents.forEachIndexed { index, recent ->
            ListItem(
                headlineContent = { RecentTitle(recent) },
                modifier = Modifier.height(UiConfig.DOCK_LIST_ROW).clickable { onChoose(index) },
                supportingContent = { Text(text = recentSubtitle(recent), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingContent = {
                    Icon(painter = painterResource(R.drawable.ic_gh_clock), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
                },
            )
        }
        HorizontalDivider()
        Row(
            modifier = Modifier.padding(horizontal = UiConfig.ITEM_GAP),
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painter = painterResource(R.drawable.ic_gh_globe), contentDescription = null, modifier = Modifier.size(UiConfig.DOCK_HINT_ICON))
            Text(
                text = stringResource(R.string.recents_globe_hint),
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
            )
        }
    }
}

@Composable
private fun RecentTitle(recent: RecentSearch) {
    val title = stringResource(R.string.recent_title, recent.from, recent.to)
    Text(text = buildAnnotatedString { withStyle(SpanStyle(fontFamily = GlobeHopFonts.mono)) { append(title) } }, maxLines = 1)
}

/** "Dec 10–17 · 2 adults", or "Dec 10 · One way · 1 adult". */
@Composable
private fun recentSubtitle(recent: RecentSearch): String {
    val locale = LocalAppLocale.current
    val dates =
        RecentDates.format(
            recent.departure,
            recent.returnDate,
            rememberDatePattern(locale.locale, PATTERN_SHORT_DAY),
            rememberDatePattern(locale.locale, PATTERN_DATE),
            RangeStyle.of(locale.ui),
        )
    val trip = if (recent.returnDate == null) stringResource(R.string.recent_subtitle, dates, stringResource(R.string.one_way)) else dates
    val adults = pluralStringResource(R.plurals.adults_n, recent.passengers, recent.passengers)
    return stringResource(R.string.recent_subtitle, trip, adults)
}

/**
 * UI-10's dates: "Dec 10" for one way or a same-day return, "Dec 10–17" within a month, and "Dec 23 – Jan 3" across
 * months (docs/ui/06).
 */
object RecentDates {
    private const val MONTH_DAY = "MMM d"
    private const val DAY = "d"

    /** In [locale]'s fixed English-style patterns ("Dec 10–17"); the panel uses the locale's own (D59). */
    fun format(departure: LocalDate, returnDate: LocalDate?, locale: Locale): String =
        format(departure, returnDate, DateTimeFormatter.ofPattern(MONTH_DAY, locale), DateTimeFormatter.ofPattern(DAY, locale), RangeStyle.EN)

    /**
     * With [monthDay] and [day] for the locale ("Dec 10", "17"; "12月10日", "17日") and its [style]'s dash: tight within a
     * month, and spaced across months where the language spaces it ("Dec 10–17", "Dec 23 – Jan 3", "12月23日–1月3日").
     */
    fun format(departure: LocalDate, returnDate: LocalDate?, monthDay: DateTimeFormatter, day: DateTimeFormatter, style: RangeStyle): String {
        val start = departure.format(monthDay)
        return when {
            returnDate == null || returnDate == departure -> start
            returnDate.year == departure.year && returnDate.month == departure.month -> start + style.range.trim() + returnDate.format(day)
            else -> start + style.range + returnDate.format(monthDay)
        }
    }
}
