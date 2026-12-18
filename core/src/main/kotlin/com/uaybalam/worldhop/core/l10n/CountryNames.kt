package com.uaybalam.worldhop.core.l10n

import com.uaybalam.worldhop.core.config.L10nConfig
import java.util.Locale

/**
 * Country names in Simplified Chinese (D59): the platform's (CLDR's, through java.util.Locale) but where the human
 * chose otherwise (中国台湾, 中国香港, 中国澳门). Null for a code the platform doesn't name.
 */
object CountryNames {
    private val ZH = Locale.forLanguageTag("zh-Hans")

    fun zh(code: String): String? {
        val upper = code.uppercase(Locale.ROOT)
        L10nConfig.COUNTRY_NAMES_ZH[upper]?.let { return it }
        if (upper.length != 2) return null
        return Locale.Builder().setRegion(upper).build().getDisplayCountry(ZH).takeIf { it.isNotBlank() && it != upper }
    }
}
