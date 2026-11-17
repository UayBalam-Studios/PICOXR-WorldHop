package com.uaybalam.globehop.ecs

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.SystemClock
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.Resource
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.globe.MarkerFade
import com.uaybalam.globehop.core.globe.ZoomGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.mesh.Hemisphere
import com.uaybalam.globehop.core.mesh.SphereMeshBuilder
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.pico.spatial.core.math.Quat as SdkQuat

/** The built globe, as probes and later phases see it. Main thread. */
interface GlobeHandle {
    val geometry: GlobeGeometry

    /** GlobeRoot: at the content center, never rotated (SP-06). */
    val root: Entity

    /**
     * L0Group: rotation O(focus), and at caps the grown globe's scale (zoom-3d); holds the hemispheres and everything
     * drawn in the globe frame (SP-06).
     */
    val l0Group: Entity

    /** The focus L0Group shows right now. It runs ahead of the session's focus while frame_probe turns it. */
    val shownFocus: LatLon
}

/** What one build produced, for `globe_ready`. */
class GlobeBuildStats(val triangles: Int, val textures: Int)

/**
 * Builds the globe (SP-06, FR-09, FR-18): GlobeRoot → L0Group → the west and east hemispheres, two unlit meshes
 * (D-14) that share one 360° × 180° texture: [basemap]'s two hemisphere bitmaps side by side, so no texture edge
 * falls on 0° and the wrap at ±180° lands on the same meridian (D26). The same globe shows every level (zoom-3d):
 * [applyZoom] grows it to the level's sphere, whole and centered in a volume grown to fit. Each level's markers (its
 * dots and IATA labels, the trip's pins and labels, D42) sit under its own [markerRoot] in L0Group, scaled by 1 / the
 * level's growth so they're built in meters on the level's sphere; only the shown level's root is enabled. Every
 * orientation change also turns the fade material's band ([fade]'s focus), so the markers fade as the globe turns
 * without a rebuild. Taps, drags and scales target the hit sphere, an unscaled entity under
 * GlobeRoot with the level's sphere collider and InteractableComponent. Bitmaps, mesh models, meshes and the texture
 * are made on Dispatchers.Default; entities and components are made on the main thread, and `probe_mesh_thread`
 * reports the split (TECH-07).
 */
class GlobeAssembler(
    override val geometry: GlobeGeometry,
    private val basemap: BasemapSource,
    private val fade: FadeMaterial? = null,
) : GlobeHandle {
    private val zoom = ZoomGeometry(geometry)
    private var rootEntity: Entity? = null
    private var l0Entity: Entity? = null
    private val markerRoots = arrayOfNulls<Entity>(LevelSpecs.ALL.size)
    private val focusDir = DoubleArray(AXES)
    private var hitEntity: Entity? = null
    private var hitShape: ShapeResource? = null
    private val resources = mutableListOf<Resource>()
    private val bitmaps = mutableListOf<Bitmap>()

    override val root: Entity get() = checkNotNull(rootEntity) { "globe not built" }
    override val l0Group: Entity get() = checkNotNull(l0Entity) { "globe not built" }

    /** L0's markers, in the globe frame under L0Group (zoom-3d). */
    val l0Markers: Entity get() = markerRoot(0)

    /** [level]'s marker root under L0Group (D42): scaled by 1 / the level's growth, enabled only while the level shows. */
    fun markerRoot(level: Int): Entity = checkNotNull(markerRoots[level]) { "globe not built" }

    override var shownFocus: LatLon = LatLon(0.0, 0.0)
        private set

    /** L0Group's scale now (zoom-3d). */
    var shownPose: ZoomGeometry.Pose = ZoomGeometry.Pose(scale = 1.0)
        private set

    val isBuilt: Boolean get() = l0Entity != null

    suspend fun build(content: SpatialViewContent, focus: LatLon): GlobeBuildStats {
        val prepared = withContext(Dispatchers.Default) { prepare() }
        bitmaps += prepared.bitmap

        // The knowledge base recommends coroutines for heavy texture work, so the meshes and textures are created
        // off the main thread; if the SDK refuses, they're created on Main instead. probe_mesh_thread records which.
        val offMain = withContext(Dispatchers.Default) { runCatching { createResources(prepared) } }
        val created = offMain.getOrNull() ?: createResources(prepared)
        resources += created.all

        val mainStartNs = SystemClock.elapsedRealtimeNanos()
        val l0 = Entity().apply { transform.setQuaternion(rotationFor(focus)) }
        var triangles = 0
        val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColorTexture(created.texture) }
        for (hemisphere in Hemisphere.entries) {
            l0.addChild(Entity().apply { components.set(ModelComponent(created.meshes.getValue(hemisphere), material)) })
            triangles += prepared.models.getValue(hemisphere).triangleIndices.size / 3
        }
        for (level in LevelSpecs.ALL.indices) {
            val shrink = (1.0 / zoom.pose(level).scale).toFloat()
            markerRoots[level] =
                Entity().apply {
                    if (level > 0) {
                        transform.setScaleVector(Vector3(shrink, shrink, shrink))
                        enabled = false
                    }
                }.also { l0.addChild(it) }
        }
        val globeRoot = Entity().apply { transform.setPosition(Vector3(0f, geometry.contentCenterYM.toFloat(), 0f)) }
        globeRoot.addChild(l0)
        content.addEntity(globeRoot)
        rootEntity = globeRoot
        l0Entity = l0
        shownFocus = focus
        setFadeFocus(focus)
        setHitSphere(geometry.r0M)
        val mainMs = (SystemClock.elapsedRealtimeNanos() - mainStartNs) / NANOS_PER_MS
        GhLog.evt(
            "probe_mesh_thread",
            "main_ms" to mainMs,
            "mesh_ms" to created.meshMs,
            "texture_ms" to created.textureMs,
            "resources_thread" to if (offMain.isSuccess) "default" else "main",
            "off_main_error" to offMain.exceptionOrNull()?.javaClass?.simpleName,
        )
        return GlobeBuildStats(triangles = triangles, textures = 1)
    }

    /** The two hemisphere meshes and the globe's texture, timed per kind for `probe_mesh_thread`. */
    private fun createResources(prepared: Prepared): CreatedResources {
        val meshStart = SystemClock.elapsedRealtimeNanos()
        val meshes =
            Hemisphere.entries.associateWith {
                MeshFactory.resource(prepared.models.getValue(it), "globe_${it.name.lowercase()}")
            }
        val textureStart = SystemClock.elapsedRealtimeNanos()
        val texture = TextureResource.create(prepared.bitmap)
        val end = SystemClock.elapsedRealtimeNanos()
        return CreatedResources(
            meshes = meshes,
            texture = texture,
            meshMs = (textureStart - meshStart) / NANOS_PER_MS,
            textureMs = (end - textureStart) / NANOS_PER_MS,
        )
    }

    /** Turns L0Group to O([focus]). One quaternion per call: the SDK's Quat is immutable (D4). Main thread. */
    fun applyFocus(focus: LatLon) {
        shownFocus = focus
        l0Entity?.transform?.setQuaternion(rotationFor(focus))
        setFadeFocus(focus)
    }

    /**
     * Turns L0Group to the orientation in [q] (x, y, z, w): FrameDriver's fly-to path, which allocates only the SDK
     * quaternion (D4). [shownFocus] catches up when the flight lands or stops. Main thread.
     */
    fun applyOrientation(q: DoubleArray) {
        l0Entity?.transform?.setQuaternion(SdkQuat(q[0].toFloat(), q[1].toFloat(), q[2].toFloat(), q[3].toFloat()))
        val shown = fade ?: return
        MarkerFade.focusDirInto(q, focusDir)
        shown.setFocus(focusDir[0].toFloat(), focusDir[1].toFloat(), focusDir[2].toFloat())
    }

    /** The fade's band centered on [focus] (D42): its unit vector in the globe frame. */
    private fun setFadeFocus(focus: LatLon) {
        val shown = fade ?: return
        val f = GlobeMath.unit(focus)
        shown.setFocus(f.x.toFloat(), f.y.toFloat(), f.z.toFloat())
    }

    /** Grows L0Group to [pose] (zoom-3d), in place (ecs/Transforms.kt). One SDK vector per call (D4). Main thread. */
    fun applyZoom(pose: ZoomGeometry.Pose) {
        shownPose = pose
        val scale = pose.scale.toFloat()
        l0Entity?.transform?.setScaleVector(Vector3(scale, scale, scale))
    }

    /**
     * The gesture target for a level (zoom-3d): a sphere collider of [radiusM] on an unscaled entity at GlobeRoot,
     * so taps land on the grown globe however the SDK scales colliders, which the knowledge base doesn't say. The
     * previous one is destroyed and its shape closed. Main thread.
     */
    fun setHitSphere(radiusM: Double) {
        val parent = rootEntity ?: return
        hitEntity?.destroy()
        hitShape?.close()
        val shape = ShapeResource.createSphere(radiusM.toFloat())
        hitShape = shape
        hitEntity =
            Entity().apply {
                components.set(CollisionComponent(listOf(shape), PhysicsMaterialResource()))
                components.set(InteractableComponent())
            }.also { parent.addChild(it) }
    }

    /** True for the hit sphere, L0Group and L0Group's descendants: the globe's gesture targets. */
    fun contains(entity: Entity): Boolean {
        if (entity === hitEntity) return true
        val target = l0Entity ?: return false
        var current: Entity? = entity
        while (current != null) {
            if (current === target) return true
            current = current.getParent()
        }
        return false
    }

    /** Destroys the entity tree and releases the meshes, the texture, its bitmap and the hit shape (SP-09). Main thread. */
    fun dispose() {
        rootEntity?.destroy()
        rootEntity = null
        l0Entity = null
        markerRoots.fill(null)
        hitEntity = null
        hitShape?.let { runCatching { it.close() } }
        hitShape = null
        resources.forEach { runCatching { it.close() } }
        resources.clear()
        bitmaps.forEach { it.recycle() }
        bitmaps.clear()
    }

    private fun prepare(): Prepared {
        val start = SystemClock.elapsedRealtime()
        val bitmap = joined(Hemisphere.entries.map { basemap.hemisphere(it) })
        GhLog.evt("basemap_ready", "source" to basemap.sourceName, "ms" to SystemClock.elapsedRealtime() - start)
        val models =
            Hemisphere.entries.associateWith { MeshFactory.model(SphereMeshBuilder.hemisphere(it, geometry.r0M)) }
        return Prepared(bitmap, models)
    }

    /** The hemisphere bitmaps side by side, west then east: the 360° × 180° texture both meshes sample (D26). */
    private fun joined(halves: List<Bitmap>): Bitmap {
        val world = Bitmap.createBitmap(halves.sumOf { it.width }, halves.first().height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(world)
        var left = 0f
        for (half in halves) {
            canvas.drawBitmap(half, left, 0f, null)
            left += half.width
            half.recycle()
        }
        return world
    }

    private class Prepared(val bitmap: Bitmap, val models: Map<Hemisphere, MeshModel>)

    private class CreatedResources(
        val meshes: Map<Hemisphere, MeshResource>,
        val texture: TextureResource,
        val meshMs: Double,
        val textureMs: Double,
    ) {
        val all: List<Resource> get() = meshes.values + texture
    }

    private companion object {
        const val NANOS_PER_MS = 1_000_000.0
        const val AXES = 3

        fun rotationFor(focus: LatLon): SdkQuat {
            val q = GlobeMath.orientation(focus)
            return SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat())
        }
    }
}
