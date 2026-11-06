package com.uaybalam.globehop.data.landmarks

import com.uaybalam.globehop.core.config.LandmarkConfig
import com.uaybalam.globehop.core.landmarks.LandmarkCatalog
import com.uaybalam.globehop.core.landmarks.LandmarkCodec
import com.uaybalam.globehop.core.landmarks.LandmarkManifest
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream

/** Opens a file under the app's assets. */
fun interface LandmarkSource {
    fun open(path: String): InputStream
}

/**
 * The bundled landmarks (D37): `assets/landmarks/landmarks.json`, read once at app start on Dispatchers.IO through
 * `:core`'s LandmarkCodec. Logs `landmarks_loaded destinations landmarks ms`, or `landmarks_failed reason` (a missing
 * file, or the manifest's first broken rule), after which [catalog] stays null and no landmarks show.
 */
class AssetLandmarkRepository(private val source: LandmarkSource, scope: CoroutineScope, private val clock: Clock) {
    private val _catalog = MutableStateFlow<LandmarkCatalog?>(null)
    val catalog: StateFlow<LandmarkCatalog?> = _catalog.asStateFlow()

    init {
        scope.launch { _catalog.value = withContext(Dispatchers.IO) { load() } }
    }

    /** The model's URI for the SDK's loader: models are named relative to the manifest's folder. */
    fun modelUri(model: String): String = ASSET_SCHEME + LandmarkConfig.ASSET_DIR + "/" + model

    private fun load(): LandmarkCatalog? {
        val start = clock.elapsedRealtimeMs()
        val text =
            try {
                source.open(LandmarkConfig.ASSET_DIR + "/" + LandmarkConfig.MANIFEST_FILE).bufferedReader().use { it.readText() }
            } catch (e: IOException) {
                GhLog.evt("landmarks_failed", "reason" to "missing")
                return null
            }
        return when (val manifest = LandmarkCodec.decode(text)) {
            is LandmarkManifest.Invalid -> {
                GhLog.evt("landmarks_failed", "reason" to manifest.errors.first(), "errors" to manifest.errors.size)
                null
            }
            is LandmarkManifest.Ok -> {
                val catalog = manifest.catalog
                GhLog.evt(
                    "landmarks_loaded",
                    "destinations" to catalog.destinations.size,
                    "landmarks" to catalog.landmarkCount,
                    "ms" to clock.elapsedRealtimeMs() - start,
                )
                catalog
            }
        }
    }

    private companion object {
        const val ASSET_SCHEME = "asset://"
    }
}
