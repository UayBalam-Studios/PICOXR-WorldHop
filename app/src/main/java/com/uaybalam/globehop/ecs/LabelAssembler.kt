package com.uaybalam.globehop.ecs

import android.content.Context
import android.graphics.Bitmap
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.globe.VisibleSet
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.mesh.LabelKind
import com.uaybalam.globehop.core.mesh.LabelPlan
import com.uaybalam.globehop.core.mesh.LabelPlanner
import com.uaybalam.globehop.core.mesh.LabelQuadBuilder
import com.uaybalam.globehop.core.mesh.LabelRequest
import com.uaybalam.globehop.core.mesh.RouteLabel
import com.uaybalam.globehop.log.GhLog

/**
 * A level's labels (FR-14): "FROM · TIJ" and "TO · CUN", plus the route's at L0 (FR-17) and the IATA labels at a
 * cap, planned by `:core`'s LabelPlanner, drawn into this assembler's LabelAtlas, and shown as one mesh under the
 * frame's parent with a TRANSPARENT unlit material (Phase 1's blend probe). At a cap the From/To labels show only
 * where the cap draws the airport. Rebuilt off the main thread when From, To, the route or the Settings label size
 * (UI-13) changes; the swap happens on Main. Main thread.
 */
class LabelAssembler(context: Context, private val geometry: GlobeGeometry) {
    private val atlas = LabelAtlas(context)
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
     * Shows [frame]'s labels for [from] and [to] at [labelScale] (FR-14), plus the [route]'s label at L0 (FR-17);
     * returns the mesh's triangle count.
     */
    suspend fun show(
        frame: MarkerFrame,
        index: AirportIndex,
        from: Airport?,
        to: Airport?,
        labelScale: Double,
        route: RouteMarker? = null,
    ): Int {
        val texts = LinkedHashMap<String, String>()
        from?.let { texts[KEY_FROM] = String.format(fromFormat, it.iata) }
        to?.let { texts[KEY_TO] = String.format(toFormat, it.iata) }
        route?.let { texts[KEY_ROUTE] = it.text }
        route?.price?.let { texts[KEY_ROUTE_PRICE] = it }
        val (plan, built) =
            MeshFactory.offMain {
                val plan = plan(frame, index, from, to, route, texts, labelScale)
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

    /** L0's From/To and route labels, or a cap's: From/To where the cap draws them, then the level's IATA labels. */
    private fun plan(
        frame: MarkerFrame,
        index: AirportIndex,
        from: Airport?,
        to: Airport?,
        route: RouteMarker?,
        texts: Map<String, String>,
        labelScale: Double,
    ): LabelPlan {
        fun request(key: String, kind: LabelKind, airport: Airport?): LabelRequest? =
            airport?.let { LabelRequest(key, kind, atlas.widthEm(texts.getValue(key)), it.latLon) }

        if (!frame.isCap) {
            val routeLabel =
                route?.let {
                    val price = it.price?.let { text -> LabelRequest(KEY_ROUTE_PRICE, LabelKind.ROUTE, atlas.widthEm(text), it.midpoint) }
                    RouteLabel(LabelRequest(KEY_ROUTE, LabelKind.ROUTE, atlas.widthEm(it.text), it.midpoint), it.apexM, price)
                }
            val fromLabel = request(KEY_FROM, LabelKind.FROM, from)
            val toLabel = request(KEY_TO, LabelKind.TO, to)
            return LabelPlan(LabelPlanner.planL0(fromLabel, toLabel, geometry, labelScale, routeLabel), dropped = 0)
        }
        fun drawn(airport: Airport?): Airport? =
            airport?.takeIf { VisibleSet.drawnOnCap(frame.level, GlobeMath.toView(frame.focus, GlobeMath.unit(it.latLon))) }
        val iata = LabelPlanner.iataRequests(index, frame.level, frame.focus, setOfNotNull(from?.iata, to?.iata), atlas::widthEm)
        return LabelPlanner.planCap(
            frame.level,
            frame.focus,
            request(KEY_FROM, LabelKind.FROM, drawn(from)),
            request(KEY_TO, LabelKind.TO, drawn(to)),
            iata,
            geometry,
            labelScale,
        )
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
        const val MESH_NAME = "labels"
    }
}
