package com.uaybalam.worldhop.platform

import android.app.LocaleManager
import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.core.l10n.UiLanguage
import java.time.ZoneId
import java.util.Locale

/**
 * The app's language and the region it formats for (D59), kept apart:
 * - [ui] is the language of the resources Android chose (`ui_language`, "en" by default and "zh-Hans" in
 *   values-b+zh+Hans), from Settings → Language or the headset's languages;
 * - [region] is the headset's: its first system locale's country, else its time zone's. Currencies, Google's `gl`, the
 *   km or mi default and the globe's first focus follow it, so 简体中文 on a US headset keeps dollars and miles.
 *
 * Read once per process: a change of either restarts World Hop (AppRestart).
 */
data class AppLocale(val ui: UiLanguage, val region: String?) {
    /** Dates and numbers are written for the UI's language in the headset's region: "zh-Hans-US", "en-JP". */
    val locale: Locale = Locale.Builder().setLanguageTag(ui.tag).apply { region?.let(::setRegion) }.build()

    /** [locale] as a BCP 47 tag, for Plan my trip's prompt. */
    val tag: String get() = locale.toLanguageTag()

    companion object {
        val DEFAULT = AppLocale(UiLanguage.EN, null)

        fun read(context: Context): AppLocale {
            val ui = UiLanguage.of(context.getString(R.string.ui_language)) ?: UiLanguage.EN
            return AppLocale(ui, systemRegion(context) ?: zoneRegion(ZoneId.systemDefault().id))
        }

        /** The country of the headset's first language ("US" for en-US), whatever language the app shows. */
        fun systemRegion(context: Context): String? =
            runCatching { context.getSystemService(LocaleManager::class.java)?.systemLocales?.get(0)?.country }
                .getOrNull()
                ?.takeIf(::isRegion)

        /** A time zone's country (android.icu): "MX" for America/Tijuana; null for "001" (the world) or none. */
        fun zoneRegion(zone: String): String? = runCatching { android.icu.util.TimeZone.getRegion(zone) }.getOrNull()?.takeIf(::isRegion)

        private fun isRegion(code: String?): Boolean = code != null && code.length == REGION_LENGTH && code.all { it in 'A'..'Z' }

        private const val REGION_LENGTH = 2
    }
}

/** The process's [AppLocale] for composables; AppRoot provides the container's. */
val LocalAppLocale = staticCompositionLocalOf { AppLocale.DEFAULT }
