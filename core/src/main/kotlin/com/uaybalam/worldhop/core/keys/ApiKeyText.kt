package com.uaybalam.worldhop.core.keys

import com.uaybalam.worldhop.core.config.ApiKeyConfig

/** Why a typed or pasted key can't be used (D60). [code] is logged; the key never is. */
enum class KeyRefusal(val code: String) {
    EMPTY("empty"),
    BAD_CHARS("bad_chars"),
    TOO_SHORT("too_short"),
    TOO_LONG("too_long"),
}

/** Something about a key worth saying, though it's still saved (D60). */
enum class KeyWarning(val code: String) {
    NO_ANTHROPIC_PREFIX("no_anthropic_prefix"),
}

/**
 * A key as the user typed or pasted it (D60): trimmed, and checked before it's stored or sent. Only printable ASCII
 * goes through, because a CR, LF or non-ASCII character in an HTTP header makes HttpURLConnection throw an exception
 * whose message holds the key.
 */
object ApiKeyText {
    sealed interface Normalized {
        /** The key to store and send; it's never logged. */
        data class Ok(val key: String, val warnings: Set<KeyWarning>) : Normalized {
            override fun toString(): String = "Ok(warnings=$warnings)"
        }

        data class Refused(val reason: KeyRefusal) : Normalized
    }

    /**
     * [raw] without the whitespace around it (spaces, tabs, CR, LF, no-break spaces) and one pair of surrounding quotes
     * ("…", '…' or `…`), then refused when empty, when any character left is outside ASCII 0x21–0x7E (a space or line
     * break inside it, an emoji…), or when it's shorter than MIN_LENGTH or longer than MAX_LENGTH.
     */
    fun normalize(kind: ApiKind, raw: String): Normalized {
        var key = raw.trim(::isBlank)
        for ((open, close) in QUOTES) {
            if (key.length >= 2 && key.first() == open && key.last() == close) {
                key = key.substring(1, key.length - 1).trim(::isBlank)
                break
            }
        }
        return when {
            key.isEmpty() -> Normalized.Refused(KeyRefusal.EMPTY)
            key.any { it.code !in PRINTABLE } -> Normalized.Refused(KeyRefusal.BAD_CHARS)
            key.length < ApiKeyConfig.MIN_LENGTH -> Normalized.Refused(KeyRefusal.TOO_SHORT)
            key.length > ApiKeyConfig.MAX_LENGTH -> Normalized.Refused(KeyRefusal.TOO_LONG)
            else -> Normalized.Ok(key, warnings(kind, key))
        }
    }

    /** The key's last SHOWN_CHARS characters, for Settings only: never log them. */
    fun shown(key: String): String = key.takeLast(ApiKeyConfig.SHOWN_CHARS)

    private fun warnings(kind: ApiKind, key: String): Set<KeyWarning> =
        if (kind == ApiKind.ANTHROPIC && !key.startsWith(ApiKeyConfig.ANTHROPIC_PREFIX)) setOf(KeyWarning.NO_ANTHROPIC_PREFIX) else emptySet()

    /** Whitespace and space characters: line breaks, tabs, no-break spaces. */
    private fun isBlank(char: Char): Boolean = char.isWhitespace() || Character.isSpaceChar(char)

    private val QUOTES = listOf('"' to '"', '\'' to '\'', '`' to '`')
    private val PRINTABLE = 0x21..0x7E
}
