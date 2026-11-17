package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.DatePicker
import com.pico.spatial.ui.design.DatePickerDefaults
import com.pico.spatial.ui.design.DateRangePicker
import com.pico.spatial.ui.design.HeaderStyle
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.NumberField
import com.pico.spatial.ui.design.NumberFieldDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.rememberDatePickerState
import com.pico.spatial.ui.design.rememberDateRangePickerState
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.config.TripConfig
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.darkPanel
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** DBG `dates_panel ok|pick` (TECH-03): what the human would do with the open panel's own state. */
sealed interface DatesPanelCommand {
    /** Picks [departure] and, on a round trip, [returnDate], as taps on the month grid would. */
    data class Pick(val departure: LocalDate, val returnDate: LocalDate?) : DatesPanelCommand

    /** Taps OK. */
    data object Confirm : DatesPanelCommand
}

/**
 * The date panel (UI-03, UI-04, FR-05, D41, docs/ui/mockups/V2TourDates): Round trip | One way, "Select dates" over
 * the range being picked ("Departure" over the date on a one-way trip), the month grid, Adults, then Cancel and Done.
 * It shows above the dock, in the panels' Augment (DockPanels), its dark popup tint drawn here (D34). A round trip
 * picks a range, one way a single date. The trip type and the adults apply at once ([onTripType], [onPassengers]), as
 * the bar's menus did; Done confirms the dates through [onConfirm] (FR-05's rules apply in TripRules); [commands] lets
 * debug builds pick and confirm without taps.
 */
@Composable
fun DatesPanel(
    trip: TripDraft,
    today: LocalDate,
    commands: Flow<DatesPanelCommand>,
    onTripType: (TripType) -> Unit,
    onPassengers: (Int) -> Unit,
    onCancel: () -> Unit,
    onConfirm: (LocalDate, LocalDate?) -> Unit,
) {
    val format = remember { DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()) }
    val oneWay = trip.tripType == TripType.ONE_WAY
    val shownMonth = DateMillis.of(trip.departure ?: today)
    val range =
        rememberDateRangePickerState(trip.departure?.let(DateMillis::of), trip.returnDate?.let(DateMillis::of), shownMonth)
    val single = rememberDatePickerState(trip.departure?.let(DateMillis::of), shownMonth)
    val start = (if (oneWay) single.selectedDateMillis else range.selectedStartDateMillis)?.let(DateMillis::toDate)
    val end = if (oneWay) null else range.selectedEndDateMillis?.let(DateMillis::toDate)
    val currentCancel by rememberUpdatedState(onCancel)
    val currentConfirm by rememberUpdatedState(onConfirm)

    // OK with no departure picked closes the panel, as Cancel does.
    fun confirm() {
        val departure = (if (oneWay) single.selectedDateMillis else range.selectedStartDateMillis)?.let(DateMillis::toDate)
        val returnDate = if (oneWay) null else range.selectedEndDateMillis?.let(DateMillis::toDate)
        if (departure == null) currentCancel() else currentConfirm(departure, returnDate)
    }
    LaunchedEffect(commands, oneWay) {
        commands.collect { command ->
            when (command) {
                is DatesPanelCommand.Pick ->
                    if (oneWay) {
                        single.selectedDateMillis = DateMillis.of(command.departure)
                    } else {
                        range.setSelection(DateMillis.of(command.departure), command.returnDate?.let(DateMillis::of))
                    }
                DatesPanelCommand.Confirm -> confirm()
            }
        }
    }
    val colors =
        DatePickerDefaults.datePikerColors(
            selectedDateBackgroundColor = GlobeHopColors.action,
            rangeBackgroundColor = GlobeHopColors.dateRange,
        )
    val header = HeaderStyle.Navigation(yearSwitchable = false)
    val segmentColors =
        SegmentControlDefaults.colors(
            selectedItemBackgroundColor = GlobeHopColors.segmentSelected,
            selectedItemContentColor = GlobeHopColors.onSegmentSelected,
        )
    Column(
        modifier =
            Modifier.width(UiConfig.DATES_PANEL_WIDTH)
                .darkPanel(UiConfig.DATES_PANEL_CORNER, GlobeHopColors.popupPanel)
                .padding(UiConfig.DATES_PANEL_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.DATES_PANEL_GAP),
    ) {
        SegmentControl(modifier = Modifier.fillMaxWidth()) {
            for (type in TripType.entries) {
                SegmentItem(
                    selected = trip.tripType == type,
                    onClick = { if (trip.tripType != type) onTripType(type) },
                    colors = segmentColors,
                    title = { Text(text = stringResource(if (type == TripType.ROUND_TRIP) R.string.round_trip else R.string.one_way)) },
                )
            }
        }
        Column {
            Text(
                text = stringResource(if (oneWay) R.string.departure else R.string.select_dates),
                style = PicoTheme.typography.bodySmall,
            )
            Text(
                text =
                    rangeLabel(
                        start = start,
                        end = end,
                        oneWay = oneWay,
                        format = format,
                        departure = stringResource(R.string.departure),
                        returnLabel = stringResource(R.string.return_label),
                        rangeTemplate = stringResource(R.string.dates_range),
                    ),
                style = PicoTheme.typography.titleLarge,
            )
        }
        HorizontalDivider()
        if (oneWay) {
            DatePicker(
                onDateSelected = {},
                modifier = Modifier.fillMaxWidth(),
                state = single,
                colors = colors,
                headerStyle = header,
            )
        } else {
            DateRangePicker(
                onStartSelected = {},
                onEndSelected = {},
                modifier = Modifier.fillMaxWidth(),
                state = range,
                colors = colors,
                headerStyle = header,
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(text = stringResource(R.string.adults), modifier = Modifier.weight(1f), style = PicoTheme.typography.bodyLarge)
            // NumberField reports the value it already shows too, so only a change goes to the trip.
            NumberField(
                value = trip.passengers,
                onValueChange = { if (it != trip.passengers) onPassengers(it) },
                valueRange = TripConfig.MIN_PASSENGERS..TripConfig.MAX_PASSENGERS,
                size = NumberFieldDefaults.size(UiConfig.MIN_TARGET),
                editable = false,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP, Alignment.End),
        ) {
            Button(onClick = onCancel) { Text(text = stringResource(R.string.cancel)) }
            Button(
                onClick = ::confirm,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = GlobeHopColors.action,
                        contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                    ),
            ) {
                Text(text = stringResource(R.string.done))
            }
        }
    }
}

/**
 * The panel's headline: "Thu, Dec 10 – Thu, Dec 17" through [rangeTemplate], with [departure] or [returnLabel] for
 * an end not picked yet; one way shows the single date.
 */
internal fun rangeLabel(
    start: LocalDate?,
    end: LocalDate?,
    oneWay: Boolean,
    format: DateTimeFormatter,
    departure: String,
    returnLabel: String,
    rangeTemplate: String,
): String {
    val from = start?.format(format) ?: departure
    if (oneWay) return from
    return rangeTemplate.format(from, end?.format(format) ?: returnLabel)
}
