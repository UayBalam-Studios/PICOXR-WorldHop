package com.uaybalam.globehop.data.companion

import com.uaybalam.globehop.core.companion.chat.ChatHistory
import com.uaybalam.globehop.core.companion.quota.GateError
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage

/** One of Chupi's answers (C4): the reply's text and what it cost, or why there's none. */
sealed interface ChatAnswer {
    data class Ok(
        val text: String,
        val model: String,
        val promptVersion: Int?,
        val inputTokens: Int? = null,
        val outputTokens: Int? = null,
        val cacheReadTokens: Int? = null,
    ) : ChatAnswer

    /**
     * No answer. [reachedClaude] when Claude took the request anyway (an HTTP 200 stream, or text before the failure), so
     * the question stays counted (D54); otherwise it's given back.
     */
    data class Failed(val failure: PlanFailure, val stage: PlanStage, val detail: String?, val reachedClaude: Boolean = false) : ChatAnswer

    /**
     * World Hop's gate didn't take the question (D54): used up, paused, not open, or no ID for this headset. Nothing
     * was spent or counted; the box shows why once the count is checked again.
     */
    data class Refused(val error: GateError) : ChatAnswer
}

/** Where Chupi's answers come from: World Hop's gate (D54; Claude directly in C4), or a debug build's fake. */
interface ChatSource {
    /** `network` or `fake`, for `dump_state`. */
    val name: String

    /**
     * Answers [history], which ends with your question (and the date when it's due). [onText] gets the reply so far
     * each time it grows, from any thread.
     */
    suspend fun answer(history: ChatHistory, onText: (String) -> Unit): ChatAnswer
}
