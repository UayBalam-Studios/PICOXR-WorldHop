package com.uaybalam.globehop.core.terrain

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.mesh.MeshData
import com.uaybalam.globehop.core.mesh.PlacedLabel
import kotlin.math.acos
import kotlin.math.max

/**
 * Markers on risen terrain (D45, pure). At a level that rises (RISE > 0) the detail patch lifts the land around the
 * focus, so the markers there stand on it. A marker's terrain height is the highest land of the world grid (t0) within
 * LIFT_REACH × the level's spacing, and past its label's far edge when it has one, × LIFT_MARGIN: each patch vertex
 * that can reach it is a box mean at the spacing, never above that, so no terrain pokes through a dot or a label.
 * Valley airports float a little. Its lift is that height risen like the patch (× RISE × R_k / R_E × the patch's
 * [feather]), the feather taken where its reach comes nearest the focus: the terrain it covers on the focus's side
 * fades less than at its own spot, and at ×40 the Pamirs rose through LBD's label 13.4° out (2026-11-19). Markers off
 * the patch, over the flat base sphere, aren't lifted. Picking stays on R_k: a
 * pinch on the most lifted marker, seen obliquely, lands up to about 132 km off its airport at Close-up's ×40, under
 * half the 277 km pick radius, so the airport stays a candidate (TerrainLiftTest).
 */
object TerrainLift {
    /** What a marker stands on: the highest land within [reachDeg] of its airport, × LIFT_MARGIN ([terrainM]). */
    data class Stand(val heightM: Double, val reachDeg: Double)

    /** A marker mesh's stands by vertex ([vertexStands]): each vertex's marker's terrain height and reach. */
    class VertexStands(val heights: FloatArray, val reaches: FloatArray)

    fun rises(
        level: Int,
        rise: Double = ReliefConfig.RISE[level],
    ): Boolean = rise > 0.0 && LevelSpecs[level].thetaDeg != null

    /** Meters at [level]'s scale that a meter of terrain rises: [rise] × R_k / R_E. */
    fun scale(
        level: Int,
        geometry: GlobeGeometry = GlobeGeometry(),
        rise: Double = ReliefConfig.RISE[level],
    ): Double = rise * LevelSpecs[level].surfaceRadiusM(geometry) / ReliefConfig.EARTH_RADIUS_M

    /** The patch's feather at [angleDeg] from its focus: 1 within (1 − FEATHER) θ, a smoothstep down to 0 at θ. */
    fun feather(
        angleDeg: Double,
        thetaDeg: Double,
    ): Double {
        val t = ((thetaDeg - angleDeg) / (ReliefConfig.FEATHER * thetaDeg)).coerceIn(0.0, 1.0)
        return t * t * (3 - 2 * t)
    }

    /**
     * The terrain a marker at [at] stands on at a cap [level], whether or not it rises now, in meters: the highest land
     * within LIFT_REACH × the level's spacing, widened by [extraReachDeg] for its label, × LIFT_MARGIN.
     */
    fun terrainM(
        world: HeightField,
        at: LatLon,
        level: Int,
        extraReachDeg: Double = 0.0,
    ): Double {
        val reach = reachDeg(level, extraReachDeg)
        if (reach <= 0.0) return 0.0
        return world.maxLandWithin(at.lat, at.lon, reach) * ReliefConfig.LIFT_MARGIN
    }

    /** How far round its airport a marker's stand reaches at a cap [level]: LIFT_REACH × the spacing + [extraReachDeg]. */
    fun reachDeg(
        level: Int,
        extraReachDeg: Double = 0.0,
    ): Double {
        val spacing = ReliefConfig.CAP_SPACING_DEG[level]
        return if (spacing <= 0.0) 0.0 else ReliefConfig.LIFT_REACH * spacing + extraReachDeg
    }

    /** A marker's [Stand] at [at] on [level]: [terrainM] and [reachDeg] for the same reach. */
    fun stand(
        world: HeightField,
        at: LatLon,
        level: Int,
        extraReachDeg: Double = 0.0,
    ): Stand = Stand(terrainM(world, at, level, extraReachDeg), reachDeg(level, extraReachDeg))

    /** [terrainM] where [level] rises with [rise], else 0. */
    fun heightM(
        world: HeightField,
        at: LatLon,
        level: Int,
        extraReachDeg: Double = 0.0,
        rise: Double = ReliefConfig.RISE[level],
    ): Double = if (rises(level, rise)) terrainM(world, at, level, extraReachDeg) else 0.0

    /** How far round the sphere [label]'s farthest corner lies from its airport, in degrees. */
    fun labelReachDeg(label: PlacedLabel): Double {
        val n = GlobeMath.unit(label.request.at)
        val halfW = label.right * (label.widthM / 2)
        val halfH = label.up * (label.heightM / 2)
        val corners = listOf(halfW + halfH, halfW - halfH, halfH - halfW, (halfW + halfH) * -1.0)
        return corners.maxOf { angleDeg(n, (label.center + it).normalized()) }
    }

    /**
     * A marker's lift for [focus] (both unit directions in the globe frame), in meters at [level]'s scale; [reachDeg] is
     * its stand's reach, so the feather is taken [reachDeg] nearer the focus, where the terrain it covers rises most.
     */
    fun liftM(
        heightM: Double,
        n: Vec3,
        focus: Vec3,
        level: Int,
        geometry: GlobeGeometry = GlobeGeometry(),
        rise: Double = ReliefConfig.RISE[level],
        reachDeg: Double = 0.0,
    ): Double {
        val theta = LevelSpecs[level].thetaDeg
        if (heightM <= 0.0 || theta == null || !rises(level, rise)) return 0.0
        return heightM * scale(level, geometry, rise) * feather(max(0.0, angleDeg(n, focus) - reachDeg), theta)
    }

    /**
     * Each vertex's stand for [mesh], whose normals are their markers' directions (D42): [standOf] runs once per marker,
     * with the normal exactly as the mesh stores it, so a label's letters and its dot share one lift.
     */
    fun vertexStands(
        mesh: MeshData,
        standOf: (Vec3) -> Stand,
    ): VertexStands {
        val cache = HashMap<Triple<Float, Float, Float>, Stand>()
        val n = mesh.normals
        val heights = FloatArray(mesh.vertexCount)
        val reaches = FloatArray(mesh.vertexCount)
        for (v in 0 until mesh.vertexCount) {
            val key = Triple(n[v * 3], n[v * 3 + 1], n[v * 3 + 2])
            val stand = cache.getOrPut(key) { standOf(Vec3(key.first.toDouble(), key.second.toDouble(), key.third.toDouble())) }
            heights[v] = max(0.0, stand.heightM).toFloat()
            reaches[v] = stand.reachDeg.toFloat()
        }
        return VertexStands(heights, reaches)
    }

    /**
     * [base]'s positions with each vertex moved out along its normal by its marker's lift for [focus], into [out]
     * (positions' size); [stands] holds each vertex's stand ([vertexStands]). No allocation: it runs when the patch moves
     * (RefreshDetail).
     */
    fun relift(
        base: MeshData,
        stands: VertexStands,
        focus: Vec3,
        level: Int,
        geometry: GlobeGeometry,
        out: FloatArray,
        rise: Double = ReliefConfig.RISE[level],
    ) {
        val k = scale(level, geometry, rise)
        val theta = LevelSpecs[level].thetaDeg
        val p = base.positions
        val nrm = base.normals
        val heights = stands.heights
        val reaches = stands.reaches
        for (v in 0 until base.vertexCount) {
            val i = v * 3
            var lift = 0.0
            if (theta != null && k > 0.0 && heights[v] > 0f) {
                val c = (nrm[i] * focus.x + nrm[i + 1] * focus.y + nrm[i + 2] * focus.z).coerceIn(-1.0, 1.0)
                lift = heights[v] * k * feather(max(0.0, Math.toDegrees(acos(c)) - reaches[v]), theta)
            }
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
