package com.uaybalam.globehop.debug.probes

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonChip
import com.pico.spatial.ui.design.ChipsDefaults
import com.pico.spatial.ui.design.DateRangePicker
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.rememberDateRangePickerState
import com.pico.spatial.ui.design.windows.DatePickerDialog
import com.pico.spatial.ui.design.windows.SpatialPopup
import com.pico.spatial.ui.design.windows.popup.HorizontalPlacement
import com.pico.spatial.ui.design.windows.popup.VerticalPlacement
import com.pico.spatial.ui.design.windows.rememberSpatialPopupPositionProvider
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.data.links.LinkOpener
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/** The Google Flights URL every Phase 1 link probe opens (task 9). */
const val PROBE_URL =
    "https://www.google.com/travel/flights?q=Flights+from+TIJ+to+CUN+on+2026-12-10+returning+2026-12-17"

/** Which 2D probes are showing; DBG commands and the probe buttons both set it. Main thread. */
class ProbeState {
    val popup = MutableStateFlow(false)
    val dates = MutableStateFlow(false)
}

/** SP-07 popup probe: about 420 dp of rows, so the human can see whether it extends below SearchWindow. */
private const val POPUP_ROWS = 6
private val POPUP_WIDTH = 420.dp
private val POPUP_OFFSET = 8.dp

/** Hands [PROBE_URL] to the browser and logs `probe_browser ok handler reason` (FR-07 probe). */
fun runBrowserProbe(context: Context, opener: LinkOpener) {
    val result = opener.open(context, PROBE_URL)
    GhLog.evt(
        "probe_browser",
        "ok" to result.ok,
        "handler" to result.handler,
        "reason" to result.reason,
        "activity_context" to (context is Activity),
    )
}

/** SearchWindow's probe buttons (row 1) and the date dialog they open. */
@Composable
fun SearchProbeButtons(state: ProbeState, onBrowser: (Context) -> Unit, onWebView: () -> Unit) {
    val context = LocalContext.current
    ProbeChip(R.string.probe_popup) { state.popup.value = !state.popup.value }
    ProbeChip(R.string.probe_dates) { state.dates.value = true }
    ProbeChip(R.string.probe_browser) { onBrowser(context) }
    ProbeChip(R.string.probe_webview, onWebView)
    DatesProbeDialog(state)
}

/** GlobeToolbar's probe buttons. */
@Composable
fun ToolbarProbeButtons(onBlend: () -> Unit, onHover: () -> Unit) {
    ProbeChip(R.string.probe_blend, onBlend)
    ProbeChip(R.string.probe_hover, onHover)
}

/** The popup probe, anchored under the From field (SP-07). */
@Composable
fun FromFieldPopup(state: ProbeState) {
    val show by state.popup.collectAsStateWithLifecycle()
    if (!show) return
    LaunchedEffect(Unit) { GhLog.evt("probe_popup", "rows" to POPUP_ROWS, "width_dp" to POPUP_WIDTH.value) }
    SpatialPopup(
        onDismissRequest = { state.popup.value = false },
        popupPositionProvider =
            rememberSpatialPopupPositionProvider(
                horizontalPlacement = HorizontalPlacement.alignStart(),
                verticalPlacement = VerticalPlacement.below(offset = POPUP_OFFSET),
            ),
    ) {
        Column(modifier = Modifier.width(POPUP_WIDTH)) {
            for (row in 1..POPUP_ROWS) {
                ListItem(
                    headlineContent = { Text(text = stringResource(R.string.probe_popup_row, row)) },
                    supportingContent = { Text(text = stringResource(R.string.probe_popup_supporting)) },
                )
            }
        }
    }
}

/** The date probe: DatePickerDialog hosting a DateRangePicker (FR-05). OK logs the raw millis and both readings. */
@Composable
private fun DatesProbeDialog(state: ProbeState) {
    val show by state.dates.collectAsStateWithLifecycle()
    if (!show) return
    val picker = rememberDateRangePickerState()
    DatePickerDialog(
        onDismissRequest = { state.dates.value = false },
        title = { Text(text = stringResource(R.string.probe_dates_title)) },
        positiveButton = {
            Button(
                onClick = {
                    logDates(picker.selectedStartDateMillis, picker.selectedEndDateMillis)
                    state.dates.value = false
                },
            ) {
                Text(text = stringResource(R.string.probe_ok))
            }
        },
        negativeButton = {
            Button(onClick = { state.dates.value = false }) { Text(text = stringResource(R.string.probe_cancel)) }
        },
    ) {
        DateRangePicker(onStartSelected = {}, onEndSelected = {}, state = picker)
    }
}

/** `probe_dates start end tz`, plus each millis read as a UTC date and as a local date (FR-05 conversion). */
private fun logDates(start: Long?, end: Long?) {
    val zone = ZoneId.systemDefault()
    fun utc(millis: Long?) = millis?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
    fun local(millis: Long?) = millis?.let { Instant.ofEpochMilli(it).atZone(zone).toLocalDate() }
    GhLog.evt(
        "probe_dates",
        "start" to start,
        "end" to end,
        "start_utc" to utc(start),
        "end_utc" to utc(end),
        "start_local" to local(start),
        "end_local" to local(end),
        "tz" to zone.id,
    )
}

@Composable
private fun ProbeChip(label: Int, onClick: () -> Unit) {
    ButtonChip(
        label = { Text(text = stringResource(label)) },
        onClick = onClick,
        modifier = Modifier.height(UiConfig.MIN_TARGET),
        chipSize = ChipsDefaults.chipSize(height = UiConfig.MIN_TARGET),
    )
}
