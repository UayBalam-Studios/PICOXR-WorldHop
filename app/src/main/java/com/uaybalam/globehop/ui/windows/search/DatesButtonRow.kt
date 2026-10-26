package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripType
import kotlinx.coroutines.flow.Flow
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
 * Departure and Return (UI-04): "Departure"/"Return" while empty, otherwise the date as `EEE, MMM d` in the device
 * locale. One way disables Return, which then reads "One way". Either opens the date panel ([DatesPanel]) through
 * [onOpen]; it shows while [open]. The pickers in 6.1.9 can't limit the selectable range, so TripRules blocks dates
 * outside [today, today + 330] instead (D8).
 */
@Composable
fun DatesButtonRow(
    trip: TripDraft,
    today: LocalDate,
    enabled: Boolean,
    open: Boolean,
    commands: Flow<DatesPanelCommand>,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onDates: (LocalDate, LocalDate?) -> Unit,
) {
    val format = remember { DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()) }
    val oneWay = trip.tripType == TripType.ONE_WAY
    DateButton(
        label = trip.departure?.format(format) ?: stringResource(R.string.departure),
        enabled = enabled,
        onClick = onOpen,
    )
    DateButton(
        label =
            when {
                oneWay -> stringResource(R.string.one_way)
                else -> trip.returnDate?.format(format) ?: stringResource(R.string.return_label)
            },
        enabled = enabled && !oneWay,
        onClick = onOpen,
    )
    if (open) DatesPanel(trip = trip, today = today, commands = commands, onCancel = onCancel, onConfirm = onDates)
}

@Composable
private fun DateButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        size = ButtonDefaults.buttonSize(width = UiConfig.DATE_BUTTON_WIDTH, height = UiConfig.ROW2_HEIGHT),
        shape = RoundedCornerShape(UiConfig.FIELD_CORNER),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_gh_calendar), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
        },
    ) {
        Text(text = label)
    }
}

/** A date on the buttons and the panel's headline: "Thu, Dec 10". */
internal const val DATE_PATTERN = "EEE, MMM d"
