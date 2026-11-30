package com.uaybalam.globehop.core.config

/** Plan my trip (D38): the AI itinerary's limits, Claude's endpoint and its defaults; the prompt is in the app (D60). */
object ItineraryConfig {
    /** The Number of days stepper's range, and a one-way trip's starting value (board 4b). */
    const val MIN_PLAN_DAYS = 1
    const val MAX_PLAN_DAYS = 14
    const val DEFAULT_ONE_WAY_DAYS = 3

    /** The local hour each time of day starts at (TimeOfDay), which puts the landing in its slot. */
    const val EARLY_MORNING_FROM_HOUR = 0
    const val MORNING_FROM_HOUR = 8
    const val LATE_MORNING_FROM_HOUR = 10
    const val MIDDAY_FROM_HOUR = 12
    const val AFTERNOON_FROM_HOUR = 14
    const val EVENING_FROM_HOUR = 18
    const val NIGHT_FROM_HOUR = 21

    /** A day keeps at most this many stops, its pinned flight stops included, so a column fits the window. */
    const val MAX_STOPS_PER_DAY = 5

    /** A stop's title and note are cut at this many characters (code points). */
    const val MAX_TITLE = 60
    const val MAX_NOTE = 40

    /**
     * Undo of a move or a removal (D39) answers this long after the edit: the toast's SavedTripsConfig.UNDO_MS, plus
     * a little for the toast to show.
     */
    const val EDIT_UNDO_WINDOW_MS = 6_000L

    /** How long a plan waits for Things to do's places (cached, fetched or failed) before planning without them. */
    const val PLACES_WAIT_MS = 45_000L

    /**
     * The provider a PromptLayer-format template must name (D38). Since D60 the app fetches no template: Plan my trip's
     * prompt is BundledPlanPrompt, and only Chupi's gate contract (ChatTemplates) still reads the format.
     */
    const val PROMPTLAYER_PROVIDER = "anthropic"

    /** BundledPlanPrompt's version (D60), saved with each plan; PromptLayer's live template was version 3. */
    const val PLAN_PROMPT_VERSION = 4

    /** The Claude Messages API, streamed (claude-api guidance, 2026-11-05). */
    const val CLAUDE_MESSAGES_URL = "https://api.anthropic.com/v1/messages"
    const val ANTHROPIC_VERSION = "2026-10-21"

    /** Server-side refusal fallback: `fallbacks: "default"` behind this beta. */
    const val ANTHROPIC_BETA = "server-side-fallback-2026-07-01"
    const val FALLBACKS = "default"

    /**
     * The model, effort and output limit when the template doesn't say, as BundledPlanPrompt doesn't: the human's model
     * choice (2026-11-06).
     */
    const val DEFAULT_MODEL = "claude-sonnet-5-5"
    const val DEFAULT_EFFORT = "medium"
    const val DEFAULT_MAX_TOKENS = 32_000

    /** Thinking counts against max_tokens, so a template's value is raised to the floor and kept under the cap. */
    const val MIN_MAX_TOKENS = 8_000
    const val MAX_MAX_TOKENS = 64_000

    /** Models that take structured outputs, effort and `fallbacks: "default"`; a template naming another gets DEFAULT_MODEL. */
    val ALLOWED_MODELS = setOf("claude-opus-5-5", "claude-opus-5", "claude-sonnet-5-5", "claude-fable-5-1")
    val EFFORTS = setOf("low", "medium", "high", "xhigh", "max")

    /** Claude's request: connecting, and the longest wait between bytes of the stream (adaptive thinking can be quiet). */
    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 120_000

    /** The one retry: an overload before any text arrived, after this delay. */
    const val MAX_RETRIES = 1
    const val RETRY_DELAY_MS = 2_000L

    /** `filesDir/itineraries/<tripId>.json`. */
    const val ITINERARY_DIR = "itineraries"
}
