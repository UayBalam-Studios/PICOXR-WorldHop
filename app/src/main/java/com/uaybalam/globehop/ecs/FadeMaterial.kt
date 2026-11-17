package com.uaybalam.globehop.ecs

import android.os.SystemClock
import com.pico.spatial.core.ecs.resource.AssetBundle
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.MaterialCullingMode
import com.pico.spatial.core.ecs.resource.ShaderGraphMaterial
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * The airport markers' fade (D42): the Shader Graph material MarkerFade, authored in Spatial Editor
 * (tools/globe_materials) and shipped as the prebuilt `globe_markers.bundle`. PICO SDK 6.1.9 loads custom shaders only
 * from an editor bundle (knowledge base `spatial-sdk_rendering_shadergraphmaterial.md`). Each marker's opacity is its
 * atlas alpha × smoothstep(cos_outer, cos_inner, dot(normalize(object-space normal), focus_dir)): the mesh's normals
 * carry each airport's direction in the globe frame, and [setFocus] turns the band with the globe.
 *
 * [load] runs once at startup on Dispatchers.IO, so the graph's first-use warm-up stays off the main thread. Right
 * after launch the SDK's native AssetBundle loader may not be registered yet (`UnsatisfiedLinkError` on the emulator,
 * 2026-11-17), so the load retries on IO up to LOAD_ATTEMPTS times, LOAD_RETRY_MS apart, before trying Main
 * (`fade_material_loaded ms thread attempts params` or `fade_material_failed reason`). The material is made global
 * (`toGlobal`): the SDK closes a material a ModelComponent stops using, as it does meshes, and this one is shared by
 * every level's layer. The bundle stays open for the app's life. Setters run on the main thread and log a failed
 * parameter once (`fade_param_failed name reason`).
 */
class FadeMaterial {
    /** MarkerFade, or null until it loads, or when it failed (the layers then use an unfaded unlit material). */
    var material: ShaderGraphMaterial? = null
        private set

    /** The promoted inputs the bundle reported, for `state` and the probe. */
    var parameterNames: List<String> = emptyList()
        private set

    private var bundle: AssetBundle? = null
    private val failedParams = mutableSetOf<String>()
    private val loading = Mutex()
    private var failed = false

    /** MarkerFade, loading it the first time; the startup load and the globe's wait share one attempt. */
    suspend fun load(): ShaderGraphMaterial? = loading.withLock { material ?: if (failed) null else open().also { if (it == null) failed = true } }

    private suspend fun open(): ShaderGraphMaterial? {
        val start = SystemClock.elapsedRealtime()
        var attempts = 0
        var offMain: Result<ShaderGraphMaterial> = Result.failure(IllegalStateException("not tried"))
        while (attempts < LOAD_ATTEMPTS) {
            attempts++
            offMain = withContext(Dispatchers.IO) { runCatching { loadFromBundle() } }
            if (offMain.isSuccess || offMain.exceptionOrNull() !is UnsatisfiedLinkError) break
            delay(LOAD_RETRY_MS)
        }
        val loaded = offMain.getOrNull() ?: runCatching { loadFromBundle() }.onFailure { error ->
            GhLog.evt("fade_material_failed", "reason" to error.javaClass.simpleName, "detail" to error.message?.take(DETAIL_CHARS))
        }.getOrNull() ?: return null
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
            "thread" to if (offMain.isSuccess) "io" else "main",
            "attempts" to attempts,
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

    private fun loadFromBundle(): ShaderGraphMaterial {
        val opened = bundle ?: AssetBundle.load(BUNDLE_URI).also { bundle = it }
        return ShaderGraphMaterial.loadFromAssetBundle(opened, MATERIAL_PATH)
    }

    companion object {
        const val BUNDLE_URI = "asset://globe_markers.bundle"

        /** The scene name, then the material's prim path (`tools/globe_materials/globe_markers.scenes.json`). */
        const val MATERIAL_PATH = "GlobeMaterials/Root/MarkerFadeCarrier/DefaultMaterial"

        const val PARAM_ATLAS = "atlas"
        const val PARAM_FOCUS = "focus_dir"
        const val PARAM_COS_INNER = "cos_inner"
        const val PARAM_COS_OUTER = "cos_outer"

        private const val DETAIL_CHARS = 120
        private const val LOAD_ATTEMPTS = 4
        private const val LOAD_RETRY_MS = 500L
    }
}
