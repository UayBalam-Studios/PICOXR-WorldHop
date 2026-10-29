package com.uaybalam.globehop.debug

import android.content.res.AssetManager
import androidx.compose.ui.graphics.ImageBitmap
import com.uaybalam.globehop.data.destination.PhotoCache
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Debug builds (DATA-22, DBG `destination fake`): FakeDestinationSource's photos, `asset://fake_destination/<file>`,
 * read from the debug assets and decoded like PhotoCache's on Dispatchers.IO; other URLs go to [network]. Logs
 * `photo_loaded host=asset source=asset ms bytes` and `photo_failed host=asset reason`. Main thread.
 */
class AssetPhotoLoader(
    private val assets: AssetManager,
    private val clock: Clock,
    private val network: PhotoLoader,
) : PhotoLoader {
    private val memory = HashMap<String, ImageBitmap>()

    override fun cached(url: String): ImageBitmap? = memory[url] ?: network.cached(url)

    override suspend fun load(url: String): ImageBitmap? {
        if (!url.startsWith(PREFIX)) return network.load(url)
        memory[url]?.let { return it }
        val startMs = clock.uptimeMs()
        val path = url.removePrefix(SCHEME)
        val bytes =
            withContext(Dispatchers.IO) {
                try {
                    assets.open(path).use { it.readBytes() }
                } catch (e: IOException) {
                    null
                }
            }
        val bitmap = bytes?.let { withContext(Dispatchers.IO) { PhotoCache.decode(it) } }
        if (bytes == null || bitmap == null) {
            GhLog.evt("photo_failed", "host" to HOST, "reason" to if (bytes == null) REASON_MISSING else REASON_DECODE)
            return null
        }
        memory[url] = bitmap
        GhLog.evt("photo_loaded", "host" to HOST, "source" to HOST, "ms" to clock.uptimeMs() - startMs, "bytes" to bytes.size)
        return bitmap
    }

    companion object {
        private const val SCHEME = "asset://"
        private const val PREFIX = SCHEME + "fake_destination/"
        private const val HOST = "asset"
        private const val REASON_MISSING = "missing"
        private const val REASON_DECODE = "decode"

        /** The URL of [file] in `assets/fake_destination/`. */
        fun url(file: String): String = PREFIX + file
    }
}
