package com.uaybalam.worldhop.ecs

import android.os.SystemClock
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.ObjectAudioComponent
import com.pico.spatial.core.ecs.animation.AnimationPlayConfig
import com.pico.spatial.core.ecs.animation.AnimationPlaybackController
import com.pico.spatial.core.ecs.animation.AnimationTransitionMode
import com.pico.spatial.core.ecs.resource.AnimationResource
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicallyBasedMaterial
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Quat as SdkQuat
import com.pico.spatial.core.math.Vector3
import com.uaybalam.worldhop.config.CompanionVisualConfig
import com.uaybalam.worldhop.core.companion.Clip
import com.uaybalam.worldhop.core.config.CompanionConfig
import com.uaybalam.worldhop.core.math.Quat
import com.uaybalam.worldhop.core.math.Vec3
import com.uaybalam.worldhop.core.mesh.RingMeshBuilder
import com.uaybalam.worldhop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/**
 * Chupi in the room Stage (D50, C3): `models/chupi.glb` (C2) under a holder that carries its place and heading and its
 * voice (ObjectAudioComponent, so sounds come from where it flies). Its pinch target is the [halo]: a faint ring round
 * the body with the collider, InteractableComponent and the system's look-at highlight, so the highlight lights the ring,
 * not the bird. Clips cross-fade; one-shots play in turn, then a loop takes over on their `Completed`. Loaded like the
 * landmarks (`Entity.load` on IO, else `loadSuspend`). Main thread.
 */
class CompanionProp {
    /** Added to the room's SpatialView: the Stage's floor frame. */
    val root = Entity()

    /** Where Chupi is: moved and turned every frame. Hidden until it appears. */
    val holder: Entity = Entity().also { root.addChild(it) }

    /** The faint ring round Chupi's body, facing where it faces (+z): its pinch target, which the system highlights. */
    val halo: Entity = Entity().also { holder.addChild(it) }

    private var model: Entity? = null
    private var haloMesh: MeshResource? = null
    private var haloMaterial: PhysicallyBasedMaterial? = null
    private var animated: Entity? = null
    private val clips = HashMap<String, AnimationResource>()
    private var current: AnimationPlaybackController? = null
    private val queue = ArrayDeque<Clip>()
    private var then: Clip? = null

    /** The clip that loops now, or the last loop asked for while a one-shot plays. */
    var loopClip: Clip? = null
        private set

    val loaded: Boolean get() = model != null

    /** The model came with its clips. Loaded while the app was paused (the headset asleep), it had none (2026-11-26). */
    val hasClips: Boolean get() = clips.isNotEmpty()

    /** Drops a loaded model, so [load] reads it again (its clips with it); the holder, the ring and the voice stay. */
    fun dropModel() {
        current = null
        queue.clear()
        then = null
        loopClip = null
        clips.clear()
        animated = null
        measured = false
        model?.destroy()
        model = null
    }

    /**
     * Shown or hidden by the holder's scale, never `enabled`: a model added under a disabled holder had no skeleton and
     * no clips (`chupi_loaded clips=0` on the headset).
     */
    var shown: Boolean = false
        set(value) {
            field = value
            val s = if (value) 1f else HIDDEN_SCALE
            holder.transform.setScaleVector(Vector3(s, s, s))
        }

    init {
        shown = false
    }

    /**
     * How big the model draws now, across its widest side in meters, or null when the SDK can't say (no model, or bounds
     * that aren't a box). Hidden, it's a few hundredths of a millimeter.
     */
    fun drawnM(): Double? =
        runCatching {
            val b = (model ?: return null).getVisualBounds(root, recursive = true)
            val size = maxOf(b.max.x - b.min.x, b.max.y - b.min.y, b.max.z - b.min.z).toDouble()
            size.takeIf { it.isFinite() && it >= 0.0 }
        }.getOrNull()

    /** The SDK has measured this model at a real size, so a tiny one later means it draws nothing (never a guess). */
    private var measured = false

    /** It should show, and the SDK, which has measured it before, says it draws nothing. */
    fun drawsNothing(): Boolean {
        val m = drawnM() ?: return false
        if (m >= CompanionConfig.MIN_DRAWN_M) {
            measured = true
            return false
        }
        return measured
    }

    suspend fun load(): Boolean {
        if (model != null) return true
        val start = SystemClock.elapsedRealtime()
        val uri = CompanionConfig.MODEL_URI
        val offMain = withContext(Dispatchers.IO + NonCancellable) { runCatching { Entity.load(uri) } }
        val entity = offMain.getOrNull() ?: withContext(NonCancellable) { runCatching { Entity.loadSuspend(uri) }.getOrNull() }
        if (entity == null) {
            GhLog.evt("chupi_load_failed", "reason" to offMain.exceptionOrNull()?.javaClass?.simpleName)
            return false
        }
        if (!currentCoroutineContext().isActive) {
            entity.destroy()
            return false
        }
        // The scale goes on a parent of the loaded entity, not on it. The GLB's top node carries a translation (the
        // build moves the body's center to the origin with it), and an entity's scale doesn't scale its own
        // translation: scaled in place, Chupi drew 0.75 × that offset, about 0.25 m, under its spot, in the room and
        // on the perch (`chupi_perch state=landed`, 2026-11-23), and its collider hung in the air above it.
        val s = (CompanionConfig.SPAN_M / CompanionConfig.MODEL_SPAN).toFloat()
        val scaler = Entity().also { it.transform.setScaleVector(Vector3(s, s, s)) }
        scaler.addChild(entity)
        holder.addChild(scaler)
        // The skeleton and its clips are read straight after the model joins the holder, before anything suspends
        // (the ring's mesh is built off the main thread): a build that read them after the ring found no clips.
        val skeleton = entity.findSkeletonRootEntity().firstOrNull()
        animated = skeleton ?: entity
        (skeleton?.getAnimationResources() ?: entity.getAnimationResources()).forEach { clips[it.getName()] = it }
        // The ring and the voice once: a reload after a model without clips keeps them.
        if (haloMesh == null) {
            addHalo()
            holder.components.set(ObjectAudioComponent())
        }
        model = scaler
        val missing = Clip.entries.filter { it.id !in clips }
        GhLog.evt(
            "chupi_loaded",
            "ms" to SystemClock.elapsedRealtime() - start,
            "thread" to if (offMain.isSuccess) "io" else "main",
            "clips" to clips.size,
            "missing" to missing.joinToString(",") { it.id }.ifEmpty { "-" },
        )
        return true
    }

    /**
     * The ring and the pinch target. The system's highlight while you look or point at Chupi shows it's pinchable, but it
     * has no strength setting and lit the whole bird too strongly (the human, 2026-11-23), so it goes on this ring
     * alone: a sibling of the model, so the bird never lights up. The annulus is built facing +y; turned 90° about x, it
     * faces Chupi's front.
     */
    private suspend fun addHalo() {
        val data = RingMeshBuilder.annulus(CompanionConfig.HALO_INNER_M, CompanionConfig.HALO_OUTER_M, 0.0, CompanionConfig.HALO_SEGMENTS)
        val mesh = MeshFactory.offMain { MeshFactory.resource(MeshFactory.model(data), HALO_MESH) }
        val material =
            PhysicallyBasedMaterial.create(BlendingMode.TRANSPARENT).apply {
                setBaseColor(color4(CompanionVisualConfig.HALO))
                setOpacity(CompanionVisualConfig.HALO_OPACITY)
                setCullingMode(MaterialCullingMode.NONE)
            }
        haloMesh = mesh
        haloMaterial = material
        val turn = (Math.PI / 4).toFloat()
        halo.transform.setQuaternion(SdkQuat(kotlin.math.sin(turn), 0f, 0f, kotlin.math.cos(turn)))
        halo.components.set(ModelComponent(mesh, material))
        halo.components.set(CollisionComponent(listOf(ShapeResource.createSphere(CompanionConfig.COLLIDER_RADIUS_M.toFloat())), PhysicsMaterialResource()))
        halo.components.set(InteractableComponent())
        halo.components.set(HoverEffectComponent())
    }

    /** The ring's opacity, 0 to 1 (DBG `chupi_halo`, to tune it on the headset). */
    fun setHaloOpacity(opacity: Float) {
        haloMaterial?.setOpacity(opacity.coerceIn(0f, 1f))
    }

    /** Is [entity] (the pinch target) Chupi? */
    fun isChupi(entity: Entity): Boolean = generateSequence(entity) { it.getParent() }.take(PARENT_DEPTH).any { it == holder }

    fun loop(clip: Clip) {
        queue.clear()
        then = null
        loopClip = clip
        play(clip, once = false)
    }

    /** [clips] once each, in turn, then [then] loops. */
    fun once(clips: List<Clip>, then: Clip) {
        if (clips.isEmpty()) return loop(then)
        queue.clear()
        queue.addAll(clips.drop(1))
        this.then = then
        loopClip = then
        play(clips.first(), once = true)
    }

    /** From `AnimationEvents.Completed`: the next clip starts once the callback returns (see [AfterCallback]). */
    fun onCompleted(controller: AnimationPlaybackController) {
        AfterCallback.post {
            if (controller != current) return@post
            val next = queue.removeFirstOrNull()
            if (next != null) return@post play(next, once = true)
            val loop = then ?: return@post
            then = null
            play(loop, once = false)
        }
    }

    private fun play(clip: Clip, once: Boolean) {
        val target = animated ?: return
        val res = clips[clip.id]
        if (res == null) {
            GhLog.evt("chupi_clip", "name" to clip.id, "result" to "missing")
            return
        }
        val resource = if (once) res.repeat(0) else res
        current = runCatching { target.playAnimation(resource, AnimationPlayConfig(CompanionConfig.CROSSFADE_S, AnimationTransitionMode.CROSSFADE)) }
            .onFailure { GhLog.evt("chupi_clip", "name" to clip.id, "result" to "error", "reason" to it.javaClass.simpleName) }
            .getOrNull()
        GhLog.evt("chupi_clip", "name" to clip.id, "once" to once)
    }

    /**
     * Puts Chupi at [position] in the Stage's frame, its front (+z) turned [yaw] radians about +y, then its nose tipped
     * [noseDown] radians (about its own +x; negative looks up).
     */
    fun place(position: Vec3, yaw: Double, noseDown: Double = 0.0) {
        val q = Quat.aboutY(yaw) * Quat.aboutX(noseDown)
        holder.transform
            .setPosition(Vector3(position.x.toFloat(), position.y.toFloat(), position.z.toFloat()))
            .setQuaternion(SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat()))
    }

    fun destroy() {
        model?.destroy()
        model = null
        animated = null
        clips.clear()
        holder.destroy()
        root.destroy()
        // After the ring's entity goes, as RingAssembler does: a ModelComponent mustn't hold a closed mesh.
        haloMesh?.let { runCatching { it.close() } }
        haloMesh = null
        haloMaterial = null
    }

    private companion object {
        /** The pinch lands on the halo's collider, under the holder; the model's nodes are a few levels down, under the scaler. */
        const val PARENT_DEPTH = 7
        const val HALO_MESH = "chupi_halo"

        /** Hidden, Chupi shrinks to nothing (a zero scale could make the skin's matrices singular). */
        const val HIDDEN_SCALE = 1e-4f
    }
}
