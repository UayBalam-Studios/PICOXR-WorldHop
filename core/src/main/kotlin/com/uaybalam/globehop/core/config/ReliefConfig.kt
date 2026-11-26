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
     * How strongly slopes catch the light: the shading normal is n − SHADE · ∇h, per level on the sharp relief (D48), the
     * t1 terrain's resolution over the whole globe. Region, Area and Close-up keep the values their detail patches had
     * on the same resolution (D45: the human's 50 closer in, Region keeping its ratio to Area). The Globe level's
     * matches the RMS shading contrast the human chose there on t0's coarse slopes (150 × 0.0091 / 0.0107): it samples
     * about mip 2 of the relief on the emulator, whose slopes average out (D48's simulation of the box mips). The
     * headset, sharper, samples a finer mip, so its Globe level shows more relief; DBG `relief_shade` tunes it there.
     */
    val SHADE_SHARP = doubleArrayOf(125.0, 62.5, 50.0, 50.0)

    /**
     * The t0 relief's strength (D45), at every level: the sharp relief's fallback (D48). The base globe kept the Globe
     * level's 150 at every level while the detail patches showed the close levels' relief.
     */
    const val SHADE_WORLD = 150.0

    /** shade = clamp(1 + GAIN · (n'·L − n·L), 0, 2): flat land keeps its colour (relief only, the human's choice). */
    const val GAIN = 1.0

    /** The light in the view frame (x right, y up, z toward the viewer): upper left, 35° above the focus's horizon. */
    const val LIGHT_VIEW_X = -1.0
    const val LIGHT_VIEW_Y = 1.0
    const val LIGHT_VIEW_Z = 1.0

    /**
     * Slopes in a terrain texture: 128 ± round(127 √(|s| / max)) per axis, s in meters per meter. The world's t0 slopes
     * are gentle (99% within ±0.013), the t1 terrain's steeper (99% within ±0.075, the Andes to ±0.26), so each
     * texture has its own max and keeps fine steps where its slopes are: about 0.0005 a step at 0.01 on the world.
     */
    const val SLOPE_MAX_WORLD = 0.1

    /** The sharp globe's relief texture (D48): the t1 terrain's slopes over the whole globe, with the regions' max. */
    const val SLOPE_MAX_SHARP = 0.3

    /**
     * The polar mip bias (2026-11-26, `:core`'s PolarBias): near a pole the equirectangular textures' u runs about
     * 1 / cos φ faster across the screen than the ground does, so the GPU sampled mips 8–10 there, whose top rows
     * average in the ice of Greenland, Ellesmere, Svalbard and Franz Josef Land: a star of grey rays at the North Pole,
     * too bright for the dark-water gate, so without the ocean's blue. GlobeSurface samples the imagery and the relief
     * with a mip bias of log2(cos φ / cos POLAR_BIAS_FROM_DEG) from POLAR_BIAS_FROM_DEG on, at most POLAR_BIAS_MAX mips
     * finer (0 elsewhere). Above 85° the textures hold only the Arctic Ocean's water (and Antarctica's ice), so the
     * finer mips' extra aliasing along u has nothing to show.
     */
    const val POLAR_BIAS_FROM_DEG = 85.0
    const val POLAR_BIAS_MAX = 2.5

    /**
     * True: the terrain and ramp textures are sampled as sRGB. `TextureResource.create(Bitmap)` takes no
     * TextureCreateOption, and the option's colour space defaults to SRGB (knowledge base
     * `spatial-sdk_resource-management_texture.md`), so the GlobeSurface material re-encodes the terrain's data channels
     * (`data_srgb`) and the ocean ramp is stored sRGB-encoded. False if the device shows bitmaps sampled raw.
     */
    const val DATA_SRGB = true

    /**
     * Markers stand on the highest smoothed land within LIFT_REACH × GLOBE_SPACING_DEG past their footprint (a dot's
     * radius, a label's far corner): every terrain-globe vertex of a triangle under them lies that close, since a
     * triangle spans at most one spacing each way (TerrainLift).
     */
    const val LIFT_REACH = 1.5
}
