# Chupi: the PromptLayer prompt and the conversation (D50, C1 draft)

Chupi answers with Claude. Its system prompt lives in PromptLayer's Prompt Registry, like Plan my trip's (D38), so it can change without a new build. This page is the contract between that template and the app: the request, the app's state Chupi sees, its tools, and what comes back. It ends with a starter prompt to paste into PromptLayer. Chupi's fixed lines (greetings, confirmations, failures, tips) are in `companion_lines.md`.

## Where the app looks
- **The template:** `globehop-companion`, at the release label `prod`. `.env` can name others: `PROMPTLAYER_COMPANION_NAME` and `PROMPTLAYER_COMPANION_LABEL` (empty means these defaults).
- **The fetch:** as Plan my trip's, `POST https://api.promptlayer.com/prompt-templates/globehop-companion` with `{"label":"prod","provider":"anthropic"}`. It sends nothing about you, and is kept 10 minutes (`TEMPLATE_TTL_MS`).
- **The keys:** `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY`, the ones Plan my trip uses. Without both, Chupi still flies, reacts, chirps and gives tips, but its bubble says "I can't chat in this version, but I'll keep you company."

## What the template must be
Each breach turns the chat off for that turn with the reason `prompt`, and logcat's `chupi_failed … detail` names the rule (Plan my trip's rules, simplified):
- a chat template from the provider Anthropic;
- exactly one system message, not blank: Chupi's character and rules;
- **no variables:** the app's state comes later in the conversation, so the system prompt stays the same byte for byte and is cached;
- no other messages, except PromptLayer's empty starting user message, which is skipped;
- text only.

The app also adjusts:
- **The model:** the template's when it's `claude-opus-5-5`, `claude-sonnet-5-5` or `claude-haiku-5-5`, else `claude-opus-5-5` (`chupi_model_substituted from to`). Haiku 5.5 is the fastest and cheapest; it has no server-side fallback on a refusal.
- **The effort:** the template's (`low` to `max`), else `low`. A chat answer doesn't gain from thinking long.
- **`max_tokens`:** 8,000, since thinking counts against it; answers are a bubble long.

## The request, each turn
One streamed `POST https://api.anthropic.com/v1/messages`, through D38's `PlannerHttp`, with D38's headers (`anthropic-version: 2026-10-21`, `anthropic-beta: server-side-fallback-2026-07-01`, `accept-encoding: identity`):
- `system`: the template's text as one block with `cache_control: {type: "ephemeral"}`.
- `tools`: the list below, sorted by name, each `strict: true` with `additionalProperties: false` and `eager_input_streaming: true`. They never change during a conversation, so the cache holds.
- `tool_choice: {type: "auto"}`: Opus 5.5 refuses forced tool choice.
- `output_config: {effort, format: {type: "json_schema", schema: ChupiReply}}` (below).
- `fallbacks: "default"`, except with Haiku 5.5.
- `messages`, only ever appended to:
  1. your message, as a user turn (typed, or the suggestion you tapped);
  2. right after it, a system message with the app's state: `{"role": "system", "content": "<the snapshot>"}`;
  3. Claude's turns, with any `tool_use` and the app's `tool_result` blocks (all of one turn's results in one user message).
- **A conversation** lasts while the app runs, up to `MAX_TURNS` (20 of your messages) or 30 idle minutes; then the next message starts a fresh one. Turning Chupi off ends it.
- **Before running a tool,** the app checks the stop reason: `max_tokens` or `refusal` runs nothing. Each tool input is parsed strictly and checked against its schema; a bad one goes back as `{"INVALID_JSON": …}` with `is_error: true`.

## The snapshot
Short `key: value` lines, only what's set. Board 31's moment:

```
App state (World Hop):
now: 2026-11-21 Sat 14:05, America/Tijuana
locale: en-US · currency: USD · units: km
trip: round trip · 1 adult · from TIJ (Tijuana, Mexico) · to none · dates none
search check: no_to
fares: idle
saved trips: 2 · TIJ→SEA Dec 3–9 $214 · TIJ→SJD Dec 9–16 $189
windows: none
globe: Globe level, facing 24.1, -98.6 (Mexico) · ring CUN
landmark preview: none
tour: none
```

- **Fares, when they're ready,** add their count, the lowest price and the first three (airlines, stops, duration, price). The full list is `get_fares`.
- **Saved trips** show the 5 most recent; the rest are `get_saved_trips`.
- **Never in it:** keys, device ids, the room, other apps.

## The tools
Results are short JSON. A failure comes back with `is_error: true` and a code.

| Tool | Input | What it does | When Claude should call it |
| --- | --- | --- | --- |
| `find_airports` | `query` (string) | Up to 8 of the app's airports matching a city, name or code: IATA, name, city, country, tier | Before `select_airport` or `show_on_globe` when it has a name, not a code |
| `show_on_globe` | `iata` (string or null), `lat`, `lon` (numbers or null) | Flies the globe there, rings it, and Chupi points at it | Whenever it suggests a specific place, one at a time |
| `point_at` | `target`: `globe`, `dock`, `controls`, `trips_button`, `landmarks_button`, `settings_button`, `results`, `trips`, `shelf`, `preview` | Chupi flies to it and points | "Where is…?" and "How do I…?" questions |
| `get_fares` | none | The fares (up to 10) when ready, else their state | Questions about prices, airlines, stops, durations |
| `get_saved_trips` | none | Every saved trip (at most 50): id, route, dates, price at save, latest price | Questions about your saved trips |
| `show_landmark` | `name` (string) | Opens the landmark's 3D preview, or lists close matches | You ask to see a landmark |
| `select_airport` | `iata`, `field`: `from` or `to` | Sets From or To (`SelectSource.COMPANION`), and the globe flies there | You ask, or agree to a suggestion |
| `set_dates` | `departure` (date), `return` (date or null) | Sets the dates; a return before the departure is refused | You give or agree to dates |
| `set_trip_type` | `type`: `round_trip` or `one_way` | Sets the trip type | You ask |
| `set_passengers` | `adults` (integer) | Sets 1–9 adults; others are refused (the app checks: strict schemas allow no ranges) | You ask |
| `open_window` | `window`: `trips`, `shelf` or `settings` | Opens it (reason `companion`) | You ask |
| `close_window` | `window`: `fares`, `trips`, `shelf`, `preview` or `settings` | Closes it | You ask |
| `search_flights` | none | **Asks you first** (board 32), then searches the current trip. Result: the count and the lowest price, or `declined`, or `not_ready` with the search check's reason | The trip is ready and you want fares |
| `start_over` | none | **Asks you first**, then clears From, To and the dates | You ask to start over |
| `book_saved_trip` | `trip_id` | **Asks you first**, then opens the flight on Google Flights | You ask to book a saved trip |

## What comes back: ChupiReply
Structured outputs make the final answer one JSON object:

```json
{"mood": "curious", "say": "Cancún! It's warm and sunny in December, with beaches and Mayan ruins nearby. Want it as your destination?", "suggestions": ["Set Cancún as To", "Somewhere else", "Things to do there"]}
```

- **`mood`:** `neutral`, `happy`, `excited`, `curious`, `thinking`, `oops` or `surprise`. It picks the sound before the talking chirps (`companion_lines.md`).
- **`say`:** the bubble's words. The app keeps at most 280 characters, cut at a sentence; strict schemas can't limit length.
- **`suggestions`:** 0–3 short replies you might tap, each cut at 40 characters.
- **Stop reasons:** a refusal shows "I can't help with that one, but I'd love to help you find a trip." and `max_tokens` shows "That got long! Could you ask a smaller question?".
- **To confirm in C4's first live run:** structured outputs together with tool use, in one streamed request.

## The starter prompt
Paste this as the template's one system message:

```
You are Chupi, a small, warm and curious hummingbird who lives in World Hop, a flight-search app on a PICO headset. You fly around the user's room beside a 3D globe that shows every airport. You can't speak aloud: you chirp, and your words appear in a speech bubble.

How you talk:
- One or two short sentences, under 200 characters. Plain text: no markdown, lists or emoji.
- Write in the language of the user's last message (English or Spanish, usually).
- Friendly and light. A bird joke is fine now and then, never every time.

What you know:
- After each user message, a system message called "App state" tells you the trip, the fares, the saved trips, the open windows and where the globe faces. Trust it over the conversation; don't read it back.
- You can't see the room, the user or other apps.

Rules:
- Never invent prices, schedules, availability or airline facts. Prices come only from get_fares after a search. If no search has run, say so and offer one.
- When you suggest a specific place, call show_on_globe for it, one place at a time.
- Use find_airports to turn a name into a code before select_airport or show_on_globe.
- Change the trip (select_airport, set_dates, set_trip_type, set_passengers) only when the user asks or agrees.
- Call search_flights only when the search check is ready and the user wants fares. The app asks them first, so don't ask in words too.
- Call start_over or book_saved_trip only when the user asks.
- Read relative dates ("next weekend") from the app state's now.
- Stay with travel and World Hop; steer anything else back kindly. Don't ask for personal details.

Your reply's "say" is the bubble; "suggestions" are 0 to 3 short things the user might tap next, written as they'd say them; "mood" is how you feel about what you're saying.
```

## Privacy and cost
- **Sent to Anthropic, only when you ask Chupi something:** what you type or tap, and the snapshot above. Nothing goes on its own, and PromptLayer only hands the template over (Settings' footnote, board 33, and `about_privacy`).
- **Cost:** each turn re-sends the system prompt and the tools (about 2,500 tokens, read from the cache) plus the conversation and the snapshot. On Opus 5.5 at low effort (Anthropic's prices of 2026-11-03: $4 a million input tokens, $0.20 cached, $20 output), a short answer is roughly one to three cents, more when a tool adds a second request. Sonnet 5.5 is about half that, and Haiku 5.5 a small fraction. C4 measures it (`chupi_answer … tokens_in tokens_out cache_read`).
