package com.uaybalam.worldhop.ecs

import android.content.Context
import android.graphics.Bitmap
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.l10n.UiLanguage
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.mesh.LabelKind
import com.uaybalam.worldhop.core.mesh.LabelPlan
import com.uaybalam.worldhop.core.mesh.LabelPlanner
import com.uaybalam.worldhop.core.mesh.LabelQuadBuilder
import com.uaybalam.worldhop.core.mesh.LabelRequest
import com.uaybalam.worldhop.core.mesh.RouteLabel
import com.uaybalam.worldhop.core.terrain.TerrainLift
import com.uaybalam.worldhop.log.GhLog

/**
 * A level's trip labels (FR-14): "FROM · TIJ" and "TO · CUN", the landmark preview ring's chip ("Seattle · SEA", D43),
 * and at the Globe level the route's label (FR-17), planned by `:core`'s LabelPlanner on the level's sphere in the
 * globe frame (D42), drawn into this assembler's LabelAtlas, and shown as one mesh under the level's marker root with a
 * TRANSPARENT unlit material (Phase 1's blend probe). The IATA labels are the level's MarkerLayer. Rebuilt off the main
 * thread when From, To, the ring, the route or the Settings label size (UI-13) changes; the swap happens on Main.
 * Main thread.
 */
class LabelAssembler(context: Context, private val geometry: GlobeGeometry, language: UiLanguage = UiLanguage.EN) {
    private val atlas = LabelAtlas(context, language)
    private val fromFormat = context.getString(R.string.label_from)
    private val toFormat = context.getString(R.string.label_to)

    private var entity: Entity? = null
    private var material: UnlitMaterial? = null
    private var mesh: MeshResource? = null
    private var texture: TextureResource? = null
    private var bitmap: Bitmap? = null

    /** How many labels the mesh shows, for `globe_level_ready labels`. */
    var count = 0
        private set

    var triangles = 0
        private set

    private class Built(val mesh: MeshResource, val texture: TextureResource, val bitmap: Bitmap, val triangles: Int)

    /**
     * Shows [frame]'s labels for [from] and [to] at [labelScale] (FR-14), the [ring]'s chip (D43), plus the [route]'s
     * label at L0 (FR-17); returns the mesh's triangle count.
     */
    suspend fun show(
        frame: MarkerFrame,
        index: AirportIndex,
        from: Airport?,
        to: Airport?,
        labelScale: Double,
        route: RouteMarker? = null,
        ring: RingMarker? = null,
        lift: MarkerLift = MarkerLift.NONE,
    ): Int {
        val texts = LinkedHashMap<String, String>()
        from?.let { texts[KEY_FROM] = String.format(fromFormat, it.iata) }
        to?.let { texts[KEY_TO] = String.format(toFormat, it.iata) }
        route?.let { texts[KEY_ROUTE] = it.text }
        route?.price?.let { texts[KEY_ROUTE_PRICE] = it }
        val ringAirport = ring?.let { index[it.iata] }
        if (ring != null && ringAirport != null) texts[KEY_RING] = ring.text
        val (plan, built) =
            MeshFactory.offMain {
                val plan = lifted(plan(frame, from, to, route, ringAirport, texts, labelScale), frame.level, lift)
                plan to if (plan.labels.isEmpty()) null else build(plan, texts)
            }
        GhLog.evt("labels_planned", "level" to frame.level, "count" to plan.labels.size, "dropped" to plan.dropped)
        if (built == null) {
            entity?.enabled = false
            count = 0
            triangles = 0
            return 0
        }
        val shownMaterial = material ?: UnlitMaterial.create(BlendingMode.TRANSPARENT).also { material = it }
        shownMaterial.setBaseColorTexture(built.texture)
        val current = entity
        if (current == null) {
            entity = Entity().apply { components.set(ModelComponent(built.mesh, shownMaterial)) }.also { frame.parent.addChild(it) }
        } else {
            current.components[ModelComponent::class.java]?.mesh = built.mesh
            current.enabled = true
        }
        mesh?.close()
        texture?.close()
        bitmap?.recycle()
        mesh = built.mesh
        texture = built.texture
        bitmap = built.bitmap
        count = plan.labels.size
        triangles = built.triangles
        return built.triangles
    }

    /** [plan]'s labels raised with their airports by [lift] (D45); the route's label, at the Globe level, never is. */
    private fun lifted(plan: LabelPlan, level: Int, lift: MarkerLift): LabelPlan {
        if (lift.heights == null || lift.rise <= 0.0) return plan
        return plan.copy(
            labels =
                plan.labels.map { label ->
                    val up = if (label.request.kind == LabelKind.ROUTE) 0.0 else lift.liftM(label.request.at, level, geometry, TerrainLift.labelReachDeg(label))
                    if (up == 0.0) label else label.copy(center = label.center + GlobeMath.unit(label.request.at) * up)
                },
        )
    }

    /** Draws [plan]'s labels into the atlas and builds their mesh; IATA labels show their code. Off the main thread. */
    private fun build(plan: LabelPlan, texts: Map<String, String>): Built {
        val drawn = atlas.draw(plan.labels.associate { it.request.key to (texts[it.request.key] ?: it.request.key) })
        val data = LabelQuadBuilder.build(plan.labels, drawn.cells)
        return Built(
            mesh = MeshFactory.resource(MeshFactory.model(data), MESH_NAME),
            texture = TextureResource.create(drawn.bitmap),
            bitmap = drawn.bitmap,
            triangles = data.triangleCount,
        )
    }

    /**
     * The trip's labels on [frame]'s level (D42: every level's in the globe frame on its sphere): From, To, the ring's
     * chip, and at the Globe level the route's label and fare. The level's IATA labels are its MarkerLayer's.
     */
    private fun plan(
        frame: MarkerFrame,
        from: Airport?,
        to: Airport?,
        route: RouteMarker?,
        ring: Airport?,
        texts: Map<String, String>,
        labelScale: Double,
    ): LabelPlan {
        fun request(key: String, kind: LabelKind, airport: Airport?): LabelRequest? =
            airport?.let { LabelRequest(key, kind, atlas.widthEm(texts.getValue(key)), it.latLon) }

        val routeLabel =
            route?.takeIf { frame.level == 0 }?.let {
                val price = it.price?.let { text -> LabelRequest(KEY_ROUTE_PRICE, LabelKind.ROUTE, atlas.widthEm(text), it.midpoint) }
                RouteLabel(LabelRequest(KEY_ROUTE, LabelKind.ROUTE, atlas.widthEm(it.text), it.midpoint), it.apexM, price)
            }
        val fromLabel = request(KEY_FROM, LabelKind.FROM, from)
        val toLabel = request(KEY_TO, LabelKind.TO, to)
        val ringLabel = request(KEY_RING, LabelKind.RING, ring)
        return LabelPlan(LabelPlanner.planTrip(frame.level, fromLabel, toLabel, geometry, labelScale, routeLabel, ringLabel), dropped = 0)
    }

    fun dispose() {
        entity?.destroy()
        entity = null
        mesh?.close()
        mesh = null
        texture?.close()
        texture = null
        bitmap?.recycle()
        bitmap = null
        material = null
        count = 0
        triangles = 0
    }

    private companion object {
        const val KEY_FROM = "from"
        const val KEY_TO = "to"
        const val KEY_ROUTE = "route"
        const val KEY_ROUTE_PRICE = "route_price"
        const val KEY_RING = "ring"
        const val MESH_NAME = "labels"
    }
}
