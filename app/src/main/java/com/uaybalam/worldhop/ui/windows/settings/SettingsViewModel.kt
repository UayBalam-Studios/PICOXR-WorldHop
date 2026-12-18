package com.uaybalam.worldhop.ui.windows.settings

import android.content.ClipboardManager
import android.content.Context
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.config.AirportConfig
import com.uaybalam.worldhop.core.config.ApiKeyConfig
import com.uaybalam.worldhop.core.keys.ApiKind
import com.uaybalam.worldhop.core.keys.KeyRefusal
import com.uaybalam.worldhop.core.l10n.LanguageChoice
import com.uaybalam.worldhop.core.links.FlightProvider
import com.uaybalam.worldhop.core.math.DistanceUnit
import com.uaybalam.worldhop.core.settings.AppSettings
import com.uaybalam.worldhop.core.settings.LabelScale
import com.uaybalam.worldhop.domain.KeysState
import com.uaybalam.worldhop.domain.SaveOutcome
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.AppContainer
import com.uaybalam.worldhop.platform.DebugCommand
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.FormatStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** What SettingsWindow shows (UI-09). [units] is the effective unit: the stored one or the locale's (D-22). */
data class SettingsUiState(
    val settings: AppSettings,
    val providers: List<FlightProvider>,
    val units: DistanceUnit,
    val hasRecents: Boolean,
    val clearArmed: Boolean,
    val snapshotDate: String,
    val version: String?,
)

/** Where DBG `settings_scroll` moves the column (a debug addition, for the screenshots). */
enum class SettingsScroll { TOP, END }

/** What the key sheet says under its field (D60). */
enum class KeyMessage { EMPTY, BAD_CHARS, TOO_SHORT, TOO_LONG, REJECTED, FAILED, NOTHING_TO_PASTE }

/**
 * Settings' key sheet for [kind] (D60): [saving] while the key is checked and stored, [message] after a refusal,
 * [removeArmed] after Remove's first tap, [reveal] while the typed key shows. The typed key isn't here: it's
 * [SettingsViewModel.keyDraft], so no copy of this state can print it.
 */
data class KeySheetState(
    val kind: ApiKind,
    val saving: Boolean = false,
    val message: KeyMessage? = null,
    val removeArmed: Boolean = false,
    val reveal: Boolean = false,
)

/**
 * SettingsWindow's state holder (UI-09, FR-20), one per open window. Every change goes to the app-scoped
 * SettingsRepository, which applies it at once and logs `settings_changed`; DBG `provider`, `reduce_motion` and
 * the other settings commands call the same methods from DebugHooksImpl, because the window is usually closed.
 * Clear recent searches needs two taps within CONFIRM_ARM_MS. Main thread.
 */
class SettingsViewModel(private val app: AppContainer) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val armed = MutableStateFlow(false)
    private var disarmJob: Job? = null
    private val version: String? =
        runCatching { app.app.packageManager.getPackageInfo(app.app.packageName, 0).versionName }.getOrNull()

    private val _scroll = MutableSharedFlow<SettingsScroll>(extraBufferCapacity = 1)
    val scroll: SharedFlow<SettingsScroll> = _scroll

    val state: StateFlow<SettingsUiState> =
        combine(app.settings.state, app.recents.items, armed, app.airports.state) { settings, recents, armed, _ ->
            uiState(settings, recents.isNotEmpty(), armed)
        }.stateIn(scope, SharingStarted.Eagerly, uiState(app.settings.state.value, app.recents.items.value.isNotEmpty(), false))

    fun start() {
        scope.launch { app.debugCommands.collect(::onDebugCommand) }
    }

    fun dispose() {
        closeKeySheet()
        scope.cancel()
    }

    fun onProvider(provider: FlightProvider) = app.settings.setProvider(provider)

    fun onAutoRotate(on: Boolean) = app.settings.setAutoRotate(on)

    fun onReduceMotion(on: Boolean) = app.settings.setReduceMotion(on)

    fun onLandmarks(on: Boolean) = app.settings.setLandmarks(on)

    fun onChupi(on: Boolean) = app.settings.setChupi(on)

    fun onChupiSounds(on: Boolean) = app.settings.setChupiSounds(on)

    /** Live services (D57) turns on only with both API keys added (D60); the switch is grayed out until then. */
    fun onLiveServices(on: Boolean) {
        if (on && !app.apiKeys.state.value.liveReady) return GhLog.evt("live_services_refused", "reason" to REASON_NO_KEYS)
        app.settings.setLiveServices(on)
    }

    fun onLabelScale(scale: LabelScale) = app.settings.setLabelScale(scale)

    fun onUnits(units: DistanceUnit) = app.settings.setUnits(units)

    /** Settings → Language's choice (D59): Android keeps it, and only a restart changes it. */
    val language: LanguageChoice = app.restart.choice()

    private val _pendingLanguage = MutableStateFlow<LanguageChoice?>(null)

    /** The language waiting for the restart's confirmation, or null. */
    val pendingLanguage: StateFlow<LanguageChoice?> = _pendingLanguage.asStateFlow()

    /** A segment of Language: another choice asks first, since it restarts World Hop. */
    fun onLanguage(choice: LanguageChoice) {
        if (choice != language) _pendingLanguage.value = choice
    }

    fun onLanguageCancel() {
        _pendingLanguage.value = null
    }

    /** Restart: the choice is set and World Hop opens again in it. */
    fun onLanguageConfirm() {
        val choice = _pendingLanguage.value ?: return
        _pendingLanguage.value = null
        app.restart.choose(choice, SOURCE_SETTINGS)
    }

    /** Help's Replay the tour (D44): Settings closes and the tour's welcome shows beside the globe. */
    fun onReplayTour() = app.tour.replay()

    /** Your API keys (D60): each service's slot, without the key. */
    val keys: StateFlow<KeysState> = app.apiKeys.state

    private val _keySheet = MutableStateFlow<KeySheetState?>(null)

    /** The key sheet (D60), or null while it's closed. */
    val keySheet: StateFlow<KeySheetState?> = _keySheet.asStateFlow()

    private val _keyDraft = MutableStateFlow("")

    /**
     * What's typed in the key sheet (D60): held only here, never saved with the window or prefilled, and wiped when the
     * sheet or the window goes.
     */
    val keyDraft: StateFlow<String> = _keyDraft.asStateFlow()

    private var keyDisarmJob: Job? = null

    fun onOpenKey(kind: ApiKind) {
        _keyDraft.value = ""
        _keySheet.value = KeySheetState(kind)
        GhLog.evt("key_sheet", "state" to "open", "kind" to kind.code)
    }

    fun onKeyDraft(text: String) {
        _keyDraft.value = text.take(ApiKeyConfig.MAX_LENGTH + DRAFT_SLACK)
        _keySheet.value = _keySheet.value?.copy(message = null)
    }

    fun onKeyReveal() {
        _keySheet.value = _keySheet.value?.let { it.copy(reveal = !it.reveal) }
    }

    /** Paste: the clipboard's text into the field, when the system lets World Hop read it. Its content isn't logged. */
    fun onKeyPaste() {
        val text =
            runCatching {
                app.app.getSystemService(ClipboardManager::class.java)?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(app.app)?.toString()
            }.getOrNull()
        GhLog.evt("key_paste", "result" to if (text.isNullOrBlank()) "empty" else "ok")
        if (text.isNullOrBlank()) {
            _keySheet.value = _keySheet.value?.copy(message = KeyMessage.NOTHING_TO_PASTE)
        } else {
            onKeyDraft(text)
        }
    }

    /** Save: checked first while Live services is on (a wrong key stays in the field with a message), then stored. */
    fun onKeySave() {
        val sheet = _keySheet.value?.takeIf { !it.saving } ?: return
        _keySheet.value = sheet.copy(saving = true, message = null, removeArmed = false)
        scope.launch {
            val message =
                when (val outcome = app.apiKeys.save(sheet.kind, _keyDraft.value)) {
                    is SaveOutcome.Saved -> null
                    is SaveOutcome.Refused ->
                        when (outcome.reason) {
                            KeyRefusal.EMPTY -> KeyMessage.EMPTY
                            KeyRefusal.BAD_CHARS -> KeyMessage.BAD_CHARS
                            KeyRefusal.TOO_SHORT -> KeyMessage.TOO_SHORT
                            KeyRefusal.TOO_LONG -> KeyMessage.TOO_LONG
                        }
                    SaveOutcome.Rejected -> KeyMessage.REJECTED
                    is SaveOutcome.Failed -> KeyMessage.FAILED
                }
            if (_keySheet.value?.kind != sheet.kind) return@launch
            if (message == null) closeKeySheet() else _keySheet.value = _keySheet.value?.copy(saving = false, message = message)
        }
    }

    /** Remove: the first tap arms it for CONFIRM_ARM_MS ("Tap again to remove"), the second removes the key. */
    fun onKeyRemove() {
        val sheet = _keySheet.value ?: return
        keyDisarmJob?.cancel()
        if (sheet.removeArmed) {
            scope.launch {
                app.apiKeys.remove(sheet.kind)
                closeKeySheet()
            }
        } else {
            _keySheet.value = sheet.copy(removeArmed = true)
            keyDisarmJob =
                scope.launch {
                    delay(UiConfig.CONFIRM_ARM_MS)
                    _keySheet.value = _keySheet.value?.copy(removeArmed = false)
                }
        }
    }

    /** Get a key: the service's key page in the browser (a link out, so it works offline too). */
    fun onGetKey(context: Context, kind: ApiKind) = app.searchCoordinator.openKeyPage(context, kind)

    fun onKeyDismiss() = closeKeySheet()

    private fun closeKeySheet() {
        keyDisarmJob?.cancel()
        val open = _keySheet.value
        _keySheet.value = null
        _keyDraft.value = ""
        if (open != null) GhLog.evt("key_sheet", "state" to "closed", "kind" to open.kind.code)
    }

    /** The first tap arms Clear recent searches for CONFIRM_ARM_MS ("Tap again to clear"); the second clears. */
    fun onClearRecents() {
        disarmJob?.cancel()
        if (armed.value) {
            armed.value = false
            app.recents.clear()
        } else {
            armed.value = true
            disarmJob =
                scope.launch {
                    delay(UiConfig.CONFIRM_ARM_MS)
                    armed.value = false
                }
        }
    }

    private fun uiState(settings: AppSettings, hasRecents: Boolean, armed: Boolean) =
        SettingsUiState(
            settings = settings,
            providers = FlightProvider.enabled(),
            units = settings.effectiveUnits(app.locale.region),
            hasRecents = hasRecents,
            clearArmed = armed && hasRecents,
            snapshotDate = snapshotDate(),
            version = version,
        )

    /**
     * airports_meta.json's date in the locale's medium format, "Oct 22, 2026"; until the airports load, the pinned
     * snapshot's date.
     */
    private fun snapshotDate(): String {
        val iso = app.airports.snapshotDate ?: AirportConfig.SNAPSHOT_DATE
        return try {
            LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(app.locale.locale))
        } catch (e: DateTimeParseException) {
            iso
        }
    }

    /**
     * Debug additions while the window is open: `settings_scroll top|end`, `settings_clear` taps Clear recent searches,
     * `settings_replay_tour` taps Replay the tour (D44), and the key sheet's (D60): `key_sheet serpapi|anthropic|close`,
     * `key_draft "<text>"` (made-up keys only: the argument is logged), `key_save`, `key_remove` and `key_reveal`.
     */
    private fun onDebugCommand(command: DebugCommand) {
        when (command.cmd) {
            "key_sheet" ->
                when (val arg = command.arg?.trim()) {
                    "close" -> onKeyDismiss()
                    else -> ApiKind.fromCode(arg.orEmpty())?.let(::onOpenKey)
                }
            "key_draft" -> onKeyDraft(command.arg.orEmpty())
            "key_save" -> onKeySave()
            "key_remove" -> onKeyRemove()
            "key_reveal" -> onKeyReveal()
            "settings_scroll" ->
                when (command.arg?.trim()) {
                    "top" -> _scroll.tryEmit(SettingsScroll.TOP)
                    "end" -> _scroll.tryEmit(SettingsScroll.END)
                }
            "settings_clear" -> onClearRecents()
            "settings_replay_tour" -> onReplayTour()
        }
    }

    private companion object {
        const val SOURCE_SETTINGS = "settings"

        /** A pasted key may carry a little whitespace or quotes past MAX_LENGTH before ApiKeyText trims them. */
        const val DRAFT_SLACK = 16

        /** `live_services_refused reason`: Live services needs both API keys (D60). */
        const val REASON_NO_KEYS = "no_keys"
    }
}
