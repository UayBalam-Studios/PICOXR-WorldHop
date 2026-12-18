package com.uaybalam.worldhop.core.itinerary

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItinerarySchemaTest {
    private fun objects(element: JsonElement): List<JsonObject> =
        when (element) {
            is JsonObject -> listOf(element) + element.values.flatMap(::objects)
            is JsonArray -> element.flatMap(::objects)
            is JsonPrimitive -> emptyList()
        }

    @Test
    fun everyObjectIsClosedAndFullyRequired() {
        val schemas = objects(ItinerarySchema.schema).filter { it["type"]?.jsonPrimitive?.content == "object" }
        // The plan, a day and a stop.
        assertEquals(3, schemas.size)
        schemas.forEach { schema ->
            assertFalse(schema["additionalProperties"]!!.jsonPrimitive.boolean)
            val properties = schema["properties"]!!.jsonObject.keys
            assertEquals(properties, schema["required"]!!.jsonArray.map { it.jsonPrimitive.content }.toSet())
            assertTrue(schema.containsKey("description"))
        }
    }

    @Test
    fun noLimitsStructuredOutputsReject() {
        val unsupported = setOf("minimum", "maximum", "multipleOf", "minLength", "maxLength", "minItems", "maxItems", "pattern")
        objects(ItinerarySchema.schema).forEach { schema -> assertTrue(schema.keys.intersect(unsupported).toString(), schema.keys.none { it in unsupported }) }
    }

    @Test
    fun aWrittenAnswerReadsBack() {
        val text =
            ItinerarySchema.write(
                listOf(
                    listOf(SchemaStop(TimeOfDay.AFTERNOON, "Walk \"the\" old town", "Plaza Mijares", "p6")),
                    listOf(SchemaStop(TimeOfDay.EVENING, "Dinner")),
                ),
            )
        assertTrue(text, text.contains(""""note":null,"place_id":null"""))
        val plan = ItineraryParser.parse(text, ItineraryFixtures.facts(days = 2), "m", null, 0)
        assertEquals(listOf("", "Walk \"the\" old town"), plan.days[0].stops.map { it.title })
        assertEquals("Art District, San José del Cabo", plan.days[0].stops[1].place?.title)
        assertEquals(listOf("Dinner"), plan.days[1].stops.map { it.title })
    }

    @Test
    fun theStop() {
        val stop =
            ItinerarySchema.schema["properties"]!!.jsonObject["days"]!!.jsonObject["items"]!!.jsonObject["properties"]!!.jsonObject["stops"]!!
                .jsonObject["items"]!!.jsonObject["properties"]!!.jsonObject
        assertEquals(listOf("time_of_day", "title", "note", "place_id"), stop.keys.toList())
        assertEquals(TimeOfDay.entries.map { it.code }, stop["time_of_day"]!!.jsonObject["enum"]!!.jsonArray.map { it.jsonPrimitive.content })
        listOf("note", "place_id").forEach { name ->
            val types = stop[name]!!.jsonObject["anyOf"]!!.jsonArray.map { it.jsonObject["type"]!!.jsonPrimitive.content }
            assertEquals(listOf("string", "null"), types)
        }
    }
}
