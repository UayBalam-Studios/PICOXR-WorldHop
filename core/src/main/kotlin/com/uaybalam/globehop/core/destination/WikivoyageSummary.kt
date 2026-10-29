package com.uaybalam.globehop.core.destination

import com.uaybalam.globehop.core.config.DestinationConfig
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.net.URLEncoder

/**
 * A destination's About (FR-41): an article's [title] and [extract], its coordinates when it has them, and its page.
 * [attribution] replaces Wikivoyage's credit, which only debug builds' sample text does.
 */
data class About(
    val title: String,
    val extract: String,
    val lat: Double?,
    val lon: Double?,
    val pageUrl: String?,
    val attribution: String? = null,
)

/**
 * Wikivoyage's REST page summary (D31, FR-41): `https://<lang>.wikivoyage.org/api/rest_v1/page/summary/<title>`, which
 * answered 200 with an extract for San José del Cabo on 2026-10-28. Only a standard article with an extract counts; a
 * disambiguation page or an empty extract reads as none.
 */
object WikivoyageSummary {
    private val json = Json { ignoreUnknownKeys = true }

    /** The device's [language] when Wikivoyage is written in it, else English. */
    fun language(language: String): String =
        language.takeIf { it in DestinationConfig.WIKIVOYAGE_LANGUAGES } ?: DestinationConfig.WIKIVOYAGE_FALLBACK

    fun host(language: String): String = language + DestinationConfig.WIKIVOYAGE_HOST_SUFFIX

    /** The summary's URL for [title]; spaces become underscores, as in Wikivoyage's page names. */
    fun url(language: String, title: String): String =
        "https://" + host(language) + DestinationConfig.WIKIVOYAGE_SUMMARY_PATH +
            URLEncoder.encode(title.trim().replace(' ', '_'), Charsets.UTF_8)

    /**
     * The article in [body], or null when it isn't a standard article with an extract.
     *
     * @throws IllegalArgumentException when [body] isn't a JSON object.
     */
    fun parse(body: String): About? {
        val root =
            runCatching { json.parseToJsonElement(body) as? JsonObject }.getOrNull()
                ?: throw IllegalArgumentException("not a JSON object")
        if (root.string("type") != STANDARD) return null
        val title = root.string("title")?.takeIf { it.isNotBlank() } ?: return null
        val extract = root.string("extract")?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val coordinates = root.obj("coordinates")
        return About(
            title = title,
            extract = extract,
            lat = coordinates?.double("lat"),
            lon = coordinates?.double("lon"),
            pageUrl = root.obj("content_urls")?.obj("desktop")?.string("page"),
        )
    }

    private const val STANDARD = "standard"
}
