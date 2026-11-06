package com.uaybalam.globehop.data.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.itinerary.PlanFacts
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanFailures
import com.uaybalam.globehop.core.itinerary.PlanRetry
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.core.itinerary.PromptLayerTemplates
import com.uaybalam.globehop.core.itinerary.PromptRefused
import com.uaybalam.globehop.log.GhLog
import kotlinx.coroutines.delay

/**
 * Plans over the network (D38): the template from [prompts], filled in on the device, then one streamed Claude request,
 * retried once after RETRY_DELAY_MS for an overload before any text (PlanRetry). Logs `plan_model_substituted`,
 * `plan_retry` and `plan_fallback`; the repository logs the rest.
 */
class NetworkItinerarySource(
    private val prompts: PromptLayerSource,
    private val claude: ClaudePlanner,
) : ItinerarySource {
    override val name = "network"
    override val saved = true

    override suspend fun plan(facts: PlanFacts): ItineraryResponse {
        val template =
            when (val fetched = prompts.template()) {
                is TemplateFetch.Ok -> fetched.template
                is TemplateFetch.Failed -> return ItineraryResponse.Failed(fetched.failure, PlanStage.PROMPT, fetched.detail)
            }
        val prompt =
            try {
                PromptLayerTemplates.prepare(template, facts)
            } catch (e: PromptRefused) {
                prompts.forget()
                return ItineraryResponse.Failed(PlanFailure.PROMPT, PlanStage.PROMPT, e.detail)
            }
        prompt.substitutedFrom?.let { GhLog.evt("plan_model_substituted", "from" to it, "to" to prompt.model) }
        var attempt = 0
        while (true) {
            val failure: PlanFailure
            val detail: String?
            val textSeen: Boolean
            when (val outcome = claude.stream(prompt)) {
                is ClaudeOutcome.Answer -> {
                    val result = outcome.result
                    result.fallbackModel?.let { GhLog.evt("plan_fallback", "to_model" to it) }
                    failure = PlanFailures.ofStream(result)
                        ?: return ItineraryResponse.Ok(result.text, result.servedBy ?: prompt.model, prompt.promptVersion, result.inputTokens, result.outputTokens)
                    detail = PlanFailures.detail(result)
                    textSeen = outcome.textSeen
                }
                is ClaudeOutcome.Failed -> {
                    failure = outcome.failure
                    detail = outcome.detail
                    textSeen = outcome.textSeen
                }
            }
            if (!PlanRetry.shouldRetry(failure, attempt, textSeen)) return ItineraryResponse.Failed(failure, PlanStage.CLAUDE, detail)
            GhLog.evt("plan_retry", "reason" to failure.code, "delay_ms" to ItineraryConfig.RETRY_DELAY_MS)
            delay(ItineraryConfig.RETRY_DELAY_MS)
            attempt += 1
        }
    }
}
