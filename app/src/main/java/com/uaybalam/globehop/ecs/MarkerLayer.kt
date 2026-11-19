package com.uaybalam.globehop.ecs

import android.content.Context
import android.os.SystemClock
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.Material
import com.pico.spatial.core.ecs.resource.MeshResource
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.mesh.DotMeshBuilder
import com.uaybalam.globehop.core.mesh.GlyphLabelBuilder
import com.uaybalam.globehop.core.mesh.LabelKind
import com.uaybalam.globehop.core.mesh.LabelPlanner
import com.uaybalam.globehop.core.mesh.LabelRequest
import com.uaybalam.globehop.core.mesh.MeshData
import com.uaybalam.globehop.core.settings.LabelScale
import com.uaybalam.globehop.core.terrain.TerrainLift
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** What a level's marker layer is built for: the trip's airports (they get pins, not dots), the ring and the label size. */
data class LayerInputs(val from: String?, val to: String?, val ring: RingMarker?, val labelScale: LabelScale)

/**
 * One level's airport dots and IATA labels (FR-13, FR-14, D42): `:core`'s DotMeshBuilder and LabelPlanner over the
 * whole sphere, as one mesh (the dots, then the labels, so labels draw on top) with the fade material, under the
 * level's marker root. MarkerFade fades each by its airport's angle from the focus, so turning the globe rebuilds
 * nothing; the layer rebuilds off the main thread only when its [LayerInputs] change (the swap happens on Main). The
 * labels keep clear of the trip's labels, pins and ring, planned here as LabelAssembler plans them. At a level that
 * rises (D45) the layer keeps its unlifted mesh and each vertex's stand (`:core`'s TerrainLift: a label and its dot
 * share one), and shows a copy lifted for the patch's focus ([relift], when the patch moves); the lift fades out
 * with the patch, so markers off it stay on the sphere. `labels_planned level count dropped`, `marker_layer_ready level
 * dots labels tris ms reason` and `marker_lift level lat lon ms`. Main thread.
 */
class MarkerLayer(private val context: Context, val level: Int, private val geometry: GlobeGeometry) {
    private var entity: Entity? = null
    private var mesh: MeshResource? = null
    private val updates = Mutex()

    /** The unlifted mesh and each vertex's stand (D45), at a level that rises with terrain; else null. */
    private var base: MeshData? = null
    private var stands: TerrainLift.VertexStands? = null

    /** The lift the shown mesh was made for. */
    private var shownLift: MarkerLift = MarkerLift.NONE

    /** The inputs the shown mesh was built for; null before the first build. */
    var builtFor: LayerInputs? = null
        private set

    var dots = 0
        private set

    var labels = 0
        private set

    var triangles = 0
        private set

    private class Built(
        val data: MeshData,
        val stands: TerrainLift.VertexStands?,
        val mesh: MeshResource?,
        val dots: Int,
        val labels: Int,
        val dropped: Int,
        val triangles: Int,
    )

    /**
     * Builds the layer for [inputs] under [parent] unless it already shows them, lifted by [lift]; [reason] goes to
     * `marker_layer_ready`. With the same inputs and a new lift it only [relift]s.
     */
    suspend fun show(parent: Entity, index: AirportIndex, atlas: MarkerAtlas, material: Material, inputs: LayerInputs, reason: String, lift: MarkerLift = MarkerLift.NONE) =
        updates.withLock {
            if (inputs == builtFor) {
                liftLocked(lift)
                return@withLock
            }
            val start = SystemClock.elapsedRealtime()
            val built = MeshFactory.offMain { build(index, atlas, inputs, lift) }
            GhLog.evt("labels_planned", "level" to level, "count" to built.labels, "dropped" to built.dropped)
            swap(parent, material, built.mesh)
            base = if (built.stands != null) built.data else null
            stands = built.stands
            shownLift = lift
            builtFor = inputs
            dots = built.dots
            labels = built.labels
            triangles = built.triangles
            GhLog.evt(
                "marker_layer_ready",
                "level" to level,
                "dots" to dots,
                "labels" to labels,
                "tris" to triangles,
                "ms" to SystemClock.elapsedRealtime() - start,
                "reason" to reason,
            )
        }

    /** Shows the layer lifted for [lift] (D45: the patch moved, or the rise changed); nothing to do at a flat level. */
    suspend fun relift(lift: MarkerLift) = updates.withLock { liftLocked(lift) }

    private suspend fun liftLocked(lift: MarkerLift) {
        val data = base ?: return
        val perVertex = stands ?: return
        if (lift == shownLift) return
        val start = SystemClock.elapsedRealtime()
        val next = MeshFactory.offMain { MeshFactory.resource(MeshFactory.model(lifted(data, perVertex, lift)), "markers_l$level") }
        val current = entity ?: return
        swap(current.getParent() ?: return, current.components[ModelComponent::class.java]?.materials?.get(0) ?: return, next)
        shownLift = lift
        GhLog.evt("marker_lift", "level" to level, "lat" to lift.focus?.lat, "lon" to lift.focus?.lon, "ms" to SystemClock.elapsedRealtime() - start)
    }

    /** [data] with every vertex out along its normal by its marker's lift for [lift]'s focus. Off the main thread. */
    private fun lifted(data: MeshData, perVertex: TerrainLift.VertexStands, lift: MarkerLift): MeshData {
        val focus = lift.focus ?: return data
        val positions = FloatArray(data.positions.size)
        TerrainLift.relift(data, perVertex, GlobeMath.unit(focus), level, geometry, positions, lift.rise)
        return MeshData(positions, data.normals, data.uvs, data.indices)
    }

    /** Shows [next] on the layer's entity (made under [parent] the first time) and closes the mesh it replaces. */
    private fun swap(parent: Entity, material: Material, next: MeshResource?) {
        val current = entity
        when {
            // The SDK takes no empty meshes: an empty layer is hidden instead.
            next == null -> current?.enabled = false
            current == null -> entity = Entity().apply { components.set(ModelComponent(next, material)) }.also { parent.addChild(it) }
            else -> {
                current.components[ModelComponent::class.java]?.mesh = next
                current.enabled = true
            }
        }
        mesh?.let { old -> if (old !== next) runCatching { old.close() } }
        mesh = next
    }

    /** Swaps the layer's material: the fade, or the unfaded fallback (DBG `fade off`). Both are global, so neither closes. */
    fun setMaterial(material: Material) {
        entity?.components?.get(ModelComponent::class.java)?.materials?.set(0, material)
    }

    fun dispose() {
        entity?.destroy()
        entity = null
        mesh?.let { runCatching { it.close() } }
        mesh = null
        base = null
        stands = null
        shownLift = MarkerLift.NONE
        builtFor = null
        dots = 0
        labels = 0
        triangles = 0
    }

    /**
     * The dots and the labels for [inputs], each vertex's stand where the level rises with terrain (D45), then
     * their SDK mesh, lifted by [lift]. Off the main thread.
     */
    private fun build(index: AirportIndex, atlas: MarkerAtlas, inputs: LayerInputs, lift: MarkerLift): Built {
        val exclude = setOfNotNull(inputs.from, inputs.to)
        val dotMesh = DotMeshBuilder.layer(index, level, exclude, atlas.sprites, geometry)
        val scale = inputs.labelScale.factor
        val fromRequest = inputs.from?.let(index::get)?.let { LabelRequest(KEY_FROM, LabelKind.FROM, atlas.textWidthEm(context.getString(R.string.label_from, it.iata)), it.latLon) }
        val toRequest = inputs.to?.let(index::get)?.let { LabelRequest(KEY_TO, LabelKind.TO, atlas.textWidthEm(context.getString(R.string.label_to, it.iata)), it.latLon) }
        val ringAirport = inputs.ring?.let { index[it.iata] }
        val ringRequest = ringAirport?.let { LabelRequest(KEY_RING, LabelKind.RING, atlas.textWidthEm(checkNotNull(inputs.ring).text), it.latLon) }
        val trip = LabelPlanner.planTrip(level, fromRequest, toRequest, geometry, scale, route = null, ring = ringRequest)
        val requests = LabelPlanner.globeRequests(index, level, exclude + setOfNotNull(ringAirport?.iata), atlas::widthEm)
        val plan = LabelPlanner.planGlobe(level, requests, trip, listOfNotNull(fromRequest, toRequest), ringRequest, geometry, scale)
        val data = MeshData.concat(dotMesh, GlyphLabelBuilder.build(plan.labels, atlas))
        val world = lift.world
        val perVertex =
            if (world == null || data.vertexCount == 0 || !TerrainLift.rises(level, lift.rise)) {
                null
            } else {
                // A label's letters and its dot share one height, reaching past the label's far corner.
                val reach = plan.labels.associate { key(GlobeMath.unit(it.request.at)) to TerrainLift.labelReachDeg(it) }
                TerrainLift.vertexStands(data) { n -> TerrainLift.stand(world, GlobeMath.latLonOf(n), level, reach[key(n)] ?: 0.0) }
            }
        val shown = if (perVertex != null) lifted(data, perVertex, lift) else data
        val resource = if (data.vertexCount == 0) null else MeshFactory.resource(MeshFactory.model(shown), "markers_l$level")
        return Built(data, perVertex, resource, dotMesh.vertexCount / DotMeshBuilder.VERTICES_PER_DOT, plan.labels.size, plan.dropped, data.triangleCount)
    }

    /** A marker's direction as its mesh normal floats: how the lift finds a vertex's label. */
    private fun key(n: com.uaybalam.globehop.core.math.Vec3) = Triple(n.x.toFloat(), n.y.toFloat(), n.z.toFloat())

    private companion object {
        const val KEY_FROM = "from"
        const val KEY_TO = "to"
        const val KEY_RING = "ring"
    }
}
