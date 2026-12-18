package com.uaybalam.worldhop.data.landmarks

import com.uaybalam.worldhop.core.config.LandmarkConfig
import com.uaybalam.worldhop.core.config.ShelfConfig
import com.uaybalam.worldhop.core.l10n.OverlayFile
import com.uaybalam.worldhop.core.l10n.Overlays
import com.uaybalam.worldhop.core.l10n.UiLanguage
import com.uaybalam.worldhop.core.landmarks.LandmarkCatalog
import com.uaybalam.worldhop.core.landmarks.LandmarkCodec
import com.uaybalam.worldhop.core.landmarks.LandmarkManifest
import com.uaybalam.worldhop.core.landmarks.ShelfCatalog
import com.uaybalam.worldhop.core.landmarks.ShelfCodec
import com.uaybalam.worldhop.core.landmarks.ShelfManifest
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.Clock
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Opens a file under the app's assets. */
fun interface LandmarkSource {
    fun open(path: String): InputStream
}

/**
 * The bundled landmarks (D37): `assets/landmarks/landmarks.json`, read once at app start on Dispatchers.IO through
 * `:core`'s LandmarkCodec, then the shelf's cities beside it (`shelf.json`, D43, through ShelfCodec). Logs
 * `landmarks_loaded destinations landmarks cities ms`, or `landmarks_failed reason` (a missing file, or the manifest's
 * first broken rule), after which [catalog] stays null and no landmarks show. A shelf file that's missing or breaks a
 * rule logs `shelf_failed reason errors` and leaves only [shelf] null: the shelf is off, trip landmarks still show.
 */
class AssetLandmarkRepository(
    private val source: LandmarkSource,
    scope: CoroutineScope,
    private val clock: Clock,
    /** In Chinese (D59) the shelf's Chinese (`shelf.zh-Hans.json`) is laid over it. */
    private val language: UiLanguage = UiLanguage.EN,
) {
    private val _catalog = MutableStateFlow<LandmarkCatalog?>(null)
    val catalog: StateFlow<LandmarkCatalog?> = _catalog.asStateFlow()

    private val _shelf = MutableStateFlow<ShelfCatalog?>(null)

    /** The shelf's cities (D43); null while loading, or when `shelf.json` failed. */
    val shelf: StateFlow<ShelfCatalog?> = _shelf.asStateFlow()

    private val _loaded = MutableStateFlow(false)

    /** True once the files were read, whether they loaded or failed. */
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    init {
        scope.launch {
            val loaded = withContext(Dispatchers.IO) { load() }
            _catalog.value = loaded?.first
            _shelf.value = loaded?.second
            _loaded.value = true
        }
    }

    /** The model's URI for the SDK's loader: models are named relative to the manifest's folder. */
    fun modelUri(model: String): String = ASSET_SCHEME + LandmarkConfig.ASSET_DIR + "/" + model

    private fun load(): Pair<LandmarkCatalog, ShelfCatalog?>? {
        val start = clock.elapsedRealtimeMs()
        val text =
            read(LandmarkConfig.MANIFEST_FILE) ?: run {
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
                val shelf = loadShelf(catalog)
                GhLog.evt(
                    "landmarks_loaded",
                    "destinations" to catalog.destinations.size,
                    "landmarks" to catalog.landmarkCount,
                    "cities" to (shelf?.cities?.size ?: 0),
                    "ms" to clock.elapsedRealtimeMs() - start,
                )
                catalog to shelf
            }
        }
    }

    private fun loadShelf(catalog: LandmarkCatalog): ShelfCatalog? {
        val text =
            read(ShelfConfig.FILE) ?: run {
                GhLog.evt("shelf_failed", "reason" to "missing", "errors" to 1)
                return null
            }
        return when (val shelf = ShelfCodec.decode(text, catalog)) {
            is ShelfManifest.Invalid -> {
                GhLog.evt("shelf_failed", "reason" to shelf.errors.first(), "errors" to shelf.errors.size)
                null
            }
            is ShelfManifest.Ok -> if (language.cjk) inChinese(shelf.catalog) else shelf.catalog
        }
    }

    /** [catalog] with the shelf's Simplified Chinese beside its English (D59); English alone when that file fails. */
    private fun inChinese(catalog: ShelfCatalog): ShelfCatalog {
        val start = clock.elapsedRealtimeMs()
        val text =
            read(ShelfConfig.ZH_FILE) ?: run {
                GhLog.evt("l10n_failed", "file" to ShelfConfig.ZH_FILE, "reason" to "missing")
                return catalog
            }
        return when (val overlay = Overlays.decodeShelf(text)) {
            is OverlayFile.Invalid -> {
                GhLog.evt("l10n_failed", "file" to ShelfConfig.ZH_FILE, "reason" to overlay.errors.first(), "errors" to overlay.errors.size)
                catalog
            }
            is OverlayFile.Ok -> {
                val (applied, report) = Overlays.applyShelf(catalog, overlay.value)
                GhLog.evt(
                    "l10n_loaded",
                    "file" to ShelfConfig.ZH_FILE,
                    "entries" to report.applied,
                    "missing" to report.missing.size,
                    "stale" to report.stale.size,
                    "ms" to clock.elapsedRealtimeMs() - start,
                )
                applied
            }
        }
    }

    /** [file] in the manifest's folder; null when it isn't there. */
    private fun read(file: String): String? =
        try {
            source.open(LandmarkConfig.ASSET_DIR + "/" + file).bufferedReader().use { it.readText() }
        } catch (e: IOException) {
            null
        }

    private companion object {
        const val ASSET_SCHEME = "asset://"
    }
}
