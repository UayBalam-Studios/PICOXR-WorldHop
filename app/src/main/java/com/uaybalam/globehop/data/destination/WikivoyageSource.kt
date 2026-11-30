package com.uaybalam.globehop.data.destination

import com.uaybalam.globehop.core.config.DestinationConfig
import com.uaybalam.globehop.core.destination.About
import com.uaybalam.globehop.core.destination.WikivoyageSummary
import java.net.HttpURLConnection
import java.net.URL

/**
 * About from Wikivoyage's page summary (D31, FR-41), free and without a key, sent with [userAgent]. A redirect is
 * followed only within the same `<lang>.wikivoyage.org`; one that leaves it fails. A title without an article (404)
 * tries the next one.
 */
class WikivoyageSource(private val userAgent: String) {
    /** The first of [titles] with a standard article in [language]; `Ok(null)` when none has one. Blocking. */
    fun about(language: String, titles: List<String>): DestinationResponse<About?> {
        for (title in titles.filter { it.isNotBlank() }.distinct()) {
            when (val response = DestinationHttp.guarded { summary(language, title) }) {
                is DestinationResponse.Failed -> return response
                is DestinationResponse.Ok -> if (response.value != null) return response
            }
        }
        return DestinationResponse.Ok(null)
    }

    /** One title's summary, following redirects within the same host. */
    private fun summary(language: String, title: String): DestinationResponse<About?> {
        val host = WikivoyageSummary.host(language)
        var url = URL(WikivoyageSummary.url(language, title))
        repeat(MAX_REDIRECTS + 1) {
            val reply = DestinationHttp.get(url, userAgent, DestinationConfig.WIKIVOYAGE_VARIANTS[language])
            when (reply.code) {
                in DestinationHttp.REDIRECT_RANGE -> {
                    val target = reply.location?.let { runCatching { URL(url, it) }.getOrNull() }
                    if (target == null || target.protocol != HTTPS || target.host != host) {
                        return DestinationResponse.Failed(DestinationFailure.REDIRECT, target?.host)
                    }
                    url = target
                }
                HttpURLConnection.HTTP_NOT_FOUND -> return DestinationResponse.Ok(null)
                !in DestinationHttp.OK_RANGE -> return DestinationResponse.Failed(DestinationFailure.HTTP, reply.code.toString())
                else -> return DestinationResponse.Ok(WikivoyageSummary.parse(reply.body))
            }
        }
        return DestinationResponse.Failed(DestinationFailure.REDIRECT, TOO_MANY)
    }

    private companion object {
        const val MAX_REDIRECTS = 3
        const val HTTPS = "https"
        const val TOO_MANY = "too_many"
    }
}
