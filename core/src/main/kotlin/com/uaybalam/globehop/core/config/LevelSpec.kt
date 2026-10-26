package com.uaybalam.globehop.core.config

import com.uaybalam.globehop.core.math.GlobeMath
import kotlin.math.sin

/**
 * One zoom level of the FR-09 table on the growing globe (zoom-3d). Every level shows the whole sphere, centered in
 * GlobeVolume, which grows to [volumeM] so the sphere always fits: L0's r0, then [radiusM] at L1–L3. [thetaDeg] is the
 * half angle of a cap level's sharp detail patch around the focus (its region texture, dots and labels). Meter values
 * are for a 0.70 m base volume and scale with [GlobeGeometry.scale].
 */
data class LevelSpec(
    val level: Int,
    val thetaDeg: Double?,
    val radiusM: Double?,
    val volumeM: Double,
    val maxTier: Int,
    val dotRadiusM: Double,
    val maxLabelTier: Int,
) {
    val isCap: Boolean get() = thetaDeg != null

    /** 70° at L0; 90° − θ_k − 1° on caps, so no detail patch contains a pole. */
    val focusLatLimitDeg: Double = if (thetaDeg == null) GlobeConfig.L0_LAT_LIMIT_DEG else 90.0 - thetaDeg - 1.0

    /** R_k: R0 at L0, [radiusM] at caps. */
    fun surfaceRadiusM(geometry: GlobeGeometry): Double = radiusM?.let { it * geometry.scale } ?: geometry.r0M

    /** The side of GlobeVolume at this level (zoom-3d). */
    fun volumeM(geometry: GlobeGeometry): Double = volumeM * geometry.scale

    /** SP-05 at this level: every generated vertex keeps |x|, |y|, |z| within this half extent of its volume. */
    fun boundsHalfM(geometry: GlobeGeometry): Double = volumeM(geometry) / 2 - GlobeConfig.BOUNDS_MARGIN_M * geometry.scale

    /** The detail patch's half width, R_k · sin θ_k; a cap's labels stay within it plus LABEL_BOX_MARGIN_M. */
    fun patchHalfWidthM(geometry: GlobeGeometry): Double = surfaceRadiusM(geometry) * sin(Math.toRadians(thetaDeg ?: RIGHT_ANGLE_DEG))

    fun dotRadiusM(geometry: GlobeGeometry): Double = dotRadiusM * geometry.scale

    /** The pick radius as a ground distance: PICK_RADIUS_M / R_k radians of arc on the Earth. */
    fun pickRadiusKm(geometry: GlobeGeometry): Double =
        geometry.pickRadiusM / surfaceRadiusM(geometry) * GlobeMath.EARTH_RADIUS_KM

    private companion object {
        const val RIGHT_ANGLE_DEG = 90.0
    }
}

/**
 * The four levels: Globe, Region, Area, Close-up (FR-09). zoom-3d: the globe grows 0.28 → 0.45 → 0.70 → 1.00 m in a
 * volume of 0.70 → 1.02 → 1.52 → 2.12 m, which fits the sphere, the tallest route arc and the plane at its apex with
 * SP-05's margin; the emulator grants at most 2.16 m (2,700 dp). Each patch is about 0.48 m across.
 */
object LevelSpecs {
    val L0 = LevelSpec(level = 0, thetaDeg = null, radiusM = null, volumeM = 0.70, maxTier = 1, dotRadiusM = 0.0025, maxLabelTier = 0)
    val L1 = LevelSpec(level = 1, thetaDeg = 30.0, radiusM = 0.45, volumeM = 1.02, maxTier = 2, dotRadiusM = 0.0030, maxLabelTier = 1)
    val L2 = LevelSpec(level = 2, thetaDeg = 20.0, radiusM = 0.70, volumeM = 1.52, maxTier = 3, dotRadiusM = 0.0035, maxLabelTier = 2)
    val L3 = LevelSpec(level = 3, thetaDeg = 14.0, radiusM = 1.00, volumeM = 2.12, maxTier = 3, dotRadiusM = 0.0040, maxLabelTier = 3)

    val ALL = listOf(L0, L1, L2, L3)

    /** Close-up, the deepest level. */
    val MAX_LEVEL: Int = ALL.lastIndex

    operator fun get(level: Int): LevelSpec = ALL[level]
}
