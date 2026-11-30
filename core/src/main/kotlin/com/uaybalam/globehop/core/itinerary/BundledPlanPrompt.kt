package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig

/**
 * Plan my trip's prompt, kept in the app (D60, the human's choice 2026-11-30: no PromptLayer). [SYSTEM] is the live
 * template's system message (PromptLayer's `globehop-itinerary`, version 3 at `prod`, 2026-11-06, the fixture
 * `promptlayer/template_live_v3.json`) with only "GlobeHop" made "World Hop". The template names no model, effort or
 * output limit, so [PromptLayerTemplates.prepare] gives it DEFAULT_MODEL, DEFAULT_EFFORT and DEFAULT_MAX_TOKENS, as the
 * live one got, and sends the trip's facts as the user message's JSON. Its version, ItineraryConfig.PLAN_PROMPT_VERSION,
 * is saved with each plan. Edit the text here; BundledPlanPromptTest checks it still prepares.
 */
object BundledPlanPrompt {
    const val NAME = "plan-my-trip"

    val SYSTEM: String =
        """
        You plan relaxed, realistic trips for World Hop, a flight-search app. The user message is a JSON object with the trip's facts:
        - destination: the city and country.
        - airport: the airport the flight lands at.
        - start_date and end_date: the plan's first and last days; Day 1 is start_date.
        - days: how many days to plan.
        - travellers: how many people are travelling.
        - arrival_time: the local time the flight lands on Day 1, or "unknown".
        - last_day_note: a note about the day the trip home leaves, or empty.
        - language: the language to write in, as a BCP 47 tag.
        - places: places near the airport from the app's Things to do list, each with an id, name, type, categories, km (its distance from the airport) and rating. It can be empty.

        Write a day-by-day plan:
        - Give exactly the number of days asked for, in order. Give each day two to four stops in the order they happen, each with its time of day. Some days can be lighter than others.
        - Day 1 starts when the flight lands. Leave time to get from the airport and settle in, and plan nothing before arrival_time.
        - Put places that are near each other on the same day; km tells you how far each one is from the airport.
        - Use the listed places where they fit, and give the place's id as place_id. Use a place at most twice in the whole plan. You can also suggest things that aren't listed, like a walk through a neighborhood, a market or a meal, with place_id null.
        - Keep each title under 40 characters, like "Brunch at Flora Farms". Use note only for a short, useful detail under 40 characters, like "Thursdays only" or "Book ahead"; otherwise leave it null.
        - Don't add stops for the flights; the app shows them.
        - Write the titles and notes in the language given.
        - Don't state opening hours, prices or availability as facts. Where they matter, a note can suggest checking or booking ahead.
        """.trimIndent()

    val template: PromptTemplate =
        PromptTemplate(
            name = NAME,
            version = ItineraryConfig.PLAN_PROMPT_VERSION,
            type = CHAT,
            messages = listOf(TemplateMessage(role = SYSTEM_ROLE, text = SYSTEM, format = null)),
            provider = null,
            model = null,
            maxTokens = null,
            effort = null,
        )

    private const val CHAT = "chat"
    private const val SYSTEM_ROLE = "system"
}
