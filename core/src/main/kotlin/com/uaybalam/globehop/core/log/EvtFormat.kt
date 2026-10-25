package com.uaybalam.globehop.core.log

import java.util.Locale

/** A latitude or longitude in degrees; EVT lines render it with 3 decimals. */
@JvmInline
value class LatLonValue(val degrees: Double)

/**
 * Formats acceptance events as `EVT <name> key=value ...` (TECH-02).
 *
 * Numbers use [Locale.US]: floats and doubles get 2 decimals, [LatLonValue] gets 3.
 * Null renders as `-`. Strings that are empty or contain whitespace or a quote are quoted.
 */
object EvtFormat {
    fun format(name: String, vararg kv: Pair<String, Any?>): String {
        val line = StringBuilder("EVT ").append(name)
        for ((key, value) in kv) {
            line.append(' ').append(key).append('=').append(render(value))
        }
        return line.toString()
    }

    private fun render(value: Any?): String = when (value) {
        null -> "-"
        is LatLonValue -> String.format(Locale.US, "%.3f", value.degrees)
        is Float, is Double -> String.format(Locale.US, "%.2f", value)
        is Enum<*> -> value.name
        else -> quoteIfNeeded(value.toString())
    }

    private fun quoteIfNeeded(text: String): String =
        if (text.isEmpty() || text.any { it.isWhitespace() || it == '"' }) {
            "\"" + text.replace("\"", "\\\"") + "\""
        } else {
            text
        }
}
