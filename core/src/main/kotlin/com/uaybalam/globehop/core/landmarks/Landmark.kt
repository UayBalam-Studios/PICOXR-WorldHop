package com.uaybalam.globehop.core.landmarks

import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3

/**
 * One landmark prop (D37): its [model] (relative to the manifest's folder), the [heightM] it stands at in the room and
 * the uniform [scale] that gives it, where its base sits ([position], meters in the Stage's floor frame: the origin on
 * the floor under the user when the Stage opened, +y up, −z ahead) and its turn about +y ([yawDeg]).
 */
data class Landmark(
    val id: String,
    val name: String,
    val model: String,
    val heightM: Double,
    val scale: Double,
    val position: Vec3,
    val yawDeg: Double,
    /** Its name in Chinese, when the shelf's Chinese is loaded (D59, the UI in Chinese). */
    val nameZh: String? = null,
) {
    val rotation: Quat get() = Quat.aboutY(Math.toRadians(yawDeg))

    val shownName: String get() = nameZh ?: name
}

/** Each destination airport's landmarks, in the manifest's order. */
data class LandmarkCatalog(val destinations: Map<String, List<Landmark>>) {
    val landmarkCount: Int get() = destinations.values.sumOf { it.size }

    /** [iata]'s landmarks; none for a destination the manifest doesn't list. */
    fun forDestination(iata: String?): List<Landmark> = iata?.let { destinations[it] }.orEmpty()

    companion object {
        val EMPTY = LandmarkCatalog(emptyMap())
    }
}
