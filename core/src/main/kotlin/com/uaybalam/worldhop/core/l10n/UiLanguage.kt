package com.uaybalam.worldhop.core.l10n

import com.uaybalam.worldhop.core.config.L10nConfig
import java.util.Locale

/**
 * The languages World Hop's screens come in (D59): English, its default resources, and Simplified Chinese
 * (`values-b+zh+Hans`). Traditional Chinese isn't one, so zh-TW and zh-HK read English.
 */
enum class UiLanguage(val tag: String, val code: String) {
    EN("en", "en"),
    ZH_HANS("zh-Hans", "zh"),
    ;

    /** Han text: no spaces between words, characters two columns wide, its own type rules (D59). */
    val cjk: Boolean get() = this == ZH_HANS

    companion object {
        /**
         * The language one locale reads in, or null when World Hop has none for it: English for any English locale;
         * Simplified Chinese for Chinese in Han's simplified script (zh, zh-CN, zh-SG, zh-Hans-US…), the script coming
         * from the region when the tag names none, as CLDR's likely subtags do (TW, HK and MO write Hant).
         */
        fun of(tag: String): UiLanguage? {
            val locale = Locale.forLanguageTag(tag)
            return when (locale.language) {
                EN.code -> EN
                ZH_HANS.code -> ZH_HANS.takeIf { script(locale) == L10nConfig.HANS_SCRIPT }
                else -> null
            }
        }

        /**
         * What Android's resources pick from a locale list ([tags], in order): the first locale World Hop has a language
         * for, else English (LocaleList's first match, with English always supported).
         */
        fun resolve(tags: List<String>): UiLanguage = tags.firstNotNullOfOrNull(::of) ?: EN

        private fun script(locale: Locale): String =
            locale.script.ifEmpty {
                if (locale.country in L10nConfig.HANT_REGIONS) L10nConfig.HANT_SCRIPT else L10nConfig.HANS_SCRIPT
            }
    }
}

/**
 * Settings → Language (D59): the headset's languages, or one of World Hop's. A choice is kept by Android as the app's
 * own locale list (LocaleManager.applicationLocales), so nothing of it is in the app's files.
 */
enum class LanguageChoice(val code: String, val language: UiLanguage?) {
    SYSTEM("system", null),
    EN("en", UiLanguage.EN),
    ZH_HANS("zh", UiLanguage.ZH_HANS),
    ;

    /**
     * The app's locale list for this choice: empty follows the headset; else the language with [region] ("zh-Hans-US"),
     * so code that reads the default locale's country (a currency, the SDK's date picker) still finds the headset's.
     */
    fun tags(region: String?): List<String> {
        val language = language ?: return emptyList()
        val country = region?.uppercase(Locale.ROOT)?.takeIf { it.length == REGION_LENGTH && it.all { c -> c in 'A'..'Z' } }
        return listOf(if (country == null) language.tag else language.tag + "-" + country)
    }

    companion object {
        /** The choice an app locale list stands for: empty follows the headset, as does a language World Hop lacks. */
        fun of(tags: List<String>): LanguageChoice =
            when (tags.firstOrNull()?.let(UiLanguage::of)) {
                UiLanguage.EN -> EN
                UiLanguage.ZH_HANS -> ZH_HANS
                null -> SYSTEM
            }

        fun fromCode(code: String): LanguageChoice? = entries.firstOrNull { it.code == code }

        private const val REGION_LENGTH = 2
    }
}
