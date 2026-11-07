package com.uaybalam.globehop.data.itinerary

/**
 * Debug builds only (DBG `plan_capture on`, D38): a copy of what PromptLayer and Claude answer, for test fixtures and
 * for reading a live failure. It gets response bodies only, never headers or requests, so no key reaches it. Release
 * builds never set one.
 */
interface PlanCapture {
    /** PromptLayer's answer to the template fetch, whatever its [code]. */
    fun onTemplate(code: Int, body: String)

    /** A Claude request is about to go out; the stream's times count from here. */
    fun onStreamStart()

    /** One line of Claude's event stream, as it arrives. */
    fun onStreamLine(line: String)

    /** Claude's answer when it isn't a stream (an HTTP error). */
    fun onClaudeError(code: Int, body: String)
}
