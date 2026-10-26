package com.uaybalam.globehop.ecs

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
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
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.mesh.CapMeshBuilder
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.data.basemap.BasemapSource
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What one cap build produced, for `globe_level_ready`: [mainMs] is the cap entities' main-thread time (TECH-07). */
class CapStats(val triangles: Int, val dots: Int, val labels: Int, val mainMs: Double, val collider: String)

/**
 * One cap level at one focus (SP-06, FR-09, FR-18). [root] (identity rotation) holds the cap entity, with the lens
 * mesh textured from the basemap's region, an InteractableComponent and a static-mesh collider (a convex one when
 * the SDK refuses the static mesh; [CapStats.collider] says which), and the level's [markers]. LevelDirector
 * attaches the root under GlobeRoot, and disposes the group once it has faded out. The region bitmap, mesh,
 * texture and collider are made off the main thread; entities on Main. `cap_build level prep_ms resources_ms
 * markers_ms` splits the build's time for PERF-03. Main thread.
 */
class CapGroup private constructor(
    val level: Int,
    val focus: LatLon,
    val root: Entity,
    private val cap: Entity,
    val markers: LevelMarkers,
    private val resources: List<Resource>,
    private val bitmap: Bitmap,
    val stats: CapStats,
) {
    /** True for the cap entity, the cap's gesture target (SP-06). */
    fun contains(entity: Entity): Boolean = entity === cap

    /** Destroys the entities and releases the meshes, textures and the region bitmap. */
    fun dispose() {
        markers.dispose()
        root.destroy()
        resources.forEach { runCatching { it.close() } }
        bitmap.recycle()
    }

    private class Prepared(val bitmap: Bitmap, val model: MeshModel, val triangles: Int)

    companion object {
        suspend fun build(
            context: Context,
            geometry: GlobeGeometry,
            basemap: BasemapSource,
            index: AirportIndex,
            level: Int,
            focus: LatLon,
            from: String?,
            to: String?,
            labelScale: LabelScale,
        ): CapGroup {
            val startNs = SystemClock.elapsedRealtimeNanos()
            val prepared = withContext(Dispatchers.Default) { prepare(geometry, basemap, level, focus) }
            val preparedNs = SystemClock.elapsedRealtimeNanos()
            val (mesh, texture) =
                MeshFactory.offMain {
                    MeshFactory.resource(prepared.model, "cap_l$level") to TextureResource.create(prepared.bitmap)
                }
            val (shape, collider) = collider(mesh)

            val mainStartNs = SystemClock.elapsedRealtimeNanos()
            val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColorTexture(texture) }
            val cap =
                Entity().apply {
                    components.set(ModelComponent(mesh, material))
                    components.set(CollisionComponent(listOf(shape), PhysicsMaterialResource()))
                    components.set(InteractableComponent())
                }
            val root = Entity().apply { addChild(cap) }
            val mainMs = (SystemClock.elapsedRealtimeNanos() - mainStartNs) / NANOS_PER_MS

            val markersStartNs = SystemClock.elapsedRealtimeNanos()
            val markers = LevelMarkers(context, geometry, MarkerFrame(root, level, focus), index)
            val markerTriangles = markers.show(from, to, labelScale)
            GhLog.evt(
                "cap_build",
                "level" to level,
                "prep_ms" to (preparedNs - startNs) / NANOS_PER_MS,
                "resources_ms" to (mainStartNs - preparedNs) / NANOS_PER_MS,
                "markers_ms" to (SystemClock.elapsedRealtimeNanos() - markersStartNs) / NANOS_PER_MS,
            )
            val stats = CapStats(prepared.triangles + markerTriangles, markers.dotCount, markers.labelCount, mainMs, collider)
            return CapGroup(level, focus, root, cap, markers, listOf(mesh, texture, shape), prepared.bitmap, stats)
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

        /** The cap's collider (SP-06): a static mesh, or a convex mesh when the SDK refuses it. */
        private suspend fun collider(mesh: MeshResource): Pair<ShapeResource, String> =
            runCatching { MeshFactory.offMain { ShapeResource.createStaticMesh(mesh) } to "static" }
                .getOrElse { MeshFactory.offMain { ShapeResource.createConvexMesh(mesh) } to "convex" }

        private const val NANOS_PER_MS = 1_000_000.0
    }
}
