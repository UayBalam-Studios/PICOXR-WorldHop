package com.uaybalam.globehop.ecs

import android.graphics.Bitmap
import android.os.SystemClock
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.ShaderGraphMaterial
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.core.config.ReliefConfig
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
 * the main thread and log a failed parameter once (`surface_param_failed name reason`).
 */
class SurfaceMaterial(private val bundle: MaterialBundle) {
    private val free = ArrayDeque<ShaderGraphMaterial>()
    private val inUse = ArrayList<ShaderGraphMaterial>()
    private val pool = Mutex()
    private val failedParams = mutableSetOf<String>()
    private var loaded = false
    private var failed = false
    private var light = Vector3(LIGHT_DEFAULT, LIGHT_DEFAULT, LIGHT_DEFAULT)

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
    }

    /** [material]'s slope strength (DBG `relief_shade`). Main thread. */
    fun setRelief(material: ShaderGraphMaterial, relief: Double) = set(material, PARAM_RELIEF) { it.setParameter(PARAM_RELIEF, relief.toFloat()) }

    /** The light, a unit vector in the globe frame, on every instance in use: FrameDriver calls it as the globe turns. */
    fun setLight(x: Float, y: Float, z: Float) {
        light = Vector3(x, y, z)
        for (material in inUse) set(material, PARAM_LIGHT) { it.setParameter(PARAM_LIGHT, light) }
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

        /** The globe and two patches, so a level change's crossfade never waits for a load. */
        private const val PRELOAD = 3
        private const val DETAIL_CHARS = 120
        private const val LIGHT_DEFAULT = 0.577f
    }
}
