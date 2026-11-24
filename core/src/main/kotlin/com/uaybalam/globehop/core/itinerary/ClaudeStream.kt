package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.destination.int
import com.uaybalam.globehop.core.destination.obj
import com.uaybalam.globehop.core.destination.string
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject

/**
 * What a streamed answer came to: the [text] of every text delta in order, the [model] `message_start` named and the
 * [fallbackModel] a `fallback` block switched to, the stop reason and its category, the token counts (with the
 * input read from the prompt cache, Chupi's chat, C4), an in-band [errorType], and whether `message_stop` arrived.
 */
data class StreamResult(
    val text: String,
    val model: String?,
    val fallbackModel: String?,
    val stopReason: String?,
    val stopCategory: String?,
    val inputTokens: Int?,
    val outputTokens: Int?,
    val errorType: String?,
    val complete: Boolean,
    val cacheReadTokens: Int? = null,
) {
    /** The model that wrote the answer: the fallback when one took over. */
    val servedBy: String? get() = fallbackModel ?: model
}

/**
 * Reads the Messages API's server-sent events line by line (D38). Text deltas are joined: after a mid-stream fallback
 * the fallback model continues the partial text, so the join is the whole answer. Thinking and signature deltas,
 * `ping` and unknown events are ignored, as is an event that isn't JSON. Not thread-safe: one stream per reader.
 */
class ClaudeStream {
    private val json = Json { ignoreUnknownKeys = true }
    private val text = StringBuilder()
    private val data = StringBuilder()
    private var pending = false
    private var model: String? = null
    private var fallbackModel: String? = null
    private var stopReason: String? = null
    private var stopCategory: String? = null
    private var inputTokens: Int? = null
    private var outputTokens: Int? = null
    private var cacheReadTokens: Int? = null
    private var errorType: String? = null
    private var complete = false

    /** True once any text arrived: a retry after it would bill the text twice. */
    var textSeen: Boolean = false
        private set

    /** The text so far, for a reply shown as it streams (Chupi's chat, C4). */
    val textSoFar: String get() = text.toString()

    /** Feeds one line of the stream, without its line break. A blank line ends an event. */
    fun onLine(line: String) {
        val clean = line.removeSuffix(CR)
        when {
            clean.isEmpty() -> dispatch()
            clean.startsWith(DATA) -> {
                if (pending) data.append('\n')
                data.append(clean.removePrefix(DATA).removePrefix(SPACE))
                pending = true
            }
            // "event:" repeats the data's type; comments, "id:" and "retry:" don't matter here.
            else -> Unit
        }
    }

    /** The answer so far: call it once the stream has ended. */
    fun result(): StreamResult {
        dispatch()
        return StreamResult(text.toString(), model, fallbackModel, stopReason, stopCategory, inputTokens, outputTokens, errorType, complete, cacheReadTokens)
    }

    private fun dispatch() {
        if (!pending) return
        val payload = data.toString()
        data.setLength(0)
        pending = false
        val event = runCatching { json.parseToJsonElement(payload) as? JsonObject }.getOrNull() ?: return
        when (event.string(TYPE)) {
            MESSAGE_START -> {
                val message = event.obj(MESSAGE)
                model = message?.string(MODEL) ?: model
                inputTokens = message?.obj(USAGE)?.int(INPUT_TOKENS) ?: inputTokens
                cacheReadTokens = message?.obj(USAGE)?.int(CACHE_READ_TOKENS) ?: cacheReadTokens
            }
            CONTENT_BLOCK_START -> {
                val block = event.obj(CONTENT_BLOCK)
                when (block?.string(TYPE)) {
                    FALLBACK -> fallbackModel = block.obj(TO)?.string(MODEL) ?: fallbackModel
                    TEXT -> append(block.string(TEXT))
                }
            }
            CONTENT_BLOCK_DELTA -> {
                val delta = event.obj(DELTA)
                if (delta?.string(TYPE) == TEXT_DELTA) append(delta.string(TEXT))
            }
            MESSAGE_DELTA -> {
                val delta = event.obj(DELTA)
                stopReason = delta?.string(STOP_REASON) ?: stopReason
                stopCategory = delta?.obj(STOP_DETAILS)?.string(CATEGORY) ?: stopCategory
                val usage = event.obj(USAGE)
                outputTokens = usage?.int(OUTPUT_TOKENS) ?: outputTokens
                inputTokens = usage?.int(INPUT_TOKENS) ?: inputTokens
                cacheReadTokens = usage?.int(CACHE_READ_TOKENS) ?: cacheReadTokens
            }
            MESSAGE_STOP -> complete = true
            ERROR -> errorType = event.obj(ERROR)?.string(TYPE) ?: UNKNOWN_ERROR
        }
    }

    private fun append(piece: String?) {
        if (piece.isNullOrEmpty()) return
        text.append(piece)
        textSeen = true
    }

    private companion object {
        const val CR = "\r"
        const val DATA = "data:"
        const val SPACE = " "
        const val TYPE = "type"
        const val MESSAGE = "message"
        const val MODEL = "model"
        const val USAGE = "usage"
        const val INPUT_TOKENS = "input_tokens"
        const val OUTPUT_TOKENS = "output_tokens"
        const val CACHE_READ_TOKENS = "cache_read_input_tokens"
        const val CONTENT_BLOCK = "content_block"
        const val DELTA = "delta"
        const val TO = "to"
        const val TEXT = "text"
        const val STOP_REASON = "stop_reason"
        const val STOP_DETAILS = "stop_details"
        const val CATEGORY = "category"
        const val MESSAGE_START = "message_start"
        const val CONTENT_BLOCK_START = "content_block_start"
        const val CONTENT_BLOCK_DELTA = "content_block_delta"
        const val MESSAGE_DELTA = "message_delta"
        const val MESSAGE_STOP = "message_stop"
        const val ERROR = "error"
        const val FALLBACK = "fallback"
        const val TEXT_DELTA = "text_delta"
        const val UNKNOWN_ERROR = "unknown_error"
    }
}
