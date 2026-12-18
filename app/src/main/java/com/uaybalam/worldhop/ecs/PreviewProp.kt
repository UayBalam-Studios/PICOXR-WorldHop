package com.uaybalam.worldhop.ecs

import android.os.SystemClock
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.HoverEffectComponent
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Vector3
import com.uaybalam.worldhop.config.GlobeVisualConfig
import com.uaybalam.worldhop.core.config.PreviewConfig
import com.uaybalam.worldhop.core.landmarks.Landmark
import com.uaybalam.worldhop.core.landmarks.ModelBox
import com.uaybalam.worldhop.core.landmarks.PreviewFit
import com.uaybalam.worldhop.core.math.Quat
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import com.pico.spatial.core.math.Quat as SdkQuat

/** How showing a landmark went: shown (from the kept models or a fresh load), failed, or overtaken by another. */
sealed interface PreviewShow {
    data class Shown(val ms: Long, val cached: Boolean) : PreviewShow

    data object Failed : PreviewShow

    data object Overtaken : PreviewShow
}

/**
 * The landmark preview's entities (D43): a root in the volume's SpatialView, the translucent stand (board 22's glass
 * base: the system's base panel shows only while you look at the volume's bottom) and the [pivot] standing on it, which
 * a drag turns. Each landmark shown hangs from the pivot in a holder: its model, scaled and moved by `:core`'s
 * PreviewFit from its own bounds, measured while it's still disabled so no frame shows it at the wrong size, and a
 * collider child covering any turn, with the system's hover highlight. The last KEPT_MODELS stay, disabled, so "More in
 * …" switches back without loading again. Main thread; models load on IO (LandmarkLoader).
 */
class PreviewProp(private val modelUri: (String) -> String) {
    /** The drag's target: the colliders hang from it. */
    val pivot = Entity()

    private val root = Entity()
    private val holders = LinkedHashMap<String, Entity>()
    private val failed = HashSet<String>()
    private var wanted: String? = null

    var yawDeg = PreviewConfig.START_YAW_DEG
        private set

    /** The landmark showing, or being loaded to show. */
    val shownId: String? get() = wanted

    fun attach(content: SpatialViewContent) {
        content.addEntity(root)
        root.addChild(stand())
        pivot.transform.setPosition(Vector3(0f, PreviewConfig.FLOOR_Y_M.toFloat(), 0f))
        root.addChild(pivot)
        setYaw(PreviewConfig.START_YAW_DEG)
    }

    /** Shows [landmark] (loaded for [iata]'s logs), hiding the others; each one starts three-quarters on. */
    suspend fun show(landmark: Landmark, iata: String): PreviewShow {
        val start = SystemClock.elapsedRealtime()
        wanted = landmark.id
        for (holder in holders.values) holder.enabled = false
        val kept = holders.remove(landmark.id)
        val holder = kept ?: load(landmark, iata) ?: return if (wanted == landmark.id) PreviewShow.Failed else PreviewShow.Overtaken
        holders[landmark.id] = holder
        trim()
        if (wanted != landmark.id) return PreviewShow.Overtaken
        setYaw(PreviewConfig.START_YAW_DEG)
        holder.enabled = true
        return PreviewShow.Shown(SystemClock.elapsedRealtime() - start, cached = kept != null)
    }

    /** A drag's step across the view: [dxM] meters of hand travel turn the pivot TURN_DEG_PER_M a meter. */
    fun turnBy(dxM: Double) = setYaw(yawDeg + dxM * PreviewConfig.TURN_DEG_PER_M)

    fun setYaw(deg: Double) {
        yawDeg = deg
        val q = Quat.aboutY(Math.toRadians(deg))
        pivot.transform.setQuaternion(SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat()))
    }

    fun destroy() {
        holders.values.forEach(Entity::destroy)
        holders.clear()
        root.destroy()
    }

    private suspend fun load(landmark: Landmark, iata: String): Entity? {
        if (landmark.id in failed) return null
        val model = LandmarkLoader.load(modelUri(landmark.model), iata, landmark.id)
        if (model == null) {
            failed += landmark.id
            return null
        }
        if (!currentCoroutineContext().isActive) {
            // The volume went while the model loaded.
            model.destroy()
            return null
        }
        val holder = Entity().apply { enabled = false }
        pivot.addChild(holder)
        holder.addChild(model)
        val bounds = model.getVisualBounds(model, recursive = true)
        val fit =
            PreviewFit.of(
                ModelBox(
                    bounds.min.x.toDouble(),
                    bounds.min.y.toDouble(),
                    bounds.min.z.toDouble(),
                    bounds.max.x.toDouble(),
                    bounds.max.y.toDouble(),
                    bounds.max.z.toDouble(),
                ),
            )
        if (fit == null) {
            holder.destroy()
            failed += landmark.id
            return null
        }
        val s = fit.scale.toFloat()
        model.transform
            .setScaleVector(Vector3(s, s, s))
            .setPosition(Vector3(fit.offsetX.toFloat(), fit.offsetY.toFloat(), fit.offsetZ.toFloat()))
        holder.addChild(collider(fit))
        return holder
    }

    /** A box around the model on the stand, as wide as any turn reaches, with the hover highlight. */
    private fun collider(fit: PreviewFit): Entity =
        Entity().apply {
            val width = (2 * fit.radius).toFloat()
            val height = fit.height.toFloat()
            transform.setPosition(Vector3(0f, height / 2, 0f))
            components.set(CollisionComponent(listOf(ShapeResource.createBox(Vector3(width, height, width))), PhysicsMaterialResource()))
            components.set(InteractableComponent())
            components.set(HoverEffectComponent())
        }

    /** The kept models beyond KEPT_MODELS go, oldest first; never the one wanted. */
    private fun trim() {
        while (holders.size > PreviewConfig.KEPT_MODELS) {
            val oldest = holders.keys.first { it != wanted }
            holders.remove(oldest)?.destroy()
        }
    }

    private fun stand(): Entity =
        Entity().apply {
            val material =
                UnlitMaterial.create(BlendingMode.TRANSPARENT).apply {
                    setBaseColor(color4(GlobeVisualConfig.PREVIEW_STAND))
                    setOpacity(GlobeVisualConfig.PREVIEW_STAND_OPACITY)
                }
            val radius = (PreviewConfig.FIT_RADIUS_M + PreviewConfig.STAND_MARGIN_M).toFloat()
            val thickness = PreviewConfig.STAND_HEIGHT_M.toFloat()
            components.set(ModelComponent(MeshResource.createCylinder(thickness, radius), material))
            transform.setPosition(Vector3(0f, (PreviewConfig.FLOOR_Y_M - PreviewConfig.STAND_HEIGHT_M / 2).toFloat(), 0f))
        }
}
