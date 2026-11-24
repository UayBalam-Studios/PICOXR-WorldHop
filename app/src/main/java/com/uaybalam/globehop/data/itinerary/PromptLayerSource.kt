package com.uaybalam.globehop.data.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.core.itinerary.PlanFailure
import com.uaybalam.globehop.core.itinerary.PlanFailures
import com.uaybalam.globehop.core.itinerary.PromptLayerTemplates
import com.uaybalam.globehop.core.itinerary.PromptRefused
import com.uaybalam.globehop.core.itinerary.PromptTemplate
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URL

/** A template fetch: the template, or why there's none. */
sealed interface TemplateFetch {
    data class Ok(val template: PromptTemplate) : TemplateFetch

    data class Failed(val failure: PlanFailure, val detail: String?) : TemplateFetch
}

/**
 * A prompt from PromptLayer's Prompt Registry (D38; Chupi's too, C4): template [name] at release [label], fetched with
 * [apiKey] and kept in memory for TEMPLATE_TTL_MS, so a fetch serves the next requests too. The request carries no
 * trip data. Logs [event] (`plan_prompt_loaded`, or Chupi's `chupi_prompt_loaded`). Debug builds can copy the answer
 * to [capture].
 */
class PromptLayerSource(
    private val apiKey: String,
    private val name: String,
    private val label: String,
    private val clock: Clock,
    private val capture: () -> PlanCapture? = { null },
    private val event: String = "plan_prompt_loaded",
) {
    private val lock = Mutex()
    private var kept: PromptTemplate? = null
    private var keptAtMs = 0L

    suspend fun template(): TemplateFetch =
        lock.withLock {
            val startMs = clock.uptimeMs()
            kept?.takeIf { startMs - keptAtMs < ItineraryConfig.TEMPLATE_TTL_MS }?.let { template ->
                loaded(template, startMs, cached = true)
                return TemplateFetch.Ok(template)
            }
            try {
                val reply = PlannerHttp.post(URL(PromptLayerTemplates.url(name)), PromptLayerTemplates.headers(apiKey), PromptLayerTemplates.body(label))
                capture()?.onTemplate(reply.code, reply.body)
                if (reply.code !in PlannerHttp.OK_RANGE) return TemplateFetch.Failed(PlanFailures.promptLayer(reply.code), reply.code.toString())
                val template = PromptLayerTemplates.parse(reply.body, name)
                kept = template
                keptAtMs = clock.uptimeMs()
                loaded(template, startMs, cached = false)
                TemplateFetch.Ok(template)
            } catch (e: SocketTimeoutException) {
                TemplateFetch.Failed(PlanFailure.TIMEOUT, null)
            } catch (e: IOException) {
                TemplateFetch.Failed(PlanFailure.OFFLINE, e.javaClass.simpleName)
            } catch (e: PromptRefused) {
                TemplateFetch.Failed(PlanFailure.PROMPT, e.detail)
            } catch (e: IllegalArgumentException) {
                TemplateFetch.Failed(PlanFailure.PROMPT, DETAIL_NOT_JSON)
            }
        }

    /** The kept template goes, so the next plan fetches it again: after the template broke a rule, it may be fixed. */
    fun forget() {
        kept = null
    }

    private fun loaded(template: PromptTemplate, startMs: Long, cached: Boolean) {
        GhLog.evt(
            event,
            "name" to template.name,
            "label" to label,
            "version" to template.version,
            "ms" to clock.uptimeMs() - startMs,
            "cached" to cached,
        )
    }

    private companion object {
        const val DETAIL_NOT_JSON = "not_json"
    }
}
