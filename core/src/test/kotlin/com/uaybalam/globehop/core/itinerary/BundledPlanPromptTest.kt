package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

/** Plan my trip's prompt in the app (D60): the live PromptLayer template's text, prepared as the live one was. */
class BundledPlanPromptTest {
    private val live = PromptLayerTemplates.parse(ItineraryFixtures.resource("/promptlayer/template_live_v3.json"), "globehop-itinerary")

    @Test
    fun itIsTheLiveTemplatesTextWithTheAppsName() {
        val liveSystem = live.messages.single { it.role == "system" }.text
        assertEquals(liveSystem.replace("GlobeHop", "World Hop"), BundledPlanPrompt.SYSTEM)
        assertFalse(BundledPlanPrompt.SYSTEM, "GlobeHop" in BundledPlanPrompt.SYSTEM)
    }

    @Test
    fun itPreparesWithTheDefaultsAndTheFactsAsJson() {
        val facts = ItineraryFixtures.facts()
        val prompt = PromptLayerTemplates.prepare(BundledPlanPrompt.template, facts)
        assertEquals(ItineraryConfig.DEFAULT_MODEL, prompt.model)
        assertNull(prompt.substitutedFrom)
        assertEquals(ItineraryConfig.DEFAULT_EFFORT, prompt.effort)
        assertEquals(ItineraryConfig.DEFAULT_MAX_TOKENS, prompt.maxTokens)
        assertEquals(ItineraryConfig.PLAN_PROMPT_VERSION, prompt.promptVersion)
        assertEquals(BundledPlanPrompt.SYSTEM, prompt.system)
        assertEquals(listOf(PromptMessage("user", facts.factsJson())), prompt.messages)
    }

    @Test
    fun theRequestIsTheLiveOneButForTheNameAndTheVersion() {
        for (facts in listOf(ItineraryFixtures.facts(), LiveSeaFixtures.facts)) {
            val fromLive = PromptLayerTemplates.prepare(live, facts)
            val bundled = PromptLayerTemplates.prepare(BundledPlanPrompt.template, facts)
            val expected =
                fromLive.copy(
                    system = fromLive.system.replace("GlobeHop", "World Hop"),
                    promptVersion = ItineraryConfig.PLAN_PROMPT_VERSION,
                    substitutedFrom = null,
                )
            assertEquals(expected, bundled)
        }
    }
}
