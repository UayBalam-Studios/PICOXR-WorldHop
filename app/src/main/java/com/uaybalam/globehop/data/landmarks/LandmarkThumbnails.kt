package com.uaybalam.globehop.data.landmarks

import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import com.uaybalam.globehop.core.config.LandmarkConfig
import com.uaybalam.globehop.core.config.ShelfConfig
import com.uaybalam.globehop.core.landmarks.thumbFor
import com.uaybalam.globehop.data.destination.PhotoCache
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * The shelf's landmark pictures (D43): the PNGs `tools/landmark_editor` draws beside the manifest
 * (`landmarks/thumbs/<model>.png`), decoded off Main with the destination photos' decoder and kept in memory
 * (ShelfConfig.THUMB_MEMORY_ENTRIES). A picture that's missing or doesn't decode isn't asked for again while the app
 * runs; it logs `thumb_failed model reason`. URLs come from [urlFor]; anything else loads nothing.
 */
class LandmarkThumbnails(private val source: LandmarkSource) : PhotoLoader {
    private val memory = LruCache<String, ImageBitmap>(ShelfConfig.THUMB_MEMORY_ENTRIES)
    private val refused = HashSet<String>()

    override fun cached(url: String): ImageBitmap? = memory.get(url)

    override suspend fun load(url: String): ImageBitmap? {
        memory.get(url)?.let { return it }
        if (!url.startsWith(PREFIX) || synchronized(refused) { url in refused }) return null
        val path = url.removePrefix(SCHEME)
        val (bitmap, reason) =
            withContext(Dispatchers.IO) {
                try {
                    val decoded = source.open(path).use { PhotoCache.decode(it.readBytes()) }
                    decoded to if (decoded == null) REASON_DECODE else null
                } catch (e: IOException) {
                    null to REASON_MISSING
                }
            }
        if (bitmap == null) {
            synchronized(refused) { refused += url }
            GhLog.evt("thumb_failed", "model" to path.substringAfterLast('/'), "reason" to reason)
            return null
        }
        memory.put(url, bitmap)
        return bitmap
    }

    companion object {
        private const val SCHEME = "asset://"
        private const val PREFIX = SCHEME + LandmarkConfig.ASSET_DIR + "/" + ShelfConfig.THUMB_DIR + "/"
        private const val REASON_MISSING = "missing"
        private const val REASON_DECODE = "decode"

        /** [model]'s picture as this loader's URL: `asset://landmarks/thumbs/SpaceNeedle.png`. */
        fun urlFor(model: String): String = SCHEME + LandmarkConfig.ASSET_DIR + "/" + thumbFor(model)
    }
}
