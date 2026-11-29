package com.uaybalam.globehop.data.fares

import com.uaybalam.globehop.core.config.FareConfig
import com.uaybalam.globehop.core.fares.FareQuery
import com.uaybalam.globehop.core.fares.SerpApiFlights
import com.uaybalam.globehop.platform.NetworkGate
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

/**
 * SerpApi's Google Flights API over HTTPS (D27): one GET per search, with FareConfig's timeouts. The URL carries
 * [apiKey], so it's never logged; SerpApiFlights.redacted gives a loggable copy.
 */
class SerpApiFareSource(private val apiKey: String) : FareSource {
    override fun fetch(query: FareQuery): FareResponse {
        val url = URL(SerpApiFlights.url(query, apiKey))
        if (!NetworkGate.isOpen(NetworkGate.FARES, url)) return FareResponse.Failed(FareFailure.OFFLINE, NetworkGate.OFFLINE_MODE)
        val connection = url.openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = FareConfig.CONNECT_TIMEOUT_MS
            connection.readTimeout = FareConfig.READ_TIMEOUT_MS
            connection.setRequestProperty("Accept", "application/json")
            val code = connection.responseCode
            val stream = if (code in HTTP_OK_RANGE) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            when {
                code == HttpURLConnection.HTTP_UNAUTHORIZED -> FareResponse.Failed(FareFailure.UNAUTHORIZED)
                code == HTTP_TOO_MANY_REQUESTS -> FareResponse.Failed(FareFailure.RATE_LIMITED)
                code !in HTTP_OK_RANGE -> FareResponse.Failed(FareFailure.HTTP, code.toString())
                else -> {
                    val result = SerpApiFlights.parse(body)
                    val error = result.error
                    if (error != null && result.options.isEmpty()) {
                        FareResponse.Failed(FareFailure.API, error)
                    } else {
                        FareResponse.Ok(result)
                    }
                }
            }
        } catch (e: SocketTimeoutException) {
            FareResponse.Failed(FareFailure.TIMEOUT)
        } catch (e: IOException) {
            FareResponse.Failed(FareFailure.OFFLINE, e.javaClass.simpleName)
        } catch (e: IllegalArgumentException) {
            FareResponse.Failed(FareFailure.PARSE)
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        val HTTP_OK_RANGE = 200..299
        const val HTTP_TOO_MANY_REQUESTS = 429
    }
}
