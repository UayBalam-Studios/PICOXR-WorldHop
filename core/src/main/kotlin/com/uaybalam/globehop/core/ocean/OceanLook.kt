package com.uaybalam.globehop.core.ocean

import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.OceanConfig
import com.uaybalam.globehop.core.globe.MarkerFade.smoothstep
import com.uaybalam.globehop.core.math.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/** One of GlobeSurface's ocean inputs as Kotlin sets it: a float, or a float3 (colours too, converted in the graph). */
sealed interface OceanInput {
    val name: String

    data class Scalar(override val name: String, val value: Double) : OceanInput

    data class Triple(override val name: String, val value: Vec3) : OceanInput
}

/**
 * One wave train (D47): it fits [cycles] whole waves round the equator (negative: westward) and [rows] along a
 * meridian, so its phase is 2π (cycles · u + rows · v) + phase(t) with u = lon / 2π + 0.5 and v = colatitude / π;
 * [east] and [north] weigh its slope on the sphere's east and north; [omega] is how fast its phase turns (rad/s);
 * [phase0] where it starts; [eastward] says which set it's in (the westerlies' or the trade winds').
 */
data class WaveTrain(
    val cycles: Double,
    val rows: Double,
    val east: Double,
    val north: Double,
    val omega: Double,
    val phase0: Double,
    val eastward: Boolean,
    val wavelengthM: Double,
)

/**
 * How the oceans look (D47, pure): the Water Lab's wave model as GlobeSurface's inputs, the same on every instance at
 * every level, so the globe and the patches draw one sea. The trains fit whole waves round the Globe level's sphere
 * ([circumferenceM]), so on the bigger spheres of the close levels they grow with the globe, as the imagery does.
 * Colours are linear RGB. The companion mirrors the graph (tools/globe_materials/ocean_branch.py) for the tests:
 *
 * - **the slope** of a train is exp(sin φ − 1) cos φ (flat troughs, peaky crests) along its direction; east slopes
 *   grow by 1 / cos(lat) (a whole number of waves round every latitude);
 * - **the normal** is N − wave_slope · gain · limb · poles · antialiasing · Σ slopes, normalized;
 * - **water's own shade** is colour × (1 + clamp(shade_gain · (n·L − N·L), −1, 1)), and the glint is
 *   pow(max(n·H, 0), glint_power) · glint_strength · glint_color; both × wet · dark, so land and sea ice don't change.
 */
data class OceanLook(
    val waveSizeM: Double,
    val waveSpeed: Double,
    val waveHeight: Double,
    val glintStrength: Double,
    val glintSize: Double,
    val glintColor: Vec3,
    val shadeGain: Double,
    val circumferenceM: Double = 2 * PI * GlobeGeometry().r0M,
) {
    /** The eight trains: four round the trade winds (westward), four round the westerlies (eastward). */
    val trains: List<WaveTrain> by lazy {
        (0 until 2 * OceanConfig.TRAINS_PER_SET).map { index ->
            val eastward = index >= OceanConfig.TRAINS_PER_SET
            val i = index % OceanConfig.TRAINS_PER_SET
            val theta = (if (eastward) 0.0 else PI) + OceanConfig.SPREAD[i]
            val lambda = waveSizeM * (1 - OceanConfig.WAVELENGTH_STEP * i) * (1 + OceanConfig.WAVELENGTH_JITTER * sin(index * JITTER_FREQ))
            val cycles = floor(circumferenceM * cos(theta) / lambda + 0.5)
            val rows = 0.5 * circumferenceM * sin(theta) / lambda
            val amp = 1 / (1 + OceanConfig.AMP_STEP * i)
            WaveTrain(
                cycles = cycles,
                rows = rows,
                east = amp * lambda * cycles / circumferenceM,
                north = -amp * sin(theta),
                omega = sqrt(2 * PI / lambda) * waveSpeed * OceanConfig.SPEED_SCALE,
                phase0 = (index * OceanConfig.PHASE_STEP) % (2 * PI),
                eastward = eastward,
                wavelengthM = lambda,
            )
        }
    }

    /** The trains' summed amplitudes, the same at every latitude (the two sets' weights add to 1). */
    val amplitudeSum: Double get() = (0 until OceanConfig.TRAINS_PER_SET).sumOf { 1 / (1 + OceanConfig.AMP_STEP * it) }

    /** The normal's tilt per unit of summed slope. */
    val waveSlope: Double get() = OceanConfig.SLOPE_SCALE * waveHeight / amplitudeSum

    /** The glint lobe's power, from its size (0 small and sharp, 1 broad). */
    val glintPower: Double get() = OceanConfig.GLINT_POWER_MIN + (1 - glintSize) * (1 - glintSize) * OceanConfig.GLINT_POWER_RANGE

    /** The warp's amplitude in u and v. */
    val warpAmount: Double get() = OceanConfig.WARP * waveSizeM / circumferenceM

    /** A typical train's phase per radian of the sphere, for the antialiasing. */
    val aaK: Double get() = circumferenceM / (waveSizeM * OceanConfig.AA_WAVELENGTH)

    /** The look's inputs, which change only with the look: the bands, the warp, the trains' shapes, the glint. */
    fun inputs(): List<OceanInput> =
        buildList {
            add(OceanInput.Scalar(LIMB_COS_INNER, OceanConfig.LIMB_COS_INNER))
            add(OceanInput.Scalar(LIMB_COS_OUTER, OceanConfig.LIMB_COS_OUTER))
            add(OceanInput.Scalar(WARP_FREQ, OceanConfig.WARP_FREQ))
            add(OceanInput.Scalar(WARP_AMOUNT, warpAmount))
            add(OceanInput.Scalar(WAVE_SLOPE, waveSlope))
            add(OceanInput.Scalar(AA_K, aaK))
            add(OceanInput.Scalar(SHADE_GAIN, shadeGain))
            add(OceanInput.Scalar(GLINT_POWER, glintPower))
            add(OceanInput.Scalar(GLINT_STRENGTH, glintStrength))
            add(OceanInput.Triple(GLINT_COLOR, glintColor))
            trains.forEachIndexed { i, t ->
                add(OceanInput.Scalar(waveU(i), 2 * PI * t.cycles))
                add(OceanInput.Scalar(waveV(i), 2 * PI * t.rows))
                add(OceanInput.Triple(waveG(i), Vec3(t.east, t.north, 0.0)))
            }
        }

    /**
     * This look with [name] set to [values] (DBG `ocean_param`): one number for a float, three for the glint colour.
     * Null for a name that isn't one of the look's, the wrong count, or a value out of range.
     */
    fun with(
        name: String,
        values: List<Double>,
    ): OceanLook? {
        val v = values.singleOrNull()?.takeIf { it >= 0 && it.isFinite() }
        val triple = values.takeIf { x -> x.size == 3 && x.all { it >= 0 && it.isFinite() } }?.let { Vec3(it[0], it[1], it[2]) }
        return when (name) {
            WAVE_SIZE -> v?.takeIf { it > 0 }?.let { copy(waveSizeM = it) }
            WAVE_SPEED -> v?.let { copy(waveSpeed = it) }
            WAVE_HEIGHT -> v?.let { copy(waveHeight = it) }
            GLINT_STRENGTH -> v?.let { copy(glintStrength = it) }
            GLINT_SIZE -> v?.takeIf { it <= 1 }?.let { copy(glintSize = it) }
            GLINT_COLOR -> triple?.let { copy(glintColor = it) }
            SHADE_GAIN -> v?.let { copy(shadeGain = it) }
            else -> null
        }
    }

    /** The most the shade brightens water: shade_gain × the steepest tilt (at 60°), at most 1. */
    fun maxShade(): Double = min(1.0, shadeGain * min(1.0, waveSlope * amplitudeSum * OceanConfig.MAX_EAST_STRETCH))

    /** The glint's added relative luminance at its centre (n · H = 1). */
    fun glintPeak(): Double = glintStrength * luminance(glintColor)

    /** The brightest the oceans can make water of colour [base]: its shade's peak plus the glint, channel by channel. */
    fun brightestWater(base: Vec3): Vec3 = base * (1 + maxShade()) + glintColor * glintStrength

    companion object {
        /** DBG `ocean_param`'s names for the look's own values. */
        const val WAVE_SIZE = "wave_size"
        const val WAVE_SPEED = "wave_speed"
        const val WAVE_HEIGHT = "wave_height"
        const val GLINT_SIZE = "glint_size"

        /** The graph's inputs. */
        const val LIMB_COS_INNER = "limb_cos_inner"
        const val LIMB_COS_OUTER = "limb_cos_outer"
        const val WARP_FREQ = "warp_freq"
        const val WARP_AMOUNT = "warp_amount"
        const val WAVE_SLOPE = "wave_slope"
        const val AA_K = "aa_k"
        const val SHADE_GAIN = "shade_gain"
        const val GLINT_POWER = "glint_power"
        const val GLINT_STRENGTH = "glint_strength"
        const val GLINT_COLOR = "glint_color"

        /** The inputs Kotlin sets apart from the look's: the switch, the view, and the motion each frame. */
        const val OCEAN_MODE = "ocean_mode"
        const val VIEW_DIR = "view_dir"
        const val WARP_OFFSET = "warp_offset"
        const val WAVE_GAIN = "wave_gain"

        fun waveU(i: Int) = "wave_u$i"

        fun waveV(i: Int) = "wave_v$i"

        fun waveG(i: Int) = "wave_g$i"

        fun wavePhase(i: Int) = "wave_phase$i"

        /** The graph's wet mask at [code] (bilinear codes blend over a texel at the coast). */
        fun wet(code: Double): Double = 1 - smoothstep(OceanConfig.WET_LOW, OceanConfig.WET_HIGH, code)

        /** The graph's dark gate on the albedo's brightest linear channel [albedoMax]. */
        fun dark(albedoMax: Double): Double = 1 - smoothstep(OceanConfig.DARK_LOW, OceanConfig.DARK_HIGH, albedoMax)

        /** The westerlies' weight at latitude [latDeg]: 0 in the tropics, 1 past about 35°. */
        fun westerly(latDeg: Double): Double =
            smoothstep(OceanConfig.WESTERLY_FROM, OceanConfig.WESTERLY_TO, kotlin.math.abs(sin(Math.toRadians(latDeg))))

        /** The trains' gain while the globe turns at [degPerS] (before OceanClock eases it). */
        fun waveGain(degPerS: Double): Double = 1 - smoothstep(OceanConfig.GAIN_FULL_DEG_S, OceanConfig.GAIN_ZERO_DEG_S, degPerS)

        /** How often a train of [wavelengthM] twinkles past the view-fixed glint at [degPerS] on a sphere of [radiusM]. */
        fun twinkleHz(
            wavelengthM: Double,
            radiusM: Double,
            degPerS: Double,
        ): Double = Math.toRadians(degPerS) * radiusM / wavelengthM

        /** Relative luminance of a linear colour. */
        fun luminance(c: Vec3): Double = 0.2126 * c.x + 0.7152 * c.y + 0.0722 * c.z

        /** A linear channel as the runtime displays it, linear again: OceanConfig.TONE_CURVE_SRGB, interpolated. */
        fun displayed(linear: Double): Double {
            val curve = OceanConfig.TONE_CURVE_SRGB
            val x = (linear / OceanConfig.TONE_CURVE_STEP).coerceIn(0.0, (curve.size - 1).toDouble())
            val i = x.toInt().coerceAtMost(curve.size - 2)
            val byte = curve[i] + (curve[i + 1] - curve[i]) * (x - i)
            return srgbToLinear(byte / BYTE)
        }

        /** A linear colour's luminance as the runtime displays it. */
        fun displayedLuminance(c: Vec3): Double = luminance(Vec3(displayed(c.x), displayed(c.y), displayed(c.z)))

        /** The contrast between two relative luminances, (lighter + 0.05) / (darker + 0.05). */
        fun contrast(
            a: Double,
            b: Double,
        ): Double = (max(a, b) + FLARE) / (min(a, b) + FLARE)

        private fun srgbToLinear(v: Double): Double = if (v <= SRGB_KNEE) v / SRGB_LINEAR_SLOPE else Math.pow((v + SRGB_OFFSET) / (1 + SRGB_OFFSET), SRGB_GAMMA)

        private const val JITTER_FREQ = 3.7
        private const val BYTE = 255.0
        private const val FLARE = 0.05
        private const val SRGB_KNEE = 0.04045
        private const val SRGB_LINEAR_SLOPE = 12.92
        private const val SRGB_OFFSET = 0.055
        private const val SRGB_GAMMA = 2.4
    }
}
