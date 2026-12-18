package com.uaybalam.worldhop.ecs

import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.LatLon
import com.uaybalam.worldhop.core.terrain.GlobeHeights
import com.uaybalam.worldhop.core.terrain.TerrainLift

/**
 * How far a level's markers stand above R_k (D45, D46): on the terrain globe, which rises [rise] × the smoothed world
 * terrain ([heights]) everywhere at every level, so the lift doesn't depend on where the detail patch is; nothing
 * without terrain. Each airport stands on the highest land within its footprint, the ring's halo or a label's far corner
 * included, so no peak pokes through a pin's foot, the ring or a label (TerrainLift). Data, so a level's markers move
 * only when it changes.
 */
data class MarkerLift(val rise: Double, val heights: GlobeHeights?) {
    /** The lift at [at] on [level], in meters at the level's scale, for a marker reaching [extraReachDeg] past its airport. */
    fun liftM(at: LatLon, level: Int, geometry: GlobeGeometry, extraReachDeg: Double = 0.0): Double {
        val grid = heights ?: return 0.0
        if (rise <= 0.0) return 0.0
        val halo = Math.toDegrees(GlobeConfig.RING_HALO_DOTS * LevelSpecs[level].dotRadiusM(geometry) / LevelSpecs[level].surfaceRadiusM(geometry))
        return TerrainLift.liftM(TerrainLift.heightM(grid, at, maxOf(halo, extraReachDeg)), level, geometry, rise)
    }

    /** A dot's lift at [at] on [level], for picking (GlobePicker): its footprint is its radius. */
    fun dotLiftM(at: LatLon, level: Int, geometry: GlobeGeometry): Double {
        val grid = heights ?: return 0.0
        if (rise <= 0.0) return 0.0
        return TerrainLift.liftM(TerrainLift.heightM(grid, at, TerrainLift.dotFootprintDeg(level, geometry)), level, geometry, rise)
    }

    companion object {
        val NONE = MarkerLift(0.0, null)
    }
}
