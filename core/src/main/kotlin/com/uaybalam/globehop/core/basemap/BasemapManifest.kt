package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.config.BasemapConfig
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.terrain.RampStop
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * One level of imagery tiles (§6.4): t0 is [tiles] hemispheres of [px]², the sharp globe's fallback since D48 (which
 * dropped the t1 and t2 tiles of [rows] × [cols] at [deg]°).
 */
@Serializable
data class TileLevel(val id: String, val px: Int, val tiles: Int = 0, val rows: Int = 0, val cols: Int = 0, val deg: Int = 0)

/** The terrain's world grid (D45): terrain/t0.png, [width] × [height] codes over the whole globe. */
@Serializable
data class TerrainWorld(val width: Int, val height: Int)

/**
 * The manifest's terrain (D45): the code's [encoding] and range, the world grid [t0] and the [oceanRamp]'s stops as
 * [code, r, g, b] (linear light, OceanRamp). Version 2's t1 tiles went with D48; an older manifest's are ignored.
 */
@Serializable
data class TerrainManifest(
    val encoding: String,
    val landMaxM: Int,
    val seaMaxM: Int,
    val t0: TerrainWorld,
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
 * One of the sharp globe's textures (D48): a KTX file under basemap/ ([file]), [width] × [height] with [mips] levels,
 * GPU-compressed as [format] (`ASTC6x6_SRGB`, `ASTC4x4`), its colours' [gamut] (`DisplayP3` for the imagery, `none`
 * for the relief's data), its [bytes] and [sha256], and for the relief the [slopeMax] its slopes were written with.
 */
@Serializable
data class SharpTexture(
    val file: String,
    val width: Int,
    val height: Int,
    val format: String,
    val gamut: String = "",
    val glInternalFormat: Int,
    val mips: Int,
    val bytes: Long,
    val sha256: String,
    val slopeMax: Double? = null,
) {
    /** True when this is the [width] × [height] [format] this app draws, with its full mip chain. */
    fun matches(
        format: String,
        width: Int,
        height: Int,
    ): Boolean = this.format == format && this.width == width && this.height == height && mips == fullChain(width, height)

    companion object {
        /** The levels down to 1 × 1. */
        fun fullChain(
            width: Int,
            height: Int,
        ): Int = Int.SIZE_BITS - maxOf(width, height).countLeadingZeroBits()
    }
}

/** The sharp globe (D48): the whole globe's [imagery] and [relief], and the tool that compressed them. */
@Serializable
data class SharpManifest(val imagery: SharpTexture, val relief: SharpTexture, val encoder: String = "")

/**
 * The basemap's manifest.json (DATA-02, pure), written by tools/build_basemap.py. Unknown fields are ignored; the
 * credit is shown in About. Version 2 added the [terrain] (D45); version 3 (D48) the [sharp] globe, and dropped the
 * t1 and t2 tiles and the terrain's t1.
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
    val sharp: SharpManifest? = null,
) {
    fun level(id: String): TileLevel? = levels.firstOrNull { it.id == id }

    /** The terrain when this app can read it. */
    val readableTerrain: TerrainManifest? get() = terrain?.takeIf { it.readable }

    /** The sharp imagery when it's the texture this app draws (BasemapConfig's format, size and gamut). */
    val readableSharpImagery: SharpTexture?
        get() =
            sharp?.imagery?.takeIf {
                it.matches(BasemapConfig.SHARP_IMAGERY_FORMAT, BasemapConfig.SHARP_IMAGERY_WIDTH, BasemapConfig.SHARP_IMAGERY_HEIGHT) &&
                    it.gamut == BasemapConfig.SHARP_IMAGERY_GAMUT
            }

    /** The sharp relief when this app reads it: its format and size, and slopes written with SLOPE_MAX_SHARP. */
    val readableSharpRelief: SharpTexture?
        get() =
            sharp?.relief?.takeIf {
                it.matches(BasemapConfig.SHARP_RELIEF_FORMAT, BasemapConfig.SHARP_RELIEF_WIDTH, BasemapConfig.SHARP_RELIEF_HEIGHT) &&
                    it.slopeMax == ReliefConfig.SLOPE_MAX_SHARP
            }

    companion object {
        const val HEMISPHERES = "t0"

        private val format = Json { ignoreUnknownKeys = true }

        /** The manifest in [json], or null when it doesn't parse or lacks the t0 level. */
        fun parse(json: String): BasemapManifest? =
            try {
                format.decodeFromString(serializer(), json).takeIf { it.level(HEMISPHERES) != null }
            } catch (e: IllegalArgumentException) {
                // SerializationException is an IllegalArgumentException.
                null
            }
    }
}
