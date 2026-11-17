package com.uaybalam.globehop.core.globe

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.GlobeLayoutConfig
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The airport markers' fade (D42, pure). Every dot and IATA label of a level has the opacity
 * alpha = smoothstep(cos θ_out, cos θ_in, n · f), where n is its airport's direction and f the focus drawn now, both in
 * the globe frame: the MarkerFade Shader Graph's own formula (tools/globe_materials/MarkerFade.usda).
 *
 * The band is set on screen, not on the globe: GlobeConfig gives it once, as fractions of the visible disc's radius
 * seen from VIEW_DISTANCE_M (90% to the rim, the human's red line), and [angleForDisc] turns each into the angle on
 * each level's sphere R_k that shows there. Angles set directly drifted as the globe grew (the human's report,
 * 2026-11-17). A pinch picks an airport where alpha ≥ 0.5 (FR-10 since D42): smoothstep is symmetric, so at
 * n · f ≥ (cos θ_in + cos θ_out) / 2.
 */
object MarkerFade {
    /** Each level's band in degrees on its sphere, for the device's globe (VOLUME_M). */
    private val innerDeg = DoubleArray(LevelSpecs.ALL.size) { angleForDisc(it, GlobeConfig.FADE_INNER_DISC) }
    private val outerDeg = DoubleArray(LevelSpecs.ALL.size) { angleForDisc(it, GlobeConfig.FADE_OUTER_DISC) }

    fun innerDeg(level: Int): Double = innerDeg[level]

    fun outerDeg(level: Int): Double = outerDeg[level]

    fun cosInner(level: Int): Double = cos(Math.toRadians(innerDeg[level]))

    fun cosOuter(level: Int): Double = cos(Math.toRadians(outerDeg[level]))

    /** The opacity of a marker whose direction has dot product [c] with the focus, at [level]. */
    fun alpha(level: Int, c: Double): Double = smoothstep(cosOuter(level), cosInner(level), c)

    /** The dot product with the focus where alpha is 0.5: where a marker becomes pickable. */
    fun pickCos(level: Int): Double = (cosInner(level) + cosOuter(level)) / 2

    /**
     * The angle on [level]'s sphere, from the point facing the viewer, of the marker that shows at [disc] of the
     * visible disc's radius (screen-plane, 1 is the rim), seen from [distanceM]. A point θ round the sphere (radius R,
     * center d away) shows at tan = R sin θ / (d − R cos θ); the rim at R / √(d² − R²). Solving
     * R sin θ + k R cos θ = k d with k = disc × the rim's tangent gives θ = asin(k d / (R √(1 + k²))) − atan(k).
     */
    fun angleForDisc(
        level: Int,
        disc: Double,
        geometry: GlobeGeometry = GlobeGeometry(),
        distanceM: Double = GlobeLayoutConfig.VIEW_DISTANCE_M,
    ): Double {
        val r = LevelSpecs[level].surfaceRadiusM(geometry)
        val k = disc * r / sqrt(distanceM * distanceM - r * r)
        return Math.toDegrees(asin((k * distanceM / (r * sqrt(1 + k * k))).coerceIn(-1.0, 1.0)) - atan(k))
    }

    /** Where on the visible disc (a fraction of its radius) the marker [deg] round [level]'s sphere shows. */
    fun discAt(
        level: Int,
        deg: Double,
        geometry: GlobeGeometry = GlobeGeometry(),
        distanceM: Double = GlobeLayoutConfig.VIEW_DISTANCE_M,
    ): Double {
        val r = LevelSpecs[level].surfaceRadiusM(geometry)
        val theta = Math.toRadians(deg)
        val rim = r / sqrt(distanceM * distanceM - r * r)
        return r * sin(theta) / (distanceM - r * cos(theta)) / rim
    }

    /** The focus in the globe frame for the globe's orientation [q]: conj(q) · ẑ, the vector O maps onto the view's +z. */
    fun focusDir(q: Quat): Vec3 = q.conjugate().rotate(Vec3(0.0, 0.0, 1.0))

    /**
     * [focusDir] for the orientation (x, y, z, w) in [q], written into [out] without allocating (FrameDriver's path,
     * TECH-08): the third row of O's rotation matrix, (2(xz − wy), 2(yz + wx), 1 − 2(x² + y²)).
     */
    fun focusDirInto(q: DoubleArray, out: DoubleArray) {
        val x = q[0]
        val y = q[1]
        val z = q[2]
        val w = q[3]
        out[0] = 2 * (x * z - w * y)
        out[1] = 2 * (y * z + w * x)
        out[2] = 1 - 2 * (x * x + y * y)
    }

    /** GLSL's smoothstep: 0 at or below [low], 1 at or above [high], 3t² − 2t³ between. */
    fun smoothstep(low: Double, high: Double, x: Double): Double {
        val t = ((x - low) / (high - low)).coerceIn(0.0, 1.0)
        return t * t * (3 - 2 * t)
    }
}
