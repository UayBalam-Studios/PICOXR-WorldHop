package com.uaybalam.globehop.ui.windows.settings

import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.config.AirportConfig
import com.uaybalam.globehop.core.l10n.LanguageChoice
import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.platform.DebugCommand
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

    fun dispose() = scope.cancel()

    fun onProvider(provider: FlightProvider) = app.settings.setProvider(provider)

    fun onAutoRotate(on: Boolean) = app.settings.setAutoRotate(on)

    fun onReduceMotion(on: Boolean) = app.settings.setReduceMotion(on)

    fun onLandmarks(on: Boolean) = app.settings.setLandmarks(on)

    fun onChupi(on: Boolean) = app.settings.setChupi(on)

    fun onChupiSounds(on: Boolean) = app.settings.setChupiSounds(on)

    fun onLiveServices(on: Boolean) = app.settings.setLiveServices(on)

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
     * and `settings_replay_tour` taps Replay the tour (D44).
     */
    private fun onDebugCommand(command: DebugCommand) {
        when (command.cmd) {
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
    }
}
