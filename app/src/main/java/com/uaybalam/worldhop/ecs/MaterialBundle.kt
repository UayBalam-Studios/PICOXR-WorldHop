package com.uaybalam.worldhop.ecs

import com.pico.spatial.core.ecs.resource.AssetBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * The prebuilt Spatial Editor bundle with the globe's Shader Graph materials, `globe_materials.bundle` (D42, D45):
 * MarkerFade and GlobeSurface, from tools/globe_materials. PICO SDK 6.1.9 loads custom shaders only from an editor
 * bundle (knowledge base `spatial-sdk_rendering_shadergraphmaterial.md`). It's opened once and stays open for the app's
 * life. Right after launch the SDK's native AssetBundle loader may not be registered yet (`UnsatisfiedLinkError` on the
 * emulator, 2026-11-17), so [load] retries on IO up to LOAD_ATTEMPTS times, LOAD_RETRY_MS apart, before trying Main.
 */
class MaterialBundle {
    /** One [load]'s outcome: its value or error, where it ran (`io` or `main`) and how many IO tries it took. */
    class Attempt<T>(val value: T?, val error: Throwable?, val thread: String, val attempts: Int)

    private var bundle: AssetBundle? = null

    suspend fun <T> load(block: (AssetBundle) -> T): Attempt<T> {
        var attempts = 0
        var offMain: Result<T> = Result.failure(IllegalStateException("not tried"))
        while (attempts < LOAD_ATTEMPTS) {
            attempts++
            offMain = withContext(Dispatchers.IO) { runCatching { block(open()) } }
            if (offMain.isSuccess || offMain.exceptionOrNull() !is UnsatisfiedLinkError) break
            delay(LOAD_RETRY_MS)
        }
        offMain.getOrNull()?.let { return Attempt(it, null, THREAD_IO, attempts) }
        val onMain = runCatching { block(open()) }
        return Attempt(onMain.getOrNull(), onMain.exceptionOrNull(), THREAD_MAIN, attempts)
    }

    @Synchronized
    private fun open(): AssetBundle = bundle ?: AssetBundle.load(URI).also { bundle = it }

    companion object {
        const val URI = "asset://globe_materials.bundle"

        /** The editor scene the carriers live in (`tools/globe_materials/globe_materials.scenes.json`). */
        const val SCENE = "GlobeMaterials"

        private const val THREAD_IO = "io"
        private const val THREAD_MAIN = "main"
        private const val LOAD_ATTEMPTS = 4
        private const val LOAD_RETRY_MS = 500L
    }
}
