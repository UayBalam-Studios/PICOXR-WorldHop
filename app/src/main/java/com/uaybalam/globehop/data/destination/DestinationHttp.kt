package com.uaybalam.globehop.data.destination

import com.uaybalam.globehop.core.config.FareConfig
import com.uaybalam.globehop.platform.NetworkGate
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

/** One response: its status, its body, and where a redirect points. */
internal class Reply(val code: Int, val body: String, val location: String?)

/** D31's HTTPS requests: FareConfig's timeouts, `Accept: application/json`, and no redirects followed for them. */
internal object DestinationHttp {
    val OK_RANGE = 200..299
    val REDIRECT_RANGE = 300..399
    const val TOO_MANY_REQUESTS = 429

    /** One GET, sent with [userAgent] and [acceptLanguage] when given. Network errors throw; [guarded] turns them into failures. */
    fun get(url: URL, userAgent: String?, acceptLanguage: String? = null): Reply {
        NetworkGate.open(NetworkGate.DESTINATION, url)
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = FareConfig.CONNECT_TIMEOUT_MS
            connection.readTimeout = FareConfig.READ_TIMEOUT_MS
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            userAgent?.let { connection.setRequestProperty("User-Agent", it) }
            acceptLanguage?.let { connection.setRequestProperty("Accept-Language", it) }
            val code = connection.responseCode
            val stream = if (code in OK_RANGE) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            return Reply(code, body, connection.getHeaderField("Location"))
        } finally {
            connection.disconnect()
        }
    }

    /** [block]'s answer, with timeouts, network errors and bodies that aren't JSON as failures. */
    inline fun <T> guarded(block: () -> DestinationResponse<T>): DestinationResponse<T> =
        try {
            block()
        } catch (e: SocketTimeoutException) {
            DestinationResponse.Failed(DestinationFailure.TIMEOUT)
        } catch (e: IOException) {
            DestinationResponse.Failed(DestinationFailure.OFFLINE, e.javaClass.simpleName)
        } catch (e: IllegalArgumentException) {
            DestinationResponse.Failed(DestinationFailure.PARSE)
        }
}
