package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.config.GlobeVisualConfig
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.trip.Field
import com.pico.spatial.core.math.Quat as SdkQuat

/**
 * The From and To pins (FR-15, UI-11): a stem cylinder and a head sphere from the SDK's primitives, standing on the
 * airport's normal under L0Group, so the sphere hides back-side pins. Each pin is a root entity turned so its +y is
 * the normal; the knowledge base doesn't say along which axis `createCylinder` lies, and the stem assumes +y.
 * Hidden (disabled) while its field is empty. Main thread.
 */
class PinAssembler(private val geometry: GlobeGeometry) {
    private class Pin(val root: Entity, val material: UnlitMaterial)

    private val pins = mutableMapOf<Field, Pin>()
    private var stemMesh: MeshResource? = null
    private var headMesh: MeshResource? = null

    fun show(globe: GlobeHandle, from: Airport?, to: Airport?) {
        place(globe, Field.FROM, from, GlobeVisualConfig.PIN_FROM)
        place(globe, Field.TO, to, GlobeVisualConfig.PIN_TO)
    }

    private fun place(globe: GlobeHandle, field: Field, airport: Airport?, color: Int) {
        if (airport == null) {
            pins[field]?.root?.enabled = false
            return
        }
        val pin = pins.getOrPut(field) { create(globe, color) }
        val n = GlobeMath.unit(airport.lat, airport.lon)
        val q = Quat.fromTo(Vec3.UP, n)
        val base = n * geometry.r0M
        pin.root.transform
            .setPosition(Vector3(base.x.toFloat(), base.y.toFloat(), base.z.toFloat()))
            .setQuaternion(SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat()))
        pin.root.enabled = true
    }

    private fun create(globe: GlobeHandle, color: Int): Pin {
        val stemHeight = (GlobeConfig.PIN_STEM_H_M * geometry.scale).toFloat()
        val headRadius = (GlobeConfig.PIN_HEAD_R_M * geometry.scale).toFloat()
        val stem = stemMesh ?: MeshResource.createCylinder(stemHeight, (GlobeConfig.PIN_STEM_R_M * geometry.scale).toFloat()).also { stemMesh = it }
        val head = headMesh ?: MeshResource.createSphere(headRadius).also { headMesh = it }
        val material = UnlitMaterial.create(BlendingMode.OPAQUE).apply { setBaseColor(color4(color)) }
        val root = Entity()
        root.addChild(
            Entity().apply {
                transform.setPosition(Vector3(0f, stemHeight / 2, 0f))
                components.set(ModelComponent(stem, material))
            },
        )
        root.addChild(
            Entity().apply {
                transform.setPosition(Vector3(0f, stemHeight + headRadius, 0f))
                components.set(ModelComponent(head, material))
            },
        )
        globe.l0Group.addChild(root)
        return Pin(root, material)
    }

    fun dispose() {
        pins.values.forEach { it.root.destroy() }
        pins.clear()
        stemMesh?.close()
        stemMesh = null
        headMesh?.close()
        headMesh = null
    }
}
