package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.Quat
import com.uaybalam.worldhop.core.math.Vec3
import kotlin.math.abs
import kotlin.math.max

/**
 * SP-05: generated meshes stay inside the volume, |x|, |y|, |z| ≤ its side / 2 − BOUNDS_MARGIN_M. zoom-3d: GlobeVolume
 * grows with the level, so each level has its own bound (`LevelSpec.boundsHalfM`).
 */
object BoundsCheck {
    private const val EPSILON = 1e-6

    /** The largest |x|, |y| or |z| of [mesh]'s vertices after rotating by [rotation], then offsetting by [offset]. */
    fun maxAbsCoordinate(mesh: MeshData, rotation: Quat = Quat.IDENTITY, offset: Vec3 = Vec3.ZERO): Double {
        var worst = 0.0
        val p = mesh.positions
        var i = 0
        while (i < p.size) {
            val v = rotation.rotate(Vec3(p[i].toDouble(), p[i + 1].toDouble(), p[i + 2].toDouble())) + offset
            worst = max(worst, max(abs(v.x), max(abs(v.y), abs(v.z))))
            i += 3
        }
        return worst
    }

    fun isInside(
        mesh: MeshData,
        geometry: GlobeGeometry,
        rotation: Quat = Quat.IDENTITY,
        offset: Vec3 = Vec3.ZERO,
        level: Int = 0,
    ): Boolean = maxAbsCoordinate(mesh, rotation, offset) <= LevelSpecs[level].boundsHalfM(geometry) + EPSILON
}
