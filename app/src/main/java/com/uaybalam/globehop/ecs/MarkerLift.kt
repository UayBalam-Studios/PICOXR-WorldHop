package com.uaybalam.globehop.ecs

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.core.terrain.HeightField
import com.uaybalam.globehop.core.terrain.TerrainLift

/**
 * How far a level's trip markers (pins, the ring, their labels) stand above R_k (D45): on the terrain risen under the
 * patch round [focus], at a level that rises, from the [world] grid; nothing at the Globe level and Region, without a
 * patch or without terrain. Each airport stands on the highest land within its reach, the ring's halo or a label's far
 * corner included, so no peak pokes through a pin's foot, the ring or a label (TerrainLift). Data, so a level's markers
 * move only when it changes.
 */
data class MarkerLift(val focus: LatLon?, val rise: Double, val world: HeightField?) {
    /** The lift at [at] on [level], in meters at the level's scale, for a marker reaching [extraReachDeg] past its airport. */
    fun liftM(at: LatLon, level: Int, geometry: GlobeGeometry, extraReachDeg: Double = 0.0): Double {
        val center = focus ?: return 0.0
        val grid = world ?: return 0.0
        if (!TerrainLift.rises(level, rise)) return 0.0
        val halo = Math.toDegrees(GlobeConfig.RING_HALO_DOTS * LevelSpecs[level].dotRadiusM(geometry) / LevelSpecs[level].surfaceRadiusM(geometry))
        val stand = TerrainLift.stand(grid, at, level, maxOf(halo, extraReachDeg))
        return TerrainLift.liftM(stand.heightM, GlobeMath.unit(at), GlobeMath.unit(center), level, geometry, rise, stand.reachDeg)
    }

    companion object {
        val NONE = MarkerLift(null, 0.0, null)
    }
}
