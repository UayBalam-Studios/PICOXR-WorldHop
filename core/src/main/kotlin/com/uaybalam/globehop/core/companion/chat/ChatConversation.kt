package com.uaybalam.globehop.core.companion.chat

import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.itinerary.PlanFailure
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** A message's role on the wire: a mid-conversation `system` message carries the date (C4). */
enum class ChatRole(val wire: String) {
    USER("user"),
    SYSTEM("system"),
    ASSISTANT("assistant"),
}

data class ChatTurn(val role: ChatRole, val text: String)

/**
 * One conversation with Chupi as Claude sees it (C4): its [turns], only ever appended to, the answered [questions],
 * the date it was last told ([toldDate]) and when you last asked or it last answered ([lastActivityMs]).
 */
data class ChatHistory(
    val turns: List<ChatTurn> = emptyList(),
    val questions: Int = 0,
    val toldDate: LocalDate? = null,
    val lastActivityMs: Long? = null,
)

/** Why a conversation started fresh (`chupi_conversation reason`). */
enum class FreshReason(val code: String) {
    FIRST("first"),
    TURNS("turns"),
    IDLE("idle"),
}

/**
 * The conversation's rules (C4). It's append-only, as the API's history check asks: a question goes in, then the date
 * as a `system` message on the conversation's first question and whenever the local date has changed (system messages
 * must follow a user message), then the answer. A question that failed is dropped with its date message: the caller
 * keeps the history from before [ask], so the next request stays valid. It starts fresh after MAX_TURNS answered
 * questions or IDLE_RESET_MS without one.
 */
object ChatConversation {
    /** Why [history] should start fresh before a question at [nowMs], or null to go on. */
    fun freshReason(history: ChatHistory, nowMs: Long): FreshReason? =
        when {
            history.turns.isEmpty() -> FreshReason.FIRST
            history.questions >= ChupiChatConfig.MAX_TURNS -> FreshReason.TURNS
            idle(history, nowMs) -> FreshReason.IDLE
            else -> null
        }

    /** True when [history] has gone quiet long enough to start fresh (checked when the chat opens, too). */
    fun idle(history: ChatHistory, nowMs: Long): Boolean {
        val last = history.lastActivityMs ?: return false
        return nowMs - last >= ChupiChatConfig.IDLE_RESET_MS
    }

    /** [history] with [question] and, when due, [today]'s date message: what the next request sends. */
    fun ask(history: ChatHistory, question: String, today: LocalDate, nowMs: Long): ChatHistory {
        val turns = history.turns.toMutableList()
        turns += ChatTurn(ChatRole.USER, question)
        if (history.toldDate != today) turns += ChatTurn(ChatRole.SYSTEM, dateLine(today))
        return history.copy(turns = turns, toldDate = today, lastActivityMs = nowMs)
    }

    /** [pending] (from [ask]) with Claude's [reply]: the question counts as answered. */
    fun answered(pending: ChatHistory, reply: String, nowMs: Long): ChatHistory =
        pending.copy(turns = pending.turns + ChatTurn(ChatRole.ASSISTANT, reply), questions = pending.questions + 1, lastActivityMs = nowMs)

    /** "Today is Monday, November 23, 2026." In English whatever the device's language: it's for Claude. */
    fun dateLine(date: LocalDate): String = DATE_PREFIX + date.format(DATE_FORMAT) + "."

    private const val DATE_PREFIX = "Today is "
    private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, uuuu", Locale.US)
}

/** Which of C1's lines a failed answer shows (`companion_lines.md`, "When something fails"). */
enum class ChatTrouble(val code: String) {
    OFFLINE("offline"),
    BUSY("busy"),
    TANGLED("tangled"),
    DECLINED("declined"),
    TOO_LONG("too_long"),
    ;

    companion object {
        /** Plan my trip's failure reasons, sorted into Chupi's lines. */
        fun of(failure: PlanFailure): ChatTrouble =
            when (failure) {
                PlanFailure.OFFLINE -> OFFLINE
                PlanFailure.HTTP_429, PlanFailure.OVERLOADED -> BUSY
                PlanFailure.DECLINED -> DECLINED
                PlanFailure.TOO_LONG -> TOO_LONG
                PlanFailure.HTTP_401, PlanFailure.HTTP, PlanFailure.TIMEOUT, PlanFailure.PROMPT, PlanFailure.PARSE, PlanFailure.NO_GUIDE -> TANGLED
            }
    }
}
