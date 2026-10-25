package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.log.LatLonValue
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GlobeSessionState(
    val open: Boolean = false,
    val level: Int = 0,
    val focus: LatLon = LatLon(GlobeConfig.INITIAL_FOCUS_LAT, GlobeConfig.INITIAL_FOCUS_LON),
    /** DBG `frame_probe`: FrameDriver turns λ0 at SPIN_DEG_PER_S (Phase 1 per-frame path probe). */
    val frameProbe: Boolean = false,
)

/**
 * App-scoped globe state: the level and focus survive GlobeVolume being closed and reopened (F7, SP-09).
 * Phase 2 puts GlobeReducer behind it. Main thread.
 */
class GlobeSession {
    private val _state = MutableStateFlow(GlobeSessionState())
    val state: StateFlow<GlobeSessionState> = _state.asStateFlow()

    fun setOpen(open: Boolean) = _state.update { it.copy(open = open) }

    /** Sets the focus at once, clamped to the level's latitude limit, and logs `globe_focus`. */
    fun setFocus(focus: LatLon, reason: String) {
        val clamped = GlobeMath.clampFocus(focus, LevelSpecs[_state.value.level].focusLatLimitDeg)
        _state.update { it.copy(focus = clamped) }
        GhLog.evt("globe_focus", "lat" to LatLonValue(clamped.lat), "lon" to LatLonValue(clamped.lon), "reason" to reason)
    }

    /** Records where a per-frame motion ended, without an EVT. */
    fun settleFocus(focus: LatLon) = _state.update { it.copy(focus = focus) }

    fun setFrameProbe(on: Boolean) = _state.update { it.copy(frameProbe = on) }
}
