package com.uaybalam.globehop.core.math

import kotlin.math.cos
import kotlin.math.sin

/**
 * A unit rotation quaternion (x, y, z, w), Hamilton convention: `a * b` applies `b` first, then `a`, and
 * [rotate] matches the column-vector rotation matrix of the same rotation.
 */
data class Quat(val x: Double, val y: Double, val z: Double, val w: Double) {
    operator fun times(o: Quat) =
        Quat(
            w * o.x + x * o.w + y * o.z - z * o.y,
            w * o.y - x * o.z + y * o.w + z * o.x,
            w * o.z + x * o.y - y * o.x + z * o.w,
            w * o.w - x * o.x - y * o.y - z * o.z,
        )

    fun conjugate() = Quat(-x, -y, -z, w)

    /** R·v for this rotation. */
    fun rotate(v: Vec3): Vec3 {
        // v' = v + 2w(q×v) + 2 q×(q×v), with q = (x, y, z)
        val q = Vec3(x, y, z)
        val t = (q cross v) * 2.0
        return v + t * w + (q cross t)
    }

    companion object {
        val IDENTITY = Quat(0.0, 0.0, 0.0, 1.0)

        /** Rotation by [radians] about +x (right-handed). */
        fun aboutX(radians: Double) = Quat(sin(radians / 2), 0.0, 0.0, cos(radians / 2))

        /** Rotation by [radians] about +y (right-handed). */
        fun aboutY(radians: Double) = Quat(0.0, sin(radians / 2), 0.0, cos(radians / 2))
    }
}
