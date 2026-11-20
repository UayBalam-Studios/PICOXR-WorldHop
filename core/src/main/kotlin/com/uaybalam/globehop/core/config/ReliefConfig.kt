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
     * How far the terrain rises, × its true height, over the whole globe at every level (D46: the human's "ALL of the
     * globe should have the relief applied at all time", 2026-11-19; until then only the close levels' detail patch
     * rose). A fraction of the sphere's radius, the same at every level, so one terrain globe grows with the zoom: the
     * Andes and Tibet stand about 30 mm proud at Close-up and 18 mm at the Globe level. The Blender look-dev's pick was
     * ×15; the human raised it after the before-and-after: ×15's 11 mm at Close-up, about 0.82 m away, is about 3.6
     * arcminutes of stereo disparity, near the smallest a headset shows (32_compare_rise_limb.png).
     */
    const val RISE = 40.0

    /**
     * The terrain globe's grid (TerrainGlobeBuilder): rows of constant latitude this far apart, each with
     * round(360 cos φ / s) vertices, about 82,500 triangles at 1°. The terrain is smoothed over the same spacing.
     */
    const val GLOBE_SPACING_DEG = 1.0

    /**
     * How many parts a cap level's detail patch splits each terrain-globe triangle's edges into (PatchDrape): 1°, 0.5°
     * and 0.33° at Region, Area and Close-up, the grids the patches had in D45. The parts lie on the globe's triangles.
     */
    val PATCH_SPLITS = intArrayOf(0, 1, 2, 3)

    /**
     * How strongly slopes catch the light: the shading normal is n − SHADE · ∇h. The Globe level's slopes come from
     * the coarser t0 terrain (19.5 km a texel), so it needs more. The look-dev's 60, 25, 20 and 20 landed close to the
     * relief painted into the imagery D45 replaced, so the change hardly showed; the human chose 150 at the Globe level
     * and 50 closer in (2026-11-19, 30_compare_globe.png and 31_compare_closeup.png), and Region keeps its ratio to Area.
     */
    val SHADE = doubleArrayOf(150.0, 62.5, 50.0, 50.0)

    /** shade = clamp(1 + GAIN · (n'·L − n·L), 0, 2): flat land keeps its colour (relief only, the human's choice). */
    const val GAIN = 1.0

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
     * Markers stand on the highest smoothed land within LIFT_REACH × GLOBE_SPACING_DEG past their footprint (a dot's
     * radius, a label's far corner): every terrain-globe vertex of a triangle under them lies that close, since a
     * triangle spans at most one spacing each way (TerrainLift).
     */
    const val LIFT_REACH = 1.5
}
