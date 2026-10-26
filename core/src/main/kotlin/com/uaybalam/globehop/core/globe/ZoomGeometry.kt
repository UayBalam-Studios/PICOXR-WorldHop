package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.Easing
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Quat
import kotlin.math.pow

/**
 * The growing globe (zoom-3d). Every level shows the whole sphere, centered in GlobeVolume, which grows to the level's
 * size so the sphere always fits: radius R_k (`LevelSpec.surfaceRadiusM`). GlobePicker measures from the same center.
 * At caps the base sphere sits BASE_SINK_M under R_k, below the detail patch and its markers, which are built at R_k.
 * Coordinates are relative to the content center. Pure.
 */
class ZoomGeometry(private val geometry: GlobeGeometry = GlobeGeometry()) {
    /** L0Group's pose: the uniform [scale] of the r0 sphere. */
    data class Pose(val scale: Double)

    /** A local transform: [rotation], then a uniform [scale]. */
    data class LocalTransform(val rotation: Quat, val scale: Double)

    /** R_k, the sphere the level's markers and detail patch sit on. */
    fun radiusM(level: Int): Double = LevelSpecs[level].surfaceRadiusM(geometry)

    /** GlobeVolume's side at [level]. */
    fun volumeM(level: Int): Double = LevelSpecs[level].volumeM(geometry)

    /** The base sphere's pose at [level]. */
    fun pose(level: Int): Pose = poseOf(radiusM(level), sinkM(level))

    /** The pose [t] (0…1) of the way from [from] to [to], eased; the radius moves in log space, so each step feels alike. */
    fun poseAt(from: Int, to: Int, t: Double): Pose {
        val e = Easing.easeInOutCubic(t)
        val radius = radiusM(from) * (radiusM(to) / radiusM(from)).pow(e)
        val sink = sinkM(from) + (sinkM(to) - sinkM(from)) * e
        return poseOf(radius, sink)
    }

    /**
     * The local transform under L0Group that cancels L0Group's own at [focus] and [pose]: a patch built in view
     * coordinates for [focus] shows where it was built, then turns and grows with the globe.
     */
    fun patchTransform(focus: LatLon, pose: Pose): LocalTransform = LocalTransform(GlobeMath.orientation(focus).conjugate(), 1.0 / pose.scale)

    private fun sinkM(level: Int): Double = if (level == 0) 0.0 else GlobeConfig.BASE_SINK_M * geometry.scale

    private fun poseOf(radiusM: Double, sinkM: Double): Pose = Pose((radiusM - sinkM) / geometry.r0M)
}
