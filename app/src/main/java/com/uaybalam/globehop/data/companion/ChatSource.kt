package com.uaybalam.globehop.data.companion

import com.uaybalam.globehop.core.companion.chat.ChatHistory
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

    data class Failed(val failure: PlanFailure, val stage: PlanStage, val detail: String?) : ChatAnswer
}

/** Where Chupi's answers come from (C4): Claude over the network, or a debug build's fake. */
interface ChatSource {
    /** `network` or `fake`, for `dump_state`. */
    val name: String

    /**
     * Answers [history], which ends with your question (and the date when it's due). [onText] gets the reply so far
     * each time it grows, from any thread.
     */
    suspend fun answer(history: ChatHistory, onText: (String) -> Unit): ChatAnswer
}
