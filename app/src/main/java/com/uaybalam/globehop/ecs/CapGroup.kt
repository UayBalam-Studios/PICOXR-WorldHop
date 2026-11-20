package com.uaybalam.globehop.ecs

import android.graphics.Bitmap
import android.os.SystemClock
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.Resource
import com.pico.spatial.core.ecs.resource.ShaderGraphMaterial
import com.pico.spatial.core.ecs.resource.TextureResource
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.mesh.PatchDrape
import com.uaybalam.globehop.core.mesh.TerrainGlobe
import com.uaybalam.globehop.core.terrain.TerrainSlopes
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.data.basemap.TerrainSource
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What one cap build produced, for `globe_level_ready`: [mainMs] is the cap entities' main-thread time (TECH-07). */
class CapStats(val triangles: Int, val mainMs: Double)

/**
 * One cap level's detail patch at one focus (SP-06, FR-09, FR-18, zoom-3d, D45, D46): [root] holds the cap entity,
 * `:core`'s PatchDrape mesh, the terrain globe's triangles round the focus split finer and scaled onto R_k in the globe
 * frame (so it has the globe's relief, just above it), textured from the basemap's region and shaded by the region
 * terrain's slopes through its own GlobeSurface instance (the unlit material without it, or with DBG `relief off`). Since D42 it's imagery only: the level's dots, labels, pins and ring
 * live under its marker root, so a drag never waits for them. LevelDirector hangs the root under L0Group so the patch
 * rides the grown globe, and disposes the group once it's replaced, which returns its surface instance to the pool.
 * The patch has no collider: taps land on GlobeAssembler's hit sphere. The region bitmaps, mesh and textures are made
 * off the main thread; entities on Main. `cap_build level prep_ms resources_ms terrain_ms tris rise_max_mm` splits the
 * build's time for PERF-03. Main thread.
 */
class CapGroup private constructor(
    val level: Int,
    val focus: LatLon,
    val root: Entity,
    private val cap: Entity,
    private val resources: List<Resource>,
    private val bitmaps: List<Bitmap>,
    private val look: SurfaceLook,
    private val shaded: ShaderGraphMaterial?,
    private val surface: SurfaceMaterial?,
    val stats: CapStats,
) {
    /** True for the cap entity. */
    fun contains(entity: Entity): Boolean = entity === cap

    /** GlobeSurface when [on] and it loaded, else the unlit material (DBG `relief`). */
    fun setRelief(on: Boolean) = look.set(on, listOf(cap))

    /** This level's slope strength (DBG `relief_shade`). */
    fun setShade(relief: Double) {
        val shown = shaded ?: return
        surface?.setRelief(shown, relief)
    }

    /** Destroys the entities, returns the surface instance to the pool, and releases the mesh, the textures and the bitmaps. */
    fun dispose() {
        root.destroy()
        shaded?.let { surface?.release(it) }
        resources.forEach { runCatching { it.close() } }
        bitmaps.forEach { it.recycle() }
    }

    private class Prepared(val bitmap: Bitmap, val terrainBitmap: Bitmap?, val model: MeshModel, val triangles: Int, val riseMaxM: Double, val terrainMs: Long)

    companion object {
        suspend fun build(
            geometry: GlobeGeometry,
            basemap: BasemapSource,
            terrain: () -> TerrainSource?,
            surface: SurfaceMaterial?,
            relief: ReliefTuning,
            level: Int,
            focus: LatLon,
            globe: TerrainGlobe,
        ): CapGroup {
            val startNs = SystemClock.elapsedRealtimeNanos()
            val prepared = withContext(Dispatchers.Default) { prepare(geometry, basemap, terrain(), globe, level, focus) }
            val preparedNs = SystemClock.elapsedRealtimeNanos()
            val (mesh, textures) =
                MeshFactory.offMain {
                    MeshFactory.resource(prepared.model, "cap_l$level") to
                        (TextureResource.create(prepared.bitmap) to prepared.terrainBitmap?.let { TextureResource.create(it) })
                }
            val (albedo, terrainTexture) = textures
            val shaded = terrainTexture?.let { surface?.acquire() }

            val mainStartNs = SystemClock.elapsedRealtimeNanos()
            if (shaded != null && terrainTexture != null) surface?.configure(shaded, albedo, terrainTexture, relief.shade[level], ReliefConfig.SLOPE_MAX_REGION)
            val look = SurfaceLook(albedo, shaded)
            val cap = Entity().apply { components.set(ModelComponent(mesh, look.first(relief.on))) }
            val root = Entity().apply { addChild(cap) }
            val mainMs = (SystemClock.elapsedRealtimeNanos() - mainStartNs) / NANOS_PER_MS
            GhLog.evt(
                "cap_build",
                "level" to level,
                "prep_ms" to (preparedNs - startNs) / NANOS_PER_MS,
                "resources_ms" to (mainStartNs - preparedNs) / NANOS_PER_MS,
                "terrain_ms" to prepared.terrainMs,
                "tris" to prepared.triangles,
                "rise_max_mm" to "%.2f".format(java.util.Locale.ROOT, prepared.riseMaxM * MM_PER_M),
                "shaded" to (shaded != null),
            )
            return CapGroup(
                level,
                focus,
                root,
                cap,
                listOfNotNull(mesh, albedo, terrainTexture),
                listOfNotNull(prepared.bitmap, prepared.terrainBitmap),
                look,
                shaded,
                surface,
                CapStats(prepared.triangles, mainMs),
            )
        }

        /**
         * The region texture (FR-18), the region's terrain texture for the shading (D45), and the patch draped on
         * [globe] with UVs into them (FR-09, D46). Off the main thread.
         */
        private fun prepare(geometry: GlobeGeometry, basemap: BasemapSource, terrain: TerrainSource?, globe: TerrainGlobe, level: Int, focus: LatLon): Prepared {
            val start = SystemClock.elapsedRealtime()
            val box = RegionBox.of(focus, level)
            val region = basemap.region(box, level)
            GhLog.evt(
                "region_texture_composed",
                "level" to level,
                "tiles" to region.tiles,
                "w" to region.bitmap.width,
                "h" to region.bitmap.height,
                "ms" to SystemClock.elapsedRealtime() - start,
            )
            val terrainStart = SystemClock.elapsedRealtime()
            val field = terrain?.let { source -> runCatching { source.region(region.box) }.onFailure { e -> GhLog.evt("terrain_failed", "reason" to e.javaClass.simpleName) }.getOrNull() }
            val terrainBitmap = field?.let { Bitmap.createBitmap(TerrainSlopes.texture(it, ReliefConfig.SLOPE_MAX_REGION), it.width, it.height, Bitmap.Config.ARGB_8888) }
            val patch = PatchDrape.build(level, focus, globe, region.box, geometry)
            val terrainMs = SystemClock.elapsedRealtime() - terrainStart
            return Prepared(region.bitmap, terrainBitmap, MeshFactory.model(patch.mesh), patch.mesh.triangleCount, patch.riseMaxM, terrainMs)
        }

        private const val NANOS_PER_MS = 1_000_000.0
        private const val MM_PER_M = 1000.0
    }
}
