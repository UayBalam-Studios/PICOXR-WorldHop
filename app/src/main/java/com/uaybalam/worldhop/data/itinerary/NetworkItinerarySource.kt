package com.uaybalam.worldhop.data.itinerary

import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.itinerary.PlanFacts
import com.uaybalam.worldhop.core.itinerary.PlanFailure
import com.uaybalam.worldhop.core.itinerary.PlanFailures
import com.uaybalam.worldhop.core.itinerary.PlanRetry
import com.uaybalam.worldhop.core.itinerary.PlanStage
import com.uaybalam.worldhop.core.itinerary.PromptLayerTemplates
import com.uaybalam.worldhop.core.itinerary.PromptRefused
import com.uaybalam.worldhop.core.itinerary.PromptTemplate
import com.uaybalam.worldhop.log.GhLog
import kotlinx.coroutines.delay

/**
 * Plans over the network (D38): [template], the prompt kept in the app (BundledPlanPrompt, D60), filled in on the
 * device, then one streamed Claude request, retried once after RETRY_DELAY_MS for an overload before any text
 * (PlanRetry). Logs `plan_model_substituted`, `plan_retry` and `plan_fallback`; the repository logs the rest.
 */
class NetworkItinerarySource(
    private val template: PromptTemplate,
    private val claude: ClaudePlanner,
) : ItinerarySource {
    override val name = "network"
    override val saved = true
    override val promptVersion: Int? get() = template.version

    override suspend fun plan(facts: PlanFacts): ItineraryResponse {
        val prompt =
            try {
                PromptLayerTemplates.prepare(template, facts)
            } catch (e: PromptRefused) {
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
