package com.uaybalam.globehop.ecs

import android.os.SystemClock
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.OpacityControllerComponent
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.config.CompanionConfig
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.log.GhLog
import kotlin.math.atan2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

/**
 * Chupi's perch window's entities (D50): a root at the volume's center, the branch (`PH_chupi_perch.glb`) standing on
 * the volume's floor under an opacity control so it fades in and out, and [chupi], the copy of Chupi that sits on it
 * while it rests. Being in the window, that copy is drawn with the branch (a window always draws over the room Stage,
 * where the flying Chupi lives) and moves with it when you drag the window. [toRoom] and [yawInRoom] tell the room
 * where the window is now. Main thread; the models load on IO.
 */
class PerchProp {
    /** Added to the window's SpatialView: the volume's center, +y up, +z toward the user. */
    val root = Entity()

    /** Chupi while it rests here; hidden otherwise. */
    val chupi = CompanionProp()

    private val stand = Entity().also { root.addChild(it) }
    private var branch: Entity? = null
    private var fade: OpacityControllerComponent? = null

    /** Where Chupi's feet go, in the volume's frame: the branch's `perch_point`, else CompanionConfig's copy of it. */
    var feet: Vec3 = DEFAULT_FEET
        private set

    val loaded: Boolean get() = branch != null && chupi.loaded

    init {
        stand.transform.setPosition(Vector3(0f, FLOOR_Y.toFloat(), 0f))
        stand.enabled = false
        root.addChild(chupi.root)
    }

    fun attach(content: SpatialViewContent) {
        content.addEntity(root)
    }

    /**
     * Puts the branch and Chupi's copy [forwardM] in front of the volume's center, toward you (2026-11-27). Everything
     * here, the feet included, is in [root]'s frame, so [toRoom] follows; the window's depth is [volumeDepthM].
     */
    fun setForward(forwardM: Float) {
        root.transform.setPosition(Vector3(0f, 0f, forwardM))
    }

    /** Loads the branch and Chupi's copy; false when either fails. Logs `perch_loaded ms thread feet node`. */
    suspend fun load(): Boolean {
        if (loaded) return true
        val start = SystemClock.elapsedRealtime()
        val uri = CompanionConfig.PERCH_MODEL_URI
        val offMain = withContext(Dispatchers.IO + NonCancellable) { runCatching { Entity.load(uri) } }
        val entity = offMain.getOrNull() ?: withContext(NonCancellable) { runCatching { Entity.loadSuspend(uri) }.getOrNull() }
        if (entity == null) {
            GhLog.evt("perch_load_failed", "part" to "branch", "reason" to offMain.exceptionOrNull()?.javaClass?.simpleName)
            return false
        }
        if (!currentCoroutineContext().isActive) {
            entity.destroy()
            return false
        }
        stand.addChild(entity)
        branch = entity
        fade = OpacityControllerComponent(0f).also(stand.components::set)
        // The branch says where the feet go; a node that comes out far from where the build put it isn't trusted.
        val node = runCatching { entity.findEntity(CompanionConfig.PERCH_POINT_NODE)?.convertPositionTo(Vector3(0f, 0f, 0f), root) }.getOrNull()?.toVec3()
        feet = node?.takeIf { (it - DEFAULT_FEET).length() < NODE_TRUST_M } ?: DEFAULT_FEET
        if (!chupi.load()) {
            GhLog.evt("perch_load_failed", "part" to "chupi")
            return false
        }
        GhLog.evt(
            "perch_loaded",
            "ms" to SystemClock.elapsedRealtime() - start,
            "thread" to if (offMain.isSuccess) "io" else "main",
            "feet" to fmt(feet),
            "node" to (node?.let(::fmt) ?: "-"),
        )
        return true
    }

    /** The branch's opacity, 0 to 1: at 0 it's disabled, so the window shows nothing but Chupi, if it's there. */
    fun setBranchOpacity(alpha: Float) {
        val f = fade ?: return
        if (alpha <= 0f) {
            stand.enabled = false
            f.opacity = 0f
        } else {
            stand.enabled = true
            f.opacity = alpha.coerceAtMost(1f)
        }
    }

    /** A point in the volume's frame, in the room Stage's frame ([stage] is an entity there), or null if it can't say. */
    fun toRoom(local: Vec3, stage: Entity): Vec3? =
        runCatching { root.convertPositionTo(Vector3(local.x.toFloat(), local.y.toFloat(), local.z.toFloat()), stage) }.getOrNull()?.toVec3()

    /** Which way the window faces in the room: the yaw (about +y) of its +z there. The volume keeps upright (gravity). */
    fun yawInRoom(stage: Entity): Double? {
        val o = toRoom(Vec3.ZERO, stage) ?: return null
        val z = toRoom(Vec3(0.0, 0.0, 1.0), stage) ?: return null
        val dx = z.x - o.x
        val dz = z.z - o.z
        return if (dx * dx + dz * dz < 1e-8) null else atan2(dx, dz)
    }

    /**
     * Where Chupi's copy draws now, in the volume's frame (its visual bounds' min and max), so a headset run shows
     * whether it fits inside the 0.44 × 0.50 × 0.38 m window or the window cuts it (the human, 2026-11-23: "it is
     * cut out in half"). Null if the SDK can't say.
     */
    fun chupiBounds(): Pair<Vec3, Vec3>? =
        runCatching {
            val b = chupi.holder.getVisualBounds(root, recursive = true)
            b.min.toVec3() to b.max.toVec3()
        }.getOrNull()

    fun destroy() {
        chupi.destroy()
        branch?.destroy()
        branch = null
        root.destroy()
    }

    private fun Vector3.toVec3() = Vec3(x.toDouble(), y.toDouble(), z.toDouble())

    private fun fmt(v: Vec3) = String.format(java.util.Locale.US, "%.3f,%.3f,%.3f", v.x, v.y, v.z)

    companion object {
        /** The branch's base, from the volume's center. */
        val FLOOR_Y: Double = -CompanionConfig.PERCH_VOLUME_H_M / 2.0 + CompanionConfig.PERCH_FLOOR_CLEAR_M

        val DEFAULT_FEET = Vec3(CompanionConfig.PERCH_POINT_X_M, FLOOR_Y + CompanionConfig.PERCH_POINT_Y_M, CompanionConfig.PERCH_POINT_Z_M)

        /** A `perch_point` farther than this from where the build put it is ignored. */
        const val NODE_TRUST_M = 0.05

        /**
         * The perch window's depth with its content [forwardM] in front of its center: deeper by as much on each side, so
         * the front clearance stays CompanionConfig.PERCH_VOLUME_D_M's.
         */
        fun volumeDepthM(forwardM: Float): Float = CompanionConfig.PERCH_VOLUME_D_M + 2f * forwardM

        /** The chat box's anchor depth, normalized (1 is the front face): over Chupi, [forwardM] in front of the middle. */
        fun chatAnchorDepth(forwardM: Float): Float = UiConfig.CHAT_ANCHOR_DEPTH + forwardM / volumeDepthM(forwardM)
    }
}
