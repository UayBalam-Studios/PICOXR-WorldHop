package com.uaybalam.globehop.core.config

/**
 * World Hop in Simplified Chinese (D59, 2026-11-29). The human's choices: Simplified Chinese only, with 你; every
 * screen, Chupi's guide and its ideas, and airport names; the headset's language plus Settings → Language; World Hop
 * and Chupi keep their names; Taiwan, Hong Kong and Macau read 中国台湾, 中国香港 and 中国澳门; Things to do stays
 * English; a changed English line fails the tests until its Chinese is updated.
 */
object L10nConfig {
    /** Simplified Chinese ships: Settings offers 简体中文 and DBG `language zh` works. */
    const val ZH_ENABLED = true

    /** BCP 47 scripts: Simplified and Traditional Han. */
    const val HANS_SCRIPT = "Hans"
    const val HANT_SCRIPT = "Hant"

    /**
     * Regions whose Chinese is Traditional when a tag names no script: CLDR's likely subtags, which Android's resources
     * follow ("zh-TW" is zh-Hant-TW; "zh-CN", "zh-SG" and a bare "zh" are Hans).
     */
    val HANT_REGIONS = setOf("AU", "BN", "GB", "GF", "HK", "ID", "MO", "PA", "PF", "PH", "SR", "TH", "TW", "US", "VN")

    /** Google's `hl` for a UI language code: Simplified Chinese is "zh-CN" to Google Flights and its links. */
    fun googleHl(language: String): String = if (language == ZH_LANGUAGE) ZH_GOOGLE_HL else language

    private const val ZH_LANGUAGE = "zh"
    private const val ZH_GOOGLE_HL = "zh-CN"

    /** Country names in Chinese where ICU's aren't the human's (D59): 台湾, 中国香港特别行政区, 中国澳门特别行政区. */
    val COUNTRY_NAMES_ZH = mapOf("TW" to "中国台湾", "HK" to "中国香港", "MO" to "中国澳门")

    /** A language change restarts World Hop: the stores get this long to write what's pending, then it goes anyway. */
    const val RESTART_FLUSH_TIMEOUT_MS = 3_000L

    /** After its windows are asked to close, the restart waits this long, so the system takes them down first. */
    const val RESTART_CLOSE_WAIT_MS = 600L

    /** The restart's helper waits at most this long for the old process to be gone, checking every RESTART_POLL_MS. */
    const val RESTART_DEATH_WAIT_MS = 3_000L
    const val RESTART_POLL_MS = 50L

    /** The old process ends itself this long after RESTART_DEATH_WAIT_MS if the helper never ran. */
    const val RESTART_HELPER_WAIT_MS = 2_000L
}
