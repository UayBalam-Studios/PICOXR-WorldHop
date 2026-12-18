package com.uaybalam.worldhop.core.basemap

import com.uaybalam.worldhop.core.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

/**
 * The sharp globe's KTX files (D48) against the manifest's record of them: the KTX 1.1 header (format, size, the full
 * mip chain), the byte count and the SHA-256, so a texture encoded again without --sharp-ktx's manifest step fails.
 * The files are in git since 2026-11-23, so a checkout without them fails here (until then this skipped, and the
 * Windows PC's builds drew t0 without the textures).
 */
class SharpTexturesTest {
    private val manifest = checkNotNull(BasemapManifest.parse(File(TestData.basemapDir, "manifest.json").readText()))

    private class Header(val internalFormat: Int, val width: Int, val height: Int, val mips: Int)

    private fun header(file: File): Header {
        val bytes = ByteArray(HEADER_BYTES)
        RandomAccessFile(file, "r").use { it.readFully(bytes) }
        assertEquals("KTX 1.1 identifier", IDENTIFIER.toList(), bytes.copyOfRange(0, IDENTIFIER.size).toList())
        val b = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals("little-endian", ENDIAN, b.getInt(OFFSET_ENDIAN))
        return Header(b.getInt(OFFSET_INTERNAL_FORMAT), b.getInt(OFFSET_WIDTH), b.getInt(OFFSET_HEIGHT), b.getInt(OFFSET_MIPS))
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(1 shl 20)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun check(texture: SharpTexture) {
        val file = File(TestData.basemapDir, texture.file)
        assertTrue("${texture.file} is missing from this checkout", file.isFile)
        val h = header(file)
        assertEquals(texture.glInternalFormat, h.internalFormat)
        assertEquals(texture.width, h.width)
        assertEquals(texture.height, h.height)
        assertEquals(SharpTexture.fullChain(texture.width, texture.height), h.mips)
        assertEquals(texture.mips, h.mips)
        assertEquals(texture.bytes, file.length())
        assertEquals(texture.sha256, sha256(file))
    }

    @Test
    fun theImagery() = check(checkNotNull(manifest.readableSharpImagery))

    @Test
    fun theRelief() = check(checkNotNull(manifest.readableSharpRelief))

    private companion object {
        val IDENTIFIER = byteArrayOf(0xAB.toByte(), 0x4B, 0x54, 0x58, 0x20, 0x31, 0x31, 0xBB.toByte(), 0x0D, 0x0A, 0x1A, 0x0A)
        const val HEADER_BYTES = 64
        const val ENDIAN = 0x04030201
        const val OFFSET_ENDIAN = 12
        const val OFFSET_INTERNAL_FORMAT = 28
        const val OFFSET_WIDTH = 36
        const val OFFSET_HEIGHT = 40
        const val OFFSET_MIPS = 56
    }
}
