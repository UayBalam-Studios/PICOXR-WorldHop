package com.uaybalam.worldhop.domain

import com.uaybalam.worldhop.core.config.LandmarkConfig
import com.uaybalam.worldhop.core.landmarks.LandmarkCatalog
import com.uaybalam.worldhop.core.landmarks.LandmarkDecision
import com.uaybalam.worldhop.core.landmarks.LandmarkPlan
import com.uaybalam.worldhop.core.landmarks.ShownLandmarks
import com.uaybalam.worldhop.core.settings.AppSettings
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.ContainerController
import com.uaybalam.worldhop.platform.DebugCommand
import com.uaybalam.worldhop.platform.RoomUser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The room's landmarks (D37): while the Trips window shows a trip whose destination has some and Settings' switch is
 * on, [shown] holds them and they want the room Stage (shared with Chupi since D50). When they stop showing, they let
 * it go after CLOSE_DELAY_MS, so clicking through trips doesn't flicker in and out of Full Space; it closes once Chupi
 * doesn't want it either. A Stage the system refused or closed itself isn't asked for again until other landmarks show. Logs `landmarks_shown iata count source` and `landmarks_hidden
 * reason`; DBG `landmarks_show <IATA>|auto` stands in for the trip's destination. Main thread.
 */
class LandmarkDirector(
    private val catalog: StateFlow<LandmarkCatalog?>,
    private val settings: StateFlow<AppSettings>,
    private val containers: ContainerController,
    private val savedTrips: SavedTripsRepository,
    private val tripsSession: TripsSession,
    private val debugCommands: SharedFlow<DebugCommand>,
    private val scope: CoroutineScope,
) {
    private val _shown = MutableStateFlow<ShownLandmarks?>(null)
    val shown: StateFlow<ShownLandmarks?> = _shown.asStateFlow()

    private val debugDestination = MutableStateFlow<String?>(null)

    /** DBG `landmarks_show`'s destination, for `state`. */
    val debugIata: String? get() = debugDestination.value

    private var closeJob: Job? = null
    private var closing = false

    /** Landmarks the Stage was refused or closed for, not asked for again. */
    private var given: ShownLandmarks? = null

    fun start() {
        scope.launch { debugCommands.collect(::onDebugCommand) }
        scope.launch {
            val switchOn = settings.map { it.landmarks }.distinctUntilChanged()
            combine(catalog, switchOn, containers.tripsOpen, destination(), debugDestination, LandmarkPlan::decide)
                .distinctUntilChanged()
                .collect(::apply)
        }
        scope.launch {
            containers.roomOpen.drop(1).collect { open ->
                if (open) return@collect
                val ours = closing
                closing = false
                val wanted = _shown.value
                when {
                    !ours -> given = wanted
                    // Asked for again while our close was on its way.
                    wanted != null && wanted != given -> open(wanted)
                }
            }
        }
    }

    private fun destination(): Flow<String?> =
        combine(savedTrips.items, tripsSession.selectedId) { items, _ -> tripsSession.selected(items)?.query?.link?.to }.distinctUntilChanged()

    private suspend fun apply(decision: LandmarkDecision) {
        val next = decision.shown
        if (next == null) {
            if (_shown.value != null) GhLog.evt("landmarks_hidden", "reason" to decision.hidden?.code)
            _shown.value = null
            given = null
            scheduleClose(decision.hidden?.code ?: REASON_HIDDEN)
            return
        }
        closeJob?.cancel()
        closeJob = null
        if (next != _shown.value) {
            _shown.value = next
            GhLog.evt("landmarks_shown", "iata" to next.iata, "count" to next.landmarks.size, "source" to next.source.code)
        }
        // Wanted even when the room is already open (Chupi's, D50), so it stays open for them after Chupi leaves.
        if (next != given) open(next)
    }

    private suspend fun open(landmarks: ShownLandmarks) {
        if (!containers.openRoom(RoomUser.LANDMARKS)) given = landmarks
    }

    private fun scheduleClose(reason: String) {
        if (closeJob?.isActive == true) return
        if (!containers.roomOpen.value) {
            scope.launch { containers.releaseRoom(RoomUser.LANDMARKS, reason) }
            return
        }
        closeJob =
            scope.launch {
                delay(LandmarkConfig.CLOSE_DELAY_MS)
                if (_shown.value != null) return@launch
                closing = containers.releaseRoom(RoomUser.LANDMARKS, reason)
            }
    }

    private fun onDebugCommand(command: DebugCommand) {
        if (command.cmd != CMD_SHOW) return
        val arg = command.arg?.trim()?.uppercase()
        debugDestination.value = arg?.takeIf { LandmarkConfig.IATA.matches(it) }
        GhLog.evt("debug_landmarks", "destination" to debugDestination.value)
    }

    private companion object {
        const val CMD_SHOW = "landmarks_show"
        const val REASON_HIDDEN = "hidden"
    }
}
