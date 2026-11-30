package com.uaybalam.globehop.ui.windows.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.CheckBoxDefaults
import com.pico.spatial.ui.design.Checkbox
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.ListItemDefaults
import com.pico.spatial.ui.design.LocalDisableAlpha
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.ScrollIndicator
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.SwitchDefaults
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.AlertDialog
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.config.L10nConfig
import com.uaybalam.globehop.core.keys.ApiKind
import com.uaybalam.globehop.core.keys.KeyCheckResult
import com.uaybalam.globehop.core.keys.KeySlot
import com.uaybalam.globehop.core.l10n.LanguageChoice
import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.domain.KeysState
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import com.uaybalam.globehop.ui.common.nameRes
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.OnSystemGlass
import com.uaybalam.globehop.ui.theme.darkPanel

/**
 * SettingsWindow (SP-03, UI-09), laid out as in docs/ui/10–11: a fixed title over a scrolling column of groups,
 * 24 dp apart: the provider, the globe's switches and label size, the distance unit, Clear recent searches, and About
 * (PRIV-03). A group's rows share one rounded surface in a native fill role, split by dividers and with no border
 * (verifier R10); the window draws the mockups' dark panel instead of PICO's glass (D34). Changes apply at once
 * (FR-20).
 */
@Composable
fun SettingsWindow(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val viewModel = remember { SettingsViewModel(app) }
    DisposableEffect(viewModel) {
        viewModel.start()
        onDispose { viewModel.dispose() }
    }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pendingLanguage by viewModel.pendingLanguage.collectAsStateWithLifecycle()
    val keys by viewModel.keys.collectAsStateWithLifecycle()
    val keySheet by viewModel.keySheet.collectAsStateWithLifecycle()
    val keyDraft by viewModel.keyDraft.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scroll = rememberScrollState()
    LaunchedEffect(viewModel) {
        viewModel.scroll.collect { target -> scroll.scrollTo(if (target == SettingsScroll.TOP) 0 else scroll.maxValue) }
    }
    ContainerLifecycle(
        container = ContainerIds.SETTINGS,
        onShown = app.containers::onSettingsShown,
        onGone = app.containers::onSettingsGone,
    )
    Column(modifier = modifier.fillMaxSize().darkPanel().probeContainerSize(ContainerIds.SETTINGS)) {
        Text(
            text = stringResource(R.string.settings),
            modifier =
                Modifier.padding(
                    start = UiConfig.SETTINGS_PADDING,
                    end = UiConfig.SETTINGS_PADDING,
                    top = UiConfig.SETTINGS_TITLE_TOP,
                    bottom = UiConfig.SETTINGS_TITLE_BOTTOM,
                ),
            style = PicoTheme.typography.headlineLarge,
            color = PicoTheme.colorScheme.labelPrimary,
        )
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .verticalScroll(scroll)
                        .padding(start = UiConfig.SETTINGS_PADDING, end = UiConfig.SETTINGS_PADDING, bottom = UiConfig.SETTINGS_PADDING),
                verticalArrangement = Arrangement.spacedBy(UiConfig.SETTINGS_GAP),
            ) {
                LiveGroup(state, keys.liveReady, viewModel::onLiveServices)
                KeysGroup(keys, viewModel::onOpenKey)
                if (L10nConfig.ZH_ENABLED) LanguageGroup(viewModel.language, viewModel::onLanguage)
                ProviderGroup(state, viewModel::onProvider)
                GlobeGroup(state, viewModel)
                DistanceGroup(state.units, viewModel::onUnits)
                TripsGroup(state, viewModel::onLandmarks)
                ChupiGroup(state, viewModel::onChupi, viewModel::onChupiSounds)
                RecentsGroup(state, viewModel::onClearRecents)
                HelpGroup(viewModel::onReplayTour)
                AboutGroup(state)
            }
            ScrollIndicator(state = scroll, orientation = Orientation.Vertical)
        }
    }
    pendingLanguage?.let { LanguageDialog(it, viewModel::onLanguageCancel, viewModel::onLanguageConfirm) }
    keySheet?.let { sheet ->
        KeySheet(
            sheet = sheet,
            draft = keyDraft,
            slot = keys.slot(sheet.kind),
            live = state.settings.liveServices,
            onDraft = viewModel::onKeyDraft,
            onReveal = viewModel::onKeyReveal,
            onPaste = viewModel::onKeyPaste,
            onSave = viewModel::onKeySave,
            onRemove = viewModel::onKeyRemove,
            onGetKey = { viewModel.onGetKey(context, sheet.kind) },
            onDismiss = viewModel::onKeyDismiss,
        )
    }
}

/**
 * "Language" (D59): System (the headset's languages), English or 简体中文, each named in itself. Another choice asks
 * first ([LanguageDialog]), since World Hop restarts in it.
 */
@Composable
private fun LanguageGroup(choice: LanguageChoice, onChoose: (LanguageChoice) -> Unit) {
    Group(R.string.settings_language, footnote = R.string.language_footnote) {
        SegmentRow(R.string.language_row, count = LanguageChoice.entries.size) {
            for (option in LanguageChoice.entries) {
                Segment(selected = choice == option, label = languageName(option), onClick = { onChoose(option) })
            }
        }
    }
}

@Composable
private fun languageName(choice: LanguageChoice): String =
    stringResource(
        when (choice) {
            LanguageChoice.SYSTEM -> R.string.language_system
            LanguageChoice.EN -> R.string.language_en
            LanguageChoice.ZH_HANS -> R.string.language_zh
        },
    )

/**
 * "Restart in 简体中文?" (D59), PICO's AlertDialog: Cancel, or Restart, which closes World Hop and opens it again in
 * [choice]. Its glass can't be darkened, so it's on the system's light glass (OnSystemGlass, D34).
 */
@Composable
private fun LanguageDialog(choice: LanguageChoice, onCancel: () -> Unit, onConfirm: () -> Unit) {
    val title =
        if (choice == LanguageChoice.SYSTEM) {
            stringResource(R.string.language_confirm_system)
        } else {
            stringResource(R.string.language_confirm_title, languageName(choice))
        }
    OnSystemGlass {
        AlertDialog(
            onDismissRequest = onCancel,
            title = { Text(text = title) },
            content = { Text(text = stringResource(R.string.language_confirm_body)) },
            buttons = {
                Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                    Button(
                        onClick = onCancel,
                        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
                        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
                    ) {
                        Text(text = stringResource(R.string.cancel))
                    }
                    Button(
                        onClick = onConfirm,
                        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
                        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = GlobeHopColors.action,
                                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                            ),
                    ) {
                        Text(text = stringResource(R.string.language_restart))
                    }
                }
            },
        )
    }
}

/** A caption over one rounded surface that holds the group's rows. */
@Composable
private fun Group(caption: Int, footnote: Int? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(UiConfig.SETTINGS_CAPTION_GAP)) {
        Caption(caption)
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(UiConfig.SETTINGS_GROUP_CORNER))
                    .background(PicoTheme.colorScheme.fillTertiary),
            content = content,
        )
        // A note under the group, in the caption's style (board 33's privacy footnote).
        footnote?.let { Caption(it) }
    }
}

@Composable
private fun Caption(text: Int) {
    Text(
        text = stringResource(text),
        modifier = Modifier.padding(start = UiConfig.SETTINGS_CAPTION_INSET, end = UiConfig.SETTINGS_CAPTION_INSET),
        style = PicoTheme.typography.bodySmall,
        color = PicoTheme.colorScheme.labelSecondary,
    )
}

/**
 * "Search flights with": one row per enabled provider, a single choice. 6.1.9's Option is a filled chip that
 * centers its content, so the rows are ListItems led by the round Checkbox, PICO's own single-choice pattern
 * (sample_material_light); the whole row selects (D12). The chosen one is the brand's Cobalt Light (10_settings, D33);
 * the others keep the native look.
 */
@Composable
private fun ProviderGroup(state: SettingsUiState, onSelect: (FlightProvider) -> Unit) {
    val current = state.settings.effectiveProvider()
    Group(R.string.settings_provider) {
        state.providers.forEachIndexed { index, provider ->
            if (index > 0) HorizontalDivider()
            val selected = provider == current
            ListItem(
                headlineContent = { Text(text = stringResource(provider.nameRes())) },
                modifier =
                    Modifier.fillMaxWidth()
                        .height(UiConfig.SETTINGS_ROW_HEIGHT)
                        .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(provider) }),
                leadingContent = {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { onSelect(provider) },
                        colors =
                            if (selected) {
                                CheckBoxDefaults.checkboxColors(
                                    backgroundColor = GlobeHopColors.activeField,
                                    contentColor = GlobeHopColors.bone,
                                    borderColor = GlobeHopColors.activeField,
                                )
                            } else {
                                CheckBoxDefaults.checkboxColors()
                            },
                    )
                },
            )
        }
    }
}

/** "Globe": Auto-rotate (used from Phase 4), Reduce motion and Label size (UI-13). */
@Composable
private fun GlobeGroup(state: SettingsUiState, viewModel: SettingsViewModel) {
    Group(R.string.settings_globe) {
        SwitchRow(R.string.auto_rotate, state.settings.autoRotate, viewModel::onAutoRotate)
        HorizontalDivider()
        SwitchRow(R.string.reduce_motion, state.settings.reduceMotion, viewModel::onReduceMotion)
        HorizontalDivider()
        SegmentRow(R.string.label_size, count = LabelScale.entries.size) {
            for (scale in LabelScale.entries) {
                Segment(
                    selected = state.settings.labelScale == scale,
                    label = stringResource(R.string.label_scale_percent, scale.percent),
                    onClick = { viewModel.onLabelScale(scale) },
                )
            }
        }
    }
}

/** "Distance": the km | mi segment, showing the stored unit or the locale's (D-22). */
@Composable
private fun DistanceGroup(units: DistanceUnit, onUnits: (DistanceUnit) -> Unit) {
    Group(R.string.settings_distance) {
        SegmentRow(R.string.units, count = DistanceUnit.entries.size) {
            Segment(selected = units == DistanceUnit.KM, label = stringResource(R.string.units_km), onClick = { onUnits(DistanceUnit.KM) })
            Segment(selected = units == DistanceUnit.MI, label = stringResource(R.string.units_mi), onClick = { onUnits(DistanceUnit.MI) })
        }
    }
}

/**
 * "Trips": Landmarks in your room (D37), a saved trip's landmarks around you in Full Space while the Trips window
 * shows it.
 */
@Composable
private fun TripsGroup(state: SettingsUiState, onLandmarks: (Boolean) -> Unit) {
    Group(R.string.settings_trips) {
        SwitchRow(R.string.landmarks_in_room, state.settings.landmarks, onLandmarks)
    }
}

/**
 * "Live services" (D57): off on a fresh install, so the app makes no network request at all; on, the live fares,
 * travel guides, places and Plan my trip with AI come back. It turns on only with both API keys added ([keysReady],
 * D60): until then it's grayed out, and its line says to add them below.
 */
@Composable
private fun LiveGroup(state: SettingsUiState, keysReady: Boolean, onLive: (Boolean) -> Unit) {
    Group(R.string.settings_live, footnote = R.string.live_footnote) {
        SwitchRow(
            R.string.live_switch,
            checked = state.settings.liveServices && keysReady,
            onChange = onLive,
            detail = if (keysReady) R.string.live_switch_detail else R.string.live_switch_needs_keys,
            enabled = keysReady,
        )
    }
}

/**
 * "Your API keys" (D60): live services use the user's own SerpApi and Anthropic keys. Each row shows its service, what
 * it's for and the key's state (never more of it than its last characters); a row opens the key sheet.
 */
@Composable
private fun KeysGroup(keys: KeysState, onOpen: (ApiKind) -> Unit) {
    Group(R.string.settings_keys, footnote = R.string.keys_footnote) {
        KeyRow(keys.slot(ApiKind.SERPAPI), R.string.key_serpapi_detail, keys.loaded, onOpen)
        HorizontalDivider()
        KeyRow(keys.slot(ApiKind.ANTHROPIC), R.string.key_anthropic_detail, keys.loaded, onOpen)
    }
}

@Composable
private fun KeyRow(slot: KeySlot, detail: Int, loaded: Boolean, onOpen: (ApiKind) -> Unit) {
    ListItem(
        headlineContent = { Text(text = stringResource(serviceName(slot.kind))) },
        modifier = Modifier.fillMaxWidth().heightIn(min = UiConfig.SETTINGS_ROW_HEIGHT).clickable(enabled = loaded) { onOpen(slot.kind) },
        supportingContent = { Text(text = stringResource(detail)) },
        leadingContent = { Icon(painter = painterResource(R.drawable.ic_gh_lock), contentDescription = null) },
        trailingContent = { if (loaded) KeyStatus(slot) },
    )
}

/** A key's state at the row's end: "•••• 1a2b" over its check ("Works · 212 searches left"), or "Not added". */
@Composable
private fun KeyStatus(slot: KeySlot) {
    val (main, note) =
        when {
            slot.unreadable -> stringResource(R.string.key_unreadable) to null
            !slot.set -> stringResource(R.string.key_not_added) to null
            else -> stringResource(R.string.key_masked, slot.shown.orEmpty()) to checkText(slot)
        }
    val trouble = slot.unreadable || slot.check == KeyCheckResult.REJECTED || slot.check == KeyCheckResult.REFUSED_ACCESS
    Column(
        modifier = Modifier.padding(end = UiConfig.KEY_STATUS_END),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(UiConfig.KEY_STATUS_GAP),
    ) {
        Text(text = main, style = PicoTheme.typography.labelLarge, color = if (slot.unreadable) PicoTheme.colorScheme.error else PicoTheme.colorScheme.labelPrimary)
        note?.let { Text(text = it, style = PicoTheme.typography.bodySmall, color = if (trouble) PicoTheme.colorScheme.error else PicoTheme.colorScheme.labelSecondary) }
    }
}

@Composable
private fun checkText(slot: KeySlot): String =
    when (slot.check) {
        null -> stringResource(R.string.key_unchecked)
        KeyCheckResult.VALID ->
            slot.searchesLeft?.let { pluralStringResource(R.plurals.key_searches_left, it, it) } ?: stringResource(R.string.key_works)
        KeyCheckResult.NO_SEARCHES_LEFT -> stringResource(R.string.key_no_searches)
        KeyCheckResult.REJECTED -> stringResource(R.string.key_rejected)
        KeyCheckResult.REFUSED_ACCESS -> stringResource(R.string.key_refused_access)
        KeyCheckResult.BUSY, KeyCheckResult.UNREADABLE -> stringResource(R.string.key_check_failed)
        KeyCheckResult.OFFLINE -> stringResource(R.string.key_unchecked)
    }

/**
 * "Chupi" (D50, board 33): the hummingbird in the room, and its chirps and wing sounds, with the privacy footnote for
 * its chat (C4: what you type and today's date go to Claude). The tips switch (C6) comes later.
 */
@Composable
private fun ChupiGroup(state: SettingsUiState, onChupi: (Boolean) -> Unit, onSounds: (Boolean) -> Unit) {
    Group(R.string.settings_chupi, footnote = R.string.chupi_privacy) {
        SwitchRow(R.string.chupi_switch, state.settings.chupi, onChupi, detail = R.string.chupi_switch_detail)
        HorizontalDivider()
        SwitchRow(R.string.chupi_sounds, state.settings.chupiSounds, onSounds, detail = R.string.chupi_sounds_detail)
    }
}

/**
 * "Recent searches": two taps clear them (FR-20). Armed, the row reads "Tap again to clear" on the brand's selected
 * fill, its icon in the row's own color (11_settings_end); with no recents it's disabled.
 */
@Composable
private fun RecentsGroup(state: SettingsUiState, onClear: () -> Unit) {
    Group(R.string.recent) {
        val armed = state.clearArmed
        ListItem(
            headlineContent = { Text(text = stringResource(if (armed) R.string.tap_again_clear else R.string.clear_recents)) },
            modifier =
                Modifier.fillMaxWidth()
                    .height(UiConfig.SETTINGS_ROW_HEIGHT)
                    .alpha(if (state.hasRecents) 1f else LocalDisableAlpha.current)
                    .clickable(enabled = state.hasRecents, onClick = onClear),
            leadingContent = { Icon(painter = painterResource(R.drawable.ic_gh_trash), contentDescription = null) },
            colors =
                if (armed) {
                    ListItemDefaults.listItemColors(backgroundColor = GlobeHopColors.selectedFill)
                } else {
                    ListItemDefaults.listItemColors()
                },
        )
    }
}

/**
 * "Help": Replay the tour (D44), which the tour's welcome and last card point to. It closes Settings and shows the
 * welcome beside the globe again.
 */
@Composable
private fun HelpGroup(onReplay: () -> Unit) {
    Group(R.string.settings_help) {
        ListItem(
            headlineContent = { Text(text = stringResource(R.string.settings_replay_tour)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = UiConfig.SETTINGS_ROW_HEIGHT).clickable(onClick = onReplay),
            supportingContent = { Text(text = stringResource(R.string.settings_replay_tour_detail)) },
            leadingContent = { Icon(painter = painterResource(R.drawable.ic_gh_pinch), contentDescription = null) },
        )
    }
}

/** "About": the app and version, the data credits, the privacy line and the trademarks (PRIV-03, PRIV-10). */
@Composable
private fun AboutGroup(state: SettingsUiState) {
    Group(R.string.about) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(UiConfig.SETTINGS_ROW_PADDING),
            verticalArrangement = Arrangement.spacedBy(UiConfig.SETTINGS_ABOUT_GAP),
        ) {
            val name = stringResource(R.string.app_name)
            val version = state.version?.let { stringResource(R.string.about_version, it) }
            val secondary = PicoTheme.colorScheme.labelSecondary
            Text(
                text =
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(name) }
                        if (version != null) {
                            append(' ')
                            withStyle(SpanStyle(color = secondary)) { append(version) }
                        }
                    },
                style = PicoTheme.typography.bodyLarge,
                color = PicoTheme.colorScheme.labelPrimary,
            )
            AboutLine(stringResource(R.string.credit_airports, state.snapshotDate))
            AboutLine(stringResource(R.string.credit_airport_names))
            AboutLine(stringResource(R.string.credit_imagery))
            AboutLine(stringResource(R.string.credit_fares))
            AboutLine(stringResource(R.string.credit_guides))
            AboutLine(stringResource(R.string.credit_places))
            AboutLine(stringResource(R.string.credit_plans))
            AboutLine(stringResource(R.string.about_privacy))
            AboutLine(stringResource(R.string.about_trademarks))
        }
    }
}

@Composable
private fun AboutLine(text: String) {
    Text(text = text, style = PicoTheme.typography.bodyLargeMultiline, color = PicoTheme.colorScheme.labelSecondary)
}

/** A row that toggles its Switch from anywhere on it (SP-11's 56 dp target); the switch is the brand's action when on. */
@Composable
private fun SwitchRow(label: Int, checked: Boolean, onChange: (Boolean) -> Unit, detail: Int? = null, enabled: Boolean = true) {
    ListItem(
        headlineContent = { Text(text = stringResource(label)) },
        modifier =
            Modifier.fillMaxWidth()
                .heightIn(min = UiConfig.SETTINGS_ROW_HEIGHT)
                // Disabled, the row is grayed out as Clear recent searches is with no recents (D60's Live services).
                .alpha(if (enabled) 1f else LocalDisableAlpha.current)
                .clickable(enabled = enabled) { onChange(!checked) },
        supportingContent = detail?.let { { Text(text = stringResource(it)) } },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onChange,
                enabled = enabled,
                colors = SwitchDefaults.switchColors(checkedTrackColor = GlobeHopColors.action),
            )
        },
    )
}

/**
 * A labeled row ending in a SegmentControl of [count] segments (Label size, Units). The control gets the segments'
 * width: left to itself it fills the row and hides the label.
 */
@Composable
private fun SegmentRow(label: Int, count: Int, segments: @Composable RowScope.() -> Unit) {
    val width =
        UiConfig.SETTINGS_SEGMENT_WIDTH * count +
            SegmentControlDefaults.ItemSpace * (count - 1) +
            SegmentControlDefaults.ContainerPadding * 2
    ListItem(
        headlineContent = { Text(text = stringResource(label)) },
        modifier = Modifier.fillMaxWidth().height(UiConfig.SETTINGS_SEGMENT_ROW_HEIGHT),
        trailingContent = { SegmentControl(modifier = Modifier.width(width), content = segments) },
    )
}

/** One 88 × 56 dp segment with the mockups' selected colors, as in the globe toolbar. */
@Composable
private fun RowScope.Segment(selected: Boolean, label: String, onClick: () -> Unit) {
    SegmentItem(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.width(UiConfig.SETTINGS_SEGMENT_WIDTH).height(UiConfig.MIN_TARGET),
        colors =
            SegmentControlDefaults.colors(
                selectedItemBackgroundColor = GlobeHopColors.segmentSelected,
                selectedItemContentColor = GlobeHopColors.onSegmentSelected,
            ),
        title = { Text(text = label) },
    )
}
