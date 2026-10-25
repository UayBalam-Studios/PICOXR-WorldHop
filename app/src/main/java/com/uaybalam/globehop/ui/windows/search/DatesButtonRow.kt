package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.DatePicker
import com.pico.spatial.ui.design.DateRangePicker
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.rememberDatePickerState
import com.pico.spatial.ui.design.rememberDateRangePickerState
import com.pico.spatial.ui.design.windows.DatePickerDialog
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.ui.theme.GlobeHopColors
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
 * locale. One way disables Return, which then reads "One way". Either opens the FR-05 dialog. The pickers in 6.1.9
 * can't limit the selectable range, so TripRules blocks dates outside [today, today + 330] instead (D8).
 */
@Composable
fun DatesButtonRow(trip: TripDraft, today: LocalDate, onDates: (LocalDate, LocalDate?) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val format = remember { DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()) }
    val oneWay = trip.tripType == TripType.ONE_WAY
    DateButton(
        label = trip.departure?.format(format) ?: stringResource(R.string.departure),
        enabled = true,
        onClick = { open = true },
    )
    DateButton(
        label =
            when {
                oneWay -> stringResource(R.string.one_way)
                else -> trip.returnDate?.format(format) ?: stringResource(R.string.return_label)
            },
        enabled = !oneWay,
        onClick = { open = true },
    )
    if (open) {
        DatesDialog(
            trip = trip,
            today = today,
            onDismiss = { open = false },
            onConfirm = { departure, returnDate ->
                open = false
                onDates(departure, returnDate)
            },
        )
    }
}

@Composable
private fun DateButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        size = ButtonDefaults.buttonSize(width = UiConfig.DATE_BUTTON_WIDTH, height = UiConfig.ROW2_HEIGHT),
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

/** DatePickerDialog with a DateRangePicker for a round trip, or a DatePicker for one way (FR-05). */
@Composable
private fun DatesDialog(trip: TripDraft, today: LocalDate, onDismiss: () -> Unit, onConfirm: (LocalDate, LocalDate?) -> Unit) {
    val shownMonth = DateMillis.of(trip.departure ?: today)
    val oneWay = trip.tripType == TripType.ONE_WAY
    val range =
        rememberDateRangePickerState(
            trip.departure?.let(DateMillis::of),
            trip.returnDate?.let(DateMillis::of),
            shownMonth,
        )
    val single = rememberDatePickerState(trip.departure?.let(DateMillis::of), shownMonth)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(if (oneWay) R.string.departure else R.string.select_dates)) },
        positiveButton = {
            Button(
                onClick = {
                    val departure = (if (oneWay) single.selectedDateMillis else range.selectedStartDateMillis)?.let(DateMillis::toDate)
                    if (departure == null) {
                        onDismiss()
                    } else {
                        onConfirm(departure, if (oneWay) null else range.selectedEndDateMillis?.let(DateMillis::toDate))
                    }
                },
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = GlobeHopColors.searchPrimary,
                        contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                    ),
            ) {
                Text(text = stringResource(R.string.ok))
            }
        },
        negativeButton = {
            Button(onClick = onDismiss) { Text(text = stringResource(R.string.cancel)) }
        },
    ) {
        if (oneWay) {
            DatePicker(onDateSelected = {}, state = single)
        } else {
            DateRangePicker(onStartSelected = {}, onEndSelected = {}, state = range)
        }
    }
}

private const val DATE_PATTERN = "EEE, MMM d"
