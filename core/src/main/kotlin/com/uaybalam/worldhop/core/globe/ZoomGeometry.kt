package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.Easing
import kotlin.math.pow

/**
 * The growing globe (zoom-3d). Every level shows the whole sphere, centered in GlobeVolume, which grows to the level's
 * size so the sphere always fits: radius R_k (`LevelSpec.surfaceRadiusM`). GlobePicker measures from the same center.
 * Since D48 the one sharp globe is the whole surface at every level, at R_k exactly, where the markers are built (no
 * detail patch to sink under). Coordinates are relative to the content center. Pure.
 */
class ZoomGeometry(private val geometry: GlobeGeometry = GlobeGeometry()) {
    /** L0Group's pose: the uniform [scale] of the r0 sphere. */
    data class Pose(val scale: Double)

    /** R_k, the sphere the level's markers sit on. */
    fun radiusM(level: Int): Double = LevelSpecs[level].surfaceRadiusM(geometry)

    /** GlobeVolume's side at [level]. */
    fun volumeM(level: Int): Double = LevelSpecs[level].volumeM(geometry)

    /** The globe's pose at [level]: R_k / r0. */
    fun pose(level: Int): Pose = Pose(radiusM(level) / geometry.r0M)

    /** The pose [t] (0…1) of the way from [from] to [to], eased; the radius moves in log space, so each step feels alike. */
    fun poseAt(from: Int, to: Int, t: Double): Pose {
        val e = Easing.easeInOutCubic(t)
        return Pose(radiusM(from) * (radiusM(to) / radiusM(from)).pow(e) / geometry.r0M)
    }

    /**
     * How far along the growth from [from] to [to] the pose [t] is, 0…1, in the same eased log space as [poseAt]: what
     * eases the per-level relief strength with the globe's size (D48).
     */
    fun progressAt(t: Double): Double = Easing.easeInOutCubic(t.coerceIn(0.0, 1.0))
}
