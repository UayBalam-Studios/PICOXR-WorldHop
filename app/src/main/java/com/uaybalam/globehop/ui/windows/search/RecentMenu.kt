package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.menu.Menu
import com.pico.spatial.ui.design.menu.MenuItem
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.trip.RecentSearch
import com.uaybalam.globehop.ui.theme.GlobeHopFonts
import com.uaybalam.globehop.ui.theme.OnSystemGlass
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The clock icon's recent searches (UI-10, docs/ui/06): a Menu of up to MAX_RECENTS items, newest first, titled
 * "{FROM} → {TO}" in DM Mono (D3) over "{dates} · {passengers}", or "No recent searches". [open] lives in
 * SearchViewModel, so DBG `recent menu` can show it. [onChoose] takes the 0-based row.
 */
@Composable
fun RecentMenu(
    recents: List<RecentSearch>,
    open: Boolean,
    enabled: Boolean,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    onChoose: (Int) -> Unit,
) {
    // The Menu anchors to this Box, which holds only the icon (the knowledge base's anchor rule).
    Box {
        ToolIcon(icon = R.drawable.ic_gh_clock, label = R.string.recent, enabled = enabled, onClick = onOpen)
        if (open) OnSystemGlass {
            Menu(onDismissRequest = onDismiss) {
                if (recents.isEmpty()) {
                    MenuItem(title = { Text(text = stringResource(R.string.no_recents)) })
                }
                recents.forEachIndexed { index, recent ->
                    MenuItem(
                        title = { RecentTitle(recent) },
                        subtitle = { Text(text = recentSubtitle(recent)) },
                        onClick = { onChoose(index) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentTitle(recent: RecentSearch) {
    val title = stringResource(R.string.recent_title, recent.from, recent.to)
    Text(text = buildAnnotatedString { withStyle(SpanStyle(fontFamily = GlobeHopFonts.mono)) { append(title) } })
}

/** "Dec 10–17 · 2 passengers", or "Dec 10 · One way · 1 passenger". */
@Composable
private fun recentSubtitle(recent: RecentSearch): String {
    val dates = RecentDates.format(recent.departure, recent.returnDate, Locale.getDefault())
    val trip = if (recent.returnDate == null) stringResource(R.string.recent_subtitle, dates, stringResource(R.string.one_way)) else dates
    val passengers = pluralStringResource(R.plurals.passengers_n, recent.passengers, recent.passengers)
    return stringResource(R.string.recent_subtitle, trip, passengers)
}

/**
 * UI-10's dates: "Dec 10" for one way or a same-day return, "Dec 10–17" within a month, and "Dec 23 – Jan 3" across
 * months (docs/ui/06).
 */
object RecentDates {
    private const val MONTH_DAY = "MMM d"
    private const val DAY = "d"
    private const val SAME_MONTH_DASH = "–"
    private const val OTHER_MONTH_DASH = " – "

    fun format(departure: LocalDate, returnDate: LocalDate?, locale: Locale): String {
        val monthDay = DateTimeFormatter.ofPattern(MONTH_DAY, locale)
        val start = departure.format(monthDay)
        return when {
            returnDate == null || returnDate == departure -> start
            returnDate.year == departure.year && returnDate.month == departure.month ->
                start + SAME_MONTH_DASH + returnDate.format(DateTimeFormatter.ofPattern(DAY, locale))
            else -> start + OTHER_MONTH_DASH + returnDate.format(monthDay)
        }
    }
}
