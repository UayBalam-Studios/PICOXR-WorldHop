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
import com.uaybalam.globehop.core.globe.VisibleSet
import com.uaybalam.globehop.core.mesh.DotMeshBuilder

/**
 * A level's airport dots (FR-13, UI-11): one unlit mesh entity per tier the level shows, under the frame's parent,
 * never one entity per airport (D-16). When From or To changes, the meshes are rebuilt without them (they get pins)
 * on Dispatchers.Default, and only the swap happens on Main. A tier with no dot (a cap over the ocean) is hidden.
 * Main thread.
 */
class DotsAssembler(private val geometry: GlobeGeometry) {
    private class TierDots(val entity: Entity, var mesh: MeshResource)

    private class Built(val mesh: MeshResource?, val dots: Int, val triangles: Int)

    private val tiers = mutableMapOf<Tier, TierDots>()
    private var shownWithout: Set<String>? = null

    /** How many dots the meshes show, for `globe_level_ready dots`. */
    var dots = 0
        private set

    var triangles = 0
        private set

    /** Shows every airport of the level's tiers in [frame] except [exclude]; returns the meshes' triangle count. */
    suspend fun show(frame: MarkerFrame, index: AirportIndex, exclude: Set<String>): Int {
        if (exclude == shownWithout) return triangles
        val shown = Tier.entries.filter { VisibleSet.shows(frame.level, it) }
        val built =
            MeshFactory.offMain {
                shown.associateWith { tier ->
                    val data =
                        if (frame.isCap) {
                            DotMeshBuilder.cap(index, tier, frame.level, frame.focus, exclude, geometry)
                        } else {
                            DotMeshBuilder.l0(index, tier, exclude, geometry)
                        }
                    // The SDK gets no empty meshes: an empty tier is hidden instead.
                    val mesh = if (data.vertexCount == 0) null else MeshFactory.resource(MeshFactory.model(data), "dots_${tier.name.lowercase()}")
                    Built(mesh, data.vertexCount / DotMeshBuilder.VERTICES_PER_DOT, data.triangleCount)
                }
            }
        for ((tier, next) in built) {
            val current = tiers[tier]
            val mesh = next.mesh
            when {
                mesh == null -> current?.entity?.enabled = false
                current == null -> {
                    val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(color4(colorOf(tier))) }
                    val entity = Entity().apply { components.set(ModelComponent(mesh, material)) }
                    frame.parent.addChild(entity)
                    tiers[tier] = TierDots(entity, mesh)
                }
                else -> {
                    current.entity.components[ModelComponent::class.java]?.mesh = mesh
                    current.entity.enabled = true
                    current.mesh.close()
                    current.mesh = mesh
                }
            }
        }
        shownWithout = exclude
        dots = built.values.sumOf { it.dots }
        triangles = built.values.sumOf { it.triangles }
        return triangles
    }

    fun dispose() {
        for (tier in tiers.values) {
            tier.entity.destroy()
            tier.mesh.close()
        }
        tiers.clear()
        shownWithout = null
        dots = 0
        triangles = 0
    }

    private fun colorOf(tier: Tier): Int =
        when (tier) {
            Tier.T1 -> GlobeVisualConfig.DOT_T1
            Tier.T2 -> GlobeVisualConfig.DOT_T2
            Tier.T3 -> GlobeVisualConfig.DOT_T3
        }
}
