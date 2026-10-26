package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.Easing
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.mesh.CapMeshBuilder
import kotlin.math.pow

/**
 * The growing globe (zoom-3d). Every level shows a whole sphere: L0's own, or at a cap the sphere that level's lens
 * is cut from, radius R_k (`LevelSpec.surfaceRadiusM`) centered c_k (`CapMeshBuilder.center`). GlobePicker already
 * measures from those, and the volume clips what lies outside it. At caps the base sphere sits BASE_SINK_M under
 * R_k, below the detail patch and its markers, which are built at R_k. Coordinates are relative to the content
 * center. Pure.
 */
class ZoomGeometry(private val geometry: GlobeGeometry = GlobeGeometry()) {
    /** L0Group's pose: the uniform [scale] of the r0 sphere and its center [centerZM] on the view axis. */
    data class Pose(val scale: Double, val centerZM: Double)

    /** A local transform: [translation], then [rotation], then a uniform [scale]. */
    data class LocalTransform(val translation: Vec3, val rotation: Quat, val scale: Double)

    /** R_k, the sphere the level's markers and detail patch sit on. */
    fun radiusM(level: Int): Double = LevelSpecs[level].surfaceRadiusM(geometry)

    /** c_k on the view axis: the content center at L0, apex − R_k at caps. */
    fun centerZM(level: Int): Double = if (level == 0) 0.0 else CapMeshBuilder.center(level, geometry).z

    /** The base sphere's pose at [level]. */
    fun pose(level: Int): Pose = poseOf(radiusM(level), centerZM(level), sinkM(level))

    /**
     * The pose [t] (0…1) of the way from [from] to [to], eased: the radius moves in log space, so each step feels
     * alike, and the front moves linearly.
     */
    fun poseAt(from: Int, to: Int, t: Double): Pose {
        val e = Easing.easeInOutCubic(t)
        val radius = radiusM(from) * (radiusM(to) / radiusM(from)).pow(e)
        val front = frontZM(from) + (frontZM(to) - frontZM(from)) * e
        val sink = sinkM(from) + (sinkM(to) - sinkM(from)) * e
        return poseOf(radius, front - radius, sink)
    }

    /**
     * The local transform under L0Group that cancels L0Group's own at [focus] and [pose]: a patch built in view
     * coordinates for [focus] shows where it was built, then turns and grows with the globe.
     */
    fun patchTransform(focus: LatLon, pose: Pose): LocalTransform {
        val inverse = GlobeMath.orientation(focus).conjugate()
        val shrink = 1.0 / pose.scale
        return LocalTransform(inverse.rotate(Vec3(0.0, 0.0, -pose.centerZM)) * shrink, inverse, shrink)
    }

    private fun frontZM(level: Int): Double = centerZM(level) + radiusM(level)

    private fun sinkM(level: Int): Double = if (level == 0) 0.0 else GlobeConfig.BASE_SINK_M * geometry.scale

    private fun poseOf(radiusM: Double, centerZM: Double, sinkM: Double): Pose = Pose((radiusM - sinkM) / geometry.r0M, centerZM)
}
