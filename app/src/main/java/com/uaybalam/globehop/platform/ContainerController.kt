package com.uaybalam.globehop.platform

import android.app.Application
import android.content.Context
import com.pico.spatial.ui.platform.containers.OpenStageResult
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeStage
import com.pico.spatial.ui.platform.containers.closeWindowContainer
import com.pico.spatial.ui.platform.containers.openStage
import com.pico.spatial.ui.platform.containers.openWindowContainer
import com.uaybalam.globehop.core.config.CompanionConfig
import com.uaybalam.globehop.domain.GlobeSession
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull

/** Who wants the room Stage (D50): it stays open while anyone does. */
enum class RoomUser(val code: String) {
    LANDMARKS("landmarks"),
    CHUPI("chupi"),
}

/**
 * Opens and closes SettingsWindow, the fares window (D28), the Trips window (D30), the landmark shelf and its preview
 * (D43) and the debug WebView window through the Context container API, so UI intents and DBG commands share one path,
 * and emits their EVTs (SP-03, SP-09, SP-20). Each is opened with its id as the tag, which keeps a single instance. The
 * fares, Trips, shelf and preview windows share their place right of the globe, kept by [RightSpots]: opening one
 * closes the others. The globe is the launch window since D41: the system opens it, and closing it closes the others.
 * The room Stage (D50; D37's landmarks Stage, now shared with Chupi) opens in the Mixed style, which puts the app in
 * Full Space while it lasts, and stays open while the landmarks or Chupi want it; Chupi's perch window is its own
 * [WindowSlot] left of the globe. Main thread.
 */
class ContainerController(
    private val app: Application,
    private val activities: ActivityTracker,
    private val session: GlobeSession,
    private val clock: Clock,
) {
    private val _settingsOpen = MutableStateFlow(false)
    val settingsOpen: StateFlow<Boolean> = _settingsOpen.asStateFlow()

    private val spots = RightSpots()
    private val shown = RightSpot.entries.associateWith { MutableStateFlow(false) }

    val faresOpen: StateFlow<Boolean> = shown.getValue(RightSpot.FARES).asStateFlow()
    val tripsOpen: StateFlow<Boolean> = shown.getValue(RightSpot.TRIPS).asStateFlow()

    /** The landmark shelf's window shows (D43). */
    val shelfOpen: StateFlow<Boolean> = shown.getValue(RightSpot.SHELF).asStateFlow()

    /** A landmark's preview volume shows (D43). */
    val previewOpen: StateFlow<Boolean> = shown.getValue(RightSpot.PREVIEW).asStateFlow()

    /** Chupi's picks window shows (D56). */
    val picksOpen: StateFlow<Boolean> = shown.getValue(RightSpot.PICKS).asStateFlow()

    private val _landmarksWanted = MutableStateFlow(false)

    /** The shelf or the preview is asked for or showing (D43): the column's Landmarks button is pressed, even mid-swap. */
    val landmarksWanted: StateFlow<Boolean> = _landmarksWanted.asStateFlow()

    private val _roomOpen = MutableStateFlow(false)

    /** The room Stage (D50; the landmarks' Stage until then) is open: the app is in Full Space. */
    val roomOpen: StateFlow<Boolean> = _roomOpen.asStateFlow()
    private val roomWants = mutableSetOf<RoomUser>()
    private val _roomWanted = MutableStateFlow<Set<RoomUser>>(emptySet())

    /** Who wants the room Stage now. */
    val roomWanted: StateFlow<Set<RoomUser>> = _roomWanted.asStateFlow()
    private val roomLock = Mutex()
    private var roomCloseReason: String? = null

    private val perch = WindowSlot()
    private val _perchOpen = MutableStateFlow(false)

    /** Chupi's perch window shows (D50). */
    val perchOpen: StateFlow<Boolean> = _perchOpen.asStateFlow()

    private var globeCloseReason: String? = null
    private var globeCreatedAtMs: Long? = null

    /** Closes the globe, the launch window (D41), which has no tag. The app's other windows close with it. */
    fun closeGlobe(reason: String) {
        if (!session.open.value) return
        globeCloseReason = reason
        context().closeWindowContainer(ContainerIds.GLOBE)
    }

    /** The globe's container was created (its first composition): the base for `globe_opened` and `globe_ready`. */
    fun onGlobeCreated() {
        globeCreatedAtMs = clock.elapsedRealtimeMs()
    }

    /** Milliseconds since the globe's container was created, for `globe_opened` and `globe_ready` (PERF-02). */
    fun msSinceGlobeCreated(): Long? = globeCreatedAtMs?.let { clock.elapsedRealtimeMs() - it }

    fun onGlobeShown() = session.setOpen(true)

    /**
     * GlobeVolume's content left composition: closed by us (debug), by the user, or by the system. The globe is the
     * launch window (D41), so the windows around it close too; the landmarks Stage follows the Trips window.
     */
    fun onGlobeGone() {
        val reason = globeCloseReason ?: REASON_USER
        globeCloseReason = null
        session.setOpen(false)
        GhLog.evt("globe_closed", "reason" to reason)
        run(spots.closeAll(REASON_GLOBE))
        if (_settingsOpen.value) closeSettings()
        closePerch(REASON_GLOBE)
    }

    fun toggleSettings(context: Context? = null) = if (_settingsOpen.value) closeSettings() else openSettings(context)

    fun openSettings(context: Context? = null) =
        (context ?: context()).openWindowContainer(ContainerIds.SETTINGS, ContainerIds.SETTINGS)

    fun closeSettings() = context().closeWindowContainer(ContainerIds.SETTINGS, ContainerIds.SETTINGS)

    fun onSettingsShown() {
        _settingsOpen.value = true
        GhLog.evt("settings_opened")
    }

    fun onSettingsGone() {
        _settingsOpen.value = false
        GhLog.evt("settings_closed")
    }

    /**
     * The fares window (D28), right of the globe, in the others' place (`trips_window … reason=search`); Search flights
     * opens it again while it shows, which keeps it.
     */
    fun openFares(reason: String, context: Context? = null) = run(spots.open(RightSpot.FARES, reason), context)

    /** Closes the fares window with [reason]; a close already on its way keeps its own reason. */
    fun closeFares(reason: String) = run(spots.close(RightSpot.FARES, reason))

    fun onFaresShown() = onShown(RightSpot.FARES)

    /** The fares window's content left composition: closed by us (trip change, debug), by the user or the system. */
    fun onFaresGone() = onGone(RightSpot.FARES)

    /** The Trips window (D30), in the others' place, which close (`fares_window … reason=trips`). */
    fun openTrips(reason: String, context: Context? = null) = run(spots.open(RightSpot.TRIPS, reason), context)

    /** Closes the Trips window with [reason]; a close already on its way keeps its own reason. */
    fun closeTrips(reason: String) = run(spots.close(RightSpot.TRIPS, reason))

    /** The controls column's Trips button (UI-30, D41): it opens the Trips window, or closes it while it shows. */
    fun toggleTrips(context: Context? = null) {
        if (spots.isWanted(RightSpot.TRIPS)) closeTrips(REASON_BUTTON) else openTrips(REASON_BUTTON, context)
    }

    fun onTripsShown() = onShown(RightSpot.TRIPS)

    /** The Trips window's content left composition: closed by us (search, debug), by the user or by the system. */
    fun onTripsGone() = onGone(RightSpot.TRIPS)

    /** The landmark shelf (D43), in the others' place (`… reason=shelf`). */
    fun openShelf(reason: String, context: Context? = null) = run(spots.open(RightSpot.SHELF, reason), context)

    fun closeShelf(reason: String) = run(spots.close(RightSpot.SHELF, reason))

    /**
     * The start screen (board 21): the shelf opens beside the globe, unless something holds the right side already. The
     * first-flight tour's Skip opens it the same way ([reason] tour, D44).
     */
    fun openShelfAtLaunch(reason: String = REASON_LAUNCH) {
        if (!spots.anyWanted()) openShelf(reason)
    }

    /** Closes every window right of the globe with [reason] (the first-flight tour's replay, D44). */
    fun closeRight(reason: String) = run(spots.closeAll(reason))

    /** The column's Landmarks button (D43): the shelf opens, or the shelf or the preview closes while either shows. */
    fun toggleShelf(context: Context? = null) {
        if (spots.isWanted(RightSpot.SHELF) || spots.isWanted(RightSpot.PREVIEW)) {
            closeShelf(REASON_BUTTON)
            closePreview(REASON_BUTTON)
        } else {
            openShelf(REASON_BUTTON, context)
        }
    }

    fun onShelfShown() = onShown(RightSpot.SHELF)

    fun onShelfGone() = onGone(RightSpot.SHELF)

    /** A landmark's preview (D43), in the shelf's place (`shelf_window … reason=preview`). */
    fun openPreview(reason: String, context: Context? = null) = run(spots.open(RightSpot.PREVIEW, reason), context)

    fun closePreview(reason: String) = run(spots.close(RightSpot.PREVIEW, reason))

    /** The preview is asked for or showing, not on its way out (D43). */
    fun previewWanted(): Boolean = spots.isWanted(RightSpot.PREVIEW)

    fun onPreviewShown() = onShown(RightSpot.PREVIEW)

    fun onPreviewGone() = onGone(RightSpot.PREVIEW)

    /** Chupi's picks (D56), in the shelf's place (`shelf_window … reason=picks`). */
    fun openPicks(reason: String, context: Context? = null) = run(spots.open(RightSpot.PICKS, reason), context)

    fun closePicks(reason: String) = run(spots.close(RightSpot.PICKS, reason))

    /** The picks are asked for or showing, not on their way out (D56). */
    fun picksWanted(): Boolean = spots.isWanted(RightSpot.PICKS)

    fun onPicksShown() = onShown(RightSpot.PICKS)

    fun onPicksGone() = onGone(RightSpot.PICKS)

    /**
     * Chupi's perch (D50): a volume left of the globe, opened when Chupi first goes to rest and kept while Chupi is in
     * the room, so it stays where you moved it. Logs `perch_window state=open|closed reason=…`.
     */
    fun openPerch(reason: String) = runPerch(perch.open(reason))

    fun closePerch(reason: String) = runPerch(perch.close(reason))

    /** The perch window is asked for or showing, not on its way out. */
    fun perchWanted(): Boolean = perch.wanted

    /** The perch window is going because we closed it; otherwise the player did (its window bar). */
    fun perchCloseAsked(): Boolean = perch.closeAsked

    /** Debug builds: closes the perch window as its window bar does, unasked. */
    fun debugClosePerch() = context().closeWindowContainer(ContainerIds.PERCH, ContainerIds.PERCH)

    /**
     * Chupi waited for the perch window and it never showed: the open is dropped, so the next one asks the system again.
     * Logs `perch_window state=dropped`.
     */
    fun dropPerchOpen() {
        if (perch.abandonOpen()) GhLog.evt("perch_window", "state" to "dropped")
    }

    fun onPerchShown() {
        val (reason, next) = perch.shown()
        _perchOpen.value = true
        GhLog.evt("perch_window", "state" to "open", "reason" to reason)
        runPerch(next)
    }

    fun onPerchGone() {
        val (reason, next) = perch.gone()
        _perchOpen.value = false
        GhLog.evt("perch_window", "state" to "closed", "reason" to reason)
        runPerch(next)
    }

    private fun runPerch(command: WindowSlot.Command?) {
        when (command) {
            WindowSlot.Command.OPEN -> context().openWindowContainer(ContainerIds.PERCH, ContainerIds.PERCH)
            WindowSlot.Command.CLOSE -> context().closeWindowContainer(ContainerIds.PERCH, ContainerIds.PERCH)
            null -> Unit
        }
    }

    private fun onShown(spot: RightSpot) {
        val (event, next) = spots.shown(spot)
        shown.getValue(spot).value = true
        GhLog.evt(spot.evt, "state" to "open", "reason" to event.reason)
        run(next)
    }

    private fun onGone(spot: RightSpot) {
        val (event, next) = spots.gone(spot)
        shown.getValue(spot).value = false
        GhLog.evt(spot.evt, "state" to "closed", "reason" to event.reason)
        run(next)
    }

    private fun run(commands: List<SpotCommand>, context: Context? = null) = commands.forEach { run(it, context) }

    private fun run(command: SpotCommand?, context: Context? = null) {
        when (command) {
            is SpotCommand.Open -> (context ?: context()).openWindowContainer(command.spot.id, command.spot.id)
            is SpotCommand.Close -> context().closeWindowContainer(command.spot.id, command.spot.id)
            null -> Unit
        }
        _landmarksWanted.value = spots.isWanted(RightSpot.SHELF) || spots.isWanted(RightSpot.PREVIEW)
    }

    /**
     * [user] wants the room Stage (D50: the landmarks' D37 Stage, shared with Chupi), which opens in the Mixed style:
     * passthrough stays on, its props are lit by the room, and the app is in Full Space until it closes. A want lasts
     * until [releaseRoom], refused or not, so whoever opens the room later finds everyone who wants it. Logs `room_stage
     * state=open result=allowed|not_allowed|error by wanted`; true when it's open.
     */
    suspend fun openRoom(user: RoomUser): Boolean {
        roomWants += user
        _roomWanted.value = roomWants.toSet()
        return roomLock.withLock {
            if (_roomOpen.value) return@withLock true
            when (val result = context().openStage(ContainerIds.ROOM, StageStyle.Mixed)) {
                OpenStageResult.Allowed -> {
                    _roomOpen.value = true
                    GhLog.evt("room_stage", "state" to "open", "result" to "allowed", "by" to user.code, "wanted" to wantedCodes())
                }
                OpenStageResult.NotAllowed ->
                    GhLog.evt("room_stage", "state" to "open", "result" to "not_allowed", "by" to user.code, "wanted" to wantedCodes())
                is OpenStageResult.Error ->
                    GhLog.evt("room_stage", "state" to "open", "result" to "error", "by" to user.code, "code" to result.code, "reason" to result.reason)
            }
            _roomOpen.value
        }
    }

    /**
     * [user] no longer wants the room. It closes with [reason] once nobody does; a close already on its way keeps its
     * own. True when this call closes it.
     */
    suspend fun releaseRoom(user: RoomUser, reason: String): Boolean {
        roomWants -= user
        _roomWanted.value = roomWants.toSet()
        if (roomWants.isNotEmpty() || !_roomOpen.value || roomCloseReason != null) return false
        roomCloseReason = reason
        closeStage()
        return true
    }

    /**
     * Closes the room Stage whoever wants it (the wants stay): it's open and shows nothing, so it must open afresh
     * (Talk to Chupi, 2026-11-29). One that's really gone never says so: it counts as gone after ROOM_CLOSE_TIMEOUT_MS.
     */
    suspend fun closeRoom(reason: String) {
        if (!_roomOpen.value) return
        roomCloseReason = reason
        closeStage()
        if (withTimeoutOrNull(CompanionConfig.ROOM_CLOSE_TIMEOUT_MS) { _roomOpen.first { !it } } == null) onRoomGone()
    }

    /** The room Stage was destroyed: closed by us, or by the system (its menu, another app). Wants stay. */
    fun onRoomGone() {
        if (!_roomOpen.value) return
        _roomOpen.value = false
        GhLog.evt("room_stage", "state" to "closed", "reason" to (roomCloseReason ?: REASON_SYSTEM), "wanted" to wantedCodes())
        roomCloseReason = null
    }

    private fun wantedCodes(): String = roomWants.joinToString(",") { it.code }.ifEmpty { "-" }

    /** Debug builds only: the WebView probe window (Phase 1). */
    fun openWebProbe() = context().openWindowContainer(ContainerIds.WEBPROBE, ContainerIds.WEBPROBE)

    /** The current Activity when there is one (container and link calls), else the Application. */
    fun context(): Context = activities.contextOr(app)

    private companion object {
        const val REASON_SYSTEM = "system"
        const val REASON_USER = "user"
        const val REASON_BUTTON = "button"
        const val REASON_GLOBE = "globe"
        const val REASON_LAUNCH = "launch"
    }
}
