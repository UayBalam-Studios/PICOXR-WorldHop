package com.uaybalam.globehop.ecs

import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.landmarks.Landmark
import com.uaybalam.globehop.core.landmarks.ShownLandmarks
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import com.pico.spatial.core.math.Quat as SdkQuat

/**
 * The landmarks Stage's props (D37): one [root] in the Stage's SpatialView, and each shown landmark's model under it,
 * placed by the manifest: its base at its position (meters, the Stage's floor frame), turned by its yaw and scaled
 * uniformly. A model loads once per landmark while the Stage lives and is kept, disabled, while another trip's
 * landmarks show. One that fails isn't tried again. Main thread.
 */
class LandmarkProps(private val modelUri: (String) -> String) {
    val root = Entity()

    private val loaded = mutableMapOf<String, Entity>()
    private val failed = mutableSetOf<String>()

    /** Shows [shown]'s landmarks and hides the others; null hides them all. */
    suspend fun show(shown: ShownLandmarks?) {
        val keys = shown?.landmarks?.map { key(shown.iata, it) }?.toSet().orEmpty()
        for ((key, entity) in loaded) entity.enabled = key in keys
        if (shown == null) return
        for (landmark in shown.landmarks) {
            val key = key(shown.iata, landmark)
            val entity = loaded[key] ?: load(shown.iata, landmark, key) ?: continue
            place(entity, landmark)
            entity.enabled = true
        }
    }

    fun destroy() {
        loaded.values.forEach(Entity::destroy)
        loaded.clear()
        root.destroy()
    }

    private suspend fun load(iata: String, landmark: Landmark, key: String): Entity? {
        if (key in failed) return null
        val entity = LandmarkLoader.load(modelUri(landmark.model), iata, landmark.id)
        if (entity == null) {
            failed += key
            return null
        }
        if (!currentCoroutineContext().isActive) {
            // The Stage went while the model loaded.
            entity.destroy()
            return null
        }
        root.addChild(entity)
        loaded[key] = entity
        return entity
    }

    private fun place(entity: Entity, landmark: Landmark) {
        val position = landmark.position
        val rotation = landmark.rotation
        val scale = landmark.scale.toFloat()
        entity.transform
            .setPosition(Vector3(position.x.toFloat(), position.y.toFloat(), position.z.toFloat()))
            .setQuaternion(SdkQuat(rotation.x.toFloat(), rotation.y.toFloat(), rotation.z.toFloat(), rotation.w.toFloat()))
            .setScaleVector(Vector3(scale, scale, scale))
    }

    private fun key(iata: String, landmark: Landmark): String = iata + "/" + landmark.id
}
