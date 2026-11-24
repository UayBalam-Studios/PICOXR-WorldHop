package com.uaybalam.globehop.data.companion

import com.uaybalam.globehop.core.companion.chat.ChatHistory
import com.uaybalam.globehop.core.companion.chat.ChatRequest
import com.uaybalam.globehop.core.companion.chat.ChatTemplates
import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanFailures
import com.uaybalam.globehop.core.itinerary.PlanRetry
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.core.itinerary.PromptRefused
import com.uaybalam.globehop.data.itinerary.ClaudeOutcome
import com.uaybalam.globehop.data.itinerary.ClaudePlanner
import com.uaybalam.globehop.data.itinerary.PromptLayerSource
import com.uaybalam.globehop.data.itinerary.TemplateFetch
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.delay

/**
 * Chupi's answers over the network (C4), with Plan my trip's pieces: the `globehop-companion` template from [prompts],
 * checked by ChatTemplates, then one streamed Claude request through [claude], retried once after RETRY_DELAY_MS for
 * an overload before any text (PlanRetry). Logs `chupi_model_substituted` and `chupi_retry`; ChupiChat logs the rest.
 */
class ClaudeChatSource(
    private val prompts: PromptLayerSource,
    private val claude: ClaudePlanner,
) : ChatSource {
    override val name = "network"

    override suspend fun answer(history: ChatHistory, onText: (String) -> Unit): ChatAnswer {
        val template =
            when (val fetched = prompts.template()) {
                is TemplateFetch.Ok -> fetched.template
                is TemplateFetch.Failed -> return ChatAnswer.Failed(fetched.failure, PlanStage.PROMPT, fetched.detail)
            }
        val prompt =
            try {
                ChatTemplates.prepare(template)
            } catch (e: PromptRefused) {
                // It may be fixed by the next question: fetch it again then.
                prompts.forget()
                return ChatAnswer.Failed(PlanFailure.PROMPT, PlanStage.PROMPT, e.detail)
            }
        prompt.substitutedFrom?.let { GhLog.evt("chupi_model_substituted", "from" to it, "to" to prompt.model) }
        val body = ChatRequest.body(prompt, history)
        var attempt = 0
        while (true) {
            val failure: PlanFailure
            val detail: String?
            val textSeen: Boolean
            when (val outcome = claude.stream(body, onText)) {
                is ClaudeOutcome.Answer -> {
                    val result = outcome.result
                    failure = PlanFailures.ofStream(result)
                        ?: return ChatAnswer.Ok(
                            text = result.text,
                            model = result.servedBy ?: prompt.model,
                            promptVersion = prompt.promptVersion,
                            inputTokens = result.inputTokens,
                            outputTokens = result.outputTokens,
                            cacheReadTokens = result.cacheReadTokens,
                        )
                    detail = PlanFailures.detail(result)
                    textSeen = outcome.textSeen
                }
                is ClaudeOutcome.Failed -> {
                    failure = outcome.failure
                    detail = outcome.detail
                    textSeen = outcome.textSeen
                }
            }
            if (!PlanRetry.shouldRetry(failure, attempt, textSeen)) return ChatAnswer.Failed(failure, PlanStage.CLAUDE, detail)
            GhLog.evt("chupi_retry", "reason" to failure.code, "delay_ms" to ItineraryConfig.RETRY_DELAY_MS)
            delay(ItineraryConfig.RETRY_DELAY_MS)
            attempt += 1
        }
    }
}
