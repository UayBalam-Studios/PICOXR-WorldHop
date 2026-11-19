package com.uaybalam.globehop.core.config

/**
 * Globe relief (D45): the terrain tools/build_basemap.py writes, how strongly slopes catch the light, and how far the
 * close levels' terrain rises. Per-level arrays are indexed by level: Globe, Region, Area, Close-up.
 */
object ReliefConfig {
    /** The terrain code's range: land 128 + round(127 √(h / LAND_MAX_M)), water 127 − round(127 √(d / SEA_MAX_M)). */
    const val LAND_MAX_M = 6400.0
    const val SEA_MAX_M = 8000.0

    /** The square-root code the manifest names (`terrain.encoding`). */
    const val ENCODING = "sqrt"

    /** The Earth the terrain's meters are on (GlobeMath.EARTH_RADIUS_KM). */
    const val EARTH_RADIUS_M = 6_371_008.8

    /**
     * How far each level's terrain rises, × its true height: none at the Globe level and Region, ×40 at Area and
     * Close-up, so the Andes and Tibet stand about 30 mm proud at Close-up. The Blender look-dev's pick was ×15
     * (docs/evidence/relief/00_lookdev_sheet_heights.png). The human raised it (2026-11-19) after the before-and-after:
     * ×15's 11 mm at Close-up, about 0.82 m away, is about 3.6 arcminutes of stereo disparity, near the smallest a
     * headset shows, and the rise points at the viewer, so nothing else shows it (32_compare_rise_limb.png).
     */
    val RISE = doubleArrayOf(0.0, 0.0, 40.0, 40.0)

    /**
     * How strongly slopes catch the light: the shading normal is n − SHADE · ∇h. The Globe level's slopes come from
     * the coarser t0 terrain (19.5 km a texel), so it needs more. The look-dev's 60, 25, 20 and 20 landed close to the
     * relief painted into the imagery D45 replaced, so the change hardly showed; the human chose 150 at the Globe level
     * and 50 closer in (2026-11-19, 30_compare_globe.png and 31_compare_closeup.png), and Region keeps its ratio to Area.
     */
    val SHADE = doubleArrayOf(150.0, 62.5, 50.0, 50.0)

    /** shade = clamp(1 + GAIN · (n'·L − n·L), 0, 2): flat land keeps its colour (relief only, the human's choice). */
    const val GAIN = 1.0

    /** The detail patch's grid spacing per level (geo-anchored rows, TerrainPatchBuilder); the Globe level has none. */
    val CAP_SPACING_DEG = doubleArrayOf(0.0, 1.0, 0.5, 0.35)

    /** The rise fades out over the patch's outer FEATHER of θ_k, so the patch meets the base sphere without a step. */
    const val FEATHER = 0.15

    /** The light in the view frame (x right, y up, z toward the viewer): upper left, 35° above the focus's horizon. */
    const val LIGHT_VIEW_X = -1.0
    const val LIGHT_VIEW_Y = 1.0
    const val LIGHT_VIEW_Z = 1.0

    /**
     * Slopes in a terrain texture: 128 ± round(127 √(|s| / max)) per axis, s in meters per meter. The world's t0 slopes
     * are gentle (99% within ±0.013), a region's t1 slopes steeper (99% within ±0.075, the Andes to ±0.26), so each
     * texture has its own max and keeps fine steps where its slopes are: about 0.0005 a step at 0.01 on the world.
     */
    const val SLOPE_MAX_WORLD = 0.1
    const val SLOPE_MAX_REGION = 0.3

    /**
     * True: the terrain and ramp textures are sampled as sRGB. `TextureResource.create(Bitmap)` takes no
     * TextureCreateOption, and the option's colour space defaults to SRGB (knowledge base
     * `spatial-sdk_resource-management_texture.md`), so the GlobeSurface material re-encodes the terrain's data channels
     * (`data_srgb`) and the ocean ramp is stored sRGB-encoded. False if the device shows bitmaps sampled raw.
     */
    const val DATA_SRGB = true

    /** A region's terrain texture is at most this many pixels a side (Region's box is wide). */
    const val TERRAIN_REGION_MAX_PX = 1024

    /**
     * Markers on risen terrain stand on the highest land within LIFT_REACH × the level's spacing (every patch vertex
     * that can touch them, with its box), × LIFT_MARGIN for the t0 and t1 codes' rounding.
     */
    const val LIFT_REACH = 2.0
    const val LIFT_MARGIN = 1.05
}
