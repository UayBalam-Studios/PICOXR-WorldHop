package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptLayerTemplatesTest {
    private val fixture get() = ItineraryFixtures.resource("/promptlayer/template_globehop_itinerary.json")

    private fun template(
        messages: List<TemplateMessage>,
        model: String? = "claude-opus-5-5",
        provider: String? = "anthropic",
        maxTokens: Int? = null,
        effort: String? = null,
        type: String? = "chat",
    ) = PromptTemplate("globehop-itinerary", 1, type, messages, provider, model, maxTokens, effort)

    private val system = TemplateMessage("system", "Plan {days} days.", null)

    private fun refusal(template: PromptTemplate): String =
        assertThrows(PromptRefused::class.java) { PromptLayerTemplates.prepare(template, ItineraryFixtures.facts()) }.detail

    @Test
    fun theRequest() {
        assertEquals("https://api.promptlayer.com/prompt-templates/globehop-itinerary", PromptLayerTemplates.url("globehop-itinerary"))
        assertEquals("https://api.promptlayer.com/prompt-templates/my%20plan%2Fv%C3%A9", PromptLayerTemplates.url("my plan/vé"))
        assertEquals("""{"label":"prod","provider":"anthropic"}""", PromptLayerTemplates.body("prod"))
        assertEquals("""{"provider":"anthropic"}""", PromptLayerTemplates.body(" "))
        assertEquals(mapOf("X-API-KEY" to "KEY", "Content-Type" to "application/json", "Accept" to "application/json"), PromptLayerTemplates.headers("KEY"))
    }

    @Test
    fun theFixtureTemplate() {
        val template = PromptLayerTemplates.parse(fixture, "fallback-name")
        assertEquals("globehop-itinerary", template.name)
        assertEquals(3, template.version)
        assertEquals("chat", template.type)
        assertEquals(listOf("system", "user"), template.messages.map { it.role })
        // A message's text blocks are joined by line.
        assertTrue(template.messages[1].text.contains("{arrival_time}.\n{last_day_note}"))
        assertEquals("f-string", template.messages[0].format)
        assertEquals("anthropic", template.provider)
        assertEquals("claude-opus-5-5", template.model)
        assertEquals(4000, template.maxTokens)
        assertNull(template.effort)
    }

    @Test
    fun theFixtureFilledIn() {
        val prompt = PromptLayerTemplates.prepare(PromptLayerTemplates.parse(fixture, "x"), ItineraryFixtures.facts())
        assertEquals("claude-opus-5-5", prompt.model)
        // 4000 is raised to the floor, since thinking counts against it; the effort defaults.
        assertEquals(ItineraryConfig.MIN_MAX_TOKENS, prompt.maxTokens)
        assertEquals("medium", prompt.effort)
        assertEquals(3, prompt.promptVersion)
        assertTrue(prompt.system, prompt.system.contains("8 days in San José del Cabo, Mexico, in the language en-US"))
        assertTrue(prompt.system, prompt.system.endsWith("""like {"days": [...]}."""))
        assertEquals(1, prompt.messages.size)
        val user = prompt.messages[0]
        assertEquals("user", user.role)
        assertTrue(user.text, user.text.startsWith("Trip: 2026-12-09 to 2026-12-16, 1 traveller(s), landing at SJD (Los Cabos International Airport) at 09:50."))
        assertTrue(user.text, user.text.contains("""Places: [{"id":"p1","name":"El Arco de Cabo San Lucas""""))
    }

    @Test
    fun aModelTheAppCantUseGivesWayToTheDefault() {
        val prompt = PromptLayerTemplates.prepare(template(listOf(system), model = "claude-haiku-4-5"), ItineraryFixtures.facts())
        assertEquals(ItineraryConfig.DEFAULT_MODEL, prompt.model)
        assertEquals("claude-haiku-4-5", prompt.substitutedFrom)
        assertNull(PromptLayerTemplates.prepare(template(listOf(system)), ItineraryFixtures.facts()).substitutedFrom)
        assertNull(PromptLayerTemplates.prepare(template(listOf(system), model = null), ItineraryFixtures.facts()).substitutedFrom)
    }

    @Test
    fun anEmptyUserMessageIsSkipped() {
        // PromptLayer starts a chat template with one; the facts then go as JSON.
        val prompt = PromptLayerTemplates.prepare(template(listOf(system, TemplateMessage("user", "  ", null))), ItineraryFixtures.facts())
        assertTrue(prompt.messages.single().text, prompt.messages.single().text.startsWith("""{"destination":"""))
        // Skipped too, an empty assistant message can't make a prefill.
        val assistant = PromptLayerTemplates.prepare(template(listOf(system, TemplateMessage("user", "Go.", null), TemplateMessage("assistant", "", null))), ItineraryFixtures.facts())
        assertEquals(listOf("user"), assistant.messages.map { it.role })
    }

    @Test
    fun theLiveTemplate() {
        // PromptLayer's answer for `prod` on 2026-11-06 (version 3, ids nulled): a jinja2 system message with the starter
        // prompt, PromptLayer's empty user message, and claude-sonnet-4-6, though the human had set Sonnet 5.5.
        val template = PromptLayerTemplates.parse(ItineraryFixtures.resource("/promptlayer/template_live_v3.json"), "x")
        assertEquals("globehop-itinerary", template.name)
        assertEquals(3, template.version)
        assertEquals("chat", template.type)
        assertEquals(listOf("system", "user"), template.messages.map { it.role })
        assertEquals("jinja2", template.messages[0].format)
        assertEquals("", template.messages[1].text)
        assertEquals("anthropic", template.provider)
        assertEquals(32_000, template.maxTokens)
        // Sonnet 4.6 isn't among the models that take structured outputs, so the human's Sonnet 5.5 takes its place; the
        // empty user message is skipped and the facts go as JSON.
        assertEquals("claude-sonnet-4-6", template.model)
        val prompt = PromptLayerTemplates.prepare(template, ItineraryFixtures.facts())
        assertEquals("claude-sonnet-5-5", prompt.model)
        assertEquals("claude-sonnet-4-6", prompt.substitutedFrom)
        assertTrue(prompt.system, prompt.system.startsWith("You plan relaxed, realistic trips for GlobeHop"))
        assertEquals(32_000, prompt.maxTokens)
        assertTrue(prompt.messages.single().text.startsWith("""{"destination":"""))
    }

    @Test
    fun withoutAUserMessageTheFactsGoAsJson() {
        val prompt = PromptLayerTemplates.prepare(template(listOf(system)), ItineraryFixtures.facts())
        assertEquals("Plan 8 days.", prompt.system)
        val facts = Json.parseToJsonElement(prompt.messages.single().text).jsonObject
        assertEquals("2026-12-09", facts["start_date"]!!.jsonPrimitive.content)
        assertEquals(ItineraryConfig.DEFAULT_MODEL, PromptLayerTemplates.prepare(template(listOf(system), model = null), ItineraryFixtures.facts()).model)
    }

    @Test
    fun theModelSettings() {
        val facts = ItineraryFixtures.facts()
        assertEquals(ItineraryConfig.DEFAULT_MAX_TOKENS, PromptLayerTemplates.prepare(template(listOf(system)), facts).maxTokens)
        assertEquals(ItineraryConfig.MAX_MAX_TOKENS, PromptLayerTemplates.prepare(template(listOf(system), maxTokens = 200_000), facts).maxTokens)
        assertEquals("high", PromptLayerTemplates.prepare(template(listOf(system), effort = "High"), facts).effort)
    }

    @Test
    fun theRules() {
        val user = TemplateMessage("user", "Go.", null)
        assertEquals("no_system", refusal(template(listOf(user))))
        assertEquals("prefill", refusal(template(listOf(system, user, TemplateMessage("assistant", "{", null)))))
        assertEquals("provider", refusal(template(listOf(system), provider = "openai")))
        assertEquals("effort", refusal(template(listOf(system), effort = "turbo")))
        assertEquals("type", refusal(template(listOf(system), type = "completion")))
        assertEquals("role", refusal(template(listOf(system, TemplateMessage("tool", "x", null)))))
        assertEquals("variable:destinaton", refusal(template(listOf(TemplateMessage("system", "Go to {destinaton}.", null)))))
        assertEquals("format", refusal(template(listOf(TemplateMessage("system", "x", "mustache")))))
    }

    @Test
    fun fStrings() {
        val variables = mapOf("days" to "8", "places" to """[{"id":"p1"}]""")
        assertEquals("8 days, {days} and } {", PromptLayerTemplates.render("{days} days, {{days}} and }} {{", "f-string", variables))
        // A brace that isn't a variable stays, and a filled value isn't read again.
        assertEquals("""{ "x": 1 } [{"id":"p1"}]""", PromptLayerTemplates.render("""{ "x": 1 } {places}""", null, variables))
    }

    @Test
    fun jinjaTemplatesTakePlainVariablesOnly() {
        val variables = mapOf("days" to "8", "places" to "[]")
        assertEquals("8 days {single}", PromptLayerTemplates.render("{{ days }} days {single}", "jinja2", variables))
        listOf("{% if days %}x{% endif %}", "{# note #}", "{{ places | tojson }}").forEach { text ->
            assertEquals(text, "jinja", assertThrows(PromptRefused::class.java) { PromptLayerTemplates.render(text, "jinja2", variables) }.detail)
        }
    }

    @Test
    fun aBodyThatIsNotATemplate() {
        assertThrows(IllegalArgumentException::class.java) { PromptLayerTemplates.parse("<html>", "x") }
        assertEquals("no_template", assertThrows(PromptRefused::class.java) { PromptLayerTemplates.parse("""{"success":false}""", "x") }.detail)
        val image = """{"prompt_template":{"type":"chat","messages":[{"role":"user","content":[{"type":"image_url","image_url":{}}]}]}}"""
        assertEquals("content", assertThrows(PromptRefused::class.java) { PromptLayerTemplates.parse(image, "x") }.detail)
        // A plain string content and a template-level format both read.
        val plain = """{"prompt_template":{"type":"chat","template_format":"jinja2","messages":[{"role":"system","content":"Hi {{ days }}"}]}}"""
        val parsed = PromptLayerTemplates.parse(plain, "fallback")
        assertEquals("fallback", parsed.name)
        assertEquals(TemplateMessage("system", "Hi {{ days }}", "jinja2"), parsed.messages.single())
    }
}
