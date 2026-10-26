package com.uaybalam.globehop.core.math

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Globe-frame math (FR-09). Globe frame: +y is the north pole, (0°, 0°) lies on +z, east toward +x.
 * View frame: the volume's frame after the orientation O(focus), with the focus on +z (toward the user).
 */
object GlobeMath {
    /** Mean Earth radius for distances (D-22). */
    const val EARTH_RADIUS_KM = 6371.0088

    private const val HALF_TURN_DEG = 180.0

    /** n(φ, λ) = (cos φ sin λ, sin φ, cos φ cos λ). */
    fun unit(lat: Double, lon: Double): Vec3 {
        val phi = Math.toRadians(lat)
        val lambda = Math.toRadians(lon)
        return Vec3(cos(phi) * sin(lambda), sin(phi), cos(phi) * cos(lambda))
    }

    fun unit(p: LatLon): Vec3 = unit(p.lat, p.lon)

    /** The lat/lon of a globe-frame direction (normalized first). */
    fun latLonOf(n: Vec3): LatLon {
        val u = n.normalized()
        val lat = Math.toDegrees(asin(u.y.coerceIn(-1.0, 1.0)))
        val lon = Math.toDegrees(atan2(u.x, u.z))
        return LatLon(lat, lon)
    }

    /** O = Rx(φ0) · Ry(−λ0): maps n(focus) to (0, 0, 1) and keeps north up. */
    fun orientation(focus: LatLon): Quat =
        Quat.aboutX(Math.toRadians(focus.lat)) * Quat.aboutY(-Math.toRadians(focus.lon))

    /**
     * [orientation] for (lat, lon) in degrees, written as x, y, z, w into [out] without allocating (FrameDriver's
     * path, TECH-08). aboutX(φ) · aboutY(−λ) multiplies out to (sin(φ/2)·cos(−λ/2), cos(φ/2)·sin(−λ/2),
     * sin(φ/2)·sin(−λ/2), cos(φ/2)·cos(−λ/2)).
     */
    fun orientationInto(lat: Double, lon: Double, out: DoubleArray) {
        val halfPhi = Math.toRadians(lat) / 2
        val halfBeta = -Math.toRadians(lon) / 2
        val sx = sin(halfPhi)
        val cx = cos(halfPhi)
        val sy = sin(halfBeta)
        val cy = cos(halfBeta)
        out[0] = sx * cy
        out[1] = cx * sy
        out[2] = sx * sy
        out[3] = cx * cy
    }

    /** u = O · n: a globe-frame direction in the view frame. */
    fun toView(focus: LatLon, n: Vec3): Vec3 = orientation(focus).rotate(n)

    /** n = Oᵀ · u: a view-frame direction back in the globe frame. */
    fun toGlobe(focus: LatLon, u: Vec3): Vec3 = orientation(focus).conjugate().rotate(u)

    /** The lat/lon shown at view-frame direction [u] for [focus]. */
    fun latLonAtView(focus: LatLon, u: Vec3): LatLon = latLonOf(toGlobe(focus, u))

    /** Wraps a longitude into −180…180; one already there comes back unchanged, so focus comparisons stay exact. */
    fun wrap180(lon: Double): Double {
        if (lon >= -HALF_TURN_DEG && lon <= HALF_TURN_DEG) return lon
        val wrapped = ((lon + 180.0) % 360.0 + 360.0) % 360.0 - 180.0
        return if (wrapped == -180.0 && lon > 0) 180.0 else wrapped
    }

    /** Clamps the focus latitude to ±[latLimit] and wraps its longitude. */
    fun clampFocus(focus: LatLon, latLimit: Double): LatLon =
        LatLon(focus.lat.coerceIn(-latLimit, latLimit), wrap180(focus.lon))
}
