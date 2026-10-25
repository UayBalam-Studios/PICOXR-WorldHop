package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.trip.TripAction
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.core.trip.TripReducer
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * The app-scoped trip draft (§5.3) behind TripReducer. Both windows read it, so a globe pick shows in the fields and
 * a typed airport shows on the globe. Phases 1–2 lose it with the process (SP-09). Main thread.
 */
class TripRepository {
    private val _state = MutableStateFlow(TripDraft())
    val state: StateFlow<TripDraft> = _state.asStateFlow()

    fun dispatch(action: TripAction) {
        val result = TripReducer.reduce(_state.value, action)
        _state.value = result.draft
        result.events.forEach(GhLog::evt)
    }
}
