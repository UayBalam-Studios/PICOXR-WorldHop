package com.uaybalam.globehop.core.config

import com.uaybalam.globehop.core.math.GlobeMath
import kotlin.math.sin

/**
 * One zoom level of the FR-09 table on the growing globe (zoom-3d). Every level shows the whole sphere, centered in
 * GlobeVolume, which grows to [volumeM] so the sphere always fits: L0's r0, then [radiusM] at L1–L3. [thetaDeg] is the
 * half angle of a cap level's sharp detail patch around the focus (its region texture). The level's airport dots and
 * IATA labels cover the whole sphere and fade with their angle from the focus (D42), at the same spot on screen at
 * every level (GlobeConfig's FADE_*_DISC; `MarkerFade` turns it into the level's angles on its sphere). Meter values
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

    /** The detail patch's half width, R_k · sin θ_k: how far its sharp imagery reaches (PatchDrape). */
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
 * The four levels: Globe, Region, Area, Close-up (FR-09), in 0.70 m reference meters (D-25). The fade bands (D42) are
 * fractions of the visible disc's radius, so every zoom level fades alike on screen: Area's first band (20° → 30° on
 * its sphere, which the human found best, 2026-11-17) for Region, Area and Close-up, and a gentle rim fade at the
 * Globe level. Bands set as angles had drifted with the globe's growth: Region's reached the rim, Close-up's a small
 * spot. zoom-3d: each level shows
 * the whole globe, in a volume that fits the sphere, the tallest route arc and the plane at its apex with SP-05's
 * margin (BoundsTest's tightest check). D41 re-spaced them for the 1.42 m Globe level, so Close-up stays under the
 * system's 2,700 dp: radii 0.28 → 0.33 → 0.39 → 0.46 in volumes 0.70 → 0.80 → 0.92 → 1.06, which is 0.57 → 0.67 → 0.79
 * → 0.93 m in 1.42 → 1.62 → 1.87 → 2.15 m volumes on the device (Area's room is for its edge labels; D46 grew Region's
 * and Close-up's for long labels raised on the terrain globe, Close-up to 2,688 dp); Close-up shows
 * the globe 1.64× its Globe size.
 */
object LevelSpecs {
    val L0 =
        LevelSpec(
            level = 0, thetaDeg = null, radiusM = null, volumeM = 0.70, maxTier = 1, dotRadiusM = 0.0025, maxLabelTier = 0,
        )
    val L1 =
        LevelSpec(
            level = 1, thetaDeg = 30.0, radiusM = 0.33, volumeM = 0.80, maxTier = 2, dotRadiusM = 0.0030, maxLabelTier = 1,
        )
    val L2 =
        LevelSpec(
            level = 2, thetaDeg = 20.0, radiusM = 0.39, volumeM = 0.92, maxTier = 3, dotRadiusM = 0.0035, maxLabelTier = 2,
        )
    val L3 =
        LevelSpec(
            level = 3, thetaDeg = 14.0, radiusM = 0.46, volumeM = 1.06, maxTier = 3, dotRadiusM = 0.0040, maxLabelTier = 3,
        )

    val ALL = listOf(L0, L1, L2, L3)

    /** Close-up, the deepest level. */
    val MAX_LEVEL: Int = ALL.lastIndex

    operator fun get(level: Int): LevelSpec = ALL[level]
}
