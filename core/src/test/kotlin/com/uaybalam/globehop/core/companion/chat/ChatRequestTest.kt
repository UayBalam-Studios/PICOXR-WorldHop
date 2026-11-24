package com.uaybalam.globehop.core.companion.chat

import java.time.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatRequestTest {
    private val prompt = ChatPrompt("claude-sonnet-5-5", "between_tools", "low", 1024, "You are Chupi.", 4)
    private val monday = LocalDate.of(2026, 11, 23)

    private fun body(prompt: ChatPrompt, history: ChatHistory): JsonObject = Json.parseToJsonElement(ChatRequest.body(prompt, history)).jsonObject

    @Test
    fun theRequest() {
        val first = ChatConversation.ask(ChatHistory(), "Somewhere warm in March?", monday, 0)
        val json = body(prompt, first)
        assertEquals("claude-sonnet-5-5", json["model"]!!.jsonPrimitive.content)
        assertEquals(1024, json["max_tokens"]!!.jsonPrimitive.int)
        assertTrue(json["stream"]!!.jsonPrimitive.boolean)
        val system = json["system"]!!.jsonArray.single().jsonObject
        assertEquals("text", system["type"]!!.jsonPrimitive.content)
        assertEquals("You are Chupi.", system["text"]!!.jsonPrimitive.content)
        assertEquals("ephemeral", system["cache_control"]!!.jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("between_tools", json["thinking"]!!.jsonObject["type"]!!.jsonPrimitive.content)
        assertEquals("low", json["output_config"]!!.jsonObject["effort"]!!.jsonPrimitive.content)
        // No tools, structured output, fallbacks or sampling parameters.
        for (absent in listOf("tools", "tool_choice", "fallbacks", "temperature", "top_p", "top_k")) assertFalse(absent, absent in json)
        assertFalse("format" in json["output_config"]!!.jsonObject)
        val messages = json["messages"]!!.jsonArray.map { it.jsonObject }
        assertEquals(listOf("user", "system"), messages.map { it["role"]!!.jsonPrimitive.content })
        assertEquals("Somewhere warm in March?", messages[0]["content"]!!.jsonPrimitive.content)
        assertEquals("Today is Monday, November 23, 2026.", messages[1]["content"]!!.jsonPrimitive.content)
    }

    @Test
    fun laterRequestsAppendTheConversation() {
        val first = ChatConversation.answered(ChatConversation.ask(ChatHistory(), "Hi!", monday, 0), "Hi! Where do you fly from?", 1)
        val second = ChatConversation.ask(first, "From Tijuana.", monday, 2)
        val roles = body(prompt, second)["messages"]!!.jsonArray.map { it.jsonObject["role"]!!.jsonPrimitive.content }
        assertEquals(listOf("user", "system", "assistant", "user"), roles)
        // The system prompt's bytes don't change from one request to the next, so the cache holds.
        assertEquals(body(prompt, first)["system"], body(prompt, second)["system"])
    }
}
