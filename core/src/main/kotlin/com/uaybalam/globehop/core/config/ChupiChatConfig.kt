package com.uaybalam.globehop.core.config

/**
 * Chupi's chat (D50, C4, 2026-11-23): its PromptLayer template, the Claude request's limits and the conversation's.
 * The human's choices: a simple trip-planning chat, the system prompt in PromptLayer, answers from the Claude API,
 * Sonnet 5.5 by default, and only today's date sent with the questions.
 */
object ChupiChatConfig {
    /**
     * Chupi's AI chat is switched off (D56, the human's choice 2026-11-28): Chupi works offline with its trip finder, and
     * the box shows the finder in place of the chat. Nothing of the chat shows or runs: no gate, count or Claude call.
     * Its code stays for the signed-in chat a later step brings back (a Convex gate).
     */
    const val CHAT_ON = false

    /**
     * Chupi's PromptLayer template and label. Since D53 the app never fetches it: the gate (server/chupi-gate) will, with
     * its own key, when questions open; these and the rules below are the contract it follows.
     */
    const val DEFAULT_PROMPT_NAME = "globehop-companion"
    const val DEFAULT_PROMPT_LABEL = "prod"

    /**
     * The models a chat may use. Each can turn its thinking off, so a reply is plain text and replays as it came: a
     * thinking block would have to be replayed exactly. Opus 5.5 can't turn thinking off, so it's left out.
     */
    const val SONNET = "claude-sonnet-5-5"
    const val HAIKU = "claude-haiku-5-5"
    val ALLOWED_MODELS = setOf(SONNET, HAIKU)

    /** A template naming another model gets this one (the human's choice, 2026-11-23). */
    const val DEFAULT_MODEL = SONNET

    /** How each model turns thinking off (claude-api guidance): Sonnet 5.5 refuses `disabled`. */
    val THINKING_OFF = mapOf(SONNET to "between_tools", HAIKU to "disabled")

    /** Thinking can be off only at effort high or below; a template's other effort becomes DEFAULT_EFFORT. */
    val EFFORTS = setOf("low", "medium", "high")
    const val DEFAULT_EFFORT = "low"

    /** A reply is a bubble long, and thinking is off, so every token is answer. */
    const val DEFAULT_MAX_TOKENS = 1_024
    const val MIN_MAX_TOKENS = 256
    const val MAX_MAX_TOKENS = 2_048

    /** A conversation starts fresh after this many answered questions, or this long without one. */
    const val MAX_TURNS = 30
    const val IDLE_RESET_MS = 30 * 60_000L

    /** What the field takes, and what the bubble shows of a reply, at most (characters). */
    const val MAX_QUESTION_CHARS = 400
    const val MAX_REPLY_CHARS = 1_000

    /** A sentence of at most SHORT_WORDS words chirps a short phrase, at most MEDIUM_WORDS a medium one, else a long one. */
    const val SHORT_WORDS = 6
    const val MEDIUM_WORDS = 14

    /** Chinese has no spaces between words: every this many Han characters count a word (D59). */
    const val CJK_CHARS_PER_WORD = 2

    /** The pause between two chirp phrases. */
    const val PHRASE_GAP_MS = 120L

    /** Debug builds' fake answers: the wait before the first word (FAKE_SLOW_FIRST_MS for `fake slow`), then each word. */
    const val FAKE_FIRST_MS = 600L
    const val FAKE_SLOW_FIRST_MS = 20_000L
    const val FAKE_WORD_MS = 45L
}
