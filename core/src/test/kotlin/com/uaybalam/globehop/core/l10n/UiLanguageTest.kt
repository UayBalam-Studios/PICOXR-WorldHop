package com.uaybalam.globehop.core.l10n

import com.uaybalam.globehop.core.config.L10nConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UiLanguageTest {
    @Test
    fun oneLocale() {
        assertEquals(UiLanguage.EN, UiLanguage.of("en-US"))
        assertEquals(UiLanguage.EN, UiLanguage.of("en"))
        for (tag in listOf("zh", "zh-CN", "zh-SG", "zh-MY", "zh-Hans", "zh-Hans-US", "zh-Hans-TW", "zh-Hans-CN")) {
            assertEquals(tag, UiLanguage.ZH_HANS, UiLanguage.of(tag))
        }
        for (tag in listOf("zh-TW", "zh-HK", "zh-MO", "zh-Hant", "zh-Hant-CN", "ja-JP", "fr", "")) {
            assertNull(tag, UiLanguage.of(tag))
        }
    }

    @Test
    fun aListPicksAsAndroidsResourcesDo() {
        // The first locale World Hop has a language for; English when there's none.
        assertEquals(UiLanguage.ZH_HANS, UiLanguage.resolve(listOf("ja-JP", "zh-CN", "en-US")))
        assertEquals(UiLanguage.EN, UiLanguage.resolve(listOf("en-US", "zh-CN")))
        assertEquals(UiLanguage.EN, UiLanguage.resolve(listOf("zh-TW", "en-US", "zh-CN")))
        assertEquals(UiLanguage.ZH_HANS, UiLanguage.resolve(listOf("zh-TW", "zh-CN")))
        assertEquals(UiLanguage.EN, UiLanguage.resolve(listOf("ja-JP")))
        assertEquals(UiLanguage.EN, UiLanguage.resolve(emptyList()))
    }

    @Test
    fun choicesBecomeTheAppsLocaleListAndBack() {
        assertEquals(emptyList<String>(), LanguageChoice.SYSTEM.tags("US"))
        assertEquals(listOf("zh-Hans-US"), LanguageChoice.ZH_HANS.tags("us"))
        assertEquals(listOf("en-GB"), LanguageChoice.EN.tags("GB"))
        // No region, or one that isn't two letters, leaves it out.
        assertEquals(listOf("zh-Hans"), LanguageChoice.ZH_HANS.tags(null))
        assertEquals(listOf("en"), LanguageChoice.EN.tags("419"))
        for (choice in LanguageChoice.entries) {
            assertEquals(choice, LanguageChoice.of(choice.tags("MX")))
            assertEquals(choice, LanguageChoice.fromCode(choice.code))
        }
        assertEquals(LanguageChoice.SYSTEM, LanguageChoice.of(listOf("fr-FR")))
        assertEquals(LanguageChoice.SYSTEM, LanguageChoice.of(listOf("zh-TW")))
        assertNull(LanguageChoice.fromCode("fr"))
    }

    @Test
    fun googleGetsZhCnForSimplifiedChinese() {
        assertEquals("zh-CN", L10nConfig.googleHl("zh"))
        assertEquals("en", L10nConfig.googleHl("en"))
        assertEquals("es", L10nConfig.googleHl("es"))
    }
}
