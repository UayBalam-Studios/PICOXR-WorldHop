package com.uaybalam.worldhop.core.fares

import com.uaybalam.worldhop.core.config.FareConfig

/**
 * Airline logo URLs from SerpApi (D28, pure). Only plain logo images under FareConfig.LOGO_URL_PREFIX (Google's) are
 * fetched, and each is kept on the device under its [fileName]: "70px/MU.png" becomes "70px_MU.png".
 */
object LogoUrls {
    private val NAME = Regex("[A-Za-z0-9_-]{1,64}\\.png")

    /** The cache file name for [url], or null when it isn't a plain logo image under the prefix; then it's never fetched. */
    fun fileName(url: String): String? =
        url.takeIf { it.startsWith(FareConfig.LOGO_URL_PREFIX) }
            ?.removePrefix(FareConfig.LOGO_URL_PREFIX)
            ?.replace('/', '_')
            ?.takeIf { NAME.matches(it) }

    /** The logo's name for logs: "MU" for ".../70px/MU.png", "multi" for mixed airlines. */
    fun code(url: String): String = url.substringAfterLast('/').substringBefore('.')
}
