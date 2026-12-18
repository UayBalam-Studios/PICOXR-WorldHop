package com.uaybalam.worldhop.core.companion.chat

import com.uaybalam.worldhop.core.config.ChupiChatConfig
import com.uaybalam.worldhop.core.itinerary.PlanFailure
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChatConversationTest {
    private val monday = LocalDate.of(2026, 11, 23)
    private val tuesday = monday.plusDays(1)

    @Test
    fun theDateLine() {
        assertEquals("Today is Monday, November 23, 2026.", ChatConversation.dateLine(monday))
    }

    @Test
    fun theDateComesAfterTheFirstQuestionOnly() {
        val first = ChatConversation.ask(ChatHistory(), "Somewhere warm?", monday, 1_000)
        assertEquals(
            listOf(ChatTurn(ChatRole.USER, "Somewhere warm?"), ChatTurn(ChatRole.SYSTEM, "Today is Monday, November 23, 2026.")),
            first.turns,
        )
        val answered = ChatConversation.answered(first, "Where do you fly from?", 2_000)
        assertEquals(1, answered.questions)
        val second = ChatConversation.ask(answered, "Tijuana", monday, 3_000)
        // Append-only: the earlier turns are untouched, and no second date message.
        assertEquals(answered.turns, second.turns.take(3))
        assertEquals(listOf(ChatTurn(ChatRole.USER, "Tijuana")), second.turns.drop(3))
    }

    @Test
    fun aNewDayIsToldAgain() {
        val day1 = ChatConversation.answered(ChatConversation.ask(ChatHistory(), "Hi", monday, 0), "Hello!", 1)
        val day2 = ChatConversation.ask(day1, "Still there?", tuesday, 2)
        assertEquals(ChatTurn(ChatRole.SYSTEM, "Today is Tuesday, November 24, 2026."), day2.turns.last())
        assertEquals(tuesday, day2.toldDate)
    }

    @Test
    fun aFailedQuestionIsDroppedWithItsDate() {
        // The caller keeps the history from before ask(): the next ask tells the date again.
        val before = ChatHistory()
        ChatConversation.ask(before, "Somewhere warm?", monday, 0)
        val retry = ChatConversation.ask(before, "Somewhere warm?", monday, 5)
        assertEquals(ChatRole.SYSTEM, retry.turns.last().role)
        assertEquals(2, retry.turns.size)
    }

    @Test
    fun whenItStartsFresh() {
        assertEquals(FreshReason.FIRST, ChatConversation.freshReason(ChatHistory(), 0))
        var history = ChatHistory()
        repeat(ChupiChatConfig.MAX_TURNS) { history = ChatConversation.answered(ChatConversation.ask(history, "Q$it", monday, 0), "A$it", 0) }
        assertEquals(FreshReason.TURNS, ChatConversation.freshReason(history, 0))
        val short = ChatConversation.answered(ChatConversation.ask(ChatHistory(), "Hi", monday, 0), "Hello!", 1_000)
        assertNull(ChatConversation.freshReason(short, 1_000 + ChupiChatConfig.IDLE_RESET_MS - 1))
        assertEquals(FreshReason.IDLE, ChatConversation.freshReason(short, 1_000 + ChupiChatConfig.IDLE_RESET_MS))
    }

    @Test
    fun failuresMapToChupisLines() {
        assertEquals(ChatTrouble.OFFLINE, ChatTrouble.of(PlanFailure.OFFLINE))
        assertEquals(ChatTrouble.BUSY, ChatTrouble.of(PlanFailure.HTTP_429))
        assertEquals(ChatTrouble.BUSY, ChatTrouble.of(PlanFailure.OVERLOADED))
        assertEquals(ChatTrouble.DECLINED, ChatTrouble.of(PlanFailure.DECLINED))
        assertEquals(ChatTrouble.TOO_LONG, ChatTrouble.of(PlanFailure.TOO_LONG))
        for (failure in listOf(PlanFailure.HTTP_401, PlanFailure.HTTP, PlanFailure.TIMEOUT, PlanFailure.PROMPT, PlanFailure.PARSE)) {
            assertEquals(ChatTrouble.TANGLED, ChatTrouble.of(failure))
        }
    }
}
