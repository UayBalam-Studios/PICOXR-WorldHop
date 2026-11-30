package com.uaybalam.globehop.core.airports

import java.text.Normalizer
import java.util.Locale

/**
 * Search normalization (FR-02, D59): Unicode NFKD, so full-width ＳＥＡ reads "sea"; combining marks and spacing
 * modifier letters (the ʻokina in Lānaʻi) dropped; lowercase in [Locale.ROOT]; the Latin letters NFKD keeps whole
 * folded to ASCII (ø, ł, ı, æ, œ, đ, ð, þ, ß, ħ); every run of characters that aren't letters or digits replaced by
 * one space, trimmed. "São Paulo" → "sao paulo", "Tromsø" → "tromso", "东京 羽田" stays. Until D59 anything outside
 * `[a-z0-9]` became a space, so Han text vanished.
 */
object TextNorm {
    private val DROPPED = Regex("[\\p{M}\\u02B0-\\u02FF]+")
    private val NON_WORD = Regex("[^\\p{L}\\p{N}]+")

    private val FOLDS =
        mapOf(
            'ø' to "o",
            'ł' to "l",
            'ı' to "i",
            'æ' to "ae",
            'œ' to "oe",
            'đ' to "d",
            'ð' to "d",
            'þ' to "th",
            'ß' to "ss",
            'ħ' to "h",
        )

    fun normalize(raw: String): String {
        val bare = DROPPED.replace(Normalizer.normalize(raw, Normalizer.Form.NFKD), "").lowercase(Locale.ROOT)
        val folded = if (bare.any { it in FOLDS }) buildString { bare.forEach { c -> append(FOLDS[c] ?: c) } } else bare
        return NON_WORD.replace(folded, " ").trim()
    }

    /** [normalize] without its spaces: Chinese has none between words, so "约翰·肯尼迪" and "约翰肯尼迪" read alike. */
    fun compact(raw: String): String = normalize(raw).replace(" ", "")
}
