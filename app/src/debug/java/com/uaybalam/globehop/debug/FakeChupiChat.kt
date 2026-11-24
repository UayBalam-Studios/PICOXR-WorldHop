package com.uaybalam.globehop.debug

import com.uaybalam.globehop.core.companion.chat.ChatHistory
import com.uaybalam.globehop.core.companion.chat.ChatRole
import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.data.companion.ChatAnswer
import com.uaybalam.globehop.data.companion.ChatSource
import kotlinx.coroutines.delay

/**
 * Debug builds (D50 C4, DBG `chupi_chat_source fake`): trip-planning replies with no request, streamed a word at a
 * time like Claude's, so the emulator spends nothing. The reply follows the conversation's step: where you fly from,
 * what you love, when you can go, then three picks and follow-ups. [slow] waits FAKE_SLOW_FIRST_MS before the first
 * word (DBG `chupi_chat_source fake slow`), to see the thinking state. [failNext] fails the next answer with that
 * reason (DBG `chupi_chat_fail`).
 */
class FakeChupiChat : ChatSource {
    override val name = "fake"

    @Volatile var slow = false

    @Volatile var failNext: PlanFailure? = null

    override suspend fun answer(history: ChatHistory, onText: (String) -> Unit): ChatAnswer {
        delay(if (slow) ChupiChatConfig.FAKE_SLOW_FIRST_MS else ChupiChatConfig.FAKE_FIRST_MS)
        val failure = failNext
        failNext = null
        if (failure != null) {
            val stage = if (failure == PlanFailure.PROMPT) PlanStage.PROMPT else PlanStage.CLAUDE
            return ChatAnswer.Failed(failure, stage, DETAIL)
        }
        val asked = history.turns.count { it.role == ChatRole.USER }
        val reply = REPLIES[(asked - 1).coerceIn(0, REPLIES.lastIndex)]
        val words = reply.split(' ')
        val text = StringBuilder()
        for ((i, word) in words.withIndex()) {
            if (i > 0) text.append(' ')
            text.append(word)
            onText(text.toString())
            delay(ChupiChatConfig.FAKE_WORD_MS)
        }
        return ChatAnswer.Ok(text.toString(), MODEL, PROMPT_VERSION)
    }

    private companion object {
        const val MODEL = "fake"
        const val PROMPT_VERSION = 0
        const val DETAIL = "debug"

        /** One reply per question, the last repeating: the canvas's conversation, as plain chat. */
        val REPLIES =
            listOf(
                "I'd love to help! Where will you be flying from?",
                "Got it! What do you love on a trip: beaches, big cities, nature, food and markets, or history and culture?",
                "Lovely. When could you go, and for how long? A long weekend, a week, or two?",
                "Here are my picks! Tokyo, where the cherry blossoms peak in late March. Istanbul, with April tulips and the Grand Bazaar. Or Paris, with mild spring days and the Louvre. Tokyo fits your dates best.",
                "Tokyo's blossoms usually peak in the last days of March, though it shifts a little each year. I'd go for a week from about March 27.",
            )
    }
}
