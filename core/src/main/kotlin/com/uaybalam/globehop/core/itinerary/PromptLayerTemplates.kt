package com.uaybalam.globehop.core.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.destination.array
import com.uaybalam.globehop.core.destination.int
import com.uaybalam.globehop.core.destination.obj
import com.uaybalam.globehop.core.destination.string
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.Locale

/** One message of a PromptLayer template: its [role], its text, and its `template_format` ([format], null = f-string). */
data class TemplateMessage(val role: String, val text: String, val format: String?)

/**
 * A PromptLayer prompt template as fetched (D38): its [messages], still unfilled, and the model settings its metadata
 * names. [type] is `chat` for a chat template.
 */
data class PromptTemplate(
    val name: String,
    val version: Int?,
    val type: String?,
    val messages: List<TemplateMessage>,
    val provider: String?,
    val model: String?,
    val maxTokens: Int?,
    val effort: String?,
)

/**
 * One plan's request, ready for Claude: the template filled in and its settings checked. [substitutedFrom] is the
 * template's model when the app used DEFAULT_MODEL in its place.
 */
data class PlanPrompt(
    val model: String,
    val maxTokens: Int,
    val effort: String,
    val system: String,
    val messages: List<PromptMessage>,
    val promptVersion: Int?,
    val substitutedFrom: String? = null,
)

data class PromptMessage(val role: String, val text: String)

/** A template the app can't use (the `prompt` failure): [detail] says why, as `no_system`, `prefill`, `model`… */
class PromptRefused(val detail: String) : IllegalArgumentException(detail)

/**
 * PromptLayer's Prompt Registry (D38; docs read 2026-11-05, reference/templates-get): the template fetch, and the
 * template filled in on the device. No trip data goes to PromptLayer: the request sends only the label and the
 * provider, and [prepare] fills the variables here.
 */
object PromptLayerTemplates {
    private val json = Json { ignoreUnknownKeys = true }
    private val F_STRING_TOKEN = Regex("""\{\{|\}\}|\{([A-Za-z_][A-Za-z0-9_]*)\}""")
    private val JINJA_VARIABLE = Regex("""\{\{\s*([A-Za-z_][A-Za-z0-9_]*)\s*\}\}""")
    private val JINJA_STATEMENT = Regex("""\{[%#]""")

    /** The template's URL: [name] is one path segment, percent-encoded. */
    fun url(name: String): String = ItineraryConfig.PROMPTLAYER_TEMPLATE_URL + pathSegment(name)

    /** The request headers, [apiKey] included. */
    fun headers(apiKey: String): Map<String, String> =
        linkedMapOf(API_KEY_HEADER to apiKey, CONTENT_TYPE to JSON_TYPE, ACCEPT to JSON_TYPE)

    /** `{"label": [label], "provider": "anthropic"}`; a blank label asks for the latest version. */
    fun body(label: String): String =
        buildJsonObject {
            if (label.isNotBlank()) put(LABEL, label)
            put(PROVIDER, ItineraryConfig.PROMPTLAYER_PROVIDER)
        }.toString()

    /**
     * The template in the response [body]; [name] stands in when the response doesn't say. `llm_kwargs` is ignored:
     * PromptLayer says its shape may change.
     *
     * @throws IllegalArgumentException when [body] isn't a template (a [PromptRefused] when a message can't be read).
     */
    fun parse(body: String, name: String): PromptTemplate {
        val root =
            runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull()
                ?: throw IllegalArgumentException("not a JSON object")
        val template = root.obj(PROMPT_TEMPLATE) ?: throw PromptRefused(DETAIL_NO_TEMPLATE)
        val model = root.obj(METADATA)?.obj(MODEL)
        val parameters = model?.obj(PARAMETERS)
        val defaultFormat = template.string(TEMPLATE_FORMAT)
        return PromptTemplate(
            name = root.string(PROMPT_NAME) ?: name,
            version = root.int(VERSION),
            type = template.string(TYPE),
            messages = template.array(MESSAGES).map { message(it, defaultFormat) },
            provider = model?.string(PROVIDER),
            model = model?.string(NAME),
            maxTokens = parameters?.int(MAX_TOKENS),
            effort = parameters?.string(EFFORT) ?: parameters?.obj(OUTPUT_CONFIG)?.string(EFFORT),
        )
    }

    /**
     * [template] filled in with [facts] and checked: a chat template for Anthropic, its model when that's one of
     * ALLOWED_MODELS, else DEFAULT_MODEL (the human's choice; PromptLayer served `claude-sonnet-4-6` for a template set to
     * Sonnet 5.5, 2026-11-06), a known effort (DEFAULT_EFFORT when none), max_tokens within MIN_MAX_TOKENS..MAX_MAX_TOKENS
     * (DEFAULT_MAX_TOKENS when none), a system message, and no assistant message last (a prefill, which structured
     * outputs reject). A user or assistant message that's empty once filled in is skipped: PromptLayer starts every chat
     * template with an empty user message (seen live, 2026-11-06). Without a user message, the facts go as JSON.
     *
     * @throws PromptRefused when the template breaks a rule.
     */
    fun prepare(template: PromptTemplate, facts: PlanFacts): PlanPrompt {
        if (template.type != null && template.type != CHAT) throw PromptRefused(DETAIL_TYPE)
        if (template.provider != null && template.provider != ItineraryConfig.PROMPTLAYER_PROVIDER) throw PromptRefused(DETAIL_PROVIDER)
        val named = template.model?.takeIf { it.isNotBlank() }
        val model = named?.takeIf { it in ItineraryConfig.ALLOWED_MODELS } ?: ItineraryConfig.DEFAULT_MODEL
        val effort = template.effort?.lowercase(Locale.ROOT) ?: ItineraryConfig.DEFAULT_EFFORT
        if (effort !in ItineraryConfig.EFFORTS) throw PromptRefused(DETAIL_EFFORT)
        val maxTokens =
            (template.maxTokens ?: ItineraryConfig.DEFAULT_MAX_TOKENS).coerceIn(ItineraryConfig.MIN_MAX_TOKENS, ItineraryConfig.MAX_MAX_TOKENS)
        val variables = facts.variables()
        val system = mutableListOf<String>()
        val turns = mutableListOf<PromptMessage>()
        for (message in template.messages) {
            val text = render(message.text, message.format, variables).trim()
            when (message.role) {
                SYSTEM -> system += text
                USER, ASSISTANT -> if (text.isNotEmpty()) turns += PromptMessage(message.role, text)
                else -> throw PromptRefused(DETAIL_ROLE)
            }
        }
        val systemText = system.filter { it.isNotEmpty() }.joinToString(PARAGRAPH)
        if (systemText.isEmpty()) throw PromptRefused(DETAIL_NO_SYSTEM)
        if (turns.lastOrNull()?.role == ASSISTANT) throw PromptRefused(DETAIL_PREFILL)
        val messages = turns.ifEmpty { listOf(PromptMessage(USER, facts.factsJson())) }
        return PlanPrompt(model, maxTokens, effort, systemText, messages, template.version, substitutedFrom = named?.takeIf { it != model })
    }

    /**
     * [text] with [variables] filled in. f-string (the default): `{name}`, with `{{` and `}}` for literal braces; any
     * other brace stays. jinja2: only plain `{{ name }}`; statements, comments and filters are refused.
     *
     * @throws PromptRefused for an unknown variable (`variable:<name>`), an unknown format or a jinja2 construct.
     */
    fun render(text: String, format: String?, variables: Map<String, String>): String =
        when (format ?: F_STRING) {
            F_STRING -> F_STRING_TOKEN.replace(text) { match ->
                when (match.value) {
                    "{{" -> "{"
                    "}}" -> "}"
                    else -> lookUp(match.groupValues[1], variables)
                }
            }
            JINJA2 -> {
                // Only plain variables: a statement, a comment, a filter ("{{ places | tojson }}") or a stray "{{" is refused.
                if (JINJA_STATEMENT.containsMatchIn(text) || JINJA_VARIABLE_START in JINJA_VARIABLE.replace(text, "")) {
                    throw PromptRefused(DETAIL_JINJA)
                }
                JINJA_VARIABLE.replace(text) { match -> lookUp(match.groupValues[1], variables) }
            }
            else -> throw PromptRefused(DETAIL_FORMAT)
        }

    private fun lookUp(name: String, variables: Map<String, String>): String =
        variables[name] ?: throw PromptRefused(DETAIL_VARIABLE + name)

    private fun message(element: JsonElement, defaultFormat: String?): TemplateMessage {
        val message = element as? JsonObject ?: throw PromptRefused(DETAIL_MESSAGE)
        val role = message.string(ROLE) ?: throw PromptRefused(DETAIL_ROLE)
        val text =
            when (val content = message[CONTENT]) {
                is JsonPrimitive -> content.takeIf { it.isString }?.content
                is JsonArray -> content.map(::textOf).joinToString(LINE)
                else -> null
            } ?: throw PromptRefused(DETAIL_CONTENT)
        return TemplateMessage(role, text, message.string(TEMPLATE_FORMAT) ?: defaultFormat)
    }

    private fun textOf(block: JsonElement): String {
        val part = block as? JsonObject ?: throw PromptRefused(DETAIL_CONTENT)
        if (part.string(TYPE) != TEXT) throw PromptRefused(DETAIL_CONTENT)
        return part.string(TEXT) ?: throw PromptRefused(DETAIL_CONTENT)
    }

    /** RFC 3986: unreserved characters stay, every other byte of the UTF-8 is %XX. */
    private fun pathSegment(name: String): String =
        buildString {
            for (byte in name.toByteArray(Charsets.UTF_8)) {
                val value = byte.toInt() and BYTE_MASK
                val char = value.toChar()
                if (char in 'A'..'Z' || char in 'a'..'z' || char in '0'..'9' || char in UNRESERVED_MARKS) {
                    append(char)
                } else {
                    append(String.format(Locale.ROOT, "%%%02X", value))
                }
            }
        }

    private const val BYTE_MASK = 0xFF
    private const val UNRESERVED_MARKS = "-._~"
    private const val API_KEY_HEADER = "X-API-KEY"
    private const val CONTENT_TYPE = "Content-Type"
    private const val ACCEPT = "Accept"
    private const val JSON_TYPE = "application/json"

    private const val LABEL = "label"
    private const val PROVIDER = "provider"
    private const val PROMPT_NAME = "prompt_name"
    private const val PROMPT_TEMPLATE = "prompt_template"
    private const val METADATA = "metadata"
    private const val MODEL = "model"
    private const val NAME = "name"
    private const val PARAMETERS = "parameters"
    private const val MAX_TOKENS = "max_tokens"
    private const val EFFORT = "effort"
    private const val OUTPUT_CONFIG = "output_config"
    private const val VERSION = "version"
    private const val TYPE = "type"
    private const val MESSAGES = "messages"
    private const val ROLE = "role"
    private const val CONTENT = "content"
    private const val TEXT = "text"
    private const val TEMPLATE_FORMAT = "template_format"

    private const val CHAT = "chat"
    private const val SYSTEM = "system"
    private const val USER = "user"
    private const val ASSISTANT = "assistant"
    private const val F_STRING = "f-string"
    private const val JINJA2 = "jinja2"
    private const val JINJA_VARIABLE_START = "{{"
    private const val PARAGRAPH = "\n\n"
    private const val LINE = "\n"

    private const val DETAIL_NO_TEMPLATE = "no_template"
    private const val DETAIL_TYPE = "type"
    private const val DETAIL_PROVIDER = "provider"
    private const val DETAIL_EFFORT = "effort"
    private const val DETAIL_ROLE = "role"
    private const val DETAIL_MESSAGE = "message"
    private const val DETAIL_CONTENT = "content"
    private const val DETAIL_NO_SYSTEM = "no_system"
    private const val DETAIL_PREFILL = "prefill"
    private const val DETAIL_FORMAT = "format"
    private const val DETAIL_JINJA = "jinja"
    private const val DETAIL_VARIABLE = "variable:"
}
