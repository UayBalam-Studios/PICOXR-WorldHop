package com.uaybalam.worldhop.data.itinerary

import com.uaybalam.worldhop.core.itinerary.PlanFacts
import com.uaybalam.worldhop.core.itinerary.PlanFailure
import com.uaybalam.worldhop.core.itinerary.PlanStage

/** What one plan request came to. */
sealed interface ItineraryResponse {
    /** Claude's [text], the plan's JSON, written by [model] from template [promptVersion]. */
    data class Ok(
        val text: String,
        val model: String,
        val promptVersion: Int?,
        val inputTokens: Int? = null,
        val outputTokens: Int? = null,
    ) : ItineraryResponse

    /** Why there's no plan, where it failed, and a [detail] for the log (a status, an error type, a refusal's category). */
    data class Failed(val failure: PlanFailure, val stage: PlanStage, val detail: String? = null) : ItineraryResponse
}

/**
 * Where plans come from (D38): Claude with the prompt kept in the app (D60), Chupi's guide (D57), or a fake in debug
 * builds. [plan] can be cancelled at any time; its network work runs on Dispatchers.IO.
 */
interface ItinerarySource {
    /** `plan_ready source`: `network` or `fake`. */
    val name: String

    /** Whether its plans are saved; the fake's stay in memory (D31's rule). */
    val saved: Boolean

    /** Whether its plans cite Things to do's places, so a plan waits for them first; Chupi's guide's don't (D57). */
    val usesPlaces: Boolean get() = true

    /** Whether its plans are made on the headset from Chupi's guide (D57), not by AI: the Plan tab says so. */
    val guide: Boolean get() = false

    /** The prompt's version its plans are written from (`plan_requested prompt`, D60); none for Chupi's guide. */
    val promptVersion: Int? get() = null

    suspend fun plan(facts: PlanFacts): ItineraryResponse
}
