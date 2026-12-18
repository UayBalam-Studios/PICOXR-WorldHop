package com.uaybalam.worldhop.core.mesh

import com.uaybalam.worldhop.core.config.RouteConfig
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sqrt

/**
 * The plane's path along a route arc (FR-17, pure). A pose is the position x, y, z in the globe frame, then the
 * rotation x, y, z, w that turns the model's +z (nose) along the arc's tangent and its +y (fin) to the radial
 * direction. Poses are written into a caller's array without allocating (TECH-08); the tangents are computed once.
 */
class PlaneTrack(private val arc: RouteArc) {
    private val tangents = DoubleArray(arc.points.size)

    init {
        val last = arc.pointCount - 1
        for (i in 0..last) {
            val a = maxOf(i - 1, 0)
            val b = min(i + 1, last)
            val dx = arc.points[AXES * b] - arc.points[AXES * a]
            val dy = arc.points[AXES * b + 1] - arc.points[AXES * a + 1]
            val dz = arc.points[AXES * b + 2] - arc.points[AXES * a + 2]
            val length = sqrt(dx * dx + dy * dy + dz * dz)
            tangents[AXES * i] = dx / length
            tangents[AXES * i + 1] = dy / length
            tangents[AXES * i + 2] = dz / length
        }
    }

    /** The pose a fraction [t] of the way from From (0) to To (1), into [out] (POSE_SIZE values). */
    fun poseInto(t: Double, out: DoubleArray) {
        val segments = arc.pointCount - 1
        val f = t.coerceIn(0.0, 1.0) * segments
        val i = min(floor(f).toInt(), segments - 1)
        val s = f - i
        val p = arc.points
        val px = p[AXES * i] + (p[AXES * (i + 1)] - p[AXES * i]) * s
        val py = p[AXES * i + 1] + (p[AXES * (i + 1) + 1] - p[AXES * i + 1]) * s
        val pz = p[AXES * i + 2] + (p[AXES * (i + 1) + 2] - p[AXES * i + 2]) * s
        // Forward: the tangents blended along the segment. Up: the radial direction, made perpendicular to it.
        var fx = tangents[AXES * i] + (tangents[AXES * (i + 1)] - tangents[AXES * i]) * s
        var fy = tangents[AXES * i + 1] + (tangents[AXES * (i + 1) + 1] - tangents[AXES * i + 1]) * s
        var fz = tangents[AXES * i + 2] + (tangents[AXES * (i + 1) + 2] - tangents[AXES * i + 2]) * s
        val fLength = sqrt(fx * fx + fy * fy + fz * fz)
        fx /= fLength
        fy /= fLength
        fz /= fLength
        val radial = (px * fx + py * fy + pz * fz)
        var ux = px - fx * radial
        var uy = py - fy * radial
        var uz = pz - fz * radial
        val uLength = sqrt(ux * ux + uy * uy + uz * uz)
        ux /= uLength
        uy /= uLength
        uz /= uLength
        // Right = up × forward, so (right, up, forward) is right-handed like the model's (x, y, z).
        val rx = uy * fz - uz * fy
        val ry = uz * fx - ux * fz
        val rz = ux * fy - uy * fx
        out[0] = px
        out[1] = py
        out[2] = pz
        rotationInto(rx, ry, rz, ux, uy, uz, fx, fy, fz, out)
    }

    /** The quaternion of the rotation whose columns are right, up and forward, into out[3..6] (Shepperd's method). */
    private fun rotationInto(
        m00: Double,
        m10: Double,
        m20: Double,
        m01: Double,
        m11: Double,
        m21: Double,
        m02: Double,
        m12: Double,
        m22: Double,
        out: DoubleArray,
    ) {
        val trace = m00 + m11 + m22
        when {
            trace > 0 -> {
                val s = sqrt(trace + 1) * 2
                out[QW] = s / 4
                out[QX] = (m21 - m12) / s
                out[QY] = (m02 - m20) / s
                out[QZ] = (m10 - m01) / s
            }
            m00 > m11 && m00 > m22 -> {
                val s = sqrt(1 + m00 - m11 - m22) * 2
                out[QW] = (m21 - m12) / s
                out[QX] = s / 4
                out[QY] = (m01 + m10) / s
                out[QZ] = (m02 + m20) / s
            }
            m11 > m22 -> {
                val s = sqrt(1 + m11 - m00 - m22) * 2
                out[QW] = (m02 - m20) / s
                out[QX] = (m01 + m10) / s
                out[QY] = s / 4
                out[QZ] = (m12 + m21) / s
            }
            else -> {
                val s = sqrt(1 + m22 - m00 - m11) * 2
                out[QW] = (m10 - m01) / s
                out[QX] = (m02 + m20) / s
                out[QY] = (m12 + m21) / s
                out[QZ] = s / 4
            }
        }
    }

    companion object {
        /** Position x, y, z, then rotation x, y, z, w. */
        const val POSE_SIZE = 7

        /** t at [elapsedMs] since the plane started: 0 → 1 over PLANE_LOOP_MS, 1 for PLANE_DWELL_MS, then 0 again. */
        fun tAt(elapsedMs: Long): Double {
            val inCycle = Math.floorMod(elapsedMs, RouteConfig.PLANE_LOOP_MS + RouteConfig.PLANE_DWELL_MS)
            return min(1.0, inCycle.toDouble() / RouteConfig.PLANE_LOOP_MS)
        }

        private const val AXES = 3
        private const val QX = 3
        private const val QY = 4
        private const val QZ = 5
        private const val QW = 6
    }
}
