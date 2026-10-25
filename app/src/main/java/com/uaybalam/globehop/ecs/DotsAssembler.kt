package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.uaybalam.globehop.config.GlobeVisualConfig
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.mesh.DotMeshBuilder

/**
 * The Globe level's T1 dots (FR-13, UI-11): one unlit mesh entity under L0Group, never one entity per airport
 * (D-16). When From or To changes, the mesh is rebuilt without them (they get pins) on Dispatchers.Default, and only
 * the swap happens on Main. Main thread.
 */
class DotsAssembler(private val geometry: GlobeGeometry) {
    private var entity: Entity? = null
    private var mesh: MeshResource? = null
    private var shownWithout: Set<String>? = null
    private var triangles = 0

    /** Shows every T1 airport except [exclude]; returns the mesh's triangle count. */
    suspend fun show(globe: GlobeHandle, index: AirportIndex, exclude: Set<String>): Int {
        if (exclude == shownWithout && entity != null) return triangles
        val (resource, count) =
            MeshFactory.offMain {
                val data = DotMeshBuilder.l0(index, Tier.T1, exclude, geometry)
                MeshFactory.resource(MeshFactory.model(data), MESH_NAME) to data.triangleCount
            }
        val current = entity
        if (current == null) {
            val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(color4(GlobeVisualConfig.DOT_T1)) }
            entity = Entity().apply { components.set(ModelComponent(resource, material)) }.also { globe.l0Group.addChild(it) }
        } else {
            current.components[ModelComponent::class.java]?.mesh = resource
        }
        mesh?.close()
        mesh = resource
        shownWithout = exclude
        triangles = count
        return count
    }

    fun dispose() {
        entity?.destroy()
        entity = null
        mesh?.close()
        mesh = null
        shownWithout = null
    }

    private companion object {
        const val MESH_NAME = "dots_t1"
    }
}
