package com.uaybalam.worldhop.data.companion

import com.uaybalam.worldhop.core.companion.chat.ChatHistory
import com.uaybalam.worldhop.core.companion.quota.GateAsk
import com.uaybalam.worldhop.core.companion.quota.GateError
import com.uaybalam.worldhop.core.companion.quota.HeadsetId
import com.uaybalam.worldhop.core.config.ChupiQuotaConfig
import com.uaybalam.worldhop.core.itinerary.ClaudeStream
import com.uaybalam.worldhop.core.itinerary.PlanFailure
import com.uaybalam.worldhop.core.itinerary.PlanFailures
import com.uaybalam.worldhop.core.itinerary.PlanStage
import com.uaybalam.worldhop.data.itinerary.PlannerHttp
import com.uaybalam.worldhop.platform.NetworkGate
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Chupi's answers through World Hop's gate (D54, server/chupi-gate): `POST <base>/v1/chupi/ask` with this headset's ID
 * and the conversation (GateAsk), nothing else. The gate counts the question, asks Claude with its own keys and the
 * prompt from PromptLayer, and streams Claude's answer back, which ClaudeStream reads as the C4 chat did. The app
 * holds no key for Chupi and can't choose the model, the prompt or the length.
 *
 * The gate's refusals: used up, paused, not open or a bad ID come back as [ChatAnswer.Refused] (nothing was spent,
 * and the box shows why once the count is checked again); the prompt's or Claude's failures as [ChatAnswer.Failed]
 * with Plan my trip's reasons, given back by the gate. A stream that breaks after it started stays counted.
 */
class GateChatSource(
    private val base: String,
    private val userAgent: String,
    private val headsetId: () -> String?,
) : ChatSource {
    override val name = "gate"

    override suspend fun answer(history: ChatHistory, onText: (String) -> Unit): ChatAnswer {
        val id =
            withContext(Dispatchers.IO) { headsetId() }?.takeIf(HeadsetId::valid)
                ?: return ChatAnswer.Refused(GateError.BAD_HEADSET)
        val stream = ClaudeStream()
        var shown = 0
        val onLine: (String) -> Unit = { line ->
            stream.onLine(line)
            val text = stream.textSoFar
            if (text.length != shown) {
                shown = text.length
                onText(text)
            }
        }
        return try {
            val reply = PlannerHttp.post(URL(base + ChupiQuotaConfig.ASK_PATH), headers(id), GateAsk.body(history), onLine, kind = NetworkGate.CHUPI)
            if (reply.code in PlannerHttp.OK_RANGE) {
                val result = stream.result()
                val failure = PlanFailures.ofStream(result)
                if (failure != null) {
                    ChatAnswer.Failed(failure, PlanStage.CLAUDE, PlanFailures.detail(result), reachedClaude = true)
                } else {
                    ChatAnswer.Ok(
                        text = result.text,
                        model = result.servedBy ?: name,
                        promptVersion = null,
                        inputTokens = result.inputTokens,
                        outputTokens = result.outputTokens,
                        cacheReadTokens = result.cacheReadTokens,
                    )
                }
            } else {
                refusal(reply.code, reply.body)
            }
        } catch (e: SocketTimeoutException) {
            ChatAnswer.Failed(PlanFailure.TIMEOUT, PlanStage.CLAUDE, null, reachedClaude = stream.textSeen)
        } catch (e: IOException) {
            ChatAnswer.Failed(PlanFailure.OFFLINE, PlanStage.CLAUDE, e.javaClass.simpleName, reachedClaude = stream.textSeen)
        }
    }

    private fun refusal(code: Int, body: String): ChatAnswer =
        when (val error = GateError.of(body)) {
            GateError.USED_UP, GateError.PAUSED, GateError.NOT_OPEN, GateError.BAD_HEADSET -> ChatAnswer.Refused(error)
            GateError.PROMPT -> ChatAnswer.Failed(PlanFailure.PROMPT, PlanStage.PROMPT, error.code)
            GateError.CLAUDE -> {
                val (status, type) = GateError.claude(body)
                val failure = if (status == null || status == 0) PlanFailure.OFFLINE else PlanFailures.claude(status, type)
                ChatAnswer.Failed(failure, PlanStage.CLAUDE, type ?: "status_$status")
            }
            GateError.BAD_CONVERSATION, GateError.TOO_LARGE -> ChatAnswer.Failed(PlanFailure.PARSE, PlanStage.CLAUDE, error.code)
            else -> ChatAnswer.Failed(PlanFailure.HTTP, PlanStage.CLAUDE, "http_$code:" + (error?.code ?: "-"))
        }

    private fun headers(id: String): Map<String, String> =
        linkedMapOf(
            ChupiQuotaConfig.HEADSET_HEADER to id,
            CONTENT_TYPE to JSON,
            ACCEPT to EVENT_STREAM,
            ACCEPT_ENCODING to IDENTITY,
            USER_AGENT to userAgent,
        )

    private companion object {
        const val CONTENT_TYPE = "Content-Type"
        const val ACCEPT = "Accept"
        const val ACCEPT_ENCODING = "Accept-Encoding"
        const val USER_AGENT = "User-Agent"
        const val JSON = "application/json"
        const val EVENT_STREAM = "text/event-stream"
        const val IDENTITY = "identity"
    }
}
