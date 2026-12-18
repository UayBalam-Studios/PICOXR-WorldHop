package com.uaybalam.worldhop.core.log

import java.util.Locale

/** A latitude or longitude in degrees; EVT lines render it with 3 decimals. */
@JvmInline
value class LatLonValue(val degrees: Double)

/**
 * Formats acceptance events as `EVT <name> key=value ...` (TECH-02).
 *
 * Numbers use [Locale.US]: floats and doubles get 2 decimals, [LatLonValue] gets 3; a value that rounds to zero has
 * no sign.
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
        is LatLonValue -> decimals("%.3f", value.degrees)
        is Float, is Double -> decimals("%.2f", value)
        is Enum<*> -> value.name
        else -> quoteIfNeeded(value.toString())
    }

    /** A rounded number; one that rounds to zero prints without a sign ("-0.000" from a tiny negative is "0.000"). */
    private fun decimals(format: String, value: Any): String {
        val text = String.format(Locale.US, format, value)
        return if (text.startsWith('-') && text.all { it == '-' || it == '0' || it == '.' }) text.substring(1) else text
    }

    private fun quoteIfNeeded(text: String): String =
        if (text.isEmpty() || text.any { it.isWhitespace() || it == '"' }) {
            "\"" + text.replace("\"", "\\\"") + "\""
        } else {
            text
        }
}
