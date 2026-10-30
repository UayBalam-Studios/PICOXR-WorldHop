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
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.DatePicker
import com.pico.spatial.ui.design.DatePickerDefaults
import com.pico.spatial.ui.design.DateRangePicker
import com.pico.spatial.ui.design.HeaderStyle
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.rememberDatePickerState
import com.pico.spatial.ui.design.rememberDateRangePickerState
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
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
 * The date panel (UI-04, FR-05, docs/ui/04): "Select dates" over the range being picked ("Departure" over the date
 * on a one-way trip), the month grid, then Cancel and OK. SpatialUI caps a dialog at its window's height minus
 * 64 dp, which leaves 208 dp in the 272 dp SearchWindow, so the panel is an Augment instead: its own small system
 * window, its glass off for the mockups' dark popup tint (D34), in front of the bar and hanging below it. A round trip picks a range, one way a single
 * date. OK confirms through [onConfirm] (FR-05's rules apply in TripRules); [commands] lets debug builds pick and
 * confirm without taps.
 */
@Composable
fun DatesPanel(
    trip: TripDraft,
    today: LocalDate,
    commands: Flow<DatesPanelCommand>,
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
    Augment(
        anchor = NormalizedPoint3D.TopFront,
        alignment = AugmentContentAlignment.TopCenter,
        offset = DpOffset3D(0.dp, UiConfig.DATES_PANEL_DROP, UiConfig.DATES_PANEL_LIFT),
        cornerRadius = UiConfig.DATES_PANEL_CORNER,
        enableMaterialBackground = false,
    ) {
        Column(
            modifier =
                Modifier.width(UiConfig.DATES_PANEL_WIDTH)
                    .darkPanel(UiConfig.DATES_PANEL_CORNER, GlobeHopColors.popupPanel)
                    .padding(UiConfig.DATES_PANEL_PADDING),
            verticalArrangement = Arrangement.spacedBy(UiConfig.DATES_PANEL_GAP),
        ) {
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
                    Text(text = stringResource(R.string.ok))
                }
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
