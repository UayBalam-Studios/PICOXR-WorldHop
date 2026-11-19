package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.ui.common.tourHalo
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The picker's millisecond values are UTC midnights: 6.1.9's CalendarModelImpl builds them with `ZoneOffset.UTC` and
 * `atStartOfDay`, so dates convert through UTC and never shift a day in other time zones (FR-05, R-07).
 */
object DateMillis {
    fun of(date: LocalDate): Long = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    fun toDate(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
}

/**
 * The dock's dates (UI-04, D41, docs/ui/mockups/V2Dock): its value line, "Add dates" until a departure is set, then
 * "Dec 9" one way, or "Dec 9 – Dec 16" (with [returnLabel] for a return not picked yet) through [rangeTemplate].
 */
internal fun dockDatesValue(
    departure: LocalDate?,
    returnDate: LocalDate?,
    oneWay: Boolean,
    format: DateTimeFormatter,
    addDates: String,
    returnLabel: String,
    rangeTemplate: String,
): String {
    val start = departure?.format(format) ?: return addDates
    if (oneWay) return start
    return rangeTemplate.format(start, returnDate?.format(format) ?: returnLabel)
}

/**
 * The dates button (UI-03, UI-04, D41): "Round trip · 1 adult" over the dates. It opens the date panel above the dock
 * ([DatesPanel]), which also holds the trip type and the adults. The pickers in 6.1.9 can't limit the selectable range,
 * so TripRules blocks dates outside [today, today + 330] instead (D8). The first-flight tour's step 3 [highlighted]s it
 * (D44, board 20): the halo and the light fill.
 */
@Composable
fun DockDatesButton(trip: TripDraft, enabled: Boolean, onOpen: () -> Unit, highlighted: Boolean = false, modifier: Modifier = Modifier) {
    val format = remember { DateTimeFormatter.ofPattern(DOCK_DATE_PATTERN, Locale.getDefault()) }
    val oneWay = trip.tripType == TripType.ONE_WAY
    val caption =
        stringResource(
            R.string.dock_dates_caption,
            stringResource(if (oneWay) R.string.one_way else R.string.round_trip),
            pluralStringResource(R.plurals.adults_n, trip.passengers, trip.passengers),
        )
    val value =
        dockDatesValue(
            departure = trip.departure,
            returnDate = trip.returnDate,
            oneWay = oneWay,
            format = format,
            addDates = stringResource(R.string.dock_add_dates),
            returnLabel = stringResource(R.string.return_label),
            rangeTemplate = stringResource(R.string.dates_range),
        )
    Button(
        onClick = onOpen,
        modifier = modifier.tourHalo(highlighted, UiConfig.DOCK_FIELD_CORNER),
        enabled = enabled,
        size = ButtonDefaults.buttonSize(width = UiConfig.DOCK_DATES_WIDTH, height = UiConfig.DOCK_FIELD_HEIGHT),
        shape = RoundedCornerShape(UiConfig.DOCK_FIELD_CORNER),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (highlighted) GlobeHopColors.panelFillLight else PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start, verticalArrangement = Arrangement.Center) {
            Text(
                text = caption,
                style = PicoTheme.typography.bodySmall,
                color = PicoTheme.colorScheme.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = PicoTheme.typography.titleSmall,
                color = if (trip.departure == null) PicoTheme.colorScheme.labelSecondary else PicoTheme.colorScheme.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A date in the date panel's headline: "Thu, Dec 10". */
internal const val DATE_PATTERN = "EEE, MMM d"

/** A date on the dock's dates button (D41): "Dec 10". */
internal const val DOCK_DATE_PATTERN = "MMM d"
