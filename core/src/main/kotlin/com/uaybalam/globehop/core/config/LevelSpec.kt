package com.uaybalam.globehop.core.config

import com.uaybalam.globehop.core.math.GlobeMath
import kotlin.math.sin

/**
 * One zoom level of the FR-09 table. L0 is the full sphere; L1–L3 are spherical caps with half angle [thetaDeg].
 * Meter values are for a 0.70 m volume and scale with [GlobeGeometry.scale].
 */
data class LevelSpec(
    val level: Int,
    val thetaDeg: Double?,
    val maxTier: Int,
    val dotRadiusM: Double,
    val maxLabelTier: Int,
) {
    val isCap: Boolean get() = thetaDeg != null

    /** 70° at L0; 90° − θ_k − 1° on caps, so no cap contains a pole. */
    val focusLatLimitDeg: Double = if (thetaDeg == null) GlobeConfig.L0_LAT_LIMIT_DEG else 90.0 - thetaDeg - 1.0

    /** R_k: R0 at L0, DISPLAY_HALF_W_M / sin θ_k on caps. */
    fun surfaceRadiusM(geometry: GlobeGeometry): Double =
        if (thetaDeg == null) geometry.r0M else geometry.displayHalfWM / sin(Math.toRadians(thetaDeg))

    fun dotRadiusM(geometry: GlobeGeometry): Double = dotRadiusM * geometry.scale

    /** The pick radius as a ground distance: PICK_RADIUS_M / R_k radians of arc on the Earth. */
    fun pickRadiusKm(geometry: GlobeGeometry): Double =
        geometry.pickRadiusM / surfaceRadiusM(geometry) * GlobeMath.EARTH_RADIUS_KM
}

/** The four levels: Globe, Region, Area, Close-up (FR-09). */
object LevelSpecs {
    val L0 = LevelSpec(level = 0, thetaDeg = null, maxTier = 1, dotRadiusM = 0.0025, maxLabelTier = 0)
    val L1 = LevelSpec(level = 1, thetaDeg = 30.0, maxTier = 2, dotRadiusM = 0.0030, maxLabelTier = 1)
    val L2 = LevelSpec(level = 2, thetaDeg = 10.0, maxTier = 3, dotRadiusM = 0.0035, maxLabelTier = 2)
    val L3 = LevelSpec(level = 3, thetaDeg = 3.5, maxTier = 3, dotRadiusM = 0.0040, maxLabelTier = 3)

    val ALL = listOf(L0, L1, L2, L3)

    /** Close-up, the deepest level. */
    val MAX_LEVEL: Int = ALL.lastIndex

    operator fun get(level: Int): LevelSpec = ALL[level]
}
