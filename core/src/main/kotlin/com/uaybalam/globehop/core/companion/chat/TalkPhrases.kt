package com.uaybalam.globehop.core.companion.chat

import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.l10n.TextColumns

enum class PhraseLength(val code: String) {
    SHORT("short"),
    MEDIUM("medium"),
    LONG("long"),
}

enum class PhraseKind(val code: String) {
    STATEMENT("statement"),
    QUESTION("question"),
    EXCLAIM("exclaim"),
}

/** One sentence's chirp phrase (C4): C2's `talk_<length>_<kind>` sound. */
data class TalkPhrase(val length: PhraseLength, val kind: PhraseKind, val words: Int) {
    val soundId: String get() = "talk_${length.code}_${kind.code}"
}

/**
 * Chupi's talking chirps (C4): one phrase per sentence of a reply, found as the text streams in.
 * - **A sentence ends** at ".", "!", "?" or "…" followed by a space or a line break, with closing quotes and brackets
 *   allowed in between, or at a line break. "。", "！" and "？" end one at once.
 * - **Not an end:** a "." inside a word ("3.5", "U.S.A") doesn't count.
 * - **Kind:** a "?" makes a question and a "!" an exclamation. Spanish "¿…?" and "¡…!" read the same.
 * - **Length:** SHORT_WORDS and MEDIUM_WORDS words decide it. Chinese has no spaces, so its Han characters count
 *   a word every CJK_CHARS_PER_WORD (D59).
 *
 * [take] is given the whole reply so far each time; with `final`, what's left counts as a sentence. Not thread-safe:
 * one reply per instance.
 */
class TalkPhrases {
    private var consumed = 0

    /** The sentences [text] finished since the last call, as phrases. */
    fun take(text: String, final: Boolean): List<TalkPhrase> {
        val out = mutableListOf<TalkPhrase>()
        var start = consumed
        var i = consumed
        scan@ while (i < text.length) {
            val c = text[i]
            when {
                c == '\n' -> {
                    emit(text, start, i, out)
                    start = i + 1
                }
                c in AT_ONCE -> {
                    val end = runEnd(text, i)
                    emit(text, start, end, out)
                    start = end
                    i = end
                    continue@scan
                }
                c in TERMINATORS -> {
                    val end = runEnd(text, i)
                    // The run reaches what's arrived so far: whether a space follows isn't known yet.
                    if (end >= text.length) break@scan
                    if (text[end].isWhitespace()) {
                        emit(text, start, end, out)
                        start = end
                    }
                    i = end
                    continue@scan
                }
            }
            i++
        }
        if (final) {
            emit(text, start, text.length, out)
            start = text.length
        }
        consumed = start
        return out
    }

    /** Past a run of terminators and closing marks starting at [from]. */
    private fun runEnd(text: String, from: Int): Int {
        var j = from + 1
        while (j < text.length && (text[j] in TERMINATORS || text[j] in AT_ONCE || text[j] in CLOSERS)) j++
        return j
    }

    private fun emit(text: String, from: Int, to: Int, out: MutableList<TalkPhrase>) {
        if (to <= from) return
        val sentence = text.substring(from, to).trim()
        val words = words(sentence)
        if (words == 0) return
        val ending = sentence.takeLastWhile { it in TERMINATORS || it in AT_ONCE || it in CLOSERS }
        val kind =
            when {
                ending.any { it == '?' || it == '？' } -> PhraseKind.QUESTION
                ending.any { it == '!' || it == '！' } -> PhraseKind.EXCLAIM
                else -> PhraseKind.STATEMENT
            }
        val length =
            when {
                words <= ChupiChatConfig.SHORT_WORDS -> PhraseLength.SHORT
                words <= ChupiChatConfig.MEDIUM_WORDS -> PhraseLength.MEDIUM
                else -> PhraseLength.LONG
            }
        out += TalkPhrase(length, kind, words)
    }

    /** The words in [sentence]: its spaced words without Han, and a word for every CJK_CHARS_PER_WORD Han characters. */
    private fun words(sentence: String): Int {
        val han = sentence.codePoints().filter(TextColumns::isHan).count().toInt()
        val spaced = sentence.split(WHITESPACE).count { word -> word.any { it.isLetterOrDigit() && !TextColumns.isHan(it.code) } }
        return spaced + (han + ChupiChatConfig.CJK_CHARS_PER_WORD - 1) / ChupiChatConfig.CJK_CHARS_PER_WORD
    }

    private companion object {
        const val TERMINATORS = ".!?…"
        const val AT_ONCE = "。！？"
        const val CLOSERS = "\"')]»”’」』）】》"
        val WHITESPACE = Regex("\\s+")
    }
}
