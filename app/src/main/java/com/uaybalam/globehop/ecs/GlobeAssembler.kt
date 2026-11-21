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
import com.uaybalam.globehop.core.config.BasemapConfig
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
import com.uaybalam.globehop.core.terrain.HeightField
import com.uaybalam.globehop.core.terrain.RampStop
import com.uaybalam.globehop.core.terrain.ReliefLight
import com.uaybalam.globehop.core.terrain.TerrainSlopes
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.data.basemap.TerrainSource
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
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

/** What one build produced, for `globe_ready`: the imagery's and the relief's sources (D48: `sharp`, `t0`, `placeholder`, `none`). */
class GlobeBuildStats(val triangles: Int, val textures: Int, val imagery: String, val relief: String)

/**
 * Builds the globe (SP-06, FR-09, FR-18): GlobeRoot → L0Group → the terrain globe (D46: `:core`'s TerrainGlobeBuilder,
 * the whole sphere risen by the smoothed world terrain, [terrainGlobe]; until then two plain hemispheres), on one
 * 360° × 180° texture. Since D48 that's the sharp globe's imagery and relief ([sharp]: 16384 × 8192 and 8192 × 4096
 * KTX files, waited for up to SHARP_WAIT_MS so the globe never shows t0 and then sharpens), the whole globe equally
 * sharp at every level with no detail patch; per texture it falls back to t0: [basemap]'s two hemisphere bitmaps side
 * by side, so no texture edge falls on 0° and the wrap at ±180° lands on the same meridian (D26), and t0's world
 * terrain slopes. DBG `basemap` switches between them live ([useSource]). The markers stand on it ([heights]), and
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
    private val sharp: SharpTextures? = null,
    private val prefersSharp: () -> Boolean = { true },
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

    /** The textures the globe wears now (D48): the sharp ones, which the app owns, or t0's, which this builds and closes. */
    private var textures: Textures? = null

    /** The level whose relief strength the globe shows (or the growth's ends, eased), for [showShade]. */
    private var shadeLevel = 0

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
        // The sharp textures (D48), waited for so the globe never shows t0 first, while the terrain globe builds; what's
        // missing falls back to t0.
        val prepared =
            coroutineScope {
                val waited = async { if (prefersSharp()) sharp?.await(BasemapConfig.SHARP_WAIT_MS) ?: SharpTextures.Loaded.NONE else SharpTextures.Loaded.NONE }
                val shape = withContext(Dispatchers.Default) { prepareShape() }
                val loaded = waited.await()
                withContext(Dispatchers.Default) { shape.withTextures(loaded, prepareTextures(t0Imagery = loaded.imagery == null, t0Relief = loaded.relief == null, shape.world)) }
            }
        val sharpSet = prepared.sharp
        // GlobeSurface's startup load, if it's still running; the globe waits for it, as the markers wait for MarkerFade.
        val lit = surface?.takeIf { (prepared.terrainBitmap != null || sharpSet.relief != null) && it.load(prepared.rampStops) }

        // The knowledge base recommends coroutines for heavy texture work, so the meshes and textures are created
        // off the main thread; if the SDK refuses, they're created on Main instead. probe_mesh_thread records which.
        val offMain = withContext(Dispatchers.Default) { runCatching { createResources(prepared) } }
        val created = offMain.getOrNull() ?: createResources(prepared)
        resources += created.mesh
        val worn = Textures.of(sharpSet, created, prepared, basemap.sourceName)
        textures = worn

        val mainStartNs = SystemClock.elapsedRealtimeNanos()
        val l0 = Entity().apply { transform.setQuaternion(rotationFor(focus)) }
        var triangles = 0
        val shaded =
            worn.terrain?.let { terrainTexture ->
                lit?.acquire()?.also { lit.configure(it, worn.albedo, terrainTexture, shadeAt(0, 0, 1.0), worn.reliefSharp) }
            }
        surfaceMaterial = shaded
        val material = SurfaceLook(worn.albedo, shaded).also { look = it }.first(relief.on)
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
        return GlobeBuildStats(triangles = triangles, textures = if (worn.terrain != null) 2 else 1, imagery = worn.imagerySource, relief = worn.reliefSource)
    }

    /** The terrain globe's mesh and t0's textures where the globe needs them, timed per kind for `probe_mesh_thread`. */
    private fun createResources(prepared: Prepared): CreatedResources {
        val meshStart = SystemClock.elapsedRealtimeNanos()
        val mesh = MeshFactory.resource(prepared.model, MESH_NAME)
        val textureStart = SystemClock.elapsedRealtimeNanos()
        val texture = prepared.bitmap?.let { TextureResource.create(it) }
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

    /**
     * Switches the globe's textures to the sharp globe's or t0's (DBG `basemap sharp|t0|placeholder`, D48), live: t0's
     * are built off the main thread first, then swapped into GlobeSurface (or the unlit look), and the textures the
     * globe stops wearing are closed when it built them. The sharp ones stay with the app. Returns the sources now.
     */
    suspend fun useSource(sharpOn: Boolean): Pair<String, String>? {
        val surfaceEntity = hemispheres.firstOrNull() ?: return null
        val sharpSet = if (sharpOn) sharp?.await(0) ?: SharpTextures.Loaded.NONE else SharpTextures.Loaded.NONE
        val prepared = withContext(Dispatchers.Default) { prepareTextures(t0Imagery = sharpSet.imagery == null, t0Relief = sharpSet.relief == null) }
        val created = MeshFactory.offMain { prepared.first?.let { TextureResource.create(it) } to prepared.second?.let { TextureResource.create(it) } }
        val worn = Textures.of(sharpSet, created.first, created.second, prepared.first, prepared.second, basemap.sourceName)
        val previous = textures
        textures = worn
        val shaded = surfaceMaterial
        val terrainTexture = worn.terrain
        if (shaded != null && terrainTexture != null) {
            surface?.setTextures(shaded, worn.albedo, terrainTexture, worn.reliefSharp)
            surface?.setRelief(shaded, shadeAt(shadeLevel, shadeLevel, 1.0))
        }
        look = SurfaceLook(worn.albedo, shaded.takeIf { terrainTexture != null }).also { newLook ->
            surfaceEntity.components[ModelComponent::class.java]?.materials?.set(0, newLook.first(relief.on))
        }
        previous?.release()
        return worn.imagerySource to worn.reliefSource
    }

    /** The imagery's and the relief's sources the globe wears now (`dump_state`). */
    val sources: Pair<String, String> get() = textures?.let { it.imagerySource to it.reliefSource } ?: (SOURCE_NONE to SOURCE_NONE)

    /** The relief strength from [from]'s to [to]'s, [progress] of the way (ReliefShade, D48), for the textures worn now. */
    private fun shadeAt(
        from: Int,
        to: Int,
        progress: Double,
    ): Double = relief.shade.during(from, to, progress, sharp = textures?.reliefSharp == true)

    /**
     * Shows the relief strength [progress] (0…1, the growth's eased progress) of the way from [from]'s to [to]'s (D48):
     * LevelDirector calls it every frame of a growth, so the strength changes while the globe grows, never as it turns.
     */
    fun showShade(
        from: Int,
        to: Int,
        progress: Double,
    ) {
        if (progress >= 1.0) shadeLevel = to
        val shown = surfaceMaterial ?: return
        surface?.setRelief(shown, shadeAt(from, to, progress))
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

    /** Re-encodes the terrain's data as sRGB or not (DBG `relief_data_srgb`, D48), until the textures change. Main thread. */
    fun setDataSrgb(on: Boolean) {
        val shown = surfaceMaterial ?: return
        surface?.setDataSrgb(shown, on)
    }

    /** Shows the relief strength of the level shown again (DBG `relief_shade` changed it). Main thread. */
    fun refreshShade() = showShade(shadeLevel, shadeLevel, 1.0)

    /** Whether the globe wears the sharp relief (D48), whose strength is per level, or t0's one strength. */
    val reliefSharp: Boolean get() = textures?.reliefSharp == true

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
        textures?.release()
        textures = null
        resources.forEach { runCatching { it.close() } }
        resources.clear()
    }

    /**
     * The terrain globe (always), and t0's imagery and terrain texture bitmaps only where the sharp textures are
     * missing (D48): the joined 4096 × 2048 bitmap alone is 32 MiB of the SDK's image pool.
     */
    private fun prepareShape(): Shape {
        val source = terrain()
        val world = source?.let { runCatching { it.world() }.onFailure { e -> GhLog.evt("terrain_failed", "reason" to e.javaClass.simpleName) }.getOrNull() }
        // The terrain globe (D46): without terrain, a plain sphere on the same grid.
        val globeHeights = world?.let { GlobeHeights(it) }
        val globe = TerrainGlobeBuilder.build(globeHeights, geometry.r0M, relief.rise)
        return Shape(MeshFactory.model(globe.mesh), globe, globeHeights, world, source?.rampStops.orEmpty())
    }

    /** The terrain globe's shape and its world terrain, built while the sharp textures load. */
    private class Shape(val model: MeshModel, val globe: TerrainGlobe, val heights: GlobeHeights?, val world: HeightField?, val rampStops: List<RampStop>) {
        fun withTextures(
            sharp: SharpTextures.Loaded,
            t0: Pair<Bitmap?, Bitmap?>,
        ) = Prepared(t0.first, model, globe, heights, t0.second, rampStops, sharp)
    }

    /** t0's joined imagery and its world terrain's texture (D45), each only when asked for. Off the main thread. */
    private fun prepareTextures(
        t0Imagery: Boolean,
        t0Relief: Boolean,
        world: HeightField? = if (t0Relief) terrain()?.let { runCatching { it.world() }.getOrNull() } else null,
    ): Pair<Bitmap?, Bitmap?> {
        val bitmap =
            if (t0Imagery) {
                val start = SystemClock.elapsedRealtime()
                joined(Hemisphere.entries.map { basemap.hemisphere(it) }).also {
                    GhLog.evt("basemap_ready", "source" to basemap.sourceName, "ms" to SystemClock.elapsedRealtime() - start)
                }
            } else {
                null
            }
        // The world terrain's texture (D45): its slopes and codes over the same 360° × 180° as the imagery.
        val terrainBitmap =
            if (t0Relief) world?.let { Bitmap.createBitmap(TerrainSlopes.texture(it, ReliefConfig.SLOPE_MAX_WORLD), it.width, it.height, Bitmap.Config.ARGB_8888) } else null
        return bitmap to terrainBitmap
    }

    /** The hemisphere bitmaps side by side, west then east: the 360° × 180° texture the globe samples (D26). */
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
        val bitmap: Bitmap?,
        val model: MeshModel,
        val globe: TerrainGlobe,
        val heights: GlobeHeights?,
        val terrainBitmap: Bitmap?,
        val rampStops: List<RampStop>,
        val sharp: SharpTextures.Loaded,
    )

    private class CreatedResources(
        val mesh: MeshResource,
        val texture: TextureResource?,
        val terrain: TextureResource?,
        val meshMs: Double,
        val textureMs: Double,
    )

    /**
     * The textures the globe wears (D48): the [albedo] and the [terrain] (null without either relief), their sources, and
     * the t0 textures and bitmaps this assembler made and must close; the sharp ones belong to SharpTextures.
     */
    private class Textures(
        val albedo: TextureResource,
        val terrain: TextureResource?,
        val reliefSharp: Boolean,
        val imagerySource: String,
        val reliefSource: String,
        private val owned: List<TextureResource>,
        private val bitmaps: List<Bitmap>,
    ) {
        fun release() {
            owned.forEach { runCatching { it.close() } }
            bitmaps.forEach { it.recycle() }
        }

        companion object {
            fun of(
                sharp: SharpTextures.Loaded,
                created: CreatedResources,
                prepared: Prepared,
                t0Name: String,
            ): Textures = of(sharp, created.texture, created.terrain, prepared.bitmap, prepared.terrainBitmap, t0Name)

            fun of(
                sharp: SharpTextures.Loaded,
                t0Texture: TextureResource?,
                t0Terrain: TextureResource?,
                t0Bitmap: Bitmap?,
                t0TerrainBitmap: Bitmap?,
                t0Name: String,
            ): Textures {
                val albedo = sharp.imagery ?: checkNotNull(t0Texture) { "neither the sharp imagery nor t0's" }
                val terrain = sharp.relief ?: t0Terrain
                return Textures(
                    albedo = albedo,
                    terrain = terrain,
                    reliefSharp = sharp.relief != null,
                    imagerySource = if (sharp.imagery != null) SOURCE_SHARP else t0Name,
                    reliefSource = if (sharp.relief != null) SOURCE_SHARP else if (t0Terrain != null) SOURCE_T0 else SOURCE_NONE,
                    owned = listOfNotNull(t0Texture, t0Terrain),
                    bitmaps = listOfNotNull(t0Bitmap, t0TerrainBitmap),
                )
            }
        }
    }

    private companion object {
        const val NANOS_PER_MS = 1_000_000.0
        const val MESH_NAME = "globe_terrain"
        const val AXES = 3
        const val QUAT = 4

        const val SOURCE_SHARP = "sharp"
        const val SOURCE_T0 = "t0"
        const val SOURCE_NONE = "none"

        /** The view's +z, toward the viewer: the oceans' view direction is it in the globe frame (D47). */
        val VIEW_AXIS = Vec3(0.0, 0.0, 1.0)

        fun rotationFor(focus: LatLon): SdkQuat {
            val q = GlobeMath.orientation(focus)
            return SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat())
        }
    }
}
