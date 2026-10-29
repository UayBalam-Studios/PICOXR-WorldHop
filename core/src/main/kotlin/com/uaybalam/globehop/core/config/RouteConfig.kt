package com.uaybalam.globehop.core.config

/**
 * The route between From and To (FR-17): the arc, the plane flying along it and its label. Meter values are for a
 * 0.70 m volume and scale with [GlobeGeometry.scale].
 */
object RouteConfig {
    const val ARC_SEGMENTS = 96

    /** The arc's height above the surface at its middle: H_MIN + H_SLOPE · d / HALF_EARTH_KM, at most H_MAX. */
    const val ARC_H_MIN_M = 0.015
    const val ARC_H_MAX_M = 0.030
    const val ARC_H_SLOPE_M = 0.030
    const val HALF_EARTH_KM = 20015.1

    /** Past this angle between the airports the great circle isn't unique, so the arc runs through a set direction. */
    const val ANTIPODAL_DEG = 179.5

    const val ARC_TUBE_R_M = 0.0012
    const val ARC_TUBE_SIDES = 6

    /** The arc grows From → To over ARC_GROW_MS through ARC_GROW_STEPS prebuilt partial tubes, so frames allocate nothing. */
    const val ARC_GROW_MS = 600L
    const val ARC_GROW_STEPS = 24

    /**
     * narrowbody_airliner.glb (D32) is scaled so its fuselage, PLANE_MODEL_LEN model units nose to tail, is PLANE_LEN_M
     * long, and flies From → To in PLANE_LOOP_MS, then waits PLANE_DWELL_MS.
     */
    const val PLANE_LEN_M = 0.035
    const val PLANE_MODEL_LEN = 38.0
    const val PLANE_LOOP_MS = 5000L
    const val PLANE_DWELL_MS = 800L

    /** With reduce motion the plane is parked here along the arc. */
    const val PLANE_PARKED_T = 0.5

    /**
     * narrowbody_airliner.glb's extent at length 1.0 (its accessors' bounds over PLANE_MODEL_LEN, rounded outward): x, y,
     * z minimum and maximum. Its nose points to +z and its fin to +y, as the placeholder's did.
     */
    val PLANE_MODEL_MIN = doubleArrayOf(-0.463, -0.083, -0.504)
    val PLANE_MODEL_MAX = doubleArrayOf(0.463, 0.223, 0.5)

    /** The view flies to the route's midpoint with its latitude clamped to this. */
    const val MID_LAT_LIMIT_DEG = 60.0
}
