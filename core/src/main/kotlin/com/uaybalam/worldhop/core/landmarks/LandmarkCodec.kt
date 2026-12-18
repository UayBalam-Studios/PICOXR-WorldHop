package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.config.LandmarkConfig
import com.uaybalam.worldhop.core.math.Vec3
import com.uaybalam.worldhop.core.trip.Decoded
import com.uaybalam.worldhop.core.trip.StoreJson
import kotlinx.serialization.Serializable
import kotlin.math.abs

/** A manifest that decoded, or every rule it breaks, each with its path ("destinations.SEA[0].scale: …"). */
sealed interface LandmarkManifest {
    data class Ok(val catalog: LandmarkCatalog) : LandmarkManifest

    data class Invalid(val errors: List<String>) : LandmarkManifest
}

/**
 * `assets/landmarks/landmarks.json` (D37, pure): `{"version":1,"destinations":{"SEA":[{"id","name","model","heightM",
 * "scale","position":[x,y,z],"yawDeg"}]}}`. Unknown fields are ignored. Its rules (LandmarkConfig) are mirrored in
 * `tools/landmark_editor`: a key is an IATA code, a destination has at most MAX_PER_DESTINATION landmarks with unique
 * slug ids and a non-blank name, a model is `models/<name>.glb`, and every number is finite and in range.
 */
object LandmarkCodec {
    fun decode(text: String): LandmarkManifest =
        when (val decoded = StoreJson.decode(text, ManifestRecord.serializer()) { it }) {
            is Decoded.Corrupt -> LandmarkManifest.Invalid(listOf(decoded.reason))
            is Decoded.Ok -> validate(decoded.value)
        }

    private fun validate(manifest: ManifestRecord): LandmarkManifest {
        val errors = mutableListOf<String>()
        if (manifest.version != LandmarkConfig.MANIFEST_VERSION) errors += "version: must be ${LandmarkConfig.MANIFEST_VERSION}"
        for ((iata, landmarks) in manifest.destinations) {
            val at = "destinations.$iata"
            if (!LandmarkConfig.IATA.matches(iata)) errors += "$at: not an IATA code"
            if (landmarks.size > LandmarkConfig.MAX_PER_DESTINATION) errors += "$at: more than ${LandmarkConfig.MAX_PER_DESTINATION} landmarks"
            val ids = mutableSetOf<String>()
            landmarks.forEachIndexed { i, landmark -> errors += landmark.problems("$at[$i]", ids) }
        }
        if (errors.isNotEmpty()) return LandmarkManifest.Invalid(errors)
        return LandmarkManifest.Ok(LandmarkCatalog(manifest.destinations.mapValues { (_, list) -> list.map(LandmarkRecord::toLandmark) }))
    }
}

@Serializable
private data class ManifestRecord(val version: Int = 0, val destinations: Map<String, List<LandmarkRecord>> = emptyMap())

@Serializable
private data class LandmarkRecord(
    val id: String = "",
    val name: String = "",
    val model: String = "",
    val heightM: Double = Double.NaN,
    val scale: Double = Double.NaN,
    val position: List<Double> = emptyList(),
    val yawDeg: Double = 0.0,
) {
    fun problems(at: String, ids: MutableSet<String>): List<String> =
        buildList {
            if (!LandmarkConfig.ID.matches(id)) add("$at.id: not a lowercase slug")
            if (!ids.add(id)) add("$at.id: used twice")
            if (name.isBlank()) add("$at.name: blank")
            if (!LandmarkConfig.MODEL.matches(model)) add("$at.model: not models/<name>.glb")
            if (!(heightM in LandmarkConfig.MIN_HEIGHT_M..LandmarkConfig.MAX_HEIGHT_M)) {
                add("$at.heightM: not within ${LandmarkConfig.MIN_HEIGHT_M}..${LandmarkConfig.MAX_HEIGHT_M}")
            }
            if (!(scale.isFinite() && scale > 0)) add("$at.scale: not above 0")
            if (position.size != COORDINATES) add("$at.position: not [x, y, z]")
            if (!position.all { it.isFinite() && abs(it) <= LandmarkConfig.MAX_DISTANCE_M }) {
                add("$at.position: beyond ${LandmarkConfig.MAX_DISTANCE_M} m")
            }
            if (!yawDeg.isFinite()) add("$at.yawDeg: not a number")
        }

    fun toLandmark() = Landmark(id, name, model, heightM, scale, Vec3(position[0], position[1], position[2]), yawDeg)

    private companion object {
        const val COORDINATES = 3
    }
}
