package com.uaybalam.worldhop.data.basemap

import android.content.res.AssetManager
import com.uaybalam.worldhop.core.basemap.BasemapManifest
import com.uaybalam.worldhop.core.basemap.SharpTexture
import com.uaybalam.worldhop.core.config.BasemapConfig
import com.uaybalam.worldhop.core.mesh.Hemisphere
import java.io.IOException

/**
 * The basemap the globe draws with (FR-18, D48): the sharp globe's textures ([sharpImagery], [sharpRelief]) when the
 * APK bundles them and [prefersSharp]; else NASA's t0 hemispheres when `basemap/manifest.json` is bundled, otherwise
 * the procedural placeholder. The manifest is read on first use, which is off the main thread. Debug builds pick with
 * DBG `basemap sharp|t0|placeholder` ([use]), which the globe applies at once. Its [terrain] (D45) is the manifest's,
 * when this app reads its code, whichever imagery shows: the markers and the terrain globe stand on its world grid.
 */
class SelectedBasemap(private val assets: AssetManager) : BasemapSource {
    private val placeholder = PlaceholderBasemap()
    private val manifest: BasemapManifest? by lazy { readManifest() }
    private val tiles: TileBasemap? by lazy { manifest?.let { TileBasemap(assets) } }

    /** The terrain (D45), or null when the bundle has none this app reads. Read off the main thread: it opens the manifest. */
    val terrain: TerrainSource? by lazy { manifest?.readableTerrain?.let { TerrainBasemap(assets, it) } }

    /** The sharp imagery and relief the manifest names, when this app draws them (D48). Off the main thread. */
    val sharpImagery: SharpTexture? get() = manifest?.readableSharpImagery
    val sharpRelief: SharpTexture? get() = manifest?.readableSharpRelief

    @Volatile private var preferTiles = true

    /** False after DBG `basemap t0` or `placeholder`: the globe draws [hemisphere]'s imagery and t0's relief. */
    @Volatile var prefersSharp = true
        private set

    private val current: BasemapSource get() = if (preferTiles) tiles ?: placeholder else placeholder

    override val sourceName: String get() = current.sourceName

    override fun hemisphere(hemisphere: Hemisphere) = current.hemisphere(hemisphere)

    /** `sharp`, `t0` (when bundled) or `placeholder`; false for anything else or for t0 when it's missing. */
    fun use(sourceName: String): Boolean {
        when (sourceName) {
            SHARP -> {
                prefersSharp = true
                preferTiles = true
            }
            TileBasemap.SOURCE_NAME -> {
                if (tiles == null) return false
                prefersSharp = false
                preferTiles = true
            }
            placeholder.sourceName -> {
                prefersSharp = false
                preferTiles = false
            }
            else -> return false
        }
        return true
    }

    private fun readManifest(): BasemapManifest? =
        try {
            assets.open("${BasemapConfig.ASSET_DIR}/${BasemapConfig.MANIFEST_FILE}").use { BasemapManifest.parse(it.reader().readText()) }
        } catch (e: IOException) {
            null
        }

    companion object {
        const val SHARP = "sharp"
    }
}
