package com.uaybalam.worldhop.data.destination

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.uaybalam.worldhop.core.config.DestinationConfig
import com.uaybalam.worldhop.core.config.FareConfig
import com.uaybalam.worldhop.core.destination.PhotoUrls
import com.uaybalam.worldhop.log.GhLog
import com.uaybalam.worldhop.platform.Clock
import com.uaybalam.worldhop.platform.NetworkGate
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

/** Loads a destination's photos (FR-45): About's banner and the place cards. Debug builds can swap it (DATA-22). */
interface PhotoLoader {
    /** The photo for [url] if it's already in memory, for a card's first frame. */
    fun cached(url: String): ImageBitmap?

    /** The photo for [url], or null when it isn't allowed or doesn't load. */
    suspend fun load(url: String): ImageBitmap?
}

/**
 * Destination photos (FR-45), modeled on LogoCache: kept decoded in memory (PHOTO_MEMORY_ENTRIES) and as files named by
 * the URL's SHA-1 in DestinationConfig.PHOTO_DIR under [cacheDir]. Only https URLs on PHOTO_HOSTS are fetched, without
 * redirects, up to PHOTO_MAX_BYTES, and they're decoded off Main so their long side is at most PHOTO_MAX_PX. Cards
 * sharing a photo share its fetch. A photo that's too big, answers an HTTP error or isn't an image isn't asked for
 * again while the app runs. Logs `photo_loaded host source ms bytes` and `photo_failed host reason`. Main thread; the
 * file, network and decoding work runs on Dispatchers.IO.
 */
class PhotoCache(private val cacheDir: () -> File, private val clock: Clock, private val scope: CoroutineScope) : PhotoLoader {
    private val memory = LruCache<String, ImageBitmap>(DestinationConfig.PHOTO_MEMORY_ENTRIES)
    private val loading = HashMap<String, Deferred<ImageBitmap?>>()

    /** Photos whose failure would only repeat. */
    private val refused = HashSet<String>()

    override fun cached(url: String): ImageBitmap? = memory.get(url)

    override suspend fun load(url: String): ImageBitmap? {
        memory.get(url)?.let { return it }
        if (!PhotoUrls.allowed(url) || url in refused) return null
        val fetch =
            loading.getOrPut(url) {
                scope.async {
                    val read = withContext(Dispatchers.IO) { read(url) }
                    read.bitmap?.let { memory.put(url, it) }
                    if (read.final) refused.add(url)
                    loading.remove(url)
                    read.bitmap
                }
            }
        return fetch.await()
    }

    /** A read's photo, or null; [final] when asking again would fail the same way. */
    private class Read(val bitmap: ImageBitmap?, val final: Boolean = false)

    /** The photo from its file, else from the network (then saved to the file). Blocking: Dispatchers.IO. */
    private fun read(url: String): Read {
        val host = PhotoUrls.host(url)
        val startMs = clock.uptimeMs()
        val file = File(File(cacheDir(), DestinationConfig.PHOTO_DIR), PhotoUrls.fileName(url))
        if (file.isFile) {
            val saved = runCatching { file.readBytes() }.getOrNull()
            val bitmap = saved?.let(::decode)
            if (saved != null && bitmap != null) {
                loaded(host, SOURCE_DISK, startMs, saved.size)
                return Read(bitmap)
            }
            file.delete()
        }
        // Offline (D57): only what's already here; not final, so Live services can load it later.
        if (!NetworkGate.allowed) return Read(null)
        val bytes =
            try {
                fetch(url)
            } catch (e: PhotoFailure) {
                GhLog.evt("photo_failed", "host" to host, "reason" to e.reason)
                return Read(null, final = true)
            } catch (e: SocketTimeoutException) {
                GhLog.evt("photo_failed", "host" to host, "reason" to REASON_TIMEOUT)
                return Read(null)
            } catch (e: IOException) {
                GhLog.evt("photo_failed", "host" to host, "reason" to REASON_OFFLINE)
                return Read(null)
            }
        val bitmap = decode(bytes)
        if (bitmap == null) {
            GhLog.evt("photo_failed", "host" to host, "reason" to REASON_DECODE)
            return Read(null, final = true)
        }
        try {
            save(file, bytes)
        } catch (e: IOException) {
            GhLog.evt("photo_failed", "host" to host, "reason" to REASON_SAVE)
        }
        loaded(host, SOURCE_NETWORK, startMs, bytes.size)
        return Read(bitmap)
    }

    private fun loaded(host: String, source: String, startMs: Long, bytes: Int) {
        GhLog.evt("photo_loaded", "host" to host, "source" to source, "ms" to clock.uptimeMs() - startMs, "bytes" to bytes)
    }

    private fun fetch(url: String): ByteArray {
        val address = URL(url)
        NetworkGate.open(NetworkGate.PHOTO, address)
        val connection = address.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = FareConfig.CONNECT_TIMEOUT_MS
            connection.readTimeout = FareConfig.READ_TIMEOUT_MS
            connection.instanceFollowRedirects = false
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw PhotoFailure("http_$code")
            return connection.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(BUFFER_BYTES)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    out.write(buffer, 0, count)
                    if (out.size() > DestinationConfig.PHOTO_MAX_BYTES) throw PhotoFailure(REASON_TOO_BIG)
                }
                out.toByteArray()
            }
        } finally {
            connection.disconnect()
        }
    }

    /** Written to `<name>.tmp`, synced, then moved over the file in one step, as JsonFile does (DATA-06). */
    private fun save(file: File, bytes: ByteArray) {
        val dir = checkNotNull(file.parentFile)
        // Photos load in parallel: another fetch may create the folder first, so only a missing folder is a failure.
        if (!dir.mkdirs() && !dir.isDirectory) throw IOException("mkdirs")
        val tmp = File(dir, file.name + TMP_SUFFIX)
        FileOutputStream(tmp).use { out ->
            out.write(bytes)
            out.fd.sync()
        }
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    private class PhotoFailure(val reason: String) : IOException(reason)

    companion object {
        /**
         * Decodes [bytes] with the smallest power-of-two sampling that brings the long side to PHOTO_MAX_PX or less;
         * null when they aren't an image.
         */
        fun decode(bytes: ByteArray): ImageBitmap? {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val longSide = maxOf(bounds.outWidth, bounds.outHeight)
            if (longSide <= 0) return null
            var sample = 1
            while (longSide / sample > DestinationConfig.PHOTO_MAX_PX) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
        }

        private const val SOURCE_DISK = "disk"
        private const val SOURCE_NETWORK = "network"
        private const val REASON_TIMEOUT = "timeout"
        private const val REASON_OFFLINE = "offline"
        private const val REASON_DECODE = "decode"
        private const val REASON_SAVE = "save"
        private const val REASON_TOO_BIG = "too_big"
        private const val TMP_SUFFIX = ".tmp"
        private const val BUFFER_BYTES = 8_192
    }
}
