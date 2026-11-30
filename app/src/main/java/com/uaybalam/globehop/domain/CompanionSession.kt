package com.uaybalam.globehop.domain

import android.os.SystemClock
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.tracking.hmd.HMDTrackingProvider
import com.uaybalam.globehop.core.companion.Absence
import com.uaybalam.globehop.core.companion.Arrival
import com.uaybalam.globehop.core.companion.CardFootprint
import com.uaybalam.globehop.core.companion.ChupiButton
import com.uaybalam.globehop.core.companion.Clip
import com.uaybalam.globehop.core.companion.CompanionPlan
import com.uaybalam.globehop.core.companion.CompanionCommand
import com.uaybalam.globehop.core.companion.CompanionDirector
import com.uaybalam.globehop.core.companion.CompanionEvent
import com.uaybalam.globehop.core.companion.CompanionState
import com.uaybalam.globehop.core.companion.Facing
import com.uaybalam.globehop.core.companion.Flight
import com.uaybalam.globehop.core.companion.HoverMotion
import com.uaybalam.globehop.core.companion.Look
import com.uaybalam.globehop.core.companion.Panel
import com.uaybalam.globehop.core.companion.Place
import com.uaybalam.globehop.core.companion.Pose
import com.uaybalam.globehop.core.companion.PresenceFacts
import com.uaybalam.globehop.core.companion.PresenceState
import com.uaybalam.globehop.core.companion.PresenceTracker
import com.uaybalam.globehop.core.companion.Reaction
import com.uaybalam.globehop.core.companion.RoomGeometry
import com.uaybalam.globehop.core.companion.RoomSpots
import com.uaybalam.globehop.core.companion.SpotKind
import com.uaybalam.globehop.core.companion.Turn
import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.config.CompanionConfig
import com.uaybalam.globehop.core.fares.PriceLevel
import com.uaybalam.globehop.core.globe.ZoomGeometry
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.trip.TripDraft
import com.uaybalam.globehop.ecs.AfterCallback
import com.uaybalam.globehop.ecs.CompanionAudio
import com.uaybalam.globehop.ecs.CompanionProp
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.ecs.PerchProp
import com.uaybalam.globehop.ecs.SoundSlot
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.ContainerController
import com.uaybalam.globehop.platform.DebugCommand
import com.uaybalam.globehop.platform.RoomUser
import java.util.Locale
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
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Chupi in the room, without AI (D50, C3), app-scoped. While Settings' Chupi switch is on it wants the room Stage
 * (shared with the landmarks); once the Stage shows it ([attach]) and the model loads, `:core`'s [CompanionDirector]
 * decides what Chupi does and this runs its commands: [RoomSpots] places, [Flight]s, the hover, clips and sounds. It
 * reacts to the app (From and To, a fare search and its answer, a saved trip, a landmark preview, the tour's cards),
 * moves when a window takes the globe's right side or the globe changes level, and goes to its perch when pinched. The
 * room is measured from the head (HMD tracking, Full Space only) and the globe's root converted into the Stage's frame.
 *
 * Its perch is a window of its own (the human's idea, 2026-11-22): a volume left of the globe holding a branch, opened
 * the first time Chupi goes to rest. Chupi flies in the room to a hover over the branch, then its copy in that window
 * ([PerchProp.chupi]) takes over and lands, so nothing draws over it and it moves with the window; to leave, the copy
 * rises back to the hover and the room's Chupi flies on from there. The room's copy, hidden meanwhile, follows the perch
 * so its sounds come from there.
 *
 * Its chat box (C4) opens over the perch window when Chupi is called there: [ChupiChat] holds the conversation, and
 * this runs Chupi's side of it, the thinking burble, a chirp phrase per finished sentence and an oops for a failure.
 *
 * It keeps track of whether Chupi is really on the scene ([presence], 2026-11-29), once a tick, from what's drawn: the
 * room and its frames, the model, its window. A Chupi that should be here and isn't is missing, and the controls
 * column's Talk to Chupi ([summon]) brings it back, whatever stranded it.
 * Logs `chupi_*` EVTs. Main thread.
 */
class CompanionSession(
    private val settings: SettingsRepository,
    private val containers: ContainerController,
    private val globeSession: GlobeSession,
    private val globe: StateFlow<GlobeHandle?>,
    private val globeForeground: StateFlow<Boolean>,
    private val trip: StateFlow<TripDraft>,
    private val fares: StateFlow<FareState>,
    private val savedTripAdded: Flow<String?>,
    private val previewShown: Flow<String?>,
    private val tourShowing: Flow<Boolean>,
    /** The walk-through that just ended ended with its Done: the box stays, as the chat (D51). */
    private val tourDone: () -> Boolean,
    /** The first-launch walk-through runs, or is about to at launch: Talk to Chupi waits, unless Chupi is missing. */
    private val walkthrough: StateFlow<Boolean>,
    private val debugCommands: SharedFlow<DebugCommand>,
    private val audio: CompanionAudio,
    private val chat: ChupiChat,
    private val scope: CoroutineScope,
) {
    private val _state = MutableStateFlow(CompanionState())

    /** What the director knows (dump_state). */
    val state: StateFlow<CompanionState> = _state.asStateFlow()

    private val _presence = MutableStateFlow(PresenceState())

    /** Whether Chupi is on the scene, as far as what's drawn says. */
    val presence: StateFlow<PresenceState> = _presence.asStateFlow()

    private var prop: CompanionProp? = null
    private var hmd: HMDTrackingProvider? = null

    /** When the room last drew a frame (uptime ms). */
    private var frameSeenMs = 0L
    private var loading: Job? = null

    private var flight: Flight? = null
    private var flightPlace: Place? = null
    private var restSpot = SpotKind.AWAY
    private var rest: Place? = null
    private var position = Vec3.ZERO
    private var yaw = 0.0
    private var look = Look.USER
    private var lastFrameMs = 0L
    private var landing = false
    private var pitch = 0.0

    /** The wings hum until then after a landing (uptime ms). */
    private var humUntilMs = 0L

    // ---- the perch window
    private var perch: PerchProp? = null
    private var perchReady = false
    private var perchLoading: Job? = null
    private var perchWait: Job? = null

    /** A flight to the perch waits for its window to show. */
    private var pendingPerch = false

    /** The perch window couldn't be had (it never showed, or failed to load): not asked for again until then. */
    private var perchRefusedUntilMs = 0L

    /** The copy in the perch window is the Chupi that shows; the room's copy hides at its spot. */
    private var inPerchNow = false

    /** Landing on the branch or rising off it, in the window's frame. */
    private var perchMotion: PerchMotion? = null

    /** Where Chupi flies once it has risen off the branch. */
    private var afterRise: SpotKind? = null

    /** The perch copy's place in the window's frame, and the window's yaw in the room, as last drawn. */
    private var perchLocal = Vec3.ZERO
    private var perchYaw = 0.0

    /** The branch shows while Chupi rests or heads there, fading in and out. */
    private var branchShown = false
    private var branchOpacity = 0f
    private var branchHideAtMs: Long? = null

    /** The globe grew over the perch: close its window once Chupi has left it, so it opens beside the globe again. */
    private var closePerchWhenClear = false

    /** Chupi sits in its perch window now (dump_state). */
    val inPerch: Boolean get() = inPerchNow

    private var rightBusy = false

    /** The first-flight tour's card while one shows, as drawn (TourCardAugment reports it). */
    private var card: CardFootprint? = null

    /** A pinch's press on Chupi: when, and in which view, until its release makes it a tap. */
    private var pressMs = -1L
    private var pressView: String? = null

    /** Settings holds the globe's left (D50: windows draw over Chupi, so it waits elsewhere). */
    private var leftBusy = false

    /** When the last queued chirp phrase ends (uptime ms): the next one waits for it (C4). */
    private var chirpsEndMs = 0L

    /** Talk to Chupi was pressed before Chupi was in the room: it's called once it's there, until then (uptime ms). */
    private var summonUntilMs = 0L

    /** Chupi's side of its chat (C4). */
    private val chatHost =
        object : ChatHost {
            override fun onChatThinking(on: Boolean) = dispatch(CompanionEvent.ChatThinking(on))

            override fun onChatPhrases(soundIds: List<String>) = queueChirps(soundIds)

            override fun onChatTrouble() = run(CompanionCommand.Sound(CompanionDirector.SOUND_OOPS))

            override fun onChatClosed(reason: String) = dispatch(CompanionEvent.ChatClosed(now()))
        }
    private var releasing = false
    private var givenUp = false
    private var retryJob: Job? = null
    private var headLogged = false

    private val zoom = ZoomGeometry()

    /** What Chupi plans round: the deepest level's globe and the column at every level, so no zoom moves it. */
    private val plan = CompanionPlan(zoom)

    fun start() {
        chat.host = chatHost
        scope.launch {
            settings.awaitLoaded()
            settings.state.map { it.chupi }.distinctUntilChanged().collect(::onSwitch)
        }
        scope.launch { settings.state.map { it.chupiSounds }.distinctUntilChanged().collect { audio.enabled = it } }
        scope.launch { trip.map { it.from }.distinctUntilChanged().drop(1).filterNotNull().collect { react(Reaction.FROM) } }
        scope.launch { trip.map { it.to }.distinctUntilChanged().drop(1).filterNotNull().collect { react(Reaction.TO) } }
        scope.launch { watchFares() }
        scope.launch { savedTripAdded.distinctUntilChanged().drop(1).filterNotNull().collect { react(Reaction.SAVED) } }
        scope.launch { previewShown.distinctUntilChanged().drop(1).filterNotNull().collect { react(Reaction.PREVIEW) } }
        // The walk-through (D51): Chupi guides from its perch while it runs.
        scope.launch {
            tourShowing.distinctUntilChanged().collect { on ->
                dispatch(CompanionEvent.Guide(on, now(), boxOffered = boxOffered(), keepChat = !on && tourDone()))
            }
        }
        scope.launch {
            // The windows right of the globe hold its right side; Settings holds its left. The tour's cards don't: they
            // sit right of the globe at its middle, below Chupi's spot there (their top 7° under your eyes, Chupi's
            // body above +3°), and making them hold the right sent Chupi left as the welcome showed (2026-11-23).
            // A zoom moves nothing: Chupi plans round the deepest level (CompanionPlan).
            val right =
                combine(containers.faresOpen, containers.tripsOpen, containers.shelfOpen, containers.previewOpen, containers.picksOpen) { a, b, c, d, e ->
                    a || b || c || d || e
                }
            combine(right, containers.settingsOpen) { r, l -> r to l }
                .distinctUntilChanged()
                .collect { (r, l) ->
                    rightBusy = r
                    leftBusy = l
                    // Settings opens above the perch window, where the chat box sits (C4).
                    if (l) chat.close(ChupiChat.CLOSE_SETTINGS)
                    spotsMoved()
                }
        }
        scope.launch { containers.roomOpen.drop(1).collect(::onRoomOpen) }
        scope.launch {
            globeForeground.drop(1).filter { it }.collect {
                maybeShow()
                if (!givenUp) return@collect
                givenUp = false
                if (_state.value.wanted) wantRoom()
            }
        }
        // The globe's window going ends what the player closed beside it: the next launch has Chupi again.
        scope.launch { globeSession.open.drop(1).filter { !it }.collect { if (_state.value.dismissed) dispatch(CompanionEvent.Recalled) } }
        scope.launch { debugCommands.collect(::onDebugCommand) }
        scope.launch {
            while (true) {
                delay(CompanionConfig.TICK_MS)
                watch()
                tick()
            }
        }
    }

    // ---------------------------------------------------------------- the room Stage

    /** The room Stage shows, with Chupi's prop and the head tracker. Main thread. */
    fun attach(prop: CompanionProp, hmd: HMDTrackingProvider) {
        // A new room before the old one said it went (its detach does nothing then): the Chupi in the old one is gone.
        // Taken as still shown, it never came into the new one.
        this.prop?.takeIf { it !== prop }?.let(::detach)
        this.prop = prop
        this.hmd = hmd
        headLogged = false
        anchorHead = null
        maybeShow()
    }

    /** The room Stage went. */
    fun detach(prop: CompanionProp) {
        if (this.prop !== prop) return
        loading?.cancel()
        loading = null
        dispatch(CompanionEvent.Gone)
        flight = null
        rest = null
        leavePerchWindow()
        containers.closePerch(REASON_ROOM)
        audio.source = null
        this.prop = null
        hmd = null
    }

    // ---------------------------------------------------------------- the perch window

    /** The perch window showed: its branch and Chupi's copy load, then a flight waiting for it goes. Main thread. */
    fun attachPerch(prop: PerchProp) {
        perch = prop
        perchReady = false
        perchLoading?.cancel()
        perchLoading = scope.launch {
            val ok = prop.load()
            if (perch !== prop) return@launch
            if (!ok) {
                perchRefusedUntilMs = now() + CompanionConfig.ROOM_RETRY_MS
                containers.closePerch(REASON_FAILED)
                if (pendingPerch) perchLost("load_failed")
                return@launch
            }
            perchReady = true
            prop.setBranchOpacity(branchOpacity)
            if (!pendingPerch) return@launch
            pendingPerch = false
            perchWait?.cancel()
            val p = this@CompanionSession.prop
            val s = _state.value
            if (p != null && s.at == SpotKind.PERCH && s.flying) fly(p, SpotKind.PERCH)
        }
    }

    /**
     * The perch window went. Closed by the player ([byPlayer], its window bar), Chupi goes with it, or flies off when it
     * was elsewhere, and only Talk to Chupi brings it back (the human's rule, 2026-11-29). Closed by us or with the globe,
     * a Chupi in it carries on in the room from where the window last had it, and one resting there or headed for it goes
     * home.
     */
    fun detachPerch(prop: PerchProp, byPlayer: Boolean) {
        if (perch !== prop) return
        perchLoading?.cancel()
        if (byPlayer && _state.value.wanted) {
            val withWindow = inPerchNow
            if (withWindow) this.prop?.shown = false
            perch = null
            perchReady = false
            branchOpacity = 0f
            closePerchWhenClear = false
            leavePerchWindow()
            GhLog.evt("chupi_dismissed", "with_window" to withWindow, "guiding" to _state.value.guiding)
            summonUntilMs = 0L
            AfterCallback.post { dispatch(CompanionEvent.Dismissed(now(), withWindow)) }
            return
        }
        val rising = afterRise
        afterRise = null
        val wasIn = inPerchNow
        val waiting = pendingPerch
        if (wasIn) exitPerch()
        perch = null
        perchReady = false
        branchShown = false
        branchOpacity = 0f
        branchHideAtMs = null
        closePerchWhenClear = false
        val p = this.prop
        val s = _state.value
        when {
            rising != null && p != null -> fly(p, rising)
            wasIn || waiting || (s.shown && s.at == SpotKind.PERCH) -> perchLost("window_gone")
        }
    }

    /** The room Stage went or Chupi left: no copy shows in the window, nothing waits for it. */
    private fun leavePerchWindow() {
        perch?.chupi?.shown = false
        inPerchNow = false
        perchMotion = null
        afterRise = null
        pendingPerch = false
        perchWait?.cancel()
        branchShown = false
        branchHideAtMs = null
    }

    /** Chupi heads home instead of to (or from) its perch; posted, so it never runs inside another step. */
    private fun perchLost(reason: String) {
        pendingPerch = false
        perchWait?.cancel()
        GhLog.evt("chupi_perch", "result" to "lost", "reason" to reason)
        AfterCallback.post { dispatch(CompanionEvent.PerchLost(now())) }
    }

    /** The perch window is up with its branch and Chupi loaded. */
    private fun perchUsable(): Boolean = perch != null && perchReady

    /** Opens the perch window (when it isn't), and lets the flight there start once it's loaded. */
    private fun waitForPerch() {
        pendingPerch = true
        if (!containers.perchWanted()) containers.openPerch(REASON_CHUPI)
        perchWait?.cancel()
        perchWait = scope.launch {
            delay(CompanionConfig.PERCH_OPEN_TIMEOUT_MS)
            if (!pendingPerch) return@launch
            perchRefusedUntilMs = now() + CompanionConfig.ROOM_RETRY_MS
            // The window never showed: the system dropped the open, so the next try must ask again.
            if (!containers.perchOpen.value) containers.dropPerchOpen()
            perchLost("timeout")
        }
    }

    /** The perch's spots in the window's frame: Chupi's body sitting on the branch, and the hover over it. */
    private fun bodyLocal(p: PerchProp) = p.feet + Vec3.UP * CompanionConfig.PERCH_LIFT_M

    private fun hoverLocal(p: PerchProp) = bodyLocal(p) + Vec3.UP * CompanionConfig.PERCH_APPROACH_UP_M

    /** Landed at the hover: the window's copy takes over there and settles onto the branch while perch_land plays. */
    private fun enterPerch(p: CompanionProp, pr: PerchProp) {
        val hover = hoverLocal(pr)
        pr.chupi.loop(p.loopClip ?: Clip.HOVER)
        perchYaw = pr.yawInRoom(p.root) ?: perchYaw
        pr.chupi.place(hover, yaw - perchYaw, pitch)
        pr.chupi.shown = true
        p.shown = false
        inPerchNow = true
        perchLocal = hover
        perchMotion = PerchMotion(hover, bodyLocal(pr), now(), CompanionConfig.PERCH_LAND_MS)
        showBranch()
        GhLog.evt("chupi_perch", "state" to "in", "feet" to fmt(pr.feet))
    }

    /** Off the branch: the window's copy rises to the hover while take_off plays, then the room's flies on to [spot]. */
    private fun startRise(spot: SpotKind) {
        val pr = perch
        if (pr == null) {
            exitPerch()
            prop?.let { fly(it, spot) }
            return
        }
        afterRise = spot
        restSpot = spot
        rest = null
        perchMotion = PerchMotion(perchLocal, hoverLocal(pr), now(), CompanionConfig.PERCH_RISE_MS)
        humUntilMs = now() + CompanionConfig.PERCH_RISE_MS + CompanionConfig.HUM_TAIL_MS
    }

    /** The room's copy takes over where the window's copy is now (the last place seen, if the window has gone). */
    private fun exitPerch() {
        if (!inPerchNow) return
        val p = prop
        val pr = perch
        inPerchNow = false
        perchMotion = null
        if (p != null) {
            pr?.toRoom(perchLocal, p.root)?.let { position = it }
            p.place(position, yaw, pitch)
            p.loop(pr?.chupi?.loopClip ?: Clip.HOVER)
            p.shown = true
        }
        pr?.chupi?.shown = false
        scheduleHideBranch()
        GhLog.evt("chupi_perch", "state" to "out")
    }

    private fun showBranch() {
        branchShown = true
        branchHideAtMs = null
    }

    private fun scheduleHideBranch() {
        if (branchShown && branchHideAtMs == null) branchHideAtMs = now() + CompanionConfig.PERCH_HIDE_DELAY_MS
    }

    /** The branch's fade, a step a frame; a covered perch's window closes once its branch has gone. */
    private fun stepBranch(now: Long, dt: Double) {
        branchHideAtMs?.let {
            if (now >= it) {
                branchShown = false
                branchHideAtMs = null
            }
        }
        val target = if (branchShown) 1f else 0f
        if (branchOpacity != target) {
            val step = (dt * 1000.0 / CompanionConfig.PERCH_FADE_MS).toFloat()
            branchOpacity = if (target > branchOpacity) minOf(target, branchOpacity + step) else maxOf(target, branchOpacity - step)
            if (perchReady) perch?.setBranchOpacity(branchOpacity)
        }
        if (closePerchWhenClear && !branchShown && branchOpacity == 0f && !inPerchNow) {
            closePerchWhenClear = false
            containers.closePerch(REASON_COVERED)
        }
    }

    /** Spots moved (a window on the right, a level change): a perched Chupi stays unless the globe now hides its perch. */
    private fun spotsMoved() {
        val kept = inPerchNow && perchVisible()
        if (inPerchNow && !kept) closePerchWhenClear = true
        dispatch(CompanionEvent.Moved(now(), perchKept = kept))
    }

    /** The perch window is up and the globe doesn't hide it from where you are. */
    private fun perchVisible(): Boolean {
        val p = prop ?: return false
        val g = geometry(p) ?: return false
        return RoomSpots.place(SpotKind.PERCH, g) != null
    }

    private fun onSwitch(on: Boolean) {
        dispatch(CompanionEvent.Switch(on))
        if (!on) {
            summonUntilMs = 0L
            chat.reset(ChupiChat.REASON_OFF)
        }
        if (on) {
            givenUp = false
            wantRoom()
            maybeShow()
        } else if (!_state.value.shown) {
            releaseRoom(REASON_OFF)
        }
    }

    private fun wantRoom() {
        retryJob?.cancel()
        scope.launch {
            // Not before the globe, the launch window, is up and in front: the room opens over it, from its Activity.
            globeForeground.first { it }
            delay(CompanionConfig.ROOM_OPEN_DELAY_MS)
            if (!_state.value.wanted || givenUp) return@launch
            val open = containers.openRoom(RoomUser.CHUPI)
            if (open || !_state.value.wanted || givenUp) return@launch
            retryJob = scope.launch {
                delay(CompanionConfig.ROOM_RETRY_MS)
                if (_state.value.wanted && !containers.roomOpen.value && !givenUp) wantRoom()
            }
        }
    }

    private fun releaseRoom(reason: String) {
        retryJob?.cancel()
        scope.launch {
            releasing = true
            if (!containers.releaseRoom(RoomUser.CHUPI, reason)) releasing = false
        }
    }

    private fun onRoomOpen(open: Boolean) {
        if (open) return
        if (releasing) {
            releasing = false
            // Wanted again while our close was on its way (the switch, or Talk to Chupi starting the room over).
            if (_state.value.wanted) wantRoom()
            return
        }
        // Closed by the system (its menu, another app): not asked for again until the globe comes back to the front.
        if (_state.value.wanted) {
            givenUp = true
            GhLog.evt("chupi_room", "result" to "closed_by_system")
        }
    }

    /** Its switch is on and the player hasn't sent it off. */
    private fun mayCome(): Boolean = _state.value.wanted && !_state.value.dismissed

    private fun maybeShow() {
        val p = prop ?: return
        if (!mayCome() || _state.value.shown || loading?.isActive == true) return
        loading = scope.launch {
            audio.load()
            // Loaded while the app is paused (the headset asleep), the model comes without its clips and Chupi never
            // moves (a first launch, 2026-11-26): load it with the globe in front, and again if it still has none.
            globeForeground.first { it }
            if (!p.load() || prop !== p || !mayCome()) return@launch
            var tries = 0
            while (!p.hasClips && tries < CompanionConfig.CLIP_RELOAD_TRIES) {
                tries += 1
                globeForeground.first { it }
                delay(CompanionConfig.CLIP_RELOAD_DELAY_MS)
                GhLog.evt("chupi_reload", "reason" to "no_clips", "try" to tries)
                p.dropModel()
                if (!p.load() || prop !== p || !mayCome()) return@launch
            }
            // Its spots are planned round the globe and its column: not before the globe is built and in the room. On
            // the headset Chupi flew in 2 s before globe_ready, to a spot planned from a guess, over the column
            // (the human's feedback, 2026-11-23).
            globe.first { it != null }
            while (prop === p && geometry(p) == null) delay(CompanionConfig.HEAD_POLL_MS)
            // And from your head: wait for the tracker's first real reading (it starts at zeros).
            withTimeoutOrNull(CompanionConfig.HEAD_WAIT_MS) {
                while (trackedHead() == null) delay(CompanionConfig.HEAD_POLL_MS)
            }
            if (prop !== p || !mayCome()) return@launch
            audio.source = p.holder
            dispatch(CompanionEvent.Shown(now()))
            // Talk to Chupi was pressed while it was away: it flies in to its perch, and its box opens there.
            if (summonUntilMs > 0L && now() <= summonUntilMs) {
                summonUntilMs = 0L
                GhLog.evt("chupi_summon", "result" to "call", "when" to "shown")
                dispatch(CompanionEvent.Tapped(now(), perchOffered()))
            }
            summonUntilMs = 0L
        }
    }

    /**
     * The controls column's Talk to Chupi (2026-11-28, board 30's column), or DBG `chupi_summon` ([source]): the call a
     * pinch on Chupi makes. In the room, Chupi flies to its perch and its box opens there; with the box open, it closes
     * (the button is pressed while the box shows). Switched off, Chupi is switched on (Settings' switch) and called
     * once it has flown in; not in the room yet (the Stage opening, the model loading, the room closed by the system),
     * it's called once it's there, within SUMMON_WAIT_MS; so is one the player sent off by closing its volume. Settings opens above the perch, where the box sits, so it
     * closes first. Missing (it should be here and isn't), it's brought back, whatever stranded it ([recover]). While the
     * walk-through runs it does nothing, unless Chupi is gone (missing or sent off). Logs `chupi_summon`.
     */
    fun summon(source: String) {
        val s = _state.value
        val seen = _presence.value
        if (!ChupiButton.of(seen.presence, walkthrough.value, panelOpen = false).usable) {
            return GhLog.evt("chupi_summon", "source" to source, "result" to "refused", "reason" to "walkthrough")
        }
        val settingsClosed = leftBusy && !s.chatting
        if (settingsClosed) containers.closeSettings()
        // Missing, or the director believes it's here while it was gone at the last look and still is: a call would fly
        // a Chupi nobody sees.
        val why = absence(now())
        val recovering = why != null && (seen.missing || (s.shown && !s.leaving && seen.absentSinceMs != null))
        val result =
            when {
                recovering -> "recover"
                s.dismissed -> "return"
                s.shown && !s.leaving -> if (s.chatting) "close" else "call"
                !s.wanted -> "switch_on"
                else -> "pending"
            }
        GhLog.evt(
            "chupi_summon",
            "source" to source,
            "result" to result,
            "settings_closed" to settingsClosed,
            "at" to s.at.name.lowercase(Locale.ROOT),
            "absence" to why?.code,
        )
        if (recovering) return recover(why)
        if (s.shown && !s.leaving) return dispatch(CompanionEvent.Tapped(now(), perchOffered()))
        summonUntilMs = now() + CompanionConfig.SUMMON_WAIT_MS
        if (!s.wanted) return settings.setChupi(true)
        if (s.dismissed) dispatch(CompanionEvent.Recalled)
        setPresence(PresenceTracker.called(now()))
        // Wanted but not here: the room was closed by the system (ask again now), or it's on its way (or leaving, and
        // comes back once it has gone: vanish).
        if (givenUp || !containers.roomOpen.value) {
            givenUp = false
            wantRoom()
        }
        maybeShow()
    }

    /**
     * Opens Chupi's box without toggling it (D56: the trip finder's Ready card after Set up this trip, when the box was
     * closed): the call a pinch makes, only while Chupi is shown and not leaving, the box is closed and the walk-through
     * isn't running. Logs `chupi_box source result`.
     */
    fun openBox(source: String) {
        val s = _state.value
        val result =
            when {
                walkthrough.value -> "walkthrough"
                s.chatting -> "open"
                !s.shown || s.leaving -> "away"
                else -> "call"
            }
        GhLog.evt("chupi_box", "source" to source, "result" to result)
        if (result == "call") dispatch(CompanionEvent.Tapped(now(), perchOffered()))
    }

    // ---------------------------------------------------------------- is Chupi on the scene

    /** Once a tick: is Chupi really here? Logs `chupi_presence` when that changes. */
    private fun watch() {
        val now = now()
        val facts = PresenceFacts(
            wanted = _state.value.wanted,
            expected = globeForeground.value && globe.value != null,
            absence = absence(now),
            dismissed = _state.value.dismissed,
        )
        setPresence(PresenceTracker.next(_presence.value, facts, now))
    }

    private fun setPresence(next: PresenceState) {
        val was = _presence.value
        _presence.value = next
        if (was.presence == next.presence) return
        GhLog.evt(
            "chupi_presence",
            "state" to next.presence.code,
            "was" to was.presence.code,
            "absence" to next.absence?.code,
            "gone_ms" to next.absentSinceMs?.let { now() - it },
            "believed" to if (_state.value.shown) _state.value.at.name.lowercase(Locale.ROOT) else "away",
            "in_perch" to inPerchNow,
            "drawn_m" to (if (inPerchNow) perch?.chupi else prop)?.drawnM(),
        )
    }

    /** Why Chupi isn't on the scene, from what's drawn, or null when it is. */
    private fun absence(now: Long): Absence? {
        val p = prop
        if (p == null || !containers.roomOpen.value) return Absence.NO_ROOM
        if (now - frameSeenMs > CompanionConfig.FRAME_STALE_MS) return Absence.NO_FRAMES
        if (inPerchNow && (perch == null || !perchReady || !containers.perchOpen.value)) return Absence.PERCH_WINDOW
        val copy = shownCopy(p)
        if (!copy.loaded) return Absence.NO_MODEL
        if (!copy.shown) return Absence.HIDDEN
        if (copy.drawsNothing()) return Absence.EMPTY
        val off = lastGeometry?.let { (position - it.globeCenter).length() } ?: 0.0
        return if (off <= CompanionConfig.ASTRAY_M) null else Absence.ASTRAY
    }

    /**
     * Talk to Chupi while Chupi is missing: whatever stranded it starts over. The director forgets it (its box closes),
     * a perch window it sat in closes, and it comes in afresh: from a room opened again when that's what went, else from
     * the one that's open, with its model read again when it drew nothing. Then it's called to its perch.
     */
    private fun recover(why: Absence?) {
        val p = prop
        val sat = inPerchNow
        loading?.cancel()
        loading = null
        retryJob?.cancel()
        dispatch(CompanionEvent.Gone)
        flight = null
        flightPlace = null
        rest = null
        restSpot = SpotKind.AWAY
        landing = false
        p?.shown = false
        leavePerchWindow()
        if (sat) {
            // Its window may be what went: forgotten here, so the flight back waits for a new one.
            perch = null
            perchReady = false
            perchLoading?.cancel()
            containers.closePerch(REASON_RECOVER)
        }
        perchRefusedUntilMs = 0L
        givenUp = false
        audio.loop(SoundSlot.HUM, null)
        audio.loop(SoundSlot.MOOD, null)
        summonUntilMs = now() + CompanionConfig.SUMMON_WAIT_MS
        setPresence(PresenceTracker.called(now()))
        when {
            !containers.roomOpen.value -> wantRoom()
            p == null || why == Absence.NO_FRAMES ->
                scope.launch {
                    // onRoomOpen asks for it again once it has gone.
                    releasing = true
                    containers.closeRoom(REASON_RECOVER)
                }
            else -> {
                if (why == Absence.EMPTY) p.dropModel()
                maybeShow()
            }
        }
    }

    // ---------------------------------------------------------------- the app's events

    private suspend fun watchFares() {
        var prev: FareState? = null
        fares.collect { s ->
            val was = prev
            prev = s
            when (s) {
                is FareState.Loading -> dispatch(CompanionEvent.Thinking(true, now()))
                is FareState.Ready -> if (was !is FareState.Ready) react(if (s.result.priceLevel == PriceLevel.LOW) Reaction.FARES_LOW else Reaction.FARES)
                is FareState.Failed -> if (was !is FareState.Failed) react(Reaction.FARES_FAILED)
                else -> if (was is FareState.Loading) dispatch(CompanionEvent.Thinking(false, now()))
            }
        }
    }

    private fun react(reaction: Reaction) {
        val s = _state.value
        val result = when {
            !s.shown -> "away"
            s.leaving -> "leaving"
            s.chatting -> "perched"
            else -> "ok"
        }
        GhLog.evt("chupi_reaction", "reaction" to reaction.code, "result" to result)
        dispatch(CompanionEvent.React(reaction, now()))
    }

    /**
     * A pinch's press or release reached the room or the perch window ([view]), [hit] Chupi, something else or nothing
     * (null): `chupi_input`, so a headset run shows whether pinches on Chupi arrive at all (the human, 2026-11-23:
     * "pinch and the fingers aren't being properly detected"). [kind] is the SDK's interaction kind (gaze, ray, direct).
     */
    fun onPointer(view: String, down: Boolean, kind: String, hit: Boolean?) {
        val t = now()
        if (down) {
            pressMs = if (hit == true) t else -1L
            pressView = view
        } else if (pressMs >= 0L && pressView == view) {
            // The SDK's tap gesture never fired on Chupi, though press and release both reached it (2026-11-23), so
            // a press on Chupi released soon after, in the same view, is the tap.
            val held = t - pressMs
            pressMs = -1L
            if (held <= CompanionConfig.TAP_MAX_MS) tapped(view, kind, held)
        }
        GhLog.evt(
            "chupi_input",
            "view" to view,
            "event" to if (down) "down" else "up",
            "kind" to kind,
            "hit" to when (hit) {
                true -> "chupi"
                false -> "other"
                null -> "none"
            },
            "at" to _state.value.at.name.lowercase(Locale.ROOT),
            "in_perch" to inPerchNow,
        )
    }

    /** Chupi was pinched: pressed and released within TAP_MAX_MS in the room or the perch window. */
    private fun tapped(view: String, kind: String, heldMs: Long) {
        GhLog.evt("chupi_tap", "source" to "pinch", "view" to view, "kind" to kind, "ms" to heldMs)
        dispatch(CompanionEvent.Tapped(now(), perchOffered()))
    }

    /**
     * The tour's card now showing, as drawn, or null when none does. Chupi keeps clear of it and waits a little
     * further right (the human's feedback, 2026-11-23: it hovered too close to the welcome's text).
     */
    fun onTourCard(footprint: CardFootprint?) {
        if (footprint == card) return
        card = footprint
        GhLog.evt(
            "chupi_card",
            "state" to if (footprint == null) "gone" else "shown",
            "align" to (footprint?.anchor?.align?.name?.lowercase(Locale.ROOT) ?: "-"),
            "w_m" to (footprint?.widthM ?: 0.0),
            "h_m" to (footprint?.heightM ?: 0.0),
        )
        spotsMoved()
    }

    /**
     * Whether Chupi can go to its perch now: the perch window is up and clear of the globe, or it isn't open yet (it
     * opens when Chupi heads there) and wasn't just refused.
     */
    private fun perchOffered(): Boolean {
        // Not while the globe is in the background: a window asked for then never shows (the headset, 2026-11-26).
        if (prop == null || !globeForeground.value || now() < perchRefusedUntilMs) return false
        if (!perchUsable()) return true
        return perchVisible()
    }

    /** The walk-through's box may open on the perch (D51): the perch is offered and Settings, which opens above it, isn't. */
    private fun boxOffered(): Boolean = perchOffered() && !leftBusy

    // ---------------------------------------------------------------- the director

    private fun dispatch(event: CompanionEvent) {
        val before = _state.value
        val step = CompanionDirector.reduce(before, event)
        _state.value = step.state
        if (before.at != step.state.at || before.pose != step.state.pose || before.shown != step.state.shown) {
            GhLog.evt("chupi_state", "at" to step.state.at.name.lowercase(Locale.ROOT), "pose" to step.state.pose.name.lowercase(Locale.ROOT), "shown" to step.state.shown, "event" to event::class.simpleName)
        }
        step.commands.forEach(::run)
        settlePerch()
        hum()
    }

    /**
     * In its window, Chupi sits on the branch while perched or napping, and hovers over it otherwise (it started
     * thinking, say, without flying off): the copy moves between the two, never beating its wings inside the branch.
     */
    private fun settlePerch() {
        val pr = perch ?: return
        if (!inPerchNow || perchMotion != null || afterRise != null) return
        val hovering = _state.value.pose == Pose.HOVER
        val want = if (hovering) hoverLocal(pr) else bodyLocal(pr)
        if ((want - perchLocal).length() < SETTLED_M) return
        val ms = if (hovering) CompanionConfig.PERCH_RISE_MS else CompanionConfig.PERCH_LAND_MS
        perchMotion = PerchMotion(perchLocal, want, now(), ms)
        if (hovering) humUntilMs = now() + ms + CompanionConfig.HUM_TAIL_MS
    }

    private fun run(command: CompanionCommand) {
        // The box opens and closes whether or not the room's Chupi is there (it lives in the perch window).
        if (command is CompanionCommand.Chat) return chat.show(command.open, command.reason, command.guide)
        val p = prop ?: return
        when (command) {
            is CompanionCommand.Appear -> appear(p, command.at)
            is CompanionCommand.FlyTo -> fly(p, command.spot)
            is CompanionCommand.Loop -> if (flight?.dart == true) Unit else shownCopy(p).loop(command.clip)
            is CompanionCommand.Once -> shownCopy(p).once(command.clips, if (flight?.dart == true) Clip.DART else command.then)
            is CompanionCommand.Sound ->
                if (command.delayMs == 0L) audio.play(command.id)
                else scope.launch {
                    delay(command.delayMs)
                    if (_state.value.shown) audio.play(command.id)
                }
            is CompanionCommand.SoundLoop -> audio.loop(SoundSlot.MOOD, command.id)
            is CompanionCommand.Face -> look = command.look
            is CompanionCommand.Chat -> Unit
            CompanionCommand.Vanish -> vanish(p)
        }
    }

    /**
     * The reply's chirp phrases, one after another (C4): each starts when the one before it ends, PHRASE_GAP_MS
     * later, while Chupi is shown.
     */
    private fun queueChirps(soundIds: List<String>) {
        val t = now()
        var at = maxOf(t, chirpsEndMs)
        for (id in soundIds) {
            run(CompanionCommand.Sound(id, at - t))
            at += (audio.longestMs(id) ?: 0L) + ChupiChatConfig.PHRASE_GAP_MS
        }
        chirpsEndMs = at
    }

    /** The Chupi that shows: the copy on the branch while it rests in its window, else the room's. */
    private fun shownCopy(p: CompanionProp): CompanionProp = if (inPerchNow) perch?.chupi ?: p else p

    private fun appear(p: CompanionProp, spot: SpotKind) {
        val g = geometry(p) ?: return
        val place = RoomSpots.place(spot, g) ?: return
        position = place.position
        rest = place
        restSpot = spot
        yaw = RoomSpots.yawToward(position, g.head) ?: 0.0
        p.place(position, yaw)
        p.shown = true
        lastFrameMs = now()
        GhLog.evt("chupi_shown", "x" to position.x, "y" to position.y, "z" to position.z)
        hum()
    }

    private fun fly(p: CompanionProp, spot: SpotKind) {
        pendingPerch = false
        perchWait?.cancel()
        if (inPerchNow) return startRise(spot)
        if (spot == SpotKind.PERCH && !perchUsable()) return waitForPerch()
        val g = geometry(p) ?: return
        if (spot == SpotKind.PERCH && RoomSpots.place(SpotKind.PERCH, g) == null) {
            // The globe grew over the perch window: it opens beside the globe again next time.
            containers.closePerch(REASON_COVERED)
            return perchLost("covered")
        }
        val place = RoomSpots.place(spot, g) ?: RoomSpots.place(SpotKind.HOME, g) ?: return
        if (spot == SpotKind.PERCH) showBranch() else scheduleHideBranch()
        val f = Flight(position, place.position, g, now())
        flight = f
        flightPlace = place
        restSpot = spot
        rest = null
        if (f.dart) p.loop(Clip.DART)
        GhLog.evt("chupi_fly", "to" to spot.name.lowercase(Locale.ROOT), "m" to f.lengthM, "ms" to f.durationMs, "dart" to f.dart, "clear_deg" to RoomSpots.clearanceDeg(place.position, g))
        hum()
        if (f.durationMs == 0L) land()
    }

    private fun land() {
        flight = null
        rest = flightPlace
        humUntilMs = now() + CompanionConfig.HUM_TAIL_MS
        val p = prop
        val pr = perch
        if (restSpot == SpotKind.PERCH && p != null && pr != null && perchReady) enterPerch(p, pr)
        dispatch(CompanionEvent.Arrived(now()))
    }

    private fun vanish(p: CompanionProp) {
        p.shown = false
        flight = null
        rest = null
        leavePerchWindow()
        containers.closePerch(REASON_OFF)
        audio.loop(SoundSlot.HUM, null)
        audio.loop(SoundSlot.MOOD, null)
        GhLog.evt("chupi_vanished")
        // Switched on again while it flew off (Talk to Chupi, or the switch): it comes back in.
        if (!_state.value.wanted) releaseRoom(REASON_OFF) else maybeShow()
    }

    /**
     * The wings' hum: while Chupi flies (brighter darting) and a moment after it lands, then quiet while it hovers
     * still or sits (the human found a constant hum unnerving up close, 2026-11-22). The tick ends the tail.
     */
    private fun hum() {
        val s = _state.value
        val id = when {
            prop?.shown != true && !inPerchNow -> null
            flight?.dart == true -> CompanionDirector.SOUND_WING_DART
            flight != null -> CompanionDirector.SOUND_WING_HOVER
            s.pose != Pose.HOVER -> null
            now() < humUntilMs -> CompanionDirector.SOUND_WING_HOVER
            else -> null
        }
        audio.loop(SoundSlot.HUM, id)
    }

    // ---------------------------------------------------------------- frames and the clock

    /** Every frame while the room shows (its SpatialView's PostSystemUpdate). */
    fun onFrame() {
        val p = prop ?: return
        val now = now()
        frameSeenMs = now
        val dt = (now - lastFrameMs).coerceIn(0L, MAX_FRAME_MS) / 1000.0
        lastFrameMs = now
        stepBranch(now, dt)
        if (inPerchNow) return framePerch(p, now, dt)
        if (!p.shown) return
        val f = flight
        var heading: Double? = null
        if (f != null) {
            val point = f.at(now)
            position = point.position
            if (f.dart) heading = point.headingYaw
            // Landing plays clips and sounds: after this ECS callback returns (AfterCallback), never inside it.
            if (point.done && !landing) {
                landing = true
                AfterCallback.post {
                    landing = false
                    if (flight === f) land()
                }
            }
        }
        val bob = if (_state.value.pose == Pose.HOVER && flight?.dart != true) HoverMotion.offset(now) else Vec3.ZERO
        val shown = position + bob
        val looking = lookTarget()
        val target = heading ?: looking?.let { RoomSpots.yawToward(shown, it) }
        if (target != null) yaw = Turn.toward(yaw, target, dt)
        // Up and down too: toward your eyes (or the globe's front), less on a perch; the dart clip leans by itself.
        val share = if (_state.value.pose == Pose.HOVER) CompanionConfig.FACE_PITCH_SHARE else CompanionConfig.PERCH_PITCH_SHARE
        val pitchTarget = if (heading != null || looking == null) 0.0 else Facing.noseDown(shown, looking, share)
        pitch = Turn.approach(pitch, pitchTarget, dt)
        p.place(shown, yaw, pitch)
    }

    /**
     * A frame on the branch: the window's copy lands, sits or rises there in the window's frame (so a moved window
     * carries it), faces you from where the window has it in the room, and the room's hidden copy follows it.
     */
    private fun framePerch(p: CompanionProp, now: Long, dt: Double) {
        val pr = perch ?: return
        val m = perchMotion
        val local = if (m == null) perchLocal else {
            val u = ((now - m.startMs).toDouble() / m.ms).coerceIn(0.0, 1.0)
            if (u >= 1.0 && !m.done) {
                m.done = true
                if (afterRise == null) AfterCallback.post { logLanded(pr) }
                // Risen: the room's Chupi flies on, after this ECS callback returns.
                AfterCallback.post {
                    val spot = afterRise
                    if (perchMotion === m) perchMotion = null
                    if (spot != null && inPerchNow) {
                        afterRise = null
                        exitPerch()
                        prop?.let { fly(it, spot) }
                    }
                }
            }
            m.from + (m.to - m.from) * Flight.ease(u)
        }
        perchLocal = local
        pr.toRoom(local, p.root)?.let { position = it }
        pr.yawInRoom(p.root)?.let { perchYaw = it }
        val looking = lookTarget()
        val target = looking?.let { RoomSpots.yawToward(position, it) }
        if (target != null) yaw = Turn.toward(yaw, target, dt)
        val share = if (_state.value.pose == Pose.HOVER) CompanionConfig.FACE_PITCH_SHARE else CompanionConfig.PERCH_PITCH_SHARE
        pitch = Turn.approach(pitch, looking?.let { Facing.noseDown(position, it, share) } ?: 0.0, dt)
        pr.chupi.place(local, yaw - perchYaw, pitch)
        // Hidden, the room's copy keeps the spot: Chupi's voice comes from it, and it flies from there.
        p.place(position, yaw, pitch)
    }

    /** Settled on the branch: where its copy draws in the window, against the window's box (`chupi_perch state=landed`). */
    private fun logLanded(pr: PerchProp) {
        if (perch !== pr || !inPerchNow) return
        val b = pr.chupiBounds()
        val half = Vec3(CompanionConfig.PERCH_VOLUME_W_M / 2.0, CompanionConfig.PERCH_VOLUME_H_M / 2.0, CompanionConfig.PERCH_VOLUME_D_M / 2.0)
        val inside = b != null && listOf(b.first.x, b.first.y, b.first.z).zip(listOf(-half.x, -half.y, -half.z)).all { (v, lo) -> v >= lo } &&
            listOf(b.second.x, b.second.y, b.second.z).zip(listOf(half.x, half.y, half.z)).all { (v, hi) -> v <= hi }
        GhLog.evt(
            "chupi_perch",
            "state" to "landed",
            "body" to fmt(perchLocal),
            "min" to (b?.first?.let(::fmt) ?: "-"),
            "max" to (b?.second?.let(::fmt) ?: "-"),
            "inside" to inside,
        )
    }

    /** What Chupi looks at: your head as it is now (it follows a lean), or the globe's front (where a chosen airport lands). */
    private fun lookTarget(): Vec3? {
        val g = lastGeometry ?: return null
        return when (look) {
            Look.USER -> trackedHead() ?: g.head
            Look.GLOBE -> RoomSpots.globeFront(g)
        }
    }

    private fun tick() {
        val p = prop ?: return
        val s = _state.value
        if (!s.shown) return
        val g = geometry(p) ?: return
        // A resting spot that moved (the user, the globe) sends Chupi there: measured from where Chupi is, so a spot it
        // already reached never sends it again (the headset logged 0 m flights every few seconds, C3).
        // Only a real move counts: the spot moved DRIFT_M, or Chupi where it is now comes closer to the globe or the
        // column than half the clear sky. Small shifts (a lean, the globe's volume resizing) leave it be.
        if (flight == null && rest != null && restSpot != SpotKind.AWAY && !inPerchNow) {
            val now = RoomSpots.place(restSpot, g)
            val drift = now?.let { (it.position - position).length() } ?: 0.0
            val clear = RoomSpots.clearanceDeg(position, g)
            if (now != null && (drift > CompanionConfig.DRIFT_M || clear < CompanionConfig.CLEAR_DEG / 2)) {
                GhLog.evt("chupi_drift", "spot" to restSpot.name.lowercase(Locale.ROOT), "m" to drift, "clear_deg" to clear)
                spotsMoved()
            }
        }
        val hover = RoomSpots.place(SpotKind.PERCH, g)
        val f = flight
        val toPerch = f != null && restSpot == SpotKind.PERCH
        when {
            // The perch window moved while Chupi flew there: it flies on to where it is now.
            toPerch && hover != null && (hover.position - f!!.to).length() > CompanionConfig.DRIFT_M -> {
                val next = Flight(position, hover.position, g, now())
                flight = next
                flightPlace = hover
                GhLog.evt("chupi_fly", "to" to "perch", "m" to next.lengthM, "ms" to next.durationMs, "dart" to next.dart, "reason" to "perch_moved")
            }
            // The globe grew over the perch window while Chupi flew there.
            toPerch && perchUsable() && hover == null -> {
                flight = null
                containers.closePerch(REASON_COVERED)
                perchLost("covered")
            }
            // Resting there when the globe grew over it: off it, home; the window closes once Chupi has left.
            inPerchNow && perchMotion == null && hover == null && perchUsable() -> spotsMoved()
            // Empty and hidden by the globe: it closes, and opens beside the globe next time.
            !inPerchNow && f == null && perchUsable() && hover == null && !branchShown -> containers.closePerch(REASON_COVERED)
        }
        dispatch(CompanionEvent.Tick(now(), perchOffered = perchOffered(), boxOffered = boxOffered()))
    }

    // ---------------------------------------------------------------- the room's geometry

    private var lastGeometry: RoomGeometry? = null

    /** The room's meters per volume meter, as measured (1 unless the system scales the volume). */
    private var roomScale = 1.0

    /** The head the spots are planned from: it moves only when the user does, so small head turns don't move Chupi. */
    private var anchorHead: Vec3? = null

    /**
     * The room now, in the Stage's frame: the head; the globe as Chupi plans round it (the deepest level's sphere, the
     * controls column at every level) and as it is now; and the hover over the perch window's branch.
     */
    private fun geometry(p: CompanionProp): RoomGeometry? {
        val head = head(p)
        val handle = globe.value
        val level = globeSession.view.value.level
        val localRadius = zoom.radiusM(level)
        // No globe, no plan: spots planned from a guessed globe sent Chupi over the column (2026-11-23).
        val center = handle?.let { h -> runCatching { h.root.convertPositionTo(Vector3(0f, 0f, 0f), p.root) }.getOrNull()?.toVec3() }
            ?: return null
        // The sphere's radius in the room, measured: a point on its surface converted like its center, so any scale
        // between the volume and the Stage counts.
        val surface = handle?.let { h -> runCatching { h.root.convertPositionTo(Vector3(localRadius.toFloat(), 0f, 0f), p.root) }.getOrNull()?.toVec3() }
        val radius = surface?.let { (it - center).length() }?.takeIf { it > 0.0 } ?: localRadius
        roomScale = radius / localRadius
        val hover = perch?.takeIf { perchReady }?.let { it.toRoom(hoverLocal(it), p.root) }
        fun panelIn(corners: List<Vec3>): Panel? {
            val h = handle ?: return null
            return Panel(corners.map { v -> runCatching { h.root.convertPositionTo(Vector3(v.x.toFloat(), v.y.toFloat(), v.z.toFloat()), p.root) }.getOrNull()?.toVec3() ?: return null })
        }
        val columns = plan.columns().mapNotNull { panelIn(it) }
        val now = listOfNotNull(panelIn(plan.column(level)))
        val shownCard = card?.let { panelIn(plan.card(it)) }
        return RoomGeometry(
            head = head,
            globeCenter = center,
            globeRadiusM = plan.radiusM() * roomScale,
            perch = hover,
            rightBusy = rightBusy,
            leftBusy = leftBusy,
            panels = columns,
            nowRadiusM = radius,
            nowPanels = now,
            card = shownCard,
        ).also { lastGeometry = it }
    }

    /** The tracker's head in the Stage's frame, or null before its first real reading (it starts at all zeros, the floor). */
    private fun trackedHead(): Vec3? {
        val raw = runCatching { hmd?.latestData?.hmdPose?.position }.getOrNull() ?: return null
        if (raw.y < CompanionConfig.MIN_HEAD_Y_M) return null
        // The tracker reports the world's frame; the room's entities live in the root's (knowledge base, HMD tracking:
        // `rootEntity.convertPositionFrom(pose.position, null)`). On the headset they were 0.25 m apart in z.
        val root = prop?.root ?: return null
        return runCatching { root.convertPositionFrom(raw, null) }.getOrNull()?.toVec3()?.takeIf { it.y >= CompanionConfig.MIN_HEAD_Y_M }
    }

    /** The head the spots are planned from (see [anchorHead]). */
    private fun head(p: CompanionProp): Vec3 {
        val v = trackedHead() ?: return anchorHead ?: Vec3(0.0, CompanionConfig.DEFAULT_HEAD_Y_M, 0.0)
        if (!headLogged) {
            headLogged = true
            val raw = runCatching { hmd?.latestData?.hmdPose?.position }.getOrNull()?.toVec3()
            GhLog.evt("chupi_head", "raw" to (raw?.let(::fmt) ?: "-"), "stage" to fmt(v))
        }
        val anchor = anchorHead
        if (anchor == null || (v - anchor).length() > CompanionConfig.HEAD_MOVE_M) anchorHead = v
        return anchorHead ?: v
    }

    // ---------------------------------------------------------------- debug commands

    private fun onDebugCommand(command: DebugCommand) {
        val arg = command.arg?.trim().orEmpty()
        when (command.cmd) {
            CMD_TAP -> {
                GhLog.evt("chupi_tap", "source" to "debug")
                dispatch(CompanionEvent.Tapped(now(), perchOffered()))
            }
            CMD_REACT -> Reaction.of(arg)?.let(::react) ?: GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to "unknown", "arg" to arg)
            CMD_FLY -> {
                val spot = SpotKind.entries.firstOrNull { it.name.equals(arg, ignoreCase = true) }
                val p = prop
                if (spot == null || p == null || !_state.value.shown) return GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to "refused", "arg" to arg)
                _state.value = _state.value.copy(at = spot, flying = true, arrival = null, returnAtMs = null)
                fly(p, spot)
            }
            CMD_CLIP -> {
                val parts = arg.split(Regex("\\s+"))
                val clip = Clip.of(parts.firstOrNull().orEmpty())
                val p = prop
                if (clip == null || p == null) return GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to "refused", "arg" to arg)
                if (parts.getOrNull(1) == "once" || !clip.loop) p.once(listOf(clip), p.loopClip ?: Clip.HOVER) else p.loop(clip)
            }
            CMD_SOUND -> audio.play(arg)
            CMD_CHAT ->
                when (arg) {
                    // With Chupi in the room, the real path (a pinch); without it (the emulator), the box by itself.
                    "open" -> if (_state.value.shown && !_state.value.leaving) dispatch(CompanionEvent.Tapped(now(), perchOffered())) else chat.show(true, REASON_DEBUG)
                    "close" -> chat.close(REASON_DEBUG)
                    else -> GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to "bad_arg", "arg" to arg)
                }
            CMD_ASK -> GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to if (chat.send(arg.removeSurrounding("\""))) "sent" else "refused")
            CMD_CHAT_RESET -> chat.reset(ChupiChat.REASON_DEBUG)
            CMD_FIELD_FOCUS -> chat.requestFocus()
            CMD_SUMMON -> summon(SOURCE_DEBUG)
            CMD_LOSE -> {
                // Strands Chupi as a bug would, to try Talk to Chupi: hidden with nothing to bring it back, or the room
                // closed as the system closes it. `close` closes its volume as the player does.
                when (arg) {
                    "hide" -> {
                        prop?.shown = false
                        perch?.chupi?.shown = false
                    }
                    "room" -> scope.launch { containers.closeRoom(REASON_DEBUG) }
                    "close" -> containers.debugClosePerch()
                    else -> return GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to "bad_arg", "arg" to arg)
                }
                GhLog.evt("debug_chupi", "cmd" to command.cmd, "arg" to arg)
            }
            CMD_HALO -> {
                val opacity = arg.toFloatOrNull()?.coerceIn(0f, 1f) ?: return GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to "bad_arg")
                prop?.setHaloOpacity(opacity)
                perch?.chupi?.setHaloOpacity(opacity)
                GhLog.evt("debug_chupi", "cmd" to command.cmd, "opacity" to opacity)
            }
            CMD_IDLE -> {
                val back = if (arg == "nap") CompanionConfig.IDLE_NAP_MS else CompanionConfig.IDLE_PERCH_MS
                _state.value = _state.value.copy(idleSinceMs = now() - back)
                GhLog.evt("debug_chupi", "cmd" to command.cmd, "arg" to arg.ifEmpty { "perch" })
                tick()
            }
            CMD_PERCH ->
                when (arg) {
                    // The window by itself: opened empty (its branch hidden) or closed.
                    "open" -> containers.openPerch(REASON_DEBUG)
                    "close" -> containers.closePerch(REASON_DEBUG)
                    else -> {
                        // Chupi goes to its perch now, as a call would, without the greeting.
                        val p = prop
                        if (p == null || !_state.value.shown || inPerchNow) {
                            return GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to if (inPerchNow) "there" else "away")
                        }
                        GhLog.evt("debug_chupi", "cmd" to command.cmd, "offered" to perchOffered())
                        _state.value = _state.value.copy(at = SpotKind.PERCH, flying = true, pose = Pose.HOVER, arrival = Arrival(), returnAtMs = null)
                        fly(p, SpotKind.PERCH)
                    }
                }
            CMD_GEOMETRY -> {
                val p = prop ?: return GhLog.evt("debug_chupi", "cmd" to command.cmd, "result" to "away")
                headLogged = false
                val g = geometry(p) ?: return
                GhLog.evt(
                    "chupi_geometry",
                    "head" to fmt(g.head),
                    "globe" to fmt(g.globeCenter),
                    "radius" to g.globeRadiusM,
                    "radius_now" to g.nowRadiusM,
                    "left_busy" to g.leftBusy,
                    "room_scale" to roomScale,
                    "globe_deg" to RoomSpots.globeDeg(g),
                    "perch" to (g.perch?.let(::fmt) ?: "-"),
                    "in_perch" to inPerchNow,
                    "perch_yaw_deg" to Math.toDegrees(perchYaw),
                    "right_busy" to g.rightBusy,
                    "card" to (g.card != null),
                    "at" to fmt(position),
                    "clear_deg" to RoomSpots.clearanceDeg(position, g),
                )
            }
        }
    }

    private fun now(): Long = SystemClock.uptimeMillis()

    private fun fmt(v: Vec3) = String.format(Locale.US, "%.3f,%.3f,%.3f", v.x, v.y, v.z)

    private fun Vector3.toVec3() = Vec3(x.toDouble(), y.toDouble(), z.toDouble())

    /** Landing on the branch or rising off it: from one point to another in the window's frame, eased. */
    private class PerchMotion(val from: Vec3, val to: Vec3, val startMs: Long, val ms: Long) {
        var done = false
    }

    companion object {
        const val REASON_OFF = "chupi_off"
        const val REASON_CHUPI = "chupi"
        const val REASON_ROOM = "room"
        const val REASON_COVERED = "covered"
        const val REASON_FAILED = "failed"
        const val REASON_DEBUG = "debug"
        const val REASON_RECOVER = "recover"

        /** Where Talk to Chupi came from (`chupi_summon source`). */
        const val SOURCE_BUTTON = "button"
        const val SOURCE_DEBUG = "debug"

        /** Closer than this to its spot in the window, Chupi is there. */
        const val SETTLED_M = 0.002

        /** A frame gap longer than this (a hitch, the app paused) turns Chupi no further than this. */
        const val MAX_FRAME_MS = 100L

        const val CMD_TAP = "chupi_tap"
        const val CMD_REACT = "chupi_react"
        const val CMD_FLY = "chupi_fly"
        const val CMD_CLIP = "chupi_clip"
        const val CMD_SOUND = "chupi_sound"
        const val CMD_HALO = "chupi_halo"
        const val CMD_IDLE = "chupi_idle"
        const val CMD_GEOMETRY = "chupi_geometry"
        const val CMD_PERCH = "chupi_perch"
        const val CMD_CHAT = "chupi_chat"
        const val CMD_ASK = "chupi_ask"
        const val CMD_CHAT_RESET = "chupi_chat_reset"
        const val CMD_FIELD_FOCUS = "chupi_field_focus"
        const val CMD_SUMMON = "chupi_summon"
        const val CMD_LOSE = "chupi_lose"
        val COMMANDS =
            setOf(
                CMD_TAP, CMD_REACT, CMD_FLY, CMD_CLIP, CMD_SOUND, CMD_HALO, CMD_IDLE, CMD_GEOMETRY, CMD_PERCH,
                CMD_CHAT, CMD_ASK, CMD_CHAT_RESET, CMD_FIELD_FOCUS, CMD_SUMMON, CMD_LOSE,
            )
    }
}
