package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.config.ReliefConfig
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.math.Vec3
import com.uaybalam.worldhop.core.mesh.MeshData
import com.uaybalam.worldhop.core.mesh.PlacedLabel
import kotlin.math.acos
import kotlin.math.max

/**
 * Markers on the terrain globe (D45, pure; D46 made it the whole globe at every level, so a marker's lift no longer
 * depends on where the detail patch is). A marker stands on the highest smoothed land (GlobeHeights) within its
 * footprint (a dot's radius, a label's far corner) plus LIFT_REACH globe cells: every terrain-globe vertex of a triangle
 * under it lies that close, and the detail patch lies on those triangles, so nothing under a dot or a label pokes
 * through it. Its lift is that height × RISE × R_k / R_E, the globe's own rise at that level. Valley airports float a
 * little. Picking accounts for the lift (GlobePicker).
 */
object TerrainLift {
    /** Meters at [level]'s scale that a meter of terrain rises: [rise] × R_k / R_E. */
    fun scale(
        level: Int,
        geometry: GlobeGeometry = GlobeGeometry(),
        rise: Double = ReliefConfig.RISE,
    ): Double = rise * LevelSpecs[level].surfaceRadiusM(geometry) / ReliefConfig.EARTH_RADIUS_M

    /** How far round its airport a marker's stand reaches: LIFT_REACH globe cells past [footprintDeg]. */
    fun reachDeg(footprintDeg: Double = 0.0): Double = ReliefConfig.LIFT_REACH * ReliefConfig.GLOBE_SPACING_DEG + footprintDeg

    /** The terrain a marker at [at] covering [footprintDeg] stands on, in meters: the highest smoothed land within reach. */
    fun heightM(
        heights: GlobeHeights,
        at: LatLon,
        footprintDeg: Double = 0.0,
    ): Double = max(0.0, heights.maxWithin(at.lat, at.lon, reachDeg(footprintDeg)))

    /** A marker's lift at [level] on terrain [heightM] meters high, in meters at the level's scale. */
    fun liftM(
        heightM: Double,
        level: Int,
        geometry: GlobeGeometry = GlobeGeometry(),
        rise: Double = ReliefConfig.RISE,
    ): Double = max(0.0, heightM) * scale(level, geometry, rise)

    /** A dot's footprint at [level]: its radius, in degrees round the sphere. */
    fun dotFootprintDeg(
        level: Int,
        geometry: GlobeGeometry = GlobeGeometry(),
    ): Double = Math.toDegrees(LevelSpecs[level].dotRadiusM(geometry) / LevelSpecs[level].surfaceRadiusM(geometry))

    /** How far round the sphere [label]'s farthest corner lies from its airport, in degrees. */
    fun labelReachDeg(label: PlacedLabel): Double {
        val n = GlobeMath.unit(label.request.at)
        val halfW = label.right * (label.widthM / 2)
        val halfH = label.up * (label.heightM / 2)
        val corners = listOf(halfW + halfH, halfW - halfH, halfH - halfW, (halfW + halfH) * -1.0)
        return corners.maxOf { angleDeg(n, (label.center + it).normalized()) }
    }

    /**
     * Each vertex's terrain height for [mesh], whose normals are their markers' directions (D42): [heightOf] runs once
     * per marker, with the normal exactly as the mesh stores it, so a label's letters and its dot share one lift.
     */
    fun vertexHeights(
        mesh: MeshData,
        heightOf: (Vec3) -> Double,
    ): FloatArray {
        val cache = HashMap<Triple<Float, Float, Float>, Float>()
        val n = mesh.normals
        return FloatArray(mesh.vertexCount) { v ->
            val key = Triple(n[v * 3], n[v * 3 + 1], n[v * 3 + 2])
            cache.getOrPut(key) { max(0.0, heightOf(Vec3(key.first.toDouble(), key.second.toDouble(), key.third.toDouble()))).toFloat() }
        }
    }

    /**
     * [base]'s positions with each vertex moved out along its normal by its marker's lift at [level], into [out]
     * (positions' size); [heights] holds each vertex's terrain height ([vertexHeights]).
     */
    fun lifted(
        base: MeshData,
        heights: FloatArray,
        level: Int,
        geometry: GlobeGeometry,
        out: FloatArray,
        rise: Double = ReliefConfig.RISE,
    ) {
        val k = scale(level, geometry, rise)
        val p = base.positions
        val nrm = base.normals
        for (v in 0 until base.vertexCount) {
            val i = v * 3
            val lift = heights[v] * k
            out[i] = (p[i] + nrm[i] * lift).toFloat()
            out[i + 1] = (p[i + 1] + nrm[i + 1] * lift).toFloat()
            out[i + 2] = (p[i + 2] + nrm[i + 2] * lift).toFloat()
        }
    }

    private fun angleDeg(
        a: Vec3,
        b: Vec3,
    ): Double = Math.toDegrees(acos((a dot b).coerceIn(-1.0, 1.0)))
}
