package com.uaybalam.worldhop.data.fares

import com.uaybalam.worldhop.core.config.ApiKeyConfig
import com.uaybalam.worldhop.core.keys.KeyCheckOutcome
import com.uaybalam.worldhop.core.keys.KeyCheckResult
import com.uaybalam.worldhop.core.keys.SerpApiAccount
import com.uaybalam.worldhop.data.itinerary.PlannerHttp
import com.uaybalam.worldhop.platform.NetworkGate
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder

/**
 * A SerpApi key's free check (D60): its account page, which isn't a search and says how many are left this month.
 * SerpApi takes the key in the URL, so the URL is never logged; the answer also holds the key and the account's email,
 * so only SerpApiAccount's counts are read from it, and it's never kept, logged or captured.
 */
internal object SerpApiAccountCheck {
    suspend fun check(key: String): KeyCheckOutcome =
        try {
            val url = URL(ApiKeyConfig.SERPAPI_ACCOUNT_URL + API_KEY + URLEncoder.encode(key, Charsets.UTF_8))
            val reply = PlannerHttp.get(url, emptyMap(), NetworkGate.KEY_CHECK, ApiKeyConfig.CONNECT_TIMEOUT_MS, ApiKeyConfig.READ_TIMEOUT_MS)
            SerpApiAccount.classify(reply.code, reply.body)
        } catch (e: SocketTimeoutException) {
            KeyCheckOutcome(KeyCheckResult.BUSY)
        } catch (e: IOException) {
            KeyCheckOutcome(KeyCheckResult.OFFLINE)
        }

    private const val API_KEY = "?api_key="
}
