package com.uaybalam.worldhop.core.terrain

import java.io.ByteArrayOutputStream
import java.util.zip.DataFormatException
import java.util.zip.Inflater
import kotlin.math.abs

/** An 8-bit grayscale image: [width] × [height] bytes, row-major from the top. */
class GrayImage(val width: Int, val height: Int, val pixels: ByteArray)

/**
 * A decoder for the terrain's PNGs (D45, pure): 8-bit grayscale, not interlaced, as tools/build_basemap.py writes them,
 * with the five scanline filters. The codes come back as bytes, without an Android Bitmap: on PICO OS a decoded bitmap
 * takes a slot of the SDK's shared image pool (D23), and a terrain tile is data, not an image.
 */
object GrayPng {
    private val SIGNATURE = byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10)
    private const val CHUNK_HEADER = 8
    private const val CRC = 4
    private const val GRAY = 0
    private const val DEPTH = 8
    private const val BYTE = 0xFF

    fun decode(png: ByteArray): GrayImage {
        require(png.size > SIGNATURE.size && SIGNATURE.indices.all { png[it] == SIGNATURE[it] }) { "not a PNG" }
        var pos = SIGNATURE.size
        var width = 0
        var height = 0
        val idat = ByteArrayOutputStream()
        while (pos + CHUNK_HEADER <= png.size) {
            val length = int(png, pos)
            val type = String(png, pos + 4, 4, Charsets.US_ASCII)
            val data = pos + CHUNK_HEADER
            require(length >= 0 && data + length <= png.size) { "truncated $type chunk" }
            when (type) {
                "IHDR" -> {
                    width = int(png, data)
                    height = int(png, data + 4)
                    val depth = png[data + 8].toInt()
                    val color = png[data + 9].toInt()
                    val interlace = png[data + 12].toInt()
                    require(depth == DEPTH && color == GRAY && interlace == 0) { "unsupported PNG: depth $depth, colour type $color, interlace $interlace" }
                }
                "IDAT" -> idat.write(png, data, length)
                "IEND" -> break
            }
            pos = data + length + CRC
        }
        require(width > 0 && height > 0) { "no IHDR" }
        val raw = inflate(idat.toByteArray(), (width + 1) * height)
        return GrayImage(width, height, unfilter(raw, width, height))
    }

    private fun int(b: ByteArray, at: Int): Int =
        (b[at].toInt() and BYTE shl 24) or (b[at + 1].toInt() and BYTE shl 16) or (b[at + 2].toInt() and BYTE shl 8) or (b[at + 3].toInt() and BYTE)

    private fun inflate(data: ByteArray, size: Int): ByteArray {
        val inflater = Inflater()
        val out = ByteArray(size)
        var n = 0
        try {
            inflater.setInput(data)
            while (n < size && !inflater.finished()) {
                val k = inflater.inflate(out, n, size - n)
                if (k == 0 && (inflater.needsInput() || inflater.needsDictionary())) break
                n += k
            }
        } catch (e: DataFormatException) {
            throw IllegalArgumentException("corrupt PNG data", e)
        } finally {
            inflater.end()
        }
        require(n == size) { "truncated PNG data: $n of $size bytes" }
        return out
    }

    /** Undoes each scanline's filter (None, Sub, Up, Average, Paeth), one byte a pixel. */
    private fun unfilter(raw: ByteArray, width: Int, height: Int): ByteArray {
        val out = ByteArray(width * height)
        for (y in 0 until height) {
            val filter = raw[y * (width + 1)].toInt()
            val src = y * (width + 1) + 1
            val dst = y * width
            for (x in 0 until width) {
                val a = if (x > 0) out[dst + x - 1].toInt() and BYTE else 0
                val b = if (y > 0) out[dst - width + x].toInt() and BYTE else 0
                val c = if (x > 0 && y > 0) out[dst - width + x - 1].toInt() and BYTE else 0
                val v = raw[src + x].toInt() and BYTE
                out[dst + x] =
                    when (filter) {
                        0 -> v
                        1 -> v + a
                        2 -> v + b
                        3 -> v + ((a + b) ushr 1)
                        4 -> v + paeth(a, b, c)
                        else -> throw IllegalArgumentException("bad PNG filter $filter on row $y")
                    }.toByte()
            }
        }
        return out
    }

    private fun paeth(a: Int, b: Int, c: Int): Int {
        val p = a + b - c
        val pa = abs(p - a)
        val pb = abs(p - b)
        val pc = abs(p - c)
        return if (pa <= pb && pa <= pc) a else if (pb <= pc) b else c
    }
}
