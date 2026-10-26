package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.globe.VisibleSet
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Quat
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.cos
import kotlin.math.sin

/**
 * Airport dots (FR-13, D-16, pure): one hexagon disc per airport, all of a tier in one mesh. Each disc lies in the
 * airport's tangent plane, spanned by east e = (cos λ, 0, −sin λ) and north = (−sin φ sin λ, cos φ, −sin φ cos λ),
 * centered at (R + DOT_LIFT_M) on its normal, with radial normals: 7 vertices and 6 triangles per dot. The radius is
 * the level's dot radius times the tier's factor.
 */
object DotMeshBuilder {
    const val VERTICES_PER_DOT = 7
    const val TRIANGLES_PER_DOT = 6

    /**
     * The Globe-level dots for [tier], in the globe frame (L0Group's rotation turns them), leaving out [exclude]:
     * the From and To airports, which get pins (FR-15).
     */
    fun l0(
        index: AirportIndex,
        tier: Tier,
        exclude: Set<String>,
        geometry: GlobeGeometry = GlobeGeometry(),
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): MeshData {
        val airports = index.tier(tier).filter { it.iata !in exclude }
        val centerRadius = geometry.r0M + GlobeConfig.DOT_LIFT_M * geometry.scale
        val dotRadius = LevelSpecs.L0.dotRadiusM(geometry) * GlobeConfig.DOT_TIER_FACTORS[tier.number - 1]
        return discs(airports, Quat.IDENTITY, Vec3.ZERO, centerRadius, dotRadius, windingCcw)
    }

    /**
     * The dots for [tier] on cap [level] centered on [focus], in view coordinates relative to the content center
     * (CapGroup isn't rotated): airports drawn on the lens (VisibleSet) except [exclude], turned by O(focus) onto
     * the cap's sphere, c_k + (R_k + DOT_LIFT_M) · u.
     */
    fun cap(
        index: AirportIndex,
        tier: Tier,
        level: Int,
        focus: LatLon,
        exclude: Set<String>,
        geometry: GlobeGeometry = GlobeGeometry(),
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): MeshData {
        val spec = LevelSpecs[level]
        val orientation = GlobeMath.orientation(focus)
        val airports =
            index.tier(tier).filter {
                it.iata !in exclude && VisibleSet.drawnOnCap(level, orientation.rotate(GlobeMath.unit(it.latLon)))
            }
        val centerRadius = spec.surfaceRadiusM(geometry) + GlobeConfig.DOT_LIFT_M * geometry.scale
        val dotRadius = spec.dotRadiusM(geometry) * GlobeConfig.DOT_TIER_FACTORS[tier.number - 1]
        return discs(airports, orientation, CapMeshBuilder.center(level, geometry), centerRadius, dotRadius, windingCcw)
    }

    /** One disc per airport: its normal, east and north turned by [rotation], centered at [origin] + normal × [centerRadius]. */
    private fun discs(
        airports: List<Airport>,
        rotation: Quat,
        origin: Vec3,
        centerRadius: Double,
        dotRadius: Double,
        windingCcw: Boolean,
    ): MeshData {
        val positions = FloatArray(airports.size * VERTICES_PER_DOT * AXES)
        val normals = FloatArray(positions.size)
        val uvs = FloatArray(airports.size * VERTICES_PER_DOT * 2)
        val indices = IntArray(airports.size * TRIANGLES_PER_DOT * AXES)
        var p = 0
        var t = 0
        for ((dot, airport) in airports.withIndex()) {
            val phi = Math.toRadians(airport.lat)
            val lambda = Math.toRadians(airport.lon)
            val n = rotation.rotate(Vec3(cos(phi) * sin(lambda), sin(phi), cos(phi) * cos(lambda)))
            val east = rotation.rotate(Vec3(cos(lambda), 0.0, -sin(lambda)))
            val north = rotation.rotate(Vec3(-sin(phi) * sin(lambda), cos(phi), -sin(phi) * cos(lambda)))
            val center = origin + n * centerRadius
            val base = dot * VERTICES_PER_DOT
            for (v in 0 until VERTICES_PER_DOT) {
                // Vertex 0 is the center; 1–6 go around it counter-clockwise seen from outside (e × north = n).
                val (c, s) = if (v == 0) 0.0 to 0.0 else ring[v - 1]
                positions[p] = (center.x + (east.x * c + north.x * s) * dotRadius).toFloat()
                positions[p + 1] = (center.y + (east.y * c + north.y * s) * dotRadius).toFloat()
                positions[p + 2] = (center.z + (east.z * c + north.z * s) * dotRadius).toFloat()
                normals[p] = n.x.toFloat()
                normals[p + 1] = n.y.toFloat()
                normals[p + 2] = n.z.toFloat()
                p += AXES
            }
            for (k in 0 until TRIANGLES_PER_DOT) {
                val a = base + 1 + k
                val b = base + 1 + (k + 1) % TRIANGLES_PER_DOT
                indices[t] = base
                indices[t + 1] = if (windingCcw) a else b
                indices[t + 2] = if (windingCcw) b else a
                t += AXES
            }
        }
        return MeshData(positions, normals, uvs, indices)
    }

    private const val AXES = 3

    /** cos and sin of the six hexagon corners, 60° apart. */
    private val ring: List<Pair<Double, Double>> =
        (0 until TRIANGLES_PER_DOT).map { k ->
            val angle = Math.toRadians(60.0 * k)
            cos(angle) to sin(angle)
        }
}
