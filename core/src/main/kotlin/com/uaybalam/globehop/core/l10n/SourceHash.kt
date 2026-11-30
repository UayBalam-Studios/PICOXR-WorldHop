package com.uaybalam.globehop.core.l10n

import java.security.MessageDigest

/**
 * A translation's record of the English it was made from (D59): the first 8 hex digits of SHA-256 over the English's
 * UTF-8 bytes. `tools/l10n/build_l10n.py` writes the same (`hashlib.sha256(text.encode()).hexdigest()[:8]`), and the
 * bundled tests fail when the English has changed since, until the Chinese is updated (the human's choice).
 */
object SourceHash {
    const val LENGTH = 8

    private val HEX = Regex("^[0-9a-f]{$LENGTH}$")

    fun of(text: String): String {
        val digest = MessageDigest.getInstance(ALGORITHM).digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it.toInt() and BYTE) }.take(LENGTH)
    }

    fun isHash(text: String): Boolean = HEX.matches(text)

    private const val ALGORITHM = "SHA-256"
    private const val BYTE = 0xFF
}
