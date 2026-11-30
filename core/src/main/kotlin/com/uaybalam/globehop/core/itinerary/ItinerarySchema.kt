package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/** One stop as the schema writes it: the debug build's fake planner and the tests make answers with it. */
data class SchemaStop(val timeOfDay: TimeOfDay, val title: String, val note: String? = null, val placeId: String? = null)

/**
 * The plan's JSON schema for Claude's structured outputs (D38): `{"days": [{"stops": [{"time_of_day", "title", "note",
 * "place_id"}]}]}`. A day's place in the array is its number, and the app owns the dates. Structured outputs need
 * `additionalProperties: false` on every object and take no length or number limits, so ItineraryParser enforces them.
 */
object ItinerarySchema {
    const val DAYS = "days"
    const val STOPS = "stops"
    const val TIME_OF_DAY = "time_of_day"
    const val TITLE = "title"
    const val NOTE = "note"
    const val PLACE_ID = "place_id"

    /**
     * A stop's meal in Chupi's offline plans (D58, Meal's code). Not part of [schema]: Claude never sends it, and
     * ItineraryParser reads it only when it's there.
     */
    const val MEAL = "meal"

    val schema: JsonObject =
        objectSchema(
            "A day-by-day plan for the trip.",
            DAYS to
                arraySchema(
                    "One entry per day of the trip, in order: the first is Day 1. Give exactly as many as the trip has days.",
                    objectSchema(
                        "One day of the trip.",
                        STOPS to
                            arraySchema(
                                "The day's stops in the order they happen, at most ${ItineraryConfig.MAX_STOPS_PER_DAY}; an " +
                                    "easy day can have fewer. The app adds the flights.",
                                objectSchema(
                                    "One thing to do.",
                                    TIME_OF_DAY to enumSchema("When in the day it happens.", TimeOfDay.entries.map { it.code }),
                                    TITLE to stringSchema("What to do, in a few words, in the plan's language."),
                                    NOTE to
                                        nullableString(
                                            "A short detail under ${ItineraryConfig.MAX_NOTE} characters, such as when it's open " +
                                                "or what to book; null when there's nothing to add.",
                                        ),
                                    PLACE_ID to
                                        nullableString("The id of the place in the list (\"p1\"…) when the stop is at one; else null."),
                                ),
                            ),
                    ),
                ),
        )

    /** An answer in the schema's shape: [days] in order, each with its stops. */
    fun write(days: List<List<SchemaStop>>): String =
        buildJsonObject {
            putJsonArray(DAYS) {
                days.forEach { stops ->
                    addJsonObject {
                        putJsonArray(STOPS) {
                            stops.forEach { stop ->
                                addJsonObject {
                                    put(TIME_OF_DAY, stop.timeOfDay.code)
                                    put(TITLE, stop.title)
                                    put(NOTE, stop.note)
                                    put(PLACE_ID, stop.placeId)
                                }
                            }
                        }
                    }
                }
            }
        }.toString()

    private fun objectSchema(description: String, vararg properties: Pair<String, JsonObject>): JsonObject =
        buildJsonObject {
            put(TYPE, OBJECT)
            put(DESCRIPTION, description)
            putJsonObject(PROPERTIES) { properties.forEach { (name, schema) -> put(name, schema) } }
            putJsonArray(REQUIRED) { properties.forEach { add(it.first) } }
            put(ADDITIONAL_PROPERTIES, false)
        }

    private fun arraySchema(description: String, items: JsonObject): JsonObject =
        buildJsonObject {
            put(TYPE, ARRAY)
            put(DESCRIPTION, description)
            put(ITEMS, items)
        }

    private fun stringSchema(description: String): JsonObject =
        buildJsonObject {
            put(TYPE, STRING)
            put(DESCRIPTION, description)
        }

    private fun enumSchema(description: String, values: List<String>): JsonObject =
        buildJsonObject {
            put(TYPE, STRING)
            put(DESCRIPTION, description)
            putJsonArray(ENUM) { values.forEach { add(it) } }
        }

    private fun nullableString(description: String): JsonObject =
        buildJsonObject {
            put(DESCRIPTION, description)
            putJsonArray(ANY_OF) {
                addJsonObject { put(TYPE, STRING) }
                addJsonObject { put(TYPE, NULL) }
            }
        }

    private const val TYPE = "type"
    private const val DESCRIPTION = "description"
    private const val PROPERTIES = "properties"
    private const val REQUIRED = "required"
    private const val ADDITIONAL_PROPERTIES = "additionalProperties"
    private const val ITEMS = "items"
    private const val ENUM = "enum"
    private const val ANY_OF = "anyOf"
    private const val OBJECT = "object"
    private const val ARRAY = "array"
    private const val STRING = "string"
    private const val NULL = "null"
}
