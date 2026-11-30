package com.uaybalam.globehop.core.companion.chat

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TalkPhrasesTest {
    private fun all(text: String): List<String> = TalkPhrases().take(text, final = true).map { it.soundId }

    @Test
    fun oneChirpPhrasePerSentence() {
        assertEquals(
            listOf("talk_short_statement", "talk_medium_exclaim", "talk_short_question"),
            all("Tokyo is lovely. The cherry blossoms peak in the last days of March! Want to go?"),
        )
    }

    @Test
    fun theLengthFollowsTheWords() {
        assertEquals(listOf("talk_short_statement"), all("Six words make a short one."))
        assertEquals(listOf("talk_medium_statement"), all("Seven words or more make a medium phrase."))
        assertEquals(
            listOf("talk_long_question"),
            all("Would you rather walk old temple gardens in the spring or ride the trains out to the snowy mountains instead?"),
        )
    }

    @Test
    fun decimalsAndInWordDotsDontEndASentence() {
        assertEquals(listOf("talk_short_statement"), all("Plan 3.5 days in the U.S.A."))
    }

    @Test
    fun spanishMarksAndClosingQuotes() {
        assertEquals(listOf("talk_short_exclaim", "talk_short_question"), all("¡Hola! ¿A dónde quieres volar?"))
        assertEquals(listOf("talk_short_exclaim", "talk_short_statement"), all("It's \"the city of light!\" Truly."))
    }

    @Test
    fun lineBreaksAndEllipsesEndSentences() {
        assertEquals(listOf("talk_short_statement", "talk_short_statement"), all("Kyoto in November\nThe maples turn red"))
        assertEquals(listOf("talk_short_statement", "talk_short_question"), all("Hmm… Lisbon, maybe?"))
    }

    @Test
    fun asTheReplyStreamsIn() {
        val phrases = TalkPhrases()
        // A terminator at the end of what's arrived waits: "3." could be "3.5".
        assertTrue(phrases.take("Stay 3.", final = false).isEmpty())
        assertTrue(phrases.take("Stay 3.5 nights", final = false).isEmpty())
        assertEquals(listOf("talk_short_statement"), phrases.take("Stay 3.5 nights. Or", final = false).map { it.soundId })
        // Nothing twice; the rest counts at the end.
        assertTrue(phrases.take("Stay 3.5 nights. Or a week", final = false).isEmpty())
        assertEquals(listOf("talk_short_question"), phrases.take("Stay 3.5 nights. Or a week?", final = true).map { it.soundId })
        assertTrue(phrases.take("Stay 3.5 nights. Or a week?", final = true).isEmpty())
    }

    @Test
    fun punctuationAloneIsNoSentence() {
        assertTrue(all("…  !").isEmpty())
        assertTrue(all("").isEmpty())
    }

    @Test
    fun chineseCountsAWordEveryTwoCharacters() {
        // 3 Han characters are 2 words; 15 are 8; 31 are 16 (D59).
        assertEquals(listOf("talk_short_exclaim"), all("你好呀！"))
        assertEquals(listOf("talk_medium_statement"), all("东京的樱花在三月底开得最漂亮了。"))
        assertEquals(listOf("talk_long_question"), all("你想去一个有海滩、有美食、还有很多博物馆可以慢慢逛上一整天的地方吗？"))
        // Latin words in a Chinese sentence count as words; a closing bracket stays with its sentence.
        assertEquals(listOf("talk_short_statement", "talk_short_statement"), all("我是 Chupi。（别担心）"))
    }
}
