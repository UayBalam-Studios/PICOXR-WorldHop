package com.uaybalam.globehop.core.config

import com.uaybalam.globehop.core.math.Vec3
import com.uaybalam.globehop.core.ocean.OceanLook

/**
 * Living oceans (D47): the GlobeSurface material's water branch, the Water Lab's "Today" look (the human's pick,
 * 2026-11-20: "the simulator with today's look is a nice effect … match that effect in the actual app"). Eight wave
 * trains on the sphere's own east and north, westward in the tropics (the trade winds) and eastward at mid-latitudes
 * (the westerlies), bent by a slow noise warp, shade the water's own colour and break up a soft Blinn-Phong glint.
 * Everything is added to water only, so land stays matte. tools/globe_materials/ocean_branch.py writes the graph; the
 * lab is https://claude.ai/artifact/9279JFrZSJjpU7TvaM4xQy.
 */
object OceanConfig {
    /** `ocean_mode`, the material's master switch: 0 draws D46's surface (also the graph's default), 1 the oceans. */
    const val MODE_OFF = 0
    const val MODE_ON = 1

    /** DBG `ocean_probe`'s taps: the wave slopes, their weight, ten known greys, (u, v, the westerlies' weight). */
    val PROBES = 2..5

    /** The graph's wet mask, 1 − smoothstep(WET_LOW, WET_HIGH, code): coasts blend over a texel (D45). */
    const val WET_LOW = 126.5
    const val WET_HIGH = 128.5

    /** The graph's dark gate on the albedo's brightest channel, linear: sea ice, bright in the imagery, gets none. */
    const val DARK_LOW = 0.012
    const val DARK_HIGH = 0.03

    /** Wave trains in each of the two sets (westward, eastward). */
    const val TRAINS_PER_SET = 4

    /** The trains' directions round each set's wind (radians): the lab's spread. */
    val SPREAD = doubleArrayOf(-0.55, -0.18, 0.2, 0.62)

    /** Each train's wavelength shrinks by this much a step, and its amplitude is 1 / (1 + AMP_STEP · i). */
    const val WAVELENGTH_STEP = 0.16
    const val WAVELENGTH_JITTER = 0.07
    const val AMP_STEP = 0.35

    /** A train's starting phase is its index × PHASE_STEP (radians), so the trains don't line up. */
    const val PHASE_STEP = 1.913

    /** The trains' angular speed is √(2π / λ) × speed × SPEED_SCALE (λ in metres), deep water's dispersion. */
    const val SPEED_SCALE = 1.6

    /** The normal's tilt: SLOPE_SCALE × height × the summed slopes / the summed amplitudes. */
    const val SLOPE_SCALE = 3.0

    /** The westerlies take over from the trade winds between these |sin lat| (about 23° and 35.5°). */
    const val WESTERLY_FROM = 0.3894
    const val WESTERLY_TO = 0.581

    /** The warp: noise at N × WARP_FREQ bends the crests by up to about WARP × λ / circumference in u and v. */
    const val WARP_FREQ = 3.0
    const val WARP = 1.3

    /** The warp drifts round a circle of WARP_DRIFT_RADIUS noise units once every WARP_DRIFT_PERIOD_S. */
    const val WARP_DRIFT_RADIUS = 2.0
    const val WARP_DRIFT_PERIOD_S = 500.0

    /** The limb: full waves above N · V = LIMB_COS_INNER, none below LIMB_COS_OUTER (the lab's band). */
    const val LIMB_COS_INNER = 0.45
    const val LIMB_COS_OUTER = 0.12

    /**
     * The trains fade together where a train of AA_WAVELENGTH × λ would change by more than about a radian a pixel.
     * The lab fades each train at its own limit; one limit at a typical train keeps the long trains, which carry the
     * look, out to where the lab keeps them (at the shortest train's limit they thinned from half the disc out).
     */
    const val AA_WAVELENGTH = 0.8

    /** The glint lobe's power is GLINT_POWER_MIN + (1 − size)² × GLINT_POWER_RANGE (the lab's size slider). */
    const val GLINT_POWER_MIN = 8.0
    const val GLINT_POWER_RANGE = 400.0

    /**
     * The trains' gain against the globe's turning speed, so a glint that's fixed to the viewer doesn't flicker while
     * the sea slides under it: full up to GAIN_FULL_DEG_S (the 4°/s idle spin keeps them), none from
     * GAIN_ZERO_DEG_S (fast drags and fly-tos), eased over GAIN_TAU_MS.
     */
    const val GAIN_FULL_DEG_S = 6.0
    const val GAIN_ZERO_DEG_S = 20.0
    const val GAIN_TAU_MS = 250.0

    /** A clock step is at most this long, so a frame after a stall (or a resume) never jumps. */
    const val MAX_STEP_MS = 100L

    /** At the idle spin's speed (GlobeConfig.SPIN_DEG_PER_S) the shortest train twinkles past the glint under this. */
    const val MAX_TWINKLE_HZ = 3.0

    /**
     * Markers win, as far as the human's chosen look allows: the brightest water must leave the darkest marker that
     * can sit over it this much contrast, (L_marker + 0.05) / (L_water + 0.05), in displayed relative luminance.
     * The "today" look's bound (a crest at the glint's centre over the shallowest water) leaves the From pin about
     * 1.3:1; D47's first, softer look kept 1.5:1.
     */
    const val MIN_MARKER_CONTRAST = 1.3

    /** The steepest east slope the bound allows for: 1 / cos 60°, above which the oceans are mostly ice. */
    const val MAX_EAST_STRETCH = 2.0

    /**
     * The runtime's tone curve, which unlit colour goes through: the displayed sRGB byte for linear 0, 0.1, … 0.9,
     * measured with `ocean_probe 4` (ten known greys by latitude) at the disc's middle on the emulator, 2026-11-20
     * (docs/evidence/oceans/01_tone_curve_*). It darkens the darks and flattens the highlights; past 0.9, held.
     */
    val TONE_CURVE_SRGB = intArrayOf(0, 59, 98, 126, 150, 168, 181, 191, 195, 201)

    /** The step between TONE_CURVE_SRGB's inputs. */
    const val TONE_CURVE_STEP = 0.1

    /** The glint's colour, a pale sunlight (linear RGB). */
    private val SUN = Vec3(1.0, 0.96, 0.88)

    /** The Water Lab's "Today": 3.5 cm waves on the Globe level's sphere, slow, gentle, with a soft glint. */
    val TODAY =
        OceanLook(
            waveSizeM = 0.035,
            waveSpeed = 0.25,
            waveHeight = 0.12,
            glintStrength = 0.05,
            glintSize = 0.55,
            glintColor = SUN,
            shadeGain = 2.5,
        )

    val PRESETS: Map<String, OceanLook> = linkedMapOf("today" to TODAY)

    const val DEFAULT_PRESET = "today"
}
