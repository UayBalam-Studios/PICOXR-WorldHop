package com.uaybalam.globehop.debug.probes

import android.app.Application
import android.graphics.Color
import android.os.SystemClock
import android.view.Gravity
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.pico.spatial.core.ecs.AttachmentPanelComponent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ObjectAudioComponent
import com.pico.spatial.core.ecs.audio.AudioPlayerController
import com.pico.spatial.core.ecs.animation.AnimationPlayConfig
import com.pico.spatial.core.ecs.animation.AnimationPlaybackController
import com.pico.spatial.core.ecs.animation.AnimationTransitionMode
import com.pico.spatial.core.ecs.event.AnimationEvents
import com.pico.spatial.core.ecs.resource.AnimationResource
import com.pico.spatial.core.ecs.resource.AudioResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.core.math.Quat
import com.pico.spatial.tracking.hmd.HMDTrackingProvider
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.gesture.TargetEntity
import com.pico.spatial.ui.foundation.gesture.detectSpatialTapGesture
import com.pico.spatial.ui.platform.containers.OpenStageResult
import com.pico.spatial.ui.platform.containers.StageStyle
import com.pico.spatial.ui.platform.containers.closeStage
import com.pico.spatial.ui.platform.containers.openStage
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.ecs.transform
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.AppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * D50 C0: the Chupi probes, in a debug-only room Stage (`chupi_probe`, Mixed). Each `probe_chupi <step> [args]`
 * answers one question of the plan and logs `probe_chupi_<step> …`; nothing here ships in release builds.
 *
 * Steps: `open`, `close`, `load [chupi]`, `clips`, `play <clip> [fade_s] [once]`, `stop`, `at "x y z"` (Stage floor
 * frame: +y up, −z ahead), `joint <deg>`, `convert`, `front`, `bubble`, `chirp`, `head`, and C2's `sound <id> [n]|all|stop`
 * (the chirp bank). `load chupi` loads C2's models/chupi.glb instead of the C0 probe model. C0's speech probe went with the voice
 * input (the human's decision, 2026-11-21: no voice in this version; its answers are in docs/evidence/companion/).
 */
class ChupiProbe(private val app: Application, private val container: AppContainer, private val scope: CoroutineScope) {
    /** Added to the Stage's SpatialView. Stage floor frame: the origin on the floor under the user, −z ahead. */
    val root = Entity()
    private val holder = Entity().also { root.addChild(it) }
    private var model: Entity? = null
    private var skeleton: Entity? = null
    private var clips: List<AnimationResource> = emptyList()
    private var playing: AnimationPlaybackController? = null
    private var chirp: AudioResource? = null
    private var bubble: Entity? = null
    private var stageOpen = false
    var hmd: HMDTrackingProvider? = null

    /** The Stage composition's context; AttachmentPanelComponent refuses the Application (needs an Activity). */
    var viewContext: android.content.Context? = null

    init {
        holder.transform.setPosition(HOME)
    }

    fun command(arg: String?, globe: GlobeHandle?) {
        val parts = arg?.trim()?.split(Regex("\\s+"), limit = 2).orEmpty()
        val step = parts.firstOrNull().orEmpty()
        val rest = parts.getOrNull(1).orEmpty()
        when (step) {
            "open" -> scope.launch { open() }
            "close" -> scope.launch { closeStage() }
            "load" -> scope.launch { load(if (rest == "chupi") CHUPI_URI else MODEL_URI) }
            "sound" -> sound(rest)
            "clips" -> listClips()
            "play" -> play(rest)
            "stop" -> stop()
            "at" -> vector(rest)?.let { moveTo(it, "debug") } ?: ignored(step)
            "joint" -> if (rest == "off") joint(null) else joint(rest.toFloatOrNull() ?: return ignored(step))
            "convert" -> convert(globe)
            "front" -> front(globe)
            "bubble" -> bubble()
            "type" -> typeProbe()
            "chirp" -> playChirp()
            "head" -> head()
            else -> ignored(step)
        }
    }

    fun isBird(entity: Entity) = entity == holder || entity.getParent() == holder

    fun onTap() = GhLog.evt("probe_chupi_tap", "target" to "bird")

    fun onShown() {
        stageOpen = true
        GhLog.evt("probe_chupi_stage", "state" to "shown")
    }

    fun onGone() {
        stageOpen = false
        GhLog.evt("probe_chupi_stage", "state" to "gone")
    }

    private suspend fun open() {
        if (container.containers.roomOpen.value) {
            GhLog.evt("probe_chupi_open", "result" to "room_open")
            return
        }
        when (val result = container.containers.context().openStage(STAGE_ID, StageStyle.Mixed)) {
            OpenStageResult.Allowed -> GhLog.evt("probe_chupi_open", "result" to "allowed")
            OpenStageResult.NotAllowed -> GhLog.evt("probe_chupi_open", "result" to "not_allowed")
            is OpenStageResult.Error -> GhLog.evt("probe_chupi_open", "result" to "error", "code" to result.code, "reason" to result.reason)
        }
    }

    /** Probe 1: load the GLB as LandmarkLoader does, IO first, and fit it to SIZE_M across. C2: `load chupi` loads the built model. */
    private suspend fun load(uri: String) {
        model?.destroy()
        val start = SystemClock.elapsedRealtime()
        val offMain = withContext(Dispatchers.IO + NonCancellable) { runCatching { Entity.load(uri) } }
        val loaded = offMain.getOrNull() ?: withContext(NonCancellable) { runCatching { Entity.loadSuspend(uri) }.getOrNull() }
        if (loaded == null) {
            GhLog.evt("probe_chupi_load", "result" to "failed", "reason" to offMain.exceptionOrNull()?.javaClass?.simpleName)
            return
        }
        val ms = SystemClock.elapsedRealtime() - start
        loaded.transform.setScaleVector(Vector3(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE))
        holder.addChild(loaded)
        model = loaded
        val box = loaded.getVisualBounds(holder, true, true)
        holder.components.set(CollisionComponent(listOf(ShapeResource.createSphere(COLLIDER_M)), PhysicsMaterialResource()))
        holder.components.set(InteractableComponent())
        skeleton = loaded.findSkeletonRootEntity().firstOrNull()
        clips = (skeleton?.getAnimationResources() ?: loaded.getAnimationResources()).toList()
        GhLog.evt(
            "probe_chupi_load",
            "result" to "ok",
            "model" to uri.substringAfterLast('/'),
            "ms" to ms,
            "thread" to if (offMain.isSuccess) "io" else "main",
            "size_m" to "${fmt(box.size.x)}x${fmt(box.size.y)}x${fmt(box.size.z)}",
            "skeletons" to loaded.findSkeletonRootEntity().size,
            "clips" to clips.joinToString(",") { it.getName() }.ifEmpty { "-" },
        )
    }

    private fun listClips() =
        GhLog.evt("probe_chupi_clips", "count" to clips.size, "names" to clips.joinToString(",") { it.getName() }.ifEmpty { "-" })

    /** Probe 2: `play <clip> [fade_s] [once]`, a cross-fade from whatever plays. */
    private fun play(args: String) {
        val a = args.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val target = skeleton ?: model
        val clip = clips.firstOrNull { it.getName() == a.getOrNull(0) }
        if (target == null || clip == null) {
            GhLog.evt("probe_chupi_play", "result" to "no_clip", "clip" to a.getOrNull(0))
            return
        }
        val fade = a.getOrNull(1)?.toFloatOrNull() ?: 0f
        val once = a.getOrNull(2) == "once"
        val resource = if (once) clip.repeat(0) else clip
        val controller =
            runCatching { target.playAnimation(resource, AnimationPlayConfig(fade, AnimationTransitionMode.CROSSFADE)) }
                .onFailure { GhLog.evt("probe_chupi_play", "result" to "error", "reason" to it.javaClass.simpleName) }
                .getOrNull() ?: return
        playing = controller
        GhLog.evt(
            "probe_chupi_play",
            "result" to "ok",
            "clip" to clip.getName(),
            "fade_s" to fade,
            "once" to once,
            "duration_s" to controller.getDuration(),
            "playing" to controller.isPlaying(),
        )
    }

    private fun stop() {
        (skeleton ?: model)?.stopAllAnimations()
        GhLog.evt("probe_chupi_stop", "was_playing" to (playing?.isPlaying() ?: false))
        playing = null
    }

    private fun moveTo(p: Vector3, reason: String) {
        holder.transform.setPosition(p)
        GhLog.evt("probe_chupi_at", "x" to fmt(p.x), "y" to fmt(p.y), "z" to fmt(p.z), "reason" to reason)
    }

    /**
     * Probe 3: turn a joint's entity (bone_2, the neck) once, and keep turning it after the animation system each frame
     * (`PostSystemUpdate`). Does the skin follow, and does the hold win over a playing clip? `joint off` releases it.
     */
    private fun joint(deg: Float?): Unit? {
        val bone = model?.findEntity(JOINT)
        if (bone == null) {
            GhLog.evt("probe_chupi_joint", "result" to "not_found", "name" to JOINT, "children" to (model?.getChildrenCount() ?: 0))
            return Unit
        }
        if (deg == null) {
            jointHold = null
            GhLog.evt("probe_chupi_joint", "result" to "released", "name" to JOINT)
            return Unit
        }
        val q = Quat(Vector3(1f, 0f, 0f), Math.toRadians(deg.toDouble()).toFloat())
        bone.transform.setQuaternion(q)
        jointHold = bone to q
        holdFrames = 0
        GhLog.evt(
            "probe_chupi_joint",
            "result" to "set",
            "name" to bone.getName(),
            "deg" to deg,
            "playing" to (playing?.isPlaying() ?: false),
        )
        return Unit
    }

    private var jointHold: Pair<Entity, Quat>? = null
    private var holdFrames = 0
    private var loops = 0

    /** After the animation system, every frame. */
    fun onPostUpdate() {
        val (bone, q) = jointHold ?: return
        bone.transform.setQuaternion(q)
        if (++holdFrames == HOLD_LOG_FRAMES) GhLog.evt("probe_chupi_joint", "result" to "held", "frames" to holdFrames)
    }

    fun onCompleted(controller: AnimationPlaybackController) =
        GhLog.evt("probe_chupi_event", "event" to "completed", "ours" to (controller == playing))

    fun onLooped(controller: AnimationPlaybackController) {
        if (++loops <= LOOP_LOGS) GhLog.evt("probe_chupi_event", "event" to "looped", "ours" to (controller == playing), "n" to loops)
    }

    /** Probe 5: where is the globe volume's center in the Stage's frame? */
    private fun convert(globe: GlobeHandle?): Vector3? {
        if (globe == null) {
            GhLog.evt("probe_chupi_convert", "result" to "no_globe")
            return null
        }
        val p = runCatching { globe.root.convertPositionTo(Vector3(0f, 0f, 0f), root) }.getOrNull()
        if (p == null) {
            GhLog.evt("probe_chupi_convert", "result" to "error")
            return null
        }
        GhLog.evt("probe_chupi_convert", "result" to "ok", "x" to fmt(p.x), "y" to fmt(p.y), "z" to fmt(p.z), "stage_open" to stageOpen)
        return p
    }

    /** Probe 4: put Chupi between you and the globe, 40% of the way from the globe's center to you. */
    private fun front(globe: GlobeHandle?) {
        val g = convert(globe) ?: return
        moveTo(Vector3(g.x * FRONT_T, g.y, g.z * FRONT_T), "front")
    }

    /** Probe 6: a 2D panel that follows Chupi, with a button. */
    private fun bubble() {
        bubble?.destroy()
        val ctx = viewContext ?: (container.containers.context() as? android.app.Activity)
        if (ctx == null) {
            GhLog.evt("probe_chupi_bubble", "event" to "no_activity_context")
            return
        }
        runCatching { showBubble(ctx) }
            .onFailure { GhLog.evt("probe_chupi_bubble", "event" to "error", "reason" to it.javaClass.simpleName, "context" to ctx.javaClass.simpleName) }
    }

    /**
     * C3's keyboard probe (C1's open item): a text field on a panel in the room. Does a pinch on it focus it and bring up
     * the system keyboard, and do keys reach it? If not, C4's "Ask Chupi…" lives in the dock's panels.
     */
    private fun typeProbe() {
        bubble?.destroy()
        val ctx = viewContext ?: (container.containers.context() as? android.app.Activity)
        if (ctx == null) {
            GhLog.evt("probe_chupi_type", "event" to "no_activity_context")
            return
        }
        runCatching {
            val imm = ctx.getSystemService(InputMethodManager::class.java)
            val field =
                EditText(ctx).apply {
                    hint = TYPE_HINT
                    isSingleLine = true
                    setTextColor(Color.WHITE)
                    setHintTextColor(Color.LTGRAY)
                    textSize = BUBBLE_TEXT_SP
                    setOnFocusChangeListener { v, has ->
                        GhLog.evt("probe_chupi_type", "event" to "focus", "focused" to has, "ime_active" to (imm?.isActive(v) == true))
                        if (has) imm?.showSoftInput(v, 0)?.let { GhLog.evt("probe_chupi_type", "event" to "show_soft_input", "result" to it) }
                    }
                    addTextChangedListener(
                        object : TextWatcher {
                            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

                            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

                            override fun afterTextChanged(s: Editable?) {
                                GhLog.evt("probe_chupi_type", "event" to "text", "chars" to (s?.length ?: 0))
                            }
                        },
                    )
                    setOnEditorActionListener { _, action, _ ->
                        GhLog.evt("probe_chupi_type", "event" to "editor_action", "action" to action)
                        false
                    }
                }
            val layout =
                LinearLayout(ctx).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(BUBBLE_PAD_PX, BUBBLE_PAD_PX, BUBBLE_PAD_PX, BUBBLE_PAD_PX)
                    setBackgroundColor(BUBBLE_COLOR)
                    addView(field, LinearLayout.LayoutParams(TYPE_FIELD_WIDTH_PX, LinearLayout.LayoutParams.WRAP_CONTENT))
                }
            val panel = AttachmentPanelComponent(ctx)
            panel.content = layout
            bubble =
                Entity().apply {
                    transform.setPosition(Vector3(0f, BUBBLE_UP_M, 0f))
                    components.set(panel)
                    holder.addChild(this)
                }
            GhLog.evt("probe_chupi_type", "event" to "shown", "context" to ctx.javaClass.simpleName)
        }.onFailure { GhLog.evt("probe_chupi_type", "event" to "error", "reason" to it.javaClass.simpleName) }
    }

    private fun showBubble(ctx: android.content.Context) {
        val text =
            TextView(ctx).apply {
                text = "Hi, I'm Chupi (probe)"
                setTextColor(Color.WHITE)
                textSize = BUBBLE_TEXT_SP
            }
        val button =
            Button(ctx).apply {
                this.text = "Tap me"
                setOnClickListener { GhLog.evt("probe_chupi_bubble", "event" to "button") }
            }
        val layout =
            LinearLayout(ctx).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(BUBBLE_PAD_PX, BUBBLE_PAD_PX, BUBBLE_PAD_PX, BUBBLE_PAD_PX)
                setBackgroundColor(BUBBLE_COLOR)
                addView(text)
                addView(button)
            }
        val panel = AttachmentPanelComponent(ctx)
        panel.content = layout
        bubble =
            Entity().apply {
                transform.setPosition(Vector3(0f, BUBBLE_UP_M, 0f))
                components.set(panel)
                holder.addChild(this)
            }
        GhLog.evt("probe_chupi_bubble", "event" to "shown", "context" to ctx.javaClass.simpleName)
    }

    /** Probe 7: a chirp from Chupi's position. */
    private fun playChirp() {
        val res = chirp ?: runCatching { AudioResource.load(CHIRP_NAME, CHIRP_PATH) }.getOrNull()?.also { chirp = it }
        if (res == null) {
            GhLog.evt("probe_chupi_chirp", "result" to "load_failed")
            return
        }
        if (holder.components[ObjectAudioComponent::class.java] == null) holder.components.set(ObjectAudioComponent())
        val controller = runCatching { holder.playAudio(res) }.getOrNull()
        GhLog.evt("probe_chupi_chirp", "result" to if (controller != null) "playing" else "error")
    }

    private val bankSounds = mutableMapOf<String, AudioResource>()
    private val bankPlaying = mutableListOf<AudioPlayerController>()
    private var bankJob: Job? = null

    /** C2: `sound <id> [n]` plays a file of the chirp bank (audio/chupi/sounds.json) from Chupi; `sound all` plays every sound's first file in turn (loops three times over); `sound stop`. */
    private fun sound(args: String) {
        val a = args.split(Regex("\\s+")).filter { it.isNotEmpty() }
        when (val id = a.getOrNull(0)) {
            null -> ignored("sound")
            "stop" -> {
                bankJob?.cancel()
                stopBank()
            }
            "all" -> {
                bankJob?.cancel()
                bankJob = scope.launch { playBank() }
            }
            else -> playSound(id, a.getOrNull(1)?.toIntOrNull() ?: 1)
        }
    }

    private fun bank(): JSONObject? =
        runCatching { JSONObject(app.assets.open(BANK_JSON).bufferedReader().use { it.readText() }).getJSONObject("sounds") }.getOrNull()

    /** Plays it and returns how long it lasts in ms (a loop: three times over), or null. */
    private fun playSound(id: String, n: Int): Long? {
        val entry = bank()?.optJSONObject(id)
        val file = entry?.getJSONArray("files")?.optJSONObject(n - 1)
        if (entry == null || file == null) {
            GhLog.evt("probe_chupi_sound", "result" to "no_sound", "id" to id, "n" to n)
            return null
        }
        val name = file.getString("file")
        val loop = entry.optBoolean("loop")
        val res = bankSounds[name] ?: runCatching { AudioResource.load(name, "$BANK_DIR/$name") }.getOrNull()?.also { bankSounds[name] = it }
        if (res == null) {
            GhLog.evt("probe_chupi_sound", "result" to "load_failed", "file" to name)
            return null
        }
        if (holder.components[ObjectAudioComponent::class.java] == null) holder.components.set(ObjectAudioComponent())
        pruneBank()
        val controller = runCatching { holder.playAudio(res) }.getOrNull()
        if (controller == null) {
            GhLog.evt("probe_chupi_sound", "result" to "error", "file" to name)
            return null
        }
        if (loop) controller.setLoop(true)
        bankPlaying += controller
        GhLog.evt(
            "probe_chupi_sound",
            "result" to "playing",
            "id" to id,
            "n" to n,
            "file" to name,
            "ms" to file.getLong("ms"),
            "duration_ms" to controller.getDuration(),
            "loop" to loop,
            "controllers" to bankPlaying.size,
        )
        return file.getLong("ms") * if (loop) LOOP_TIMES else 1
    }

    private suspend fun playBank() {
        val ids = bank()?.keys()?.asSequence()?.toList().orEmpty()
        GhLog.evt("probe_chupi_sound_all", "state" to "start", "sounds" to ids.size)
        for (id in ids) {
            val ms = playSound(id, 1) ?: continue
            delay(ms + BANK_GAP_MS)
            stopBank()
        }
        GhLog.evt("probe_chupi_sound_all", "state" to "done")
    }

    private fun pruneBank() {
        bankPlaying.removeAll { c -> (!c.isPlaying()).also { if (it) c.close() } }
    }

    private fun stopBank() {
        bankPlaying.forEach {
            it.stop()
            it.close()
        }
        bankPlaying.clear()
    }

    /** Probe 8: the HMD pose, raw and in the Stage's frame. */
    private fun head() {
        val data = hmd?.latestData
        if (data == null) {
            GhLog.evt("probe_chupi_head", "result" to "no_data", "stage_open" to stageOpen)
            return
        }
        val raw = data.hmdPose.position
        val local = root.convertPositionFrom(raw, null)
        GhLog.evt(
            "probe_chupi_head",
            "result" to "ok",
            "raw" to "${fmt(raw.x)},${fmt(raw.y)},${fmt(raw.z)}",
            "stage" to "${fmt(local.x)},${fmt(local.y)},${fmt(local.z)}",
        )
    }

    private fun vector(s: String): Vector3? {
        val v = s.trim('"').split(Regex("[\\s,]+")).mapNotNull { it.toFloatOrNull() }
        return if (v.size == 3) Vector3(v[0], v[1], v[2]) else null
    }

    private fun ignored(step: String) = GhLog.evt("probe_chupi_ignored", "step" to step.ifEmpty { "-" })

    private fun fmt(v: Float) = String.format(Locale.US, "%.3f", v)

    companion object {
        const val STAGE_ID = "chupi_probe"
        const val MODEL_URI = "asset://chupi_probe/PH_chupi_probe.glb"

        /** C2's model and chirp bank, in the main assets. */
        const val CHUPI_URI = "asset://models/chupi.glb"
        const val BANK_JSON = "audio/chupi/sounds.json"
        const val BANK_DIR = "asset://audio/chupi"
        private const val LOOP_TIMES = 3
        private const val BANK_GAP_MS = 450L
        const val CHIRP_NAME = "chupi_probe_chirp"
        const val CHIRP_PATH = "asset://chupi_probe/PH_chirp_probe.wav"
        const val JOINT = "bone_2"
        private const val HOLD_LOG_FRAMES = 120
        private const val LOOP_LOGS = 3

        /** The probe GLB's wingspan is 1 m; Chupi's is SIZE_M. */
        private const val SIZE_M = 0.25f
        private const val MODEL_SCALE = SIZE_M
        private const val COLLIDER_M = 0.12f
        private const val FRONT_T = 0.6f
        private const val BUBBLE_UP_M = 0.22f
        private const val BUBBLE_TEXT_SP = 18f
        private const val BUBBLE_PAD_PX = 24
        private val BUBBLE_COLOR = Color.argb(235, 0x22, 0x24, 0x2A)
        private const val TYPE_HINT = "Ask Chupi… (probe)"
        private const val TYPE_FIELD_WIDTH_PX = 640

        /** Upper left of where the globe opens, 1.3 m ahead at about eye level. */
        private val HOME = Vector3(-0.55f, 1.45f, -1.3f)
    }
}

/** The probe Stage's content: the probe's root in a SpatialView, a tap detector on Chupi, and the HMD provider. */
@Composable
fun ChupiProbeStage(probe: ChupiProbe) {
    val context = LocalContext.current
    probe.viewContext = context
    val hmd = remember { HMDTrackingProvider() }
    ContainerLifecycle(container = ChupiProbe.STAGE_ID, onShown = probe::onShown, onGone = probe::onGone)
    DisposableEffect(hmd) {
        GhLog.evt("probe_chupi_head", "result" to "start", "start" to hmd.start(), "support" to hmd.supportState)
        probe.hmd = hmd
        onDispose {
            hmd.stop()
            probe.hmd = null
        }
    }
    val target = remember { TargetEntity.any { probe.isBird(it) } }
    SpatialView(
        modifier = Modifier.fillMaxSize().pointerInput(Unit) { detectSpatialTapGesture(context, target) { probe.onTap() } },
        initial = { content, _ ->
            content.addEntity(probe.root)
            content.subscribe(AnimationEvents.Completed::class.java) { probe.onCompleted(it.playbackController) }
            content.subscribe(AnimationEvents.Looped::class.java) { probe.onLooped(it.playbackController) }
            content.subscribe(AnimationEvents.PostSystemUpdate::class.java) { probe.onPostUpdate() }
        },
    )
}
