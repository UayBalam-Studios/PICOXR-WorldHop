package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.config.GlobeVisualConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.mesh.RingMeshBuilder
import com.pico.spatial.core.math.Quat as SdkQuat

/**
 * The ring around the landmark preview's airport (D43, board 22): a white ring in a translucent gold halo, `:core`'s
 * RingMeshBuilder annuli for the frame's level, made once (off the main thread) and moved in place. It stands like the
 * pins: in the globe frame on the level's sphere (D42), so the sphere hides it on the back. Hidden (disabled) without
 * a ring. Main thread.
 */
class RingAssembler(private val geometry: GlobeGeometry) {
    private var root: Entity? = null
    private var meshes: List<MeshResource> = emptyList()

    var triangles = 0
        private set

    /** Stands the ring on [airport], raised by [lift] (D45: the risen terrain at a close level), or hides it. */
    suspend fun show(frame: MarkerFrame, airport: Airport?, lift: MarkerLift = MarkerLift.NONE) {
        val stand = airport?.let { RingMeshBuilder.stand(frame.level, it.latLon, geometry) }
        if (stand == null) {
            root?.enabled = false
            return
        }
        val ring = root ?: create(frame).also { root = it }
        val q = Quat.fromTo(Vec3.UP, stand.normal)
        val base = stand.base + stand.normal * lift.liftM(checkNotNull(airport).latLon, frame.level, geometry)
        ring.transform
            .setPosition(Vector3(base.x.toFloat(), base.y.toFloat(), base.z.toFloat()))
            .setQuaternion(SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat()))
        ring.enabled = true
    }

    private suspend fun create(frame: MarkerFrame): Entity {
        val radii = RingMeshBuilder.radii(frame.level, geometry)
        val ringData = RingMeshBuilder.annulus(radii.inner, radii.outer, radii.lift)
        val haloData = RingMeshBuilder.annulus(radii.outer, radii.halo, radii.lift)
        val (ringMesh, haloMesh) =
            MeshFactory.offMain {
                MeshFactory.resource(MeshFactory.model(ringData), RING_MESH) to MeshFactory.resource(MeshFactory.model(haloData), HALO_MESH)
            }
        meshes = listOf(ringMesh, haloMesh)
        triangles = ringData.triangleCount + haloData.triangleCount
        val ringMaterial = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(color4(GlobeVisualConfig.RING)) }
        val haloMaterial =
            UnlitMaterial.create(BlendingMode.TRANSPARENT).apply {
                setBaseColor(color4(GlobeVisualConfig.RING_HALO))
                setOpacity(GlobeVisualConfig.RING_HALO_OPACITY)
            }
        val ring = Entity()
        ring.addChild(Entity().apply { components.set(ModelComponent(haloMesh, haloMaterial)) })
        ring.addChild(Entity().apply { components.set(ModelComponent(ringMesh, ringMaterial)) })
        frame.parent.addChild(ring)
        return ring
    }

    fun dispose() {
        root?.destroy()
        root = null
        meshes.forEach { runCatching { it.close() } }
        meshes = emptyList()
        triangles = 0
    }

    private companion object {
        const val RING_MESH = "ring"
        const val HALO_MESH = "ring_halo"
    }
}
