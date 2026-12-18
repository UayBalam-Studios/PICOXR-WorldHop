package com.uaybalam.worldhop.ecs

import android.os.SystemClock
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.ShaderGraphMaterial
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.math.Vector3
import com.uaybalam.worldhop.log.GhLog
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The airport markers' fade (D42): the Shader Graph material MarkerFade, authored in Spatial Editor
 * (tools/globe_materials) and shipped in the prebuilt [MaterialBundle] (`globe_materials.bundle` since D45). Each
 * marker's opacity is its atlas alpha × smoothstep(cos_outer, cos_inner, dot(normalize(object-space normal), focus_dir)):
 * the mesh's normals carry each airport's direction in the globe frame, and [setFocus] turns the band with the globe.
 *
 * [load] runs once at startup, off the main thread through the bundle's retry (`fade_material_loaded ms thread attempts
 * params` or `fade_material_failed reason`). The material is made global (`toGlobal`): the SDK closes a material a
 * ModelComponent stops using, as it does meshes, and this one is shared by every level's layer. Setters run on the main
 * thread and log a failed parameter once (`fade_param_failed name reason`).
 */
class FadeMaterial(private val bundle: MaterialBundle) {
    /** MarkerFade, or null until it loads, or when it failed (the layers then use an unfaded unlit material). */
    var material: ShaderGraphMaterial? = null
        private set

    /** The promoted inputs the bundle reported, for `state` and the probe. */
    var parameterNames: List<String> = emptyList()
        private set

    private val failedParams = mutableSetOf<String>()
    private val loading = Mutex()
    private var failed = false

    /** MarkerFade, loading it the first time; the startup load and the globe's wait share one attempt. */
    suspend fun load(): ShaderGraphMaterial? = loading.withLock { material ?: if (failed) null else open().also { if (it == null) failed = true } }

    private suspend fun open(): ShaderGraphMaterial? {
        val start = SystemClock.elapsedRealtime()
        val attempt = bundle.load { ShaderGraphMaterial.loadFromAssetBundle(it, MATERIAL_PATH) }
        val loaded = attempt.value
        if (loaded == null) {
            val error = attempt.error
            GhLog.evt("fade_material_failed", "reason" to error?.javaClass?.simpleName, "detail" to error?.message?.take(DETAIL_CHARS))
            return null
        }
        loaded.toGlobal()
        loaded.setBlendingMode(BlendingMode.TRANSPARENT)
        loaded.setDepthWrite(false)
        loaded.setDepthTest(true)
        loaded.setCullingMode(MaterialCullingMode.BACK)
        parameterNames = runCatching { loaded.getParameterNames().toList() }.getOrDefault(emptyList())
        material = loaded
        GhLog.evt(
            "fade_material_loaded",
            "ms" to SystemClock.elapsedRealtime() - start,
            "thread" to attempt.thread,
            "attempts" to attempt.attempts,
            "params" to parameterNames.joinToString(","),
        )
        return loaded
    }

    /** The band's center, [x] [y] [z] in the globe frame: conj(O)·ẑ, the unit vector of the focus drawn now. */
    fun setFocus(x: Float, y: Float, z: Float) = set(PARAM_FOCUS) { it.setParameter(PARAM_FOCUS, Vector3(x, y, z)) }

    /** Opacity 1 within [cosInner] of the focus (as a dot product), 0 beyond [cosOuter]. */
    fun setBand(cosInner: Float, cosOuter: Float) {
        set(PARAM_COS_INNER) { it.setParameter(PARAM_COS_INNER, cosInner) }
        set(PARAM_COS_OUTER) { it.setParameter(PARAM_COS_OUTER, cosOuter) }
    }

    fun setAtlas(texture: TextureResource) = set(PARAM_ATLAS) { it.setParameter(PARAM_ATLAS, texture) }

    private inline fun set(name: String, apply: (ShaderGraphMaterial) -> Unit) {
        val shown = material ?: return
        runCatching { apply(shown) }.onFailure { error ->
            if (failedParams.add(name)) GhLog.evt("fade_param_failed", "name" to name, "reason" to error.javaClass.simpleName)
        }
    }

    companion object {
        /** The scene name, then the material's prim path (`tools/globe_materials/globe_materials.scenes.json`). */
        const val MATERIAL_PATH = "${MaterialBundle.SCENE}/Root/MarkerFadeCarrier/DefaultMaterial"

        const val PARAM_ATLAS = "atlas"
        const val PARAM_FOCUS = "focus_dir"
        const val PARAM_COS_INNER = "cos_inner"
        const val PARAM_COS_OUTER = "cos_outer"

        private const val DETAIL_CHARS = 120
    }
}
