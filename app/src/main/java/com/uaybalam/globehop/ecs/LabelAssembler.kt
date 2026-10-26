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
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.mesh.LabelKind
import com.uaybalam.globehop.core.mesh.LabelPlanner
import com.uaybalam.globehop.core.mesh.LabelQuadBuilder
import com.uaybalam.globehop.core.mesh.LabelRequest
import com.uaybalam.globehop.log.GhLog

/**
 * The Globe level's From/To labels (FR-14): "FROM · TIJ" and "TO · CUN" planned by `:core`'s LabelPlanner, drawn
 * into the LabelAtlas, and shown as one mesh under L0Group with a TRANSPARENT unlit material (Phase 1's blend
 * probe). Rebuilt off the main thread when From, To or the Settings label size (UI-13) changes; the swap happens on
 * Main. Main thread.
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

    private class Built(val mesh: MeshResource, val texture: TextureResource, val bitmap: Bitmap, val count: Int, val triangles: Int)

    /** Shows the labels for [from] and [to] at [labelScale] (FR-14); returns the mesh's triangle count. */
    suspend fun show(globe: GlobeHandle, from: Airport?, to: Airport?, labelScale: Double): Int {
        if (from == null && to == null) {
            entity?.enabled = false
            GhLog.evt("labels_planned", "level" to 0, "count" to 0, "dropped" to 0)
            return 0
        }
        val texts = LinkedHashMap<String, String>()
        from?.let { texts[KEY_FROM] = String.format(fromFormat, it.iata) }
        to?.let { texts[KEY_TO] = String.format(toFormat, it.iata) }
        val built =
            MeshFactory.offMain {
                val fromRequest = from?.let { LabelRequest(KEY_FROM, LabelKind.FROM, atlas.widthEm(texts.getValue(KEY_FROM)), it.latLon) }
                val toRequest = to?.let { LabelRequest(KEY_TO, LabelKind.TO, atlas.widthEm(texts.getValue(KEY_TO)), it.latLon) }
                val placed = LabelPlanner.planL0(fromRequest, toRequest, geometry, labelScale)
                val drawn = atlas.draw(texts)
                val data = LabelQuadBuilder.build(placed, drawn.cells)
                Built(
                    mesh = MeshFactory.resource(MeshFactory.model(data), MESH_NAME),
                    texture = TextureResource.create(drawn.bitmap),
                    bitmap = drawn.bitmap,
                    count = placed.size,
                    triangles = data.triangleCount,
                )
            }
        val shownMaterial = material ?: UnlitMaterial.create(BlendingMode.TRANSPARENT).also { material = it }
        shownMaterial.setBaseColorTexture(built.texture)
        val current = entity
        if (current == null) {
            entity = Entity().apply { components.set(ModelComponent(built.mesh, shownMaterial)) }.also { globe.l0Group.addChild(it) }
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
        GhLog.evt("labels_planned", "level" to 0, "count" to built.count, "dropped" to 0)
        return built.triangles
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
    }

    private companion object {
        const val KEY_FROM = "from"
        const val KEY_TO = "to"
        const val MESH_NAME = "labels"
    }
}
