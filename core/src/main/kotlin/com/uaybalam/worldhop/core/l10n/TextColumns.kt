package com.uaybalam.worldhop.core.l10n

/**
 * How wide text sits on a line (D59): a wide character (Han, kana, Hangul, full-width forms and CJK punctuation) takes
 * two columns, any other code point one, so "Tokyo Tower" and "东京塔" are 11 and 6. The bundled content's length
 * limits count columns, so a Chinese line keeps about the room an English one has.
 */
object TextColumns {
    fun of(text: String): Int {
        var columns = 0
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            columns += if (isWide(cp)) WIDE else NARROW
            i += Character.charCount(cp)
        }
        return columns
    }

    /** [text] cut to at most [max] columns, never inside a code point. */
    fun cut(text: String, max: Int): String {
        var columns = 0
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val width = if (isWide(cp)) WIDE else NARROW
            if (columns + width > max) return text.substring(0, i)
            columns += width
            i += Character.charCount(cp)
        }
        return text
    }

    /** Whether [text] has a Han character: Chinese, whatever else it holds. */
    fun hasHan(text: String): Boolean = text.codePoints().anyMatch(::isHan)

    fun isHan(codePoint: Int): Boolean = Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.HAN

    /** East Asian Wide and Fullwidth, in the blocks World Hop's text can hold. */
    fun isWide(cp: Int): Boolean =
        cp in 0x1100..0x115F ||
            cp in 0x2E80..0x303E ||
            cp in 0x3041..0x33FF ||
            cp in 0x3400..0x4DBF ||
            cp in 0x4E00..0x9FFF ||
            cp in 0xA000..0xA4CF ||
            cp in 0xAC00..0xD7A3 ||
            cp in 0xF900..0xFAFF ||
            cp in 0xFE30..0xFE4F ||
            cp in 0xFF00..0xFF60 ||
            cp in 0xFFE0..0xFFE6 ||
            cp in 0x20000..0x2FFFD ||
            cp in 0x30000..0x3FFFD

    private const val WIDE = 2
    private const val NARROW = 1
}
