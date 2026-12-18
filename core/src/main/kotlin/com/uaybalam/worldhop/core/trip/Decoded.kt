package com.uaybalam.worldhop.core.trip

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.time.DateTimeException

/** What a codec read from a stored file (DATA-06): the value, or the corrupt signal and why. */
sealed interface Decoded<out T> {
    data class Ok<T>(val value: T) : Decoded<T>

    /** [reason] is `json` (syntax, a wrong type, an unknown enum value) or `date` (a date that doesn't parse). */
    data class Corrupt(val reason: String) : Decoded<Nothing>
}

/**
 * The JSON rules trip.json, recents.json and saved_trips.json share (DATA-03, DATA-04, DATA-06, DATA-20): unknown fields
 * are ignored.
 */
internal object StoreJson {
    const val VERSION = 1

    val format = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun <R, T> decode(text: String, serializer: KSerializer<R>, convert: (R) -> T): Decoded<T> =
        try {
            Decoded.Ok(convert(format.decodeFromString(serializer, text)))
        } catch (e: IllegalArgumentException) {
            // SerializationException is an IllegalArgumentException.
            Decoded.Corrupt(REASON_JSON)
        } catch (e: DateTimeException) {
            Decoded.Corrupt(REASON_DATE)
        }

    private const val REASON_JSON = "json"
    private const val REASON_DATE = "date"
}
