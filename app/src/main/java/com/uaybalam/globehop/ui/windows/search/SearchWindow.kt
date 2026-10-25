package com.uaybalam.globehop.ui.windows.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonChip
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.ChipsDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.IconButtonDefaults
import com.pico.spatial.ui.design.Link
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors

/**
 * SearchWindow (SP-01, UI-01), laid out as in docs/ui/02_search_start.png. Phase 1 is the probe build: every
 * search control is disabled and the status line reads "Probe build". The gear opens SettingsWindow and
 * "Show globe" reopens GlobeVolume. Debug builds add the 2D probe buttons in row 1 and the popup probe on the
 * From field. The window keeps the system glass (no root background).
 */
@Composable
fun SearchWindow(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val context = LocalContext.current
    val viewModel = remember { SearchViewModel(app) }
    val globeOpen by viewModel.globeOpen.collectAsStateWithLifecycle(initialValue = app.globeSession.state.value.open)

    ContainerLifecycle(container = ContainerIds.SEARCH)
    LaunchedEffect(Unit) { viewModel.onFirstComposition(context) }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .probeContainerSize(ContainerIds.SEARCH)
                .padding(UiConfig.SEARCH_PADDING),
        verticalArrangement = Arrangement.spacedBy(UiConfig.ROW_GAP),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(UiConfig.ROW1_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        ) {
            TripTypeChip()
            PassengersChip()
            Spacer(modifier = Modifier.weight(1f))
            app.debugHooks.SearchProbes()
            ToolIcon(icon = R.drawable.ic_gh_clock, label = R.string.recent, enabled = false) {}
            ToolIcon(icon = R.drawable.ic_gh_settings, label = R.string.settings, enabled = true) {
                viewModel.onSettings(context)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(UiConfig.ROW2_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP),
        ) {
            Box {
                AirportField(hint = R.string.from_hint, active = true)
                app.debugHooks.FromFieldProbe()
            }
            ToolIcon(icon = R.drawable.ic_gh_swap, label = R.string.swap, enabled = false) {}
            AirportField(hint = R.string.to_hint, active = false)
            GroupGap()
            DateButton(label = R.string.departure)
            DateButton(label = R.string.return_label)
            GroupGap()
            SearchFlightsButton()
        }
        Row(
            modifier = Modifier.fillMaxWidth().height(UiConfig.ROW3_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.status_probe_build),
                modifier = Modifier.weight(1f),
                style = PicoTheme.typography.bodyLarge,
                color = PicoTheme.colorScheme.labelSecondary,
            )
            if (!globeOpen) {
                Link(onClick = { viewModel.onShowGlobe(context) }) { Text(text = stringResource(R.string.show_globe)) }
            }
        }
    }
}

/** Trip type (UI-03); the menu arrives in Phase 2. */
@Composable
private fun TripTypeChip() {
    ButtonChip(
        label = { Text(text = stringResource(R.string.round_trip)) },
        onClick = {},
        modifier = Modifier.width(UiConfig.TRIP_TYPE_WIDTH),
        trailingIcon = { ChipIcon(R.drawable.ic_gh_chevron_down) },
        enabled = false,
        chipSize = ChipsDefaults.chipSize(height = UiConfig.MIN_TARGET),
    )
}

/** Passengers (UI-03): a person icon and the count; the menu arrives in Phase 2. */
@Composable
private fun PassengersChip() {
    val count = 1
    ButtonChip(
        label = { Text(text = count.toString()) },
        onClick = {},
        modifier = Modifier.width(UiConfig.PASSENGERS_WIDTH),
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_gh_person),
                contentDescription = pluralStringResource(R.plurals.passengers_n, count, count),
                modifier = Modifier.size(UiConfig.SMALL_ICON),
            )
        },
        trailingIcon = { ChipIcon(R.drawable.ic_gh_chevron_down) },
        enabled = false,
        chipSize = ChipsDefaults.chipSize(height = UiConfig.MIN_TARGET),
    )
}

@Composable
private fun ChipIcon(icon: Int) {
    Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
}

/** A 56 dp icon button with the mockups' neutral fill: Recent, Settings, Swap. */
@Composable
private fun ToolIcon(icon: Int, label: Int, enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        size = IconButtonDefaults.iconButtonSize(UiConfig.MIN_TARGET),
        colors =
            IconButtonDefaults.iconButtonColors(
                containerColor = PicoTheme.colorScheme.fillSecondary,
                contentColor = PicoTheme.colorScheme.labelPrimary,
            ),
    ) {
        Icon(painter = painterResource(icon), contentDescription = stringResource(label))
    }
}

/**
 * An airport field (UI-02). The active field carries the "on globe" icon in the mockup's accent; the other one
 * the pin. Typing arrives in Phase 2.
 */
@Composable
private fun AirportField(hint: Int, active: Boolean) {
    SearchField(
        value = "",
        onValueChange = {},
        onSearch = {},
        modifier = Modifier.width(UiConfig.FIELD_WIDTH).height(UiConfig.ROW2_HEIGHT),
        placeholder = { Text(text = stringResource(hint)) },
        leadingContent = {
            if (active) {
                Icon(
                    painter = painterResource(R.drawable.ic_gh_globe),
                    contentDescription = null,
                    tint = GlobeHopColors.activeField,
                )
            } else {
                Icon(painter = painterResource(R.drawable.ic_gh_pin), contentDescription = null)
            }
        },
        enabled = false,
        cornerRadius = UiConfig.FIELD_CORNER,
    )
}

/** Departure / Return (UI-04); the date dialog arrives in Phase 2. */
@Composable
private fun DateButton(label: Int) {
    Button(
        onClick = {},
        enabled = false,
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
        Text(text = stringResource(label))
    }
}

/** Search flights (UI-06): the mockup's primary blue once the trip is ready (Phase 2); neutral while disabled. */
@Composable
private fun SearchFlightsButton(ready: Boolean = false) {
    Button(
        onClick = {},
        enabled = ready,
        size = ButtonDefaults.buttonSize(width = UiConfig.SEARCH_BUTTON_WIDTH, height = UiConfig.ROW2_HEIGHT),
        colors =
            if (ready) {
                ButtonDefaults.buttonColors(
                    containerColor = GlobeHopColors.searchPrimary,
                    contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                )
            } else {
                ButtonDefaults.buttonColors(
                    containerColor = PicoTheme.colorScheme.fillSecondary,
                    contentColor = PicoTheme.colorScheme.labelPrimary,
                )
            },
        trailingIcon = {
            Icon(painter = painterResource(R.drawable.ic_gh_arrow_up_right), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
        },
    ) {
        Text(text = stringResource(R.string.search_flights))
    }
}

/** The 24 dp gaps between the field, date and search groups (UI-01): 8 dp gap + 8 dp spacer + 8 dp gap. */
@Composable
private fun RowScope.GroupGap() {
    Spacer(modifier = Modifier.width(UiConfig.GROUP_GAP - UiConfig.ITEM_GAP * 2))
}
