package com.uaybalam.globehop.ecs

import android.graphics.Bitmap
import android.os.SystemClock
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.Resource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.mesh.CapMeshBuilder
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What one cap build produced, for `globe_level_ready`: [mainMs] is the cap entities' main-thread time (TECH-07). */
class CapStats(val triangles: Int, val mainMs: Double)

/**
 * One cap level's detail patch at one focus (SP-06, FR-09, FR-18, zoom-3d): [root] holds the cap entity, the lens
 * mesh textured from the basemap's region, in view coordinates for [focus]. Since D42 it's imagery only: the level's
 * dots, labels, pins and ring live under its marker root in the globe frame, so a drag never waits for them.
 * LevelDirector hangs the root under L0Group so the patch rides the grown globe, and disposes the group once it's
 * replaced. The patch has no collider: taps land on GlobeAssembler's hit sphere. The region bitmap, mesh and texture
 * are made off the main thread; entities on Main. `cap_build level prep_ms resources_ms` splits the build's time for
 * PERF-03. Main thread.
 */
class CapGroup private constructor(
    val level: Int,
    val focus: LatLon,
    val root: Entity,
    private val cap: Entity,
    private val resources: List<Resource>,
    private val bitmap: Bitmap,
    val stats: CapStats,
) {
    /** True for the cap entity. */
    fun contains(entity: Entity): Boolean = entity === cap

    /** Destroys the entities and releases the mesh, the texture and the region bitmap. */
    fun dispose() {
        root.destroy()
        resources.forEach { runCatching { it.close() } }
        bitmap.recycle()
    }

    private class Prepared(val bitmap: Bitmap, val model: MeshModel, val triangles: Int)

    companion object {
        suspend fun build(
            geometry: GlobeGeometry,
            basemap: BasemapSource,
            level: Int,
            focus: LatLon,
        ): CapGroup {
            val startNs = SystemClock.elapsedRealtimeNanos()
            val prepared = withContext(Dispatchers.Default) { prepare(geometry, basemap, level, focus) }
            val preparedNs = SystemClock.elapsedRealtimeNanos()
            val (mesh, texture) =
                MeshFactory.offMain {
                    MeshFactory.resource(prepared.model, "cap_l$level") to TextureResource.create(prepared.bitmap)
                }

            val mainStartNs = SystemClock.elapsedRealtimeNanos()
            val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColorTexture(texture) }
            val cap = Entity().apply { components.set(ModelComponent(mesh, material)) }
            val root = Entity().apply { addChild(cap) }
            val mainMs = (SystemClock.elapsedRealtimeNanos() - mainStartNs) / NANOS_PER_MS
            GhLog.evt(
                "cap_build",
                "level" to level,
                "prep_ms" to (preparedNs - startNs) / NANOS_PER_MS,
                "resources_ms" to (mainStartNs - preparedNs) / NANOS_PER_MS,
            )
            return CapGroup(level, focus, root, cap, listOf(mesh, texture), prepared.bitmap, CapStats(prepared.triangles, mainMs))
        }

        /** The region texture (FR-18) and the lens mesh with UVs into it (FR-09). Off the main thread. */
        private fun prepare(geometry: GlobeGeometry, basemap: BasemapSource, level: Int, focus: LatLon): Prepared {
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
            val data = CapMeshBuilder.build(level, focus, region.box, geometry)
            return Prepared(region.bitmap, MeshFactory.model(data), data.triangleCount)
        }

        private const val NANOS_PER_MS = 1_000_000.0
    }
}
