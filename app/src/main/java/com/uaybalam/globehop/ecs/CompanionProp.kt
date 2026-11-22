package com.uaybalam.globehop.ecs

import android.os.SystemClock
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ObjectAudioComponent
import com.pico.spatial.core.ecs.animation.AnimationPlayConfig
import com.pico.spatial.core.ecs.animation.AnimationPlaybackController
import com.pico.spatial.core.ecs.animation.AnimationTransitionMode
import com.pico.spatial.core.ecs.resource.AnimationResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.math.Quat as SdkQuat
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.companion.Clip
import com.uaybalam.globehop.core.config.CompanionConfig
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/**
 * Chupi in the room Stage (D50, C3): `models/chupi.glb` (C2) under a holder that carries its place and heading, its
 * pinch target (a sphere and InteractableComponent) and its voice (ObjectAudioComponent, so sounds come from where it
 * flies). Clips cross-fade; one-shots play in turn, then a loop takes over on their `Completed`. Loaded like the
 * landmarks (`Entity.load` on IO, else `loadSuspend`). Main thread.
 */
class CompanionProp {
    /** Added to the room's SpatialView: the Stage's floor frame. */
    val root = Entity()

    /** Where Chupi is: moved and turned every frame. Hidden until it appears. */
    val holder: Entity = Entity().also { root.addChild(it) }

    private var model: Entity? = null
    private var animated: Entity? = null
    private val clips = HashMap<String, AnimationResource>()
    private var current: AnimationPlaybackController? = null
    private val queue = ArrayDeque<Clip>()
    private var then: Clip? = null

    /** The clip that loops now, or the last loop asked for while a one-shot plays. */
    var loopClip: Clip? = null
        private set

    val loaded: Boolean get() = model != null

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
        val s = (CompanionConfig.SPAN_M / CompanionConfig.MODEL_SPAN).toFloat()
        entity.transform.setScaleVector(Vector3(s, s, s))
        holder.addChild(entity)
        holder.components.set(CollisionComponent(listOf(ShapeResource.createSphere(CompanionConfig.COLLIDER_RADIUS_M.toFloat())), PhysicsMaterialResource()))
        holder.components.set(InteractableComponent())
        holder.components.set(ObjectAudioComponent())
        model = entity
        val skeleton = entity.findSkeletonRootEntity().firstOrNull()
        animated = skeleton ?: entity
        (skeleton?.getAnimationResources() ?: entity.getAnimationResources()).forEach { clips[it.getName()] = it }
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
    }

    private companion object {
        /** The pinch lands on the holder's collider; its model's nodes are a few levels down. */
        const val PARENT_DEPTH = 6

        /** Hidden, Chupi shrinks to nothing (a zero scale could make the skin's matrices singular). */
        const val HIDDEN_SCALE = 1e-4f
    }
}
