package com.uaybalam.worldhop.data.itinerary

import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.itinerary.ClaudeMessages
import com.uaybalam.worldhop.core.itinerary.ClaudeStream
import com.uaybalam.worldhop.core.itinerary.PlanFailure
import com.uaybalam.worldhop.core.itinerary.PlanFailures
import com.uaybalam.worldhop.core.itinerary.PlanPrompt
import com.uaybalam.worldhop.core.itinerary.StreamResult
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URL

/** One streamed request: the answer as it ended, or a failure before or during it. */
sealed interface ClaudeOutcome {
    /** HTTP 200: [result] says how the stream ended (PlanFailures.ofStream). */
    data class Answer(val result: StreamResult, val textSeen: Boolean) : ClaudeOutcome

    /** An HTTP error, a timeout or a broken connection; [textSeen] when text had arrived before it. */
    data class Failed(val failure: PlanFailure, val detail: String?, val textSeen: Boolean) : ClaudeOutcome
}

/**
 * The Claude Messages API, streamed over raw HTTPS with [apiKey] (D38). One request per call; no retries here. Debug
 * builds can copy the answer to [capture].
 */
class ClaudePlanner(private val apiKey: String, private val capture: () -> PlanCapture? = { null }) {
    suspend fun stream(prompt: PlanPrompt): ClaudeOutcome = stream(ClaudeMessages.body(prompt))

    /**
     * One streamed request with this [body] (Chupi's chat, C4, sends its own). [onText] gets the text so far each time
     * it grows, on the request's IO thread.
     */
    suspend fun stream(body: String, onText: ((String) -> Unit)? = null): ClaudeOutcome {
        val stream = ClaudeStream()
        val tap = capture()
        tap?.onStreamStart()
        var shown = 0
        val onLine: (String) -> Unit = { line ->
            tap?.onStreamLine(line)
            stream.onLine(line)
            if (onText != null) {
                val text = stream.textSoFar
                if (text.length != shown) {
                    shown = text.length
                    onText(text)
                }
            }
        }
        return try {
            val reply = PlannerHttp.post(URL(ItineraryConfig.CLAUDE_MESSAGES_URL), ClaudeMessages.headers(apiKey), body, onLine)
            if (reply.code in PlannerHttp.OK_RANGE) {
                ClaudeOutcome.Answer(stream.result(), stream.textSeen)
            } else {
                tap?.onClaudeError(reply.code, reply.body)
                val type = ClaudeMessages.errorType(reply.body)
                ClaudeOutcome.Failed(PlanFailures.claude(reply.code, type), type ?: reply.code.toString(), textSeen = false)
            }
        } catch (e: SocketTimeoutException) {
            ClaudeOutcome.Failed(PlanFailure.TIMEOUT, null, stream.textSeen)
        } catch (e: IOException) {
            ClaudeOutcome.Failed(PlanFailure.OFFLINE, e.javaClass.simpleName, stream.textSeen)
        }
    }
}
