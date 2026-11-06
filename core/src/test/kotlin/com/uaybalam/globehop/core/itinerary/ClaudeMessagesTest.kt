package com.uaybalam.globehop.core.itinerary

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class ClaudeMessagesTest {
    private val prompt =
        PlanPrompt(
            model = "claude-opus-5-5",
            maxTokens = 32_000,
            effort = "medium",
            system = "Plan the trip.",
            messages = listOf(PromptMessage("user", "Facts")),
            promptVersion = 3,
        )

    @Test
    fun theBody() {
        val body = Json.parseToJsonElement(ClaudeMessages.body(prompt)).jsonObject
        // Nothing else: no temperature, top_p, top_k or thinking.
        assertEquals(setOf("model", "max_tokens", "stream", "system", "messages", "output_config", "fallbacks"), body.keys)
        assertEquals("claude-opus-5-5", body["model"]!!.jsonPrimitive.content)
        assertEquals(32_000, body["max_tokens"]!!.jsonPrimitive.int)
        assertEquals(true, body["stream"]!!.jsonPrimitive.boolean)
        assertEquals("Plan the trip.", body["system"]!!.jsonPrimitive.content)
        val message = body["messages"]!!.jsonArray.single().jsonObject
        assertEquals("user", message["role"]!!.jsonPrimitive.content)
        assertEquals("Facts", message["content"]!!.jsonPrimitive.content)
        val output = body["output_config"]!!.jsonObject
        assertEquals(setOf("effort", "format"), output.keys)
        assertEquals("medium", output["effort"]!!.jsonPrimitive.content)
        val format = output["format"]!!.jsonObject
        assertEquals("json_schema", format["type"]!!.jsonPrimitive.content)
        assertEquals(ItinerarySchema.schema, format["schema"])
        assertEquals("default", body["fallbacks"]!!.jsonPrimitive.content)
    }

    @Test
    fun anErrorBody() {
        assertEquals("overloaded_error", ClaudeMessages.errorType("""{"type":"error","error":{"type":"overloaded_error","message":"Overloaded"}}"""))
        assertEquals(null, ClaudeMessages.errorType("<html>Bad gateway</html>"))
        assertEquals(null, ClaudeMessages.errorType("""{"type":"error"}"""))
    }

    @Test
    fun theHeaders() {
        assertEquals(
            mapOf(
                "x-api-key" to "KEY",
                "anthropic-version" to "2026-10-21",
                "anthropic-beta" to "server-side-fallback-2026-07-01",
                "content-type" to "application/json",
                "accept" to "text/event-stream",
                "accept-encoding" to "identity",
            ),
            ClaudeMessages.headers("KEY"),
        )
    }
}
