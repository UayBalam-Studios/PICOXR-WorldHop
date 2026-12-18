package com.uaybalam.worldhop.core.keys

import com.uaybalam.worldhop.core.config.ApiKeyConfig
import java.util.Base64

/**
 * An encrypted key as stored (D60): `v1:<iv>:<ciphertext>`, both parts Base64 without line breaks. The app's
 * KeystoreCipher makes the parts with AES-GCM and a key that never leaves the headset's Keystore.
 */
object KeyBlob {
    /** [iv] and [ciphertext] in the stored form. */
    fun encode(iv: ByteArray, ciphertext: ByteArray): String =
        listOf(ApiKeyConfig.BLOB_VERSION, ENCODER.encodeToString(iv), ENCODER.encodeToString(ciphertext)).joinToString(SEPARATOR)

    /** The IV and the ciphertext in [text], or null when it isn't this version's form (a part missing, empty or not Base64). */
    fun decode(text: String): Pair<ByteArray, ByteArray>? {
        val parts = text.split(SEPARATOR)
        if (parts.size != PARTS || parts[0] != ApiKeyConfig.BLOB_VERSION) return null
        val iv = runCatching { DECODER.decode(parts[1]) }.getOrNull() ?: return null
        val ciphertext = runCatching { DECODER.decode(parts[2]) }.getOrNull() ?: return null
        return if (iv.isEmpty() || ciphertext.isEmpty()) null else iv to ciphertext
    }

    private const val SEPARATOR = ":"
    private const val PARTS = 3
    private val ENCODER = Base64.getEncoder()
    private val DECODER = Base64.getDecoder()
}
