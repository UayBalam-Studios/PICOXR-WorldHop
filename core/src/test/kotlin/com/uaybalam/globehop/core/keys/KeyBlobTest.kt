package com.uaybalam.globehop.core.keys

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The stored form of an encrypted key (D60): `v1:<iv>:<ciphertext>`. */
class KeyBlobTest {
    private val iv = ByteArray(12) { it.toByte() }
    private val ciphertext = ByteArray(80) { (it * 7).toByte() }

    @Test
    fun itComesBackAsItWent() {
        val text = KeyBlob.encode(iv, ciphertext)
        assertEquals("v1", text.substringBefore(':'))
        val (backIv, backCiphertext) = KeyBlob.decode(text)!!
        assertArrayEquals(iv, backIv)
        assertArrayEquals(ciphertext, backCiphertext)
    }

    @Test
    fun anythingElseIsNoBlob() {
        val good = KeyBlob.encode(iv, ciphertext)
        val parts = good.split(':')
        for (bad in listOf("", "v1", "v1:", "v1::", "v2:${parts[1]}:${parts[2]}", "v1:${parts[1]}", "v1::${parts[2]}", "v1:${parts[1]}:", "v1:@@@:${parts[2]}", "$good:extra")) {
            assertNull(bad, KeyBlob.decode(bad))
        }
    }
}
