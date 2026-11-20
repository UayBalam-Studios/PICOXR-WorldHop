package com.uaybalam.globehop.ecs

import android.graphics.Bitmap
import android.os.SystemClock
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.ShaderGraphMaterial
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.config.OceanConfig
import com.uaybalam.globehop.core.config.ReliefConfig
import com.uaybalam.globehop.core.ocean.OceanInput
import com.uaybalam.globehop.core.ocean.OceanLook
import com.uaybalam.globehop.core.terrain.OceanRamp
import com.uaybalam.globehop.core.terrain.RampStop
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The globe's surface (D45): the Shader Graph material GlobeSurface in the [MaterialBundle] (tools/globe_materials).
 * Land is shaded by its slopes from the terrain texture, relief only: shade = clamp(1 + relief_gain · (n'·L − n·L)),
 * n' = normalize(n − relief · (sx east + sy north)), so flat land keeps its colour. Dark water gets the ocean ramp by
 * its depth code. The light is in the globe frame, where the sphere's and the patches' normals are.
 *
 * Every surface (the globe, each cap patch) needs its own instance: ShaderGraphMaterial has no deep copy, and each
 * `loadFromAssetBundle` gives an independent one (knowledge base `spatial-sdk_rendering_shadergraphmaterial.md`).
 * [load] fills a pool of PRELOAD instances at startup, off the main thread (`surface_material_loaded ms thread attempts
 * params instances` or `surface_material_failed reason detail`), with the ramp's 256 × 1 texture; [acquire] hands one
 * out (loading another when the pool is empty) and [release] takes it back. Instances and the ramp are global, so the
 * SDK doesn't close them when an entity lets go. [setLight] turns every instance's light with the globe. Setters run on
 * the main thread and log a failed parameter once (`surface_param_failed name reason`); one that failed isn't tried
 * again, since the bundle lacks it.
 *
 * The oceans (D47) are the graph's water branch, switched by `ocean_mode` ([ocean]'s mode): the look's inputs (the
 * wave trains' shapes, the warp, the glint), the view direction ([setView], beside the light), and the trains' phases,
 * the warp's drift and the trains' gain ([setWaves], every frame while they move). Every setter applies to every
 * instance in use in one pass, and [configure] gives a new patch the current values, so the globe and the patches
 * always draw the same sea.
 */
class SurfaceMaterial(
    private val bundle: MaterialBundle,
    private val ocean: OceanTuning,
) {
    private val free = ArrayDeque<ShaderGraphMaterial>()
    private val inUse = ArrayList<ShaderGraphMaterial>()
    private val pool = Mutex()
    private val failedParams = mutableSetOf<String>()
    private var loaded = false
    private var failed = false
    private var light = Vector3(LIGHT_DEFAULT, LIGHT_DEFAULT, LIGHT_DEFAULT)
    private var view = Vector3(0f, 0f, 1f)
    private val phases = FloatArray(ocean.look.trains.size) { ocean.look.trains[it].phase0.toFloat() }
    private var warpOffset = Vector3(0f, 0f, 0f)
    private var waveGain = 1f

    /** The ocean ramp's texture, shared by every instance; null before [load] or without ramp stops. */
    var ramp: TextureResource? = null
        private set

    /** The promoted inputs the bundle reported, for `dump_state`. */
    var parameterNames: List<String> = emptyList()
        private set

    val available: Boolean get() = loaded && !failed

    /** Fills the pool and makes the ramp from [stops]; the startup load and the globe's wait share one attempt. */
    suspend fun load(stops: List<RampStop>): Boolean =
        pool.withLock {
            if (loaded || failed) return@withLock available
            val start = SystemClock.elapsedRealtime()
            var first: MaterialBundle.Attempt<ShaderGraphMaterial>? = null
            repeat(PRELOAD) {
                val attempt = bundle.load { ShaderGraphMaterial.loadFromAssetBundle(it, MATERIAL_PATH) }
                if (first == null) first = attempt
                attempt.value?.let { free += prepare(it) }
            }
            val opened = first
            if (free.isEmpty() || opened == null) {
                failed = true
                val error = opened?.error
                GhLog.evt("surface_material_failed", "reason" to error?.javaClass?.simpleName, "detail" to error?.message?.take(DETAIL_CHARS))
                return@withLock false
            }
            ramp = if (stops.isEmpty()) null else withContext(Dispatchers.Default) { rampTexture(stops) }
            parameterNames = runCatching { free.first().getParameterNames().toList() }.getOrDefault(emptyList())
            loaded = true
            GhLog.evt(
                "surface_material_loaded",
                "ms" to SystemClock.elapsedRealtime() - start,
                "thread" to opened.thread,
                "attempts" to opened.attempts,
                "params" to parameterNames.joinToString(","),
                "instances" to free.size,
                "ramp" to stops.size,
            )
            true
        }

    /** An instance for one surface, from the pool or loaded now; null when GlobeSurface didn't load. */
    suspend fun acquire(): ShaderGraphMaterial? =
        pool.withLock {
            if (!available) return@withLock null
            val material = free.removeFirstOrNull() ?: bundle.load { ShaderGraphMaterial.loadFromAssetBundle(it, MATERIAL_PATH) }.value?.let(::prepare)
            material?.also { inUse += it }
        }

    /** [material] goes back to the pool: its entity is gone. Main thread. */
    fun release(material: ShaderGraphMaterial) {
        if (inUse.remove(material)) free += material
    }

    /**
     * Sets [material] up for one surface: its [albedo] and [terrain] textures, the slope strength [relief] and the
     * terrain texture's [slopeMax] (TerrainSlopes), the ramp and the light now. Main thread.
     */
    fun configure(material: ShaderGraphMaterial, albedo: TextureResource, terrain: TextureResource, relief: Double, slopeMax: Double) {
        set(material, PARAM_ALBEDO) { it.setParameter(PARAM_ALBEDO, albedo) }
        set(material, PARAM_TERRAIN) { it.setParameter(PARAM_TERRAIN, terrain) }
        ramp?.let { texture -> set(material, PARAM_OCEAN_RAMP) { it.setParameter(PARAM_OCEAN_RAMP, texture) } }
        set(material, PARAM_RAMP) { it.setParameter(PARAM_RAMP, if (ramp != null) 1f else 0f) }
        set(material, PARAM_SLOPE_MAX) { it.setParameter(PARAM_SLOPE_MAX, slopeMax.toFloat()) }
        set(material, PARAM_GAIN) { it.setParameter(PARAM_GAIN, ReliefConfig.GAIN.toFloat()) }
        set(material, PARAM_DATA_SRGB) { it.setParameter(PARAM_DATA_SRGB, if (ReliefConfig.DATA_SRGB) 1f else 0f) }
        setRelief(material, relief)
        set(material, PARAM_LIGHT) { it.setParameter(PARAM_LIGHT, light) }
        applyOcean(material)
    }

    /** The ocean branch's switch on every instance: [OceanTuning.mode] (off, on or a probe). Main thread. */
    fun setOceanMode() {
        val mode = ocean.mode.toFloat()
        for (material in inUse) set(material, OceanLook.OCEAN_MODE) { it.setParameter(OceanLook.OCEAN_MODE, mode) }
    }

    /** [OceanTuning.look]'s inputs on every instance (a preset or DBG `ocean_param`). Main thread. */
    fun setOceanLook() {
        for (material in inUse) applyLook(material)
    }

    /** The view direction in the globe frame (the focus, conj(O) · ẑ) on every instance, as the globe turns. */
    fun setView(
        x: Float,
        y: Float,
        z: Float,
    ) {
        view = Vector3(x, y, z)
        for (material in inUse) set(material, OceanLook.VIEW_DIR) { it.setParameter(OceanLook.VIEW_DIR, view) }
    }

    /** The trains' phases, the warp's offset and the trains' gain on every instance: OceanClock's step, each frame. */
    fun setWaves(
        phase: DoubleArray,
        warp: DoubleArray,
        gain: Double,
    ) {
        for (i in phases.indices) phases[i] = phase[i].toFloat()
        warpOffset = Vector3(warp[0].toFloat(), warp[1].toFloat(), warp[2].toFloat())
        waveGain = gain.toFloat()
        for (material in inUse) applyWaves(material)
    }

    /** [material]'s slope strength (DBG `relief_shade`). Main thread. */
    fun setRelief(material: ShaderGraphMaterial, relief: Double) = set(material, PARAM_RELIEF) { it.setParameter(PARAM_RELIEF, relief.toFloat()) }

    /** The light, a unit vector in the globe frame, on every instance in use: FrameDriver calls it as the globe turns. */
    fun setLight(x: Float, y: Float, z: Float) {
        light = Vector3(x, y, z)
        for (material in inUse) set(material, PARAM_LIGHT) { it.setParameter(PARAM_LIGHT, light) }
    }

    private fun applyOcean(material: ShaderGraphMaterial) {
        set(material, OceanLook.OCEAN_MODE) { it.setParameter(OceanLook.OCEAN_MODE, ocean.mode.toFloat()) }
        applyLook(material)
        set(material, OceanLook.VIEW_DIR) { it.setParameter(OceanLook.VIEW_DIR, view) }
        applyWaves(material)
    }

    private fun applyLook(material: ShaderGraphMaterial) {
        for (input in ocean.look.inputs()) {
            when (input) {
                is OceanInput.Scalar -> set(material, input.name) { it.setParameter(input.name, input.value.toFloat()) }
                is OceanInput.Triple ->
                    set(material, input.name) {
                        it.setParameter(input.name, Vector3(input.value.x.toFloat(), input.value.y.toFloat(), input.value.z.toFloat()))
                    }
            }
        }
    }

    private fun applyWaves(material: ShaderGraphMaterial) {
        for (i in phases.indices) {
            val name = PHASE_NAMES[i]
            set(material, name) { it.setParameter(name, phases[i]) }
        }
        set(material, OceanLook.WARP_OFFSET) { it.setParameter(OceanLook.WARP_OFFSET, warpOffset) }
        set(material, OceanLook.WAVE_GAIN) { it.setParameter(OceanLook.WAVE_GAIN, waveGain) }
    }

    private fun prepare(material: ShaderGraphMaterial): ShaderGraphMaterial =
        material.apply {
            toGlobal()
            setBlendingMode(BlendingMode.OPAQUE)
            setDepthWrite(true)
            setDepthTest(true)
            setCullingMode(MaterialCullingMode.BACK)
        }

    /** OceanRamp's 256 × 1 lookup, sRGB-encoded when the texture is sampled as sRGB (ReliefConfig.DATA_SRGB). */
    private fun rampTexture(stops: List<RampStop>): TextureResource {
        val bitmap = Bitmap.createBitmap(OceanRamp.pixels(stops, ReliefConfig.DATA_SRGB), OceanRamp.CODES, 1, Bitmap.Config.ARGB_8888)
        return TextureResource.create(bitmap).also { it.toGlobal() }
    }

    private inline fun set(material: ShaderGraphMaterial, name: String, apply: (ShaderGraphMaterial) -> Unit) {
        if (name in failedParams) return
        runCatching { apply(material) }.onFailure { error ->
            if (failedParams.add(name)) GhLog.evt("surface_param_failed", "name" to name, "reason" to error.javaClass.simpleName)
        }
    }

    companion object {
        /** The scene name, then the material's prim path (`tools/globe_materials/globe_materials.scenes.json`). */
        const val MATERIAL_PATH = "${MaterialBundle.SCENE}/Root/GlobeSurfaceCarrier/DefaultMaterial"

        const val PARAM_ALBEDO = "albedo"
        const val PARAM_TERRAIN = "terrain"
        const val PARAM_OCEAN_RAMP = "ocean_ramp"
        const val PARAM_LIGHT = "light_dir"
        const val PARAM_RELIEF = "relief"
        const val PARAM_GAIN = "relief_gain"
        const val PARAM_SLOPE_MAX = "slope_max"
        const val PARAM_RAMP = "ramp"
        const val PARAM_DATA_SRGB = "data_srgb"

        /** The trains' phase inputs, named once (setWaves runs every frame). */
        private val PHASE_NAMES = Array(OceanConfig.TRAINS_PER_SET * 2) { OceanLook.wavePhase(it) }

        /** The globe and two patches, so a level change's crossfade never waits for a load. */
        private const val PRELOAD = 3
        private const val DETAIL_CHARS = 120
        private const val LIGHT_DEFAULT = 0.577f
    }
}
