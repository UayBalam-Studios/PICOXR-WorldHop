package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.terrain.RampStop
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * One level of the tile pyramid (§6.4): t0 is [tiles] hemispheres of [px]²; t1 and t2 are [rows] × [cols] tiles of
 * [deg]° at [px]², row 0 at the north pole and column 0 at 180° W.
 */
@Serializable
data class TileLevel(val id: String, val px: Int, val tiles: Int = 0, val rows: Int = 0, val cols: Int = 0, val deg: Int = 0)

/** The terrain's world grid (D45): terrain/t0.png, [width] × [height] codes over the whole globe. */
@Serializable
data class TerrainWorld(val width: Int, val height: Int)

/** The terrain's tiles (D45): terrain/t1/, [rows] × [cols] tiles of [deg]° at [px]², row 0 at the north pole. */
@Serializable
data class TerrainTiles(val rows: Int, val cols: Int, val deg: Int, val px: Int)

/**
 * The manifest's terrain (D45, version 2): the code's [encoding] and range, the world grid [t0], the tiles [t1], and
 * the [oceanRamp]'s stops as [code, r, g, b] (linear light, OceanRamp).
 */
@Serializable
data class TerrainManifest(
    val encoding: String,
    val landMaxM: Int,
    val seaMaxM: Int,
    val t0: TerrainWorld,
    val t1: TerrainTiles,
    val sources: List<String> = emptyList(),
    val credit: String = "",
    val oceanRamp: List<List<Double>> = emptyList(),
) {
    /** True when this app reads the code: ReliefConfig's encoding and range. */
    val readable: Boolean
        get() = encoding == ReliefConfig.ENCODING && landMaxM == ReliefConfig.LAND_MAX_M.toInt() && seaMaxM == ReliefConfig.SEA_MAX_M.toInt()

    val rampStops: List<RampStop>
        get() = oceanRamp.filter { it.size == RAMP_FIELDS }.map { RampStop(it[0].toInt(), it[1], it[2], it[3]) }

    private companion object {
        const val RAMP_FIELDS = 4
    }
}

/**
 * The basemap's manifest.json (DATA-02, pure), written by tools/build_basemap.py. Unknown fields are ignored; the
 * credit is shown in About. Version 2 adds the [terrain] (D45); an older app ignores it.
 */
@Serializable
data class BasemapManifest(
    val version: Int,
    val source: String,
    val sourceWidth: Int,
    val sourceHeight: Int,
    val credit: String,
    val levels: List<TileLevel>,
    val terrain: TerrainManifest? = null,
) {
    fun level(id: String): TileLevel? = levels.firstOrNull { it.id == id }

    /** The terrain when this app can read it. */
    val readableTerrain: TerrainManifest? get() = terrain?.takeIf { it.readable }

    companion object {
        const val HEMISPHERES = "t0"
        const val REGION = "t1"
        const val AREA = "t2"

        private val format = Json { ignoreUnknownKeys = true }

        /** The manifest in [json], or null when it doesn't parse or lacks the t0 or t1 level. */
        fun parse(json: String): BasemapManifest? =
            try {
                format.decodeFromString(serializer(), json).takeIf { it.level(HEMISPHERES) != null && it.level(REGION) != null }
            } catch (e: IllegalArgumentException) {
                // SerializationException is an IllegalArgumentException.
                null
            }
    }
}
