package com.uaybalam.worldhop.core.destination

import com.uaybalam.worldhop.core.config.DestinationConfig
import java.net.URI
import java.security.MessageDigest

/** Photos (FR-45, pure): only https URLs on PHOTO_HOSTS are fetched, each cached under the SHA-1 of its URL. */
object PhotoUrls {
    fun allowed(url: String?): Boolean {
        val uri = url?.let { runCatching { URI(it) }.getOrNull() } ?: return false
        return uri.scheme == HTTPS && uri.host in DestinationConfig.PHOTO_HOSTS
    }

    /** The URL's host, for `photo_loaded host` and `photo_failed host`. */
    fun host(url: String): String = runCatching { URI(url).host }.getOrNull() ?: UNKNOWN

    /** The cache file's name: the URL's SHA-1 in hex. */
    fun fileName(url: String): String =
        MessageDigest.getInstance(SHA_1).digest(url.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    private const val HTTPS = "https"
    private const val SHA_1 = "SHA-1"
    private const val UNKNOWN = "-"
}
