package com.uaybalam.globehop.data.basemap

import android.content.res.AssetManager
import com.uaybalam.globehop.core.basemap.BasemapManifest
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.BasemapConfig
import com.uaybalam.globehop.core.mesh.Hemisphere
import java.io.IOException

/**
 * The basemap the globe draws with (FR-18): NASA's tiles when the APK bundles `basemap/manifest.json`, otherwise the
 * procedural placeholder. The manifest is read on first use, which is off the main thread. Debug builds can pick
 * either with DBG `basemap` ([use]), which applies from the next build: reopen the globe or change level.
 */
class SelectedBasemap(private val assets: AssetManager) : BasemapSource {
    private val placeholder = PlaceholderBasemap()
    private val tiles: TileBasemap? by lazy { readManifest()?.let { TileBasemap(assets, it) } }

    @Volatile private var preferTiles = true

    private val current: BasemapSource get() = if (preferTiles) tiles ?: placeholder else placeholder

    override val sourceName: String get() = current.sourceName

    override fun hemisphere(hemisphere: Hemisphere) = current.hemisphere(hemisphere)

    override fun region(box: RegionBox, level: Int) = current.region(box, level)

    /** Uses the tiles (when bundled) or the placeholder from the next build; false when the tiles are asked for but missing. */
    fun use(sourceName: String): Boolean {
        when (sourceName) {
            placeholder.sourceName -> preferTiles = false
            TILES -> if (tiles != null) preferTiles = true else return false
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

    private companion object {
        const val TILES = "tiles"
    }
}
