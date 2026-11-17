package com.uaybalam.globehop.core.mesh

import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.globe.VisibleSet
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.cos
import kotlin.math.sin

/**
 * Airport dots (FR-13, D-16, D42; pure): one quad per airport of a level's tiers over the whole sphere, all in one mesh
 * that the MarkerFade material fades by each airport's angle from the focus, so turning the globe rebuilds nothing.
 * Each quad lies in its airport's tangent plane, spanned by east e = (cos λ, 0, −sin λ) and north
 * n = (−sin φ sin λ, cos φ, −sin φ cos λ), centered at R_k + DOT_LIFT_M on its normal in the globe frame (the level's
 * marker root undoes L0Group's growth), and shows its tier's disc sprite: the quad's half size is the level's dot radius
 * × the tier's factor / DOT_SPRITE_FILL, so the disc keeps FR-13's radius. Every vertex's normal is the airport's
 * direction, the shader's input. Small airports come first, so larger dots draw over them (one transparent mesh
 * draws in index order). 4 vertices and 2 triangles per dot.
 */
object DotMeshBuilder {
    const val VERTICES_PER_DOT = 4
    const val TRIANGLES_PER_DOT = 2

    /**
     * Every airport [level] shows except [exclude] (From and To get pins, FR-15), each textured from its tier's cell in
     * [sprites] (UVs with a top-left origin, flipped per [flipV] as every globe mesh is).
     */
    fun layer(
        index: AirportIndex,
        level: Int,
        exclude: Set<String>,
        sprites: Map<Tier, AtlasCell>,
        geometry: GlobeGeometry = GlobeGeometry(),
        flipV: Boolean = GlobeConfig.FLIP_V,
        windingCcw: Boolean = GlobeConfig.WINDING_CCW,
    ): MeshData {
        val spec = LevelSpecs[level]
        val tiers = Tier.entries.filter { VisibleSet.shows(level, it) }.sortedByDescending { it.number }
        val airports = tiers.flatMap { tier -> index.tier(tier).filter { it.iata !in exclude }.map { tier to it } }
        val centerRadius = spec.surfaceRadiusM(geometry) + GlobeConfig.DOT_LIFT_M * geometry.scale
        val positions = FloatArray(airports.size * VERTICES_PER_DOT * AXES)
        val normals = FloatArray(positions.size)
        val uvs = FloatArray(airports.size * VERTICES_PER_DOT * 2)
        val indices = IntArray(airports.size * TRIANGLES_PER_DOT * AXES)
        for ((dot, entry) in airports.withIndex()) {
            val (tier, airport) = entry
            val cell = checkNotNull(sprites[tier]) { "no sprite for $tier" }
            val half = spec.dotRadiusM(geometry) * GlobeConfig.DOT_TIER_FACTORS[tier.number - 1] / GlobeConfig.DOT_SPRITE_FILL
            val phi = Math.toRadians(airport.lat)
            val lambda = Math.toRadians(airport.lon)
            val n = Vec3(cos(phi) * sin(lambda), sin(phi), cos(phi) * cos(lambda))
            val east = Vec3(cos(lambda), 0.0, -sin(lambda)) * half
            val north = Vec3(-sin(phi) * sin(lambda), cos(phi), -sin(phi) * cos(lambda)) * half
            val center = n * centerRadius
            // Top-left, top-right, bottom-left, bottom-right, as LabelQuadBuilder lays out a quad.
            val corners = arrayOf(center - east + north, center + east + north, center - east - north, center + east - north)
            val us = floatArrayOf(cell.u0, cell.u1, cell.u0, cell.u1)
            val vs = floatArrayOf(cell.v0, cell.v0, cell.v1, cell.v1)
            val base = dot * VERTICES_PER_DOT
            for ((c, corner) in corners.withIndex()) {
                val p = (base + c) * AXES
                positions[p] = corner.x.toFloat()
                positions[p + 1] = corner.y.toFloat()
                positions[p + 2] = corner.z.toFloat()
                normals[p] = n.x.toFloat()
                normals[p + 1] = n.y.toFloat()
                normals[p + 2] = n.z.toFloat()
                val t = (base + c) * 2
                uvs[t] = us[c]
                uvs[t + 1] = if (flipV) 1f - vs[c] else vs[c]
            }
            quadIndices(base, windingCcw).copyInto(indices, dot * TRIANGLES_PER_DOT * AXES)
        }
        return MeshData(positions, normals, uvs, indices)
    }

    /** Two triangles over a quad's top-left, top-right, bottom-left, bottom-right corners, counter-clockwise from outside. */
    fun quadIndices(base: Int, windingCcw: Boolean = GlobeConfig.WINDING_CCW): IntArray =
        if (windingCcw) intArrayOf(base, base + 2, base + 3, base, base + 3, base + 1) else intArrayOf(base, base + 3, base + 2, base, base + 1, base + 3)

    private const val AXES = 3
}
