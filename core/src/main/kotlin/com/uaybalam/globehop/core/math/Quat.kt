package com.uaybalam.globehop.core.math

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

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

        /** The shortest rotation taking unit vector [from] to unit vector [to]. */
        fun fromTo(from: Vec3, to: Vec3): Quat {
            val d = from dot to
            if (d < OPPOSITE) {
                // Half a turn about any axis perpendicular to [from].
                val helper = if (abs(from.x) < HELPER_X_LIMIT) Vec3(1.0, 0.0, 0.0) else Vec3(0.0, 1.0, 0.0)
                val axis = (helper cross from).normalized()
                return Quat(axis.x, axis.y, axis.z, 0.0)
            }
            val c = from cross to
            val w = 1 + d
            val n = sqrt(c.x * c.x + c.y * c.y + c.z * c.z + w * w)
            return Quat(c.x / n, c.y / n, c.z / n, w / n)
        }

        private const val OPPOSITE = -1 + 1e-9
        private const val HELPER_X_LIMIT = 0.9
    }
}
