package com.uaybalam.globehop.data.itinerary

import com.uaybalam.globehop.core.config.ItineraryConfig
import com.uaybalam.globehop.platform.NetworkGate
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

/** One answer: its status, and its body unless it was streamed. */
internal class PlannerReply(val code: Int, val body: String)

/**
 * Plan my trip's HTTPS requests (D38): one POST with ItineraryConfig's timeouts and no redirects, and the keys' free
 * checks (D60): one GET. Cancelling the caller disconnects, so a blocked read ends at once; the IOException that causes
 * is the cancellation's, never a failure. URLs, headers and bodies are never logged: they carry the keys and the trip.
 */
internal object PlannerHttp {
    val OK_RANGE = 200..299

    /**
     * POSTs [body] with [headers]. A 2xx answer goes to [onLine] line by line when it's given (the stream), else it comes
     * back whole; an error answer's body always comes back whole. The blocking work runs on Dispatchers.IO. Network
     * errors throw.
     */
    suspend fun post(
        url: URL,
        headers: Map<String, String>,
        body: String,
        onLine: ((String) -> Unit)? = null,
        kind: String = NetworkGate.PLANNER,
    ): PlannerReply {
        NetworkGate.open(kind, url)
        val connection = url.openConnection() as HttpURLConnection
        try {
            return cancellable(connection) {
                connection.connectTimeout = ItineraryConfig.CONNECT_TIMEOUT_MS
                connection.readTimeout = ItineraryConfig.READ_TIMEOUT_MS
                connection.instanceFollowRedirects = false
                connection.requestMethod = POST
                connection.doOutput = true
                headers.forEach(connection::setRequestProperty)
                val bytes = body.toByteArray(Charsets.UTF_8)
                connection.setFixedLengthStreamingMode(bytes.size)
                connection.outputStream.use { it.write(bytes) }
                val code = connection.responseCode
                if (code in OK_RANGE && onLine != null) {
                    connection.inputStream.bufferedReader(Charsets.UTF_8).useLines { lines -> lines.forEach(onLine) }
                    PlannerReply(code, "")
                } else {
                    val stream = if (code in OK_RANGE) connection.inputStream else connection.errorStream
                    PlannerReply(code, stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty())
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    /**
     * GETs [url] with [headers] and these timeouts (D60's key checks), and returns the answer whole, error or not. The
     * blocking work runs on Dispatchers.IO. Network errors throw, a closed NetworkGate included.
     */
    suspend fun get(url: URL, headers: Map<String, String>, kind: String, connectTimeoutMs: Int, readTimeoutMs: Int): PlannerReply {
        NetworkGate.open(kind, url)
        val connection = url.openConnection() as HttpURLConnection
        try {
            return cancellable(connection) {
                connection.connectTimeout = connectTimeoutMs
                connection.readTimeout = readTimeoutMs
                connection.instanceFollowRedirects = false
                connection.requestMethod = GET
                headers.forEach(connection::setRequestProperty)
                val code = connection.responseCode
                val stream = if (code in OK_RANGE) connection.inputStream else connection.errorStream
                PlannerReply(code, stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty())
            }
        } finally {
            connection.disconnect()
        }
    }

    /**
     * [block] on Dispatchers.IO, given up at once when the caller is cancelled: the connection is closed under it. Its
     * own exceptions come back through the Result, so a cancellation is the only one the await sees.
     */
    private suspend fun <T> cancellable(connection: HttpURLConnection, block: () -> T): T =
        coroutineScope {
            val work = async(Dispatchers.IO) { runCatching(block) }
            try {
                work.await()
            } catch (e: CancellationException) {
                connection.disconnect()
                throw e
            }
        }.getOrThrow()

    private const val POST = "POST"
    private const val GET = "GET"
}
