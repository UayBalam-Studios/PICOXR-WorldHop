package com.uaybalam.globehop.debug

import com.uaybalam.globehop.data.itinerary.PlanCapture
import com.uaybalam.globehop.platform.Clock
import java.io.File
import java.util.concurrent.Executors

/**
 * Debug builds (DBG `plan_capture on`, D38): PromptLayer's and Claude's answers in [dir] (`cacheDir/plan_capture/`), for
 * test fixtures. `template_<code>.json` is the template fetch's body; `stream.txt` is Claude's event stream line by
 * line, and `stream_ms.txt` each line's milliseconds since the request went out; `claude_error_<code>.json` is an error
 * answer. A new request starts the stream files over. Writes run on one background thread, in order. Bodies only: no
 * header or request reaches it.
 */
class FilePlanCapture(private val dir: File, private val clock: Clock) : PlanCapture {
    private val writer = Executors.newSingleThreadExecutor()

    @Volatile private var startMs = 0L

    override fun onTemplate(code: Int, body: String) = write("template_$code.json", body)

    override fun onStreamStart() {
        startMs = clock.elapsedRealtimeMs()
        writer.execute {
            dir.mkdirs()
            File(dir, STREAM).writeText("")
            File(dir, STREAM_MS).writeText("")
        }
    }

    override fun onStreamLine(line: String) {
        val at = clock.elapsedRealtimeMs() - startMs
        writer.execute {
            File(dir, STREAM).appendText(line + "\n")
            File(dir, STREAM_MS).appendText("$at\n")
        }
    }

    override fun onClaudeError(code: Int, body: String) = write("claude_error_$code.json", body)

    private fun write(name: String, body: String) {
        writer.execute {
            dir.mkdirs()
            File(dir, name).writeText(body)
        }
    }

    private companion object {
        const val STREAM = "stream.txt"
        const val STREAM_MS = "stream_ms.txt"
    }
}
