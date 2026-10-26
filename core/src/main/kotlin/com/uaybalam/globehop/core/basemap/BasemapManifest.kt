package com.uaybalam.globehop.core.basemap

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * One level of the tile pyramid (§6.4): t0 is [tiles] hemispheres of [px]²; t1 and t2 are [rows] × [cols] tiles of
 * [deg]° at [px]², row 0 at the north pole and column 0 at 180° W.
 */
@Serializable
data class TileLevel(val id: String, val px: Int, val tiles: Int = 0, val rows: Int = 0, val cols: Int = 0, val deg: Int = 0)

/**
 * The basemap's manifest.json (DATA-02, pure), written by tools/build_basemap.py. Unknown fields are ignored; the
 * credit is shown in About.
 */
@Serializable
data class BasemapManifest(
    val version: Int,
    val source: String,
    val sourceWidth: Int,
    val sourceHeight: Int,
    val credit: String,
    val levels: List<TileLevel>,
) {
    fun level(id: String): TileLevel? = levels.firstOrNull { it.id == id }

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
