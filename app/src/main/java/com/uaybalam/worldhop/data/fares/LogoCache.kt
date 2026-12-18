package com.uaybalam.worldhop.data.fares

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.uaybalam.worldhop.core.config.FareConfig
import com.uaybalam.worldhop.core.fares.LogoUrls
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

/**
 * Airline logos for the fares window (D28): Google's logo images, kept decoded in memory (LOGO_MEMORY_ENTRIES) and as
 * files in FareConfig.LOGO_DIR under [cacheDir], so each logo is fetched once per device until the system clears the
 * app's cache. Only URLs that LogoUrls allows are fetched, without redirects, up to LOGO_MAX_BYTES. A fetch runs in
 * [scope], so a row that scrolls away doesn't cancel it, and rows sharing a logo share its fetch. Logs `logo_loaded` and
 * `logo_failed`. Main thread; the file and network work runs on Dispatchers.IO.
 */
class LogoCache(private val cacheDir: () -> File, private val clock: Clock, private val scope: CoroutineScope) {
    private val memory = LruCache<String, ImageBitmap>(FareConfig.LOGO_MEMORY_ENTRIES)
    private val loading = HashMap<String, Deferred<ImageBitmap?>>()

    /** The logo for [url] if it's already in memory, for a row's first frame. */
    fun cached(url: String): ImageBitmap? = memory.get(url)

    /** The logo for [url], from memory, its file or the network; null when it isn't allowed or doesn't load. */
    suspend fun load(url: String): ImageBitmap? {
        memory.get(url)?.let { return it }
        val name = LogoUrls.fileName(url) ?: return null
        val fetch =
            loading.getOrPut(url) {
                scope.async {
                    val bitmap = withContext(Dispatchers.IO) { read(url, name) }
                    if (bitmap != null) memory.put(url, bitmap)
                    loading.remove(url)
                    bitmap
                }
            }
        return fetch.await()
    }

    /** The logo from its file, else from the network (then saved to the file). Blocking: Dispatchers.IO. */
    private fun read(url: String, name: String): ImageBitmap? {
        val code = LogoUrls.code(url)
        val startMs = clock.uptimeMs()
        val file = File(File(cacheDir(), FareConfig.LOGO_DIR), name)
        if (file.isFile) {
            val saved = runCatching { file.readBytes() }.getOrNull()
            val bitmap = saved?.let(::decode)
            if (saved != null && bitmap != null) {
                GhLog.evt("logo_loaded", "code" to code, "source" to SOURCE_DISK, "ms" to clock.uptimeMs() - startMs, "bytes" to saved.size)
                return bitmap
            }
            file.delete()
        }
        // Offline (D57): only what's already here; asking again once Live services is on.
        if (!NetworkGate.allowed) return null
        val bytes =
            try {
                fetch(url)
            } catch (e: LogoFailure) {
                GhLog.evt("logo_failed", "code" to code, "reason" to e.reason)
                return null
            } catch (e: SocketTimeoutException) {
                GhLog.evt("logo_failed", "code" to code, "reason" to REASON_TIMEOUT)
                return null
            } catch (e: IOException) {
                GhLog.evt("logo_failed", "code" to code, "reason" to REASON_OFFLINE)
                return null
            }
        val bitmap = decode(bytes)
        if (bitmap == null) {
            GhLog.evt("logo_failed", "code" to code, "reason" to REASON_DECODE)
            return null
        }
        try {
            save(file, bytes)
        } catch (e: IOException) {
            GhLog.evt("logo_failed", "code" to code, "reason" to REASON_SAVE)
        }
        GhLog.evt("logo_loaded", "code" to code, "source" to SOURCE_NETWORK, "ms" to clock.uptimeMs() - startMs, "bytes" to bytes.size)
        return bitmap
    }

    private fun fetch(url: String): ByteArray {
        val address = URL(url)
        NetworkGate.open(NetworkGate.LOGO, address)
        val connection = address.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = FareConfig.CONNECT_TIMEOUT_MS
            connection.readTimeout = FareConfig.READ_TIMEOUT_MS
            connection.instanceFollowRedirects = false
            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw LogoFailure("http_$code")
            return connection.inputStream.use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(BUFFER_BYTES)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    out.write(buffer, 0, count)
                    if (out.size() > FareConfig.LOGO_MAX_BYTES) throw LogoFailure(REASON_TOO_BIG)
                }
                out.toByteArray()
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun decode(bytes: ByteArray): ImageBitmap? = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()

    /** Written to `<name>.tmp`, synced, then moved over the file in one step, as JsonFile does (DATA-06). */
    private fun save(file: File, bytes: ByteArray) {
        val dir = checkNotNull(file.parentFile)
        // Logos load in parallel: another fetch may create the folder first, so only a missing folder is a failure.
        if (!dir.mkdirs() && !dir.isDirectory) throw IOException("mkdirs")
        val tmp = File(dir, file.name + TMP_SUFFIX)
        FileOutputStream(tmp).use { out ->
            out.write(bytes)
            out.fd.sync()
        }
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    private class LogoFailure(val reason: String) : IOException(reason)

    private companion object {
        const val SOURCE_DISK = "disk"
        const val SOURCE_NETWORK = "network"
        const val REASON_TIMEOUT = "timeout"
        const val REASON_OFFLINE = "offline"
        const val REASON_DECODE = "decode"
        const val REASON_SAVE = "save"
        const val REASON_TOO_BIG = "too_big"
        const val TMP_SUFFIX = ".tmp"
        const val BUFFER_BYTES = 8_192
    }
}
