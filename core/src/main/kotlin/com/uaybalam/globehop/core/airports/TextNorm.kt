package com.uaybalam.globehop.core.airports

import java.text.Normalizer
import java.util.Locale

/**
 * Search normalization (FR-02): Unicode NFD, combining marks dropped, lowercase in [Locale.ROOT], every run of
 * characters outside `[a-z0-9]` replaced by one space, trimmed. "São Paulo" → "sao paulo".
 */
object TextNorm {
    private val MARKS = Regex("\\p{M}+")
    private val NON_ALNUM = Regex("[^a-z0-9]+")

    fun normalize(raw: String): String {
        val bare = MARKS.replace(Normalizer.normalize(raw, Normalizer.Form.NFD), "").lowercase(Locale.ROOT)
        return NON_ALNUM.replace(bare, " ").trim()
    }
}
