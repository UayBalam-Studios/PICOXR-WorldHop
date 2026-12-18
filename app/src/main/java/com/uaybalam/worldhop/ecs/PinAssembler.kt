package com.uaybalam.worldhop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Vector3
import com.uaybalam.worldhop.config.GlobeVisualConfig
import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.Quat
import com.uaybalam.worldhop.core.math.Vec3
import com.uaybalam.worldhop.core.trip.Field
import com.pico.spatial.core.math.Quat as SdkQuat

/**
 * The From and To pins (FR-15, UI-11): a stem cylinder and a head sphere from the SDK's primitives, standing on the
 * airport's normal on the level's sphere R_k, in the globe frame under the level's marker root (D42), so the globe
 * turns them and the sphere hides back-side pins. Each pin is a root entity turned so its +y is the normal; the
 * knowledge base doesn't say along which axis `createCylinder` lies, and the stem assumes +y. Hidden (disabled) while
 * its field is empty. Main thread.
 */
class PinAssembler(private val geometry: GlobeGeometry) {
    private class Pin(val root: Entity, val material: UnlitMaterial)

    private val pins = mutableMapOf<Field, Pin>()
    private var stemMesh: MeshResource? = null
    private var headMesh: MeshResource? = null

    /** Stands the pins on From and To, raised by [lift] (D45: the risen terrain at a close level). */
    fun show(frame: MarkerFrame, from: Airport?, to: Airport?, lift: MarkerLift = MarkerLift.NONE) {
        place(frame, Field.FROM, from, GlobeVisualConfig.PIN_FROM, lift)
        place(frame, Field.TO, to, GlobeVisualConfig.PIN_TO, lift)
    }

    private fun place(frame: MarkerFrame, field: Field, airport: Airport?, color: Int, lift: MarkerLift) {
        val stand = airport?.let { stand(frame, it, lift) }
        if (stand == null) {
            pins[field]?.root?.enabled = false
            return
        }
        val (base, normal) = stand
        val pin = pins.getOrPut(field) { create(frame, color) }
        val q = Quat.fromTo(Vec3.UP, normal)
        pin.root.transform
            .setPosition(Vector3(base.x.toFloat(), base.y.toFloat(), base.z.toFloat()))
            .setQuaternion(SdkQuat(q.x.toFloat(), q.y.toFloat(), q.z.toFloat(), q.w.toFloat()))
        pin.root.enabled = true
    }

    /** Where [airport]'s pin stands in [frame], on the level's sphere raised by [lift], and its normal. */
    private fun stand(frame: MarkerFrame, airport: Airport, lift: MarkerLift): Pair<Vec3, Vec3> {
        val n = GlobeMath.unit(airport.lat, airport.lon)
        return n * (LevelSpecs[frame.level].surfaceRadiusM(geometry) + lift.liftM(airport.latLon, frame.level, geometry)) to n
    }

    private fun create(frame: MarkerFrame, color: Int): Pin {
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
        frame.parent.addChild(root)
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
