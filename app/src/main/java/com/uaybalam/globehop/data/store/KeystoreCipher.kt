package com.uaybalam.globehop.data.store

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.uaybalam.globehop.core.config.ApiKeyConfig
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Encrypts the user's API keys (D60). [aad] ties a ciphertext to its slot, so one opens only where it was made. */
interface KeyCipher {
    /** [plain] encrypted: the IV the cipher chose, and the ciphertext with its tag. */
    fun encrypt(plain: ByteArray, aad: ByteArray): Pair<ByteArray, ByteArray>

    /** The plain bytes; throws GeneralSecurityException (or ProviderException) when it can't: no key, another key, tampering. */
    fun decrypt(iv: ByteArray, ciphertext: ByteArray, aad: ByteArray): ByteArray

    /** Whether there's a key to decrypt with; a fresh install has none until the first save. */
    fun hasKey(): Boolean

    /** Forgets the key, after it stopped working; the next save makes a new one. */
    fun reset()
}

/**
 * [KeyCipher] over an AES-256-GCM key in the Android Keystore (D60): it never leaves the headset, isn't exported or
 * backed up, and needs no screen lock (no user authentication). StrongBox isn't asked for: hardware without it would
 * throw. The key is made on the first [encrypt], so an install without keys never touches the Keystore. Blocking: call
 * it on Dispatchers.IO.
 */
class KeystoreCipher(private val alias: String = ApiKeyConfig.KEYSTORE_ALIAS) : KeyCipher {
    override fun encrypt(plain: ByteArray, aad: ByteArray): Pair<ByteArray, ByteArray> {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key() ?: newKey())
        cipher.updateAAD(aad)
        val ciphertext = cipher.doFinal(plain)
        return cipher.iv to ciphertext
    }

    override fun decrypt(iv: ByteArray, ciphertext: ByteArray, aad: ByteArray): ByteArray {
        val key = key() ?: throw GeneralSecurityException("no_key")
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(ApiKeyConfig.GCM_TAG_BITS, iv))
        cipher.updateAAD(aad)
        return cipher.doFinal(ciphertext)
    }

    override fun hasKey(): Boolean = keyStore().containsAlias(alias)

    override fun reset() {
        keyStore().deleteEntry(alias)
    }

    private fun keyStore(): KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

    private fun key(): SecretKey? = keyStore().getKey(alias, null) as? SecretKey

    private fun newKey(): SecretKey {
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(ApiKeyConfig.KEY_BITS)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
