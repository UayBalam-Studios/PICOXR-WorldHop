package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.links.FlightProvider
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.settings.AppSettings
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.data.store.PrefsSettingsStore
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The Settings choices (FR-20), app-scoped: SettingsWindow, DBG commands, Search, the globe and the status line read
 * [state]. `globehop_prefs` is read on Dispatchers.IO at startup. A change applies at once, logs `settings_changed
 * key value` (even when the value was already set, so DBG resets show), then is written on Dispatchers.IO. Changes
 * wait for the first read. Main thread.
 */
class SettingsRepository(private val store: PrefsSettingsStore, private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(AppSettings())
    val state: StateFlow<AppSettings> = _state.asStateFlow()

    private val writes = Mutex()
    private val loaded = scope.async { _state.value = withContext(Dispatchers.IO) { store.load() } }

    fun setProvider(provider: FlightProvider) = set(PROVIDER, provider) { it.copy(provider = provider) }

    fun setAutoRotate(on: Boolean) = set(AUTO_ROTATE, on) { it.copy(autoRotate = on) }

    fun setReduceMotion(on: Boolean) = set(REDUCE_MOTION, on) { it.copy(reduceMotion = on) }

    fun setLabelScale(scale: LabelScale) = set(LABEL_SCALE, scale.code) { it.copy(labelScale = scale) }

    fun setUnits(units: DistanceUnit) = set(UNITS, units) { it.copy(units = units) }

    fun setLandmarks(on: Boolean) = set(LANDMARKS, on) { it.copy(landmarks = on) }

    fun setChupi(on: Boolean) = set(CHUPI, on) { it.copy(chupi = on) }

    fun setChupiSounds(on: Boolean) = set(CHUPI_SOUNDS, on) { it.copy(chupiSounds = on) }

    /** Live services (D57): off keeps the app offline, with no network request at all. */
    fun setLiveServices(on: Boolean) = set(LIVE_SERVICES, on) { it.copy(liveServices = on) }

    /** Suspends until `globehop_prefs` has been read, so a switch the user turned off never shows as on. */
    suspend fun awaitLoaded() {
        loaded.await()
    }

    private fun set(key: String, value: Any, change: (AppSettings) -> AppSettings) {
        scope.launch {
            loaded.await()
            val next = change(_state.value)
            _state.value = next
            GhLog.evt("settings_changed", "key" to key, "value" to value)
            withContext(NonCancellable) { writes.withLock { withContext(Dispatchers.IO) { store.save(next) } } }
        }
    }

    /** DATA-05's key names. */
    private companion object {
        const val PROVIDER = "provider"
        const val AUTO_ROTATE = "auto_rotate"
        const val REDUCE_MOTION = "reduce_motion"
        const val LABEL_SCALE = "label_scale"
        const val UNITS = "units"
        const val LANDMARKS = "landmarks"
        const val CHUPI = "chupi"
        const val CHUPI_SOUNDS = "chupi_sounds"
        const val LIVE_SERVICES = "live_services"
    }
}
