package com.uaybalam.globehop.debug

import com.uaybalam.globehop.core.itinerary.ItinerarySchema
import com.uaybalam.globehop.core.itinerary.PlanFacts
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanStage
import com.uaybalam.globehop.core.itinerary.SchemaStop
import com.uaybalam.globehop.core.itinerary.TimeOfDay
import com.uaybalam.globehop.data.itinerary.ItineraryResponse
import com.uaybalam.globehop.data.itinerary.ItinerarySource
import kotlinx.coroutines.delay

/**
 * Debug builds (D38, DBG `plan fake`): board 4b's plan for SJD, answered in the schema's JSON with no request, so the
 * app's own parser reads it; other destinations get a short plain plan. Its place ids are found by the places' names,
 * so it works with the fake places and the real ones. [slow] waits SLOW_MS first (DBG `plan fake slow`), to try Cancel,
 * closing the window and switching trips. [failNext] fails the next plan with that reason (DBG `plan_fail`); `parse`
 * answers text that isn't a plan, so the parser fails it. Nothing it plans is saved.
 */
class FakeItinerarySource : ItinerarySource {
    override val name = "fake"
    override val saved = false

    @Volatile var slow = false

    @Volatile var failNext: PlanFailure? = null

    override suspend fun plan(facts: PlanFacts): ItineraryResponse {
        delay(if (slow) SLOW_MS else QUICK_MS)
        val failure = failNext
        failNext = null
        return when (failure) {
            null -> ItineraryResponse.Ok(ItinerarySchema.write(days(facts)), MODEL, PROMPT_VERSION)
            PlanFailure.PARSE -> ItineraryResponse.Ok(NOT_A_PLAN, MODEL, PROMPT_VERSION)
            PlanFailure.PROMPT -> ItineraryResponse.Failed(failure, PlanStage.PROMPT, DETAIL)
            else -> ItineraryResponse.Failed(failure, PlanStage.CLAUDE, DETAIL)
        }
    }

    private fun days(facts: PlanFacts): List<List<SchemaStop>> {
        val ids = facts.placeIds.entries.associate { (id, place) -> place.title to id }
        val place = { title: String -> ids[title] }
        val plan = if (facts.airport == SJD) sjd(place) else plain(facts.destination)
        return List(facts.days) { plan.getOrElse(it) { emptyList() } }
    }

    /** Board 4b's eight days (20 stops with the two flights). */
    private fun sjd(place: (String) -> String?): List<List<SchemaStop>> =
        listOf(
            listOf(
                SchemaStop(TimeOfDay.AFTERNOON, "Check in and settle", "San José del Cabo"),
                SchemaStop(TimeOfDay.EVENING, "Old town stroll", "Plaza Mijares", place(ART)),
            ),
            listOf(
                SchemaStop(TimeOfDay.LATE_MORNING, "Brunch at Flora Farms", placeId = place(FARM)),
                SchemaStop(TimeOfDay.EVENING, "Thursday art walk", "Thursdays only", place(ART)),
            ),
            listOf(
                SchemaStop(TimeOfDay.MORNING, "Whale-watching tour", "Boat tour", place(MARINA)),
                SchemaStop(TimeOfDay.MIDDAY, "Water taxi to El Arco", "Cabo San Lucas", place(ARCH)),
                SchemaStop(TimeOfDay.AFTERNOON, "Playa del Amor", "Beach · by boat", place(LOVERS)),
                SchemaStop(TimeOfDay.EVENING, "Dinner by the marina", "Cabo San Lucas"),
            ),
            listOf(
                SchemaStop(TimeOfDay.MORNING, "Snorkel at Chileno", placeId = place(CHILENO)),
                SchemaStop(TimeOfDay.AFTERNOON, "Spa afternoon", "Book ahead"),
            ),
            listOf(
                SchemaStop(TimeOfDay.MORNING, "Slow breakfast in town"),
                SchemaStop(TimeOfDay.AFTERNOON, "Glassblowing studio", "Free to watch"),
                SchemaStop(TimeOfDay.EVENING, "Sunset at El Arco", placeId = place(ARCH)),
            ),
            listOf(
                SchemaStop(TimeOfDay.LATE_MORNING, "Snorkel trip from the marina", "Book ahead", place(MARINA)),
                SchemaStop(TimeOfDay.EVENING, "Seafood dinner"),
            ),
            listOf(
                SchemaStop(TimeOfDay.MORNING, "Market for souvenirs"),
                SchemaStop(TimeOfDay.AFTERNOON, "Farewell lunch at Flora Farms", placeId = place(FARM)),
            ),
            listOf(SchemaStop(TimeOfDay.MORNING, "Pack and check out")),
        )

    private fun plain(destination: String): List<List<SchemaStop>> =
        List(PLAIN_DAYS) {
            listOf(
                SchemaStop(TimeOfDay.MORNING, "Explore $destination"),
                SchemaStop(TimeOfDay.AFTERNOON, "Lunch nearby"),
                SchemaStop(TimeOfDay.EVENING, "Dinner in town"),
            )
        }

    private companion object {
        const val QUICK_MS = 600L
        const val SLOW_MS = 20_000L
        const val PLAIN_DAYS = 14
        const val MODEL = "fake"
        const val PROMPT_VERSION = 0
        const val DETAIL = "fake"
        const val NOT_A_PLAN = "Here's your plan!"
        const val SJD = "SJD"
        const val ARCH = "El Arco de Cabo San Lucas"
        const val LOVERS = "Playa del Amor"
        const val CHILENO = "Playa Chileno"
        const val MARINA = "Cabo San Lucas Marina"
        const val FARM = "Flora Farms"
        const val ART = "Art District, San José del Cabo"
    }
}
