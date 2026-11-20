package com.uaybalam.globehop.ecs

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.SystemClock
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.CollisionComponent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.InteractableComponent
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.PhysicsMaterialResource
import com.pico.spatial.core.ecs.resource.Resource
import com.pico.spatial.core.ecs.resource.ShaderGraphMaterial
import com.pico.spatial.core.ecs.resource.ShapeResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.globe.MarkerFade
import com.uaybalam.globehop.core.globe.ZoomGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.mesh.Hemisphere
import com.uaybalam.globehop.core.mesh.TerrainGlobe
import com.uaybalam.globehop.core.mesh.TerrainGlobeBuilder
import com.uaybalam.globehop.core.terrain.GlobeHeights
import com.uaybalam.globehop.core.terrain.RampStop
import com.uaybalam.globehop.core.terrain.ReliefLight
import com.uaybalam.globehop.core.terrain.TerrainSlopes
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.data.basemap.TerrainSource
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
 * Builds the globe (SP-06, FR-09, FR-18): GlobeRoot → L0Group → the terrain globe (D46: `:core`'s TerrainGlobeBuilder,
 * the whole sphere risen by the smoothed world terrain, [terrainGlobe]; until then two plain hemispheres), on one
 * 360° × 180° texture: [basemap]'s two hemisphere bitmaps side by side, so no texture edge falls on 0° and the wrap at
 * ±180° lands on the same meridian (D26). The detail patches drape on it, the markers stand on it ([heights]), and
 * [setRise] builds it again. The same globe shows every level (zoom-3d):
 * [applyZoom] grows it to the level's sphere, whole and centered in a volume grown to fit. Each level's markers (its
 * dots and IATA labels, the trip's pins and labels, D42) sit under its own [markerRoot] in L0Group, scaled by 1 / the
 * level's growth so they're built in meters on the level's sphere; only the shown level's root is enabled. Every
 * orientation change also turns the fade material's band ([fade]'s focus), so the markers fade as the globe turns
 * without a rebuild. Since D45 the hemispheres wear the [surface] material (GlobeSurface) with the world terrain's
 * texture (`:core`'s TerrainSlopes over t0), so mountains catch a light fixed to the viewer and the ocean shows its
 * depths; every orientation change turns that light into the globe frame ([setLight], on every surface instance, the
 * patches' too). Without the material or the terrain they wear the unlit material, as do they with DBG `relief off`
 * ([setRelief]). Taps, drags and scales target the hit sphere, an unscaled entity under
 * GlobeRoot with the level's sphere collider and InteractableComponent. Bitmaps, mesh models, meshes and the texture
 * are made on Dispatchers.Default; entities and components are made on the main thread, and `probe_mesh_thread`
 * reports the split (TECH-07).
 */
class GlobeAssembler(
    override val geometry: GlobeGeometry,
    private val basemap: BasemapSource,
    private val fade: FadeMaterial? = null,
    private val terrain: () -> TerrainSource? = { null },
    private val surface: SurfaceMaterial? = null,
    private val relief: ReliefTuning = ReliefTuning(),
) : GlobeHandle {
    private val zoom = ZoomGeometry(geometry)
    private var rootEntity: Entity? = null
    private var l0Entity: Entity? = null
    private val markerRoots = arrayOfNulls<Entity>(LevelSpecs.ALL.size)
    private val focusDir = DoubleArray(AXES)
    private val lightDir = DoubleArray(AXES)
    private val viewDir = doubleArrayOf(0.0, 0.0, 1.0)
    private val lightOrientation = DoubleArray(QUAT)
    private var hemispheres: List<Entity> = emptyList()
    private var look: SurfaceLook? = null
    private var globeMesh: MeshResource? = null

    /** The terrain globe as built (D46), for the detail patches; null until the globe's built. */
    var terrainGlobe: TerrainGlobe? = null
        private set

    /** The smoothed world terrain the globe and the markers stand on (D46); null without terrain. */
    var heights: GlobeHeights? = null
        private set

    /** The hemispheres' GlobeSurface instance, or null without the material or the terrain (D45). */
    var surfaceMaterial: ShaderGraphMaterial? = null
        private set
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
        prepared.terrainBitmap?.let { bitmaps += it }
        // GlobeSurface's startup load, if it's still running; the globe waits for it, as the markers wait for MarkerFade.
        val lit = surface?.takeIf { prepared.terrainBitmap != null && it.load(prepared.rampStops) }

        // The knowledge base recommends coroutines for heavy texture work, so the meshes and textures are created
        // off the main thread; if the SDK refuses, they're created on Main instead. probe_mesh_thread records which.
        val offMain = withContext(Dispatchers.Default) { runCatching { createResources(prepared) } }
        val created = offMain.getOrNull() ?: createResources(prepared)
        resources += created.all

        val mainStartNs = SystemClock.elapsedRealtimeNanos()
        val l0 = Entity().apply { transform.setQuaternion(rotationFor(focus)) }
        var triangles = 0
        val shaded =
            created.terrain?.let { terrainTexture ->
                lit?.acquire()?.also { lit.configure(it, created.texture, terrainTexture, relief.shade[0], ReliefConfig.SLOPE_MAX_WORLD) }
            }
        surfaceMaterial = shaded
        val material = SurfaceLook(created.texture, shaded).also { look = it }.first(relief.on)
        hemispheres = listOf(Entity().apply { components.set(ModelComponent(created.mesh, material)) }.also { l0.addChild(it) })
        triangles += prepared.globe.mesh.triangleCount
        globeMesh = created.mesh
        terrainGlobe = prepared.globe
        heights = prepared.heights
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
        setLight(focus)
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
        return GlobeBuildStats(triangles = triangles, textures = if (created.terrain != null) 2 else 1)
    }

    /** The terrain globe's mesh and the globe's textures, timed per kind for `probe_mesh_thread`. */
    private fun createResources(prepared: Prepared): CreatedResources {
        val meshStart = SystemClock.elapsedRealtimeNanos()
        val mesh = MeshFactory.resource(prepared.model, MESH_NAME)
        val textureStart = SystemClock.elapsedRealtimeNanos()
        val texture = TextureResource.create(prepared.bitmap)
        val terrainTexture = prepared.terrainBitmap?.let { TextureResource.create(it) }
        val end = SystemClock.elapsedRealtimeNanos()
        return CreatedResources(
            mesh = mesh,
            texture = texture,
            terrain = terrainTexture,
            meshMs = (textureStart - meshStart) / NANOS_PER_MS,
            textureMs = (end - textureStart) / NANOS_PER_MS,
        )
    }

    /** Turns L0Group to O([focus]). One quaternion per call: the SDK's Quat is immutable (D4). Main thread. */
    fun applyFocus(focus: LatLon) {
        shownFocus = focus
        l0Entity?.transform?.setQuaternion(rotationFor(focus))
        setFadeFocus(focus)
        setLight(focus)
    }

    /**
     * Turns L0Group to the orientation in [q] (x, y, z, w): FrameDriver's fly-to path, which allocates only the SDK
     * quaternion (D4). [shownFocus] catches up when the flight lands or stops. Main thread.
     */
    fun applyOrientation(q: DoubleArray) {
        l0Entity?.transform?.setQuaternion(SdkQuat(q[0].toFloat(), q[1].toFloat(), q[2].toFloat(), q[3].toFloat()))
        setLight(q)
        val shown = fade ?: return
        MarkerFade.focusDirInto(q, focusDir)
        shown.setFocus(focusDir[0].toFloat(), focusDir[1].toFloat(), focusDir[2].toFloat())
    }

    /** The relief's light for the globe turned to [focus] (D45): ReliefTuning's view light in the globe frame. */
    fun setLight(focus: LatLon) {
        GlobeMath.orientationInto(focus.lat, focus.lon, lightOrientation)
        setLight(lightOrientation)
    }

    /**
     * The light and the view direction in the globe frame for the orientation [q] (D45, D47): the oceans' glint uses
     * one view direction for the whole globe, the focus conj(O) · ẑ, rather than the engine's per-eye one.
     */
    private fun setLight(q: DoubleArray) {
        val shown = surface ?: return
        ReliefLight.globeDirInto(q, lightDir, relief.light)
        shown.setLight(lightDir[0].toFloat(), lightDir[1].toFloat(), lightDir[2].toFloat())
        ReliefLight.globeDirInto(q, viewDir, VIEW_AXIS)
        shown.setView(viewDir[0].toFloat(), viewDir[1].toFloat(), viewDir[2].toFloat())
    }

    /** The view direction drawn now, in the globe frame (read only): OceanClock measures the globe's turning with it. */
    val viewDirection: DoubleArray get() = viewDir

    /** Where the glint's centre is (D47, DBG `ocean_glint`): the half vector of the light and the view, on the globe. */
    fun glintAt(): LatLon = GlobeMath.latLonOf(Vec3(lightDir[0] + viewDir[0], lightDir[1] + viewDir[1], lightDir[2] + viewDir[2]).normalized())

    /** The globe's material: GlobeSurface when [on] and it loaded, else the unlit one (DBG `relief`, D45). Main thread. */
    fun setRelief(on: Boolean) {
        look?.set(on, hemispheres)
    }

    /**
     * Builds the terrain globe again for [rise] (DBG `relief_rise`, D46), off the main thread, and swaps its mesh in;
     * replacing the mesh releases the old one (knowledge base, "Use and release resources"). Returns the new globe.
     */
    suspend fun setRise(rise: Double): TerrainGlobe? {
        val surfaceEntity = hemispheres.firstOrNull() ?: return null
        val globe = withContext(Dispatchers.Default) { TerrainGlobeBuilder.build(heights, geometry.r0M, rise) }
        val mesh = MeshFactory.offMain { MeshFactory.resource(MeshFactory.model(globe.mesh), MESH_NAME) }
        surfaceEntity.components[ModelComponent::class.java]?.mesh = mesh
        globeMesh?.let { resources.remove(it) }
        resources += mesh
        globeMesh = mesh
        terrainGlobe = globe
        return globe
    }

    /** The Globe level's slope strength (DBG `relief_shade 0 <x>`). Main thread. */
    fun setShade(relief: Double) {
        val shown = surfaceMaterial ?: return
        surface?.setRelief(shown, relief)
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
        hemispheres = emptyList()
        globeMesh = null
        terrainGlobe = null
        heights = null
        surfaceMaterial?.let { surface?.release(it) }
        surfaceMaterial = null
        look = null
        resources.forEach { runCatching { it.close() } }
        resources.clear()
        bitmaps.forEach { it.recycle() }
        bitmaps.clear()
    }

    private fun prepare(): Prepared {
        val start = SystemClock.elapsedRealtime()
        val bitmap = joined(Hemisphere.entries.map { basemap.hemisphere(it) })
        GhLog.evt("basemap_ready", "source" to basemap.sourceName, "ms" to SystemClock.elapsedRealtime() - start)
        val source = terrain()
        val world = source?.let { runCatching { it.world() }.onFailure { e -> GhLog.evt("terrain_failed", "reason" to e.javaClass.simpleName) }.getOrNull() }
        // The terrain globe (D46): without terrain, a plain sphere on the same grid.
        val globeHeights = world?.let { GlobeHeights(it) }
        val globe = TerrainGlobeBuilder.build(globeHeights, geometry.r0M, relief.rise)
        // The world terrain's texture (D45): its slopes and codes over the same 360° × 180° as the imagery.
        val terrainBitmap = world?.let { Bitmap.createBitmap(TerrainSlopes.texture(it, ReliefConfig.SLOPE_MAX_WORLD), it.width, it.height, Bitmap.Config.ARGB_8888) }
        return Prepared(bitmap, MeshFactory.model(globe.mesh), globe, globeHeights, terrainBitmap, source?.rampStops.orEmpty())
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

    private class Prepared(
        val bitmap: Bitmap,
        val model: MeshModel,
        val globe: TerrainGlobe,
        val heights: GlobeHeights?,
        val terrainBitmap: Bitmap?,
        val rampStops: List<RampStop>,
    )

    private class CreatedResources(
        val mesh: MeshResource,
        val texture: TextureResource,
        val terrain: TextureResource?,
        val meshMs: Double,
        val textureMs: Double,
    ) {
        val all: List<Resource> get() = listOfNotNull(mesh, texture, terrain)
    }

    private companion object {
        const val NANOS_PER_MS = 1_000_000.0
        const val MESH_NAME = "globe_terrain"
        const val AXES = 3
        const val QUAT = 4

        /** The view's +z, toward the viewer: the oceans' view direction is it in the globe frame (D47). */
        val VIEW_AXIS = Vec3(0.0, 0.0, 1.0)

        fun rotationFor(focus: LatLon): SdkQuat {
            val q = GlobeMath.orientation(focus)
            return SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat())
        }
    }
}
