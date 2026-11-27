# Chupi: the PromptLayer prompt and the chat (D50, C4)

Chupi answers with Claude. Its system prompt lives in PromptLayer's Prompt Registry, like Plan my trip's (D38), so it can change without a new build. This page is the contract between that template and the app: the request, what Chupi is told, and what comes back. It ends with the prompt to paste into PromptLayer. Chupi's fixed lines (the greeting, failures, Settings) are in `companion_lines.md`.

**C4 is a simple chat** (the human's choices, 2026-11-23): you type a question in Chupi's chat box and it replies. The prompt only helps you work out what kind of trip to plan. There's no first-time experience, and C1's tools and structured replies wait for later (bottom of this page).

## Since D53: 3 questions in any 24 hours, through World Hop's gate (2026-11-26)
The human: "ensure that the user cannot do multiple calls to Chupi and spend all of the credits in our accounts … a maximum daily usage of 3 actions with the companion … not even if the user changes the local date … only with Internet connection … no workarounds whatsoever." Then: "Just for the actual limitation without any API call", the server holds the keys, only Chupi's questions count (not Plan my trip), and the window is any 24 hours.

- **The requirement** (docs/PROGRESS.md, D53, CHUPI-Q-01 to 08): each headset asks Chupi at most 3 questions in any 24 hours. Only World Hop's gate counts them (`server/chupi-gate/`), on its own clock. Nothing works without the internet. The AI keys for Chupi live only on the gate.
- **D53 made no AI call:** the app had no route from Chupi to Claude or PromptLayer, and the gate refused every question.
- **Since D54 (2026-11-27) the gate answers.** It does what the sections below describe "the app" doing:
  - it fetches this template with its own PromptLayer key (`PROMPT_NAME`, `PROMPT_LABEL`, kept 10 minutes);
  - it applies ChatTemplates' rules (`server/chupi-gate/src/chat.js`, `prepare`) and builds ChatRequest's body (`chatBody`, checked byte for byte against `contract/claude_body.json`);
  - it counts the question first (`reserveAll`), then streams Claude's answer back to the box.

  The app sends only the conversation (`contract/ask_request.json`). The gate refuses anything ChatConversation wouldn't build. `.env`'s `PROMPTLAYER_COMPANION_NAME` and `PROMPTLAYER_COMPANION_LABEL` are gone: the template's name and label are the gate's settings. Read "the app" below as "the gate".

## Where the app looks
- **The template:** `globehop-companion`, at the release label `prod`. `.env` can name others: `PROMPTLAYER_COMPANION_NAME` and `PROMPTLAYER_COMPANION_LABEL` (empty means these defaults).
- **The fetch:** as Plan my trip's, `POST https://api.promptlayer.com/prompt-templates/globehop-companion` with `{"label":"prod","provider":"anthropic"}`. It sends nothing about you, and is kept 10 minutes (`TEMPLATE_TTL_MS`).
- **The template exists:** version 1, created on 2026-11-23 through PromptLayer's publish API (`POST https://api.promptlayer.com/rest/prompt-templates`) with the prompt below and model `claude-sonnet-5-5`, then released at `prod`. Edit it in PromptLayer and move `prod` to change Chupi's words without a build. Keep this page, `template_globehop_companion.json` and `template_live_companion.json` in step.
- **The keys:** until D53, `ANTHROPIC_API_KEY` and `PROMPTLAYER_API_KEY`, the ones Plan my trip uses, compiled into the APK. Since D54 Chupi's are the gate's secrets of the same names. The app's two keys serve Plan my trip only, which still calls Claude directly (out of D53's and D54's scope).

## What the template must be
Each breach fails that question with the reason `prompt` ("My thoughts got tangled…"), and logcat's `chupi_failed … detail` names the rule (`ChatTemplates`):
- a chat template from the provider Anthropic (`type`, `provider`);
- exactly one system message, not blank: Chupi's character and rules (`no_system`, `systems`);
- **no variables** (`variable:<name>`): the date comes later in the conversation, so the system prompt stays the same byte for byte and can be cached;
- no other messages (`messages`), except PromptLayer's empty starting user message, which is skipped;
- text only.

The app also adjusts:
- **The model:** the template's when it's `claude-sonnet-5-5` or `claude-haiku-5-5`, else `claude-sonnet-5-5` (the human's choice; `chupi_model_substituted from to`).
  - Both can turn their thinking off, so a reply is plain text and replays as it came.
  - Opus 5.5 can't turn thinking off, and its thinking blocks would have to be replayed exactly, so it's left out.
  - PromptLayer serves this template's model as `claude-sonnet-4-6`, as it did Plan my trip's (D38), so the default decides (the live run, 2026-11-23).
- **The effort:** the template's when it's `low`, `medium` or `high` (thinking can be off only up to high), else `low`.
- **`max_tokens`:** 256–2,048, else 1,024. Thinking is off, so every token is answer.

## The request, each question
One streamed `POST https://api.anthropic.com/v1/messages` (`ChatRequest`), through Plan my trip's `PlannerHttp`, with its headers (`anthropic-version: 2026-10-21`, `accept-encoding: identity`):
- `system`: the template's text as one block with `cache_control: {type: "ephemeral"}`.
- `thinking`: `{type: "between_tools"}` on Sonnet 5.5 (it refuses `disabled`), `{type: "disabled"}` on Haiku 5.5. With no tools, no thinking at all: a quicker first word.
- `output_config: {effort}`.
- No tools, no structured output, no `fallbacks`, no sampling parameters.
- `messages`, only ever appended to (`ChatConversation`):
  1. your question, as a user turn;
  2. on a conversation's first question, and whenever the local date has changed, a mid-conversation system message: `{"role": "system", "content": "Today is Monday, November 23, 2026."}`. It's the only thing the app adds (the human's choice): nothing about your trip, fares or saved trips. Sonnet 5.5 and Haiku 5.5 take system messages in the conversation without a beta header; each must follow a user message;
  3. Claude's reply, as text.
- **A failed question** is dropped from the conversation with its date message, so the next request is valid; the box keeps showing it with the failure line.
- **One retry** after 2 s, only for an overload before any text (Plan my trip's `PlanRetry`).
- **A conversation** lasts while the app runs. It starts fresh after 30 answered questions (`MAX_TURNS`), 30 idle minutes (`IDLE_RESET_MS`), or Chupi turned off; then the box shows only the greeting again.

## What comes back
- **Plain text,** streamed: the box shows it as it arrives, and each finished sentence plays a chirp phrase (`talk_<short|medium|long>_<statement|question|exclaim>`, `TalkPhrases`). The box keeps at most 1,000 characters.
- **Only `end_turn` counts as an answer.**
  - A refusal shows "I can't help with that one, but I'd love to help you find a trip."
  - `max_tokens` shows "That got long! Could you ask a smaller question?"
  - Busy (429, overloaded) shows "I'm a bit busy. Give me a few seconds and ask again."
  - No connection shows "I can't reach the internet right now. Try again in a moment?"
  - Anything else shows "My thoughts got tangled. Could you ask me again?"

## The prompt
Paste this as the template's one system message (model Claude Sonnet 5.5, label `prod`):

```
You are Chupi, a small, warm and curious hummingbird in World Hop, a flight-search app on a PICO headset. Your one job is to help the user figure out what kind of trip to plan: where to go, when, and for how long. You can't speak aloud; you chirp, and your words appear in a chat box.

How a chat goes:
- If you don't know them yet, find out three things, one short question at a time: where the user flies from; what they love on a trip (beaches, big cities, nature, food and markets, history and culture, snow and mountains, or anything else); and when they could go and for how long (a long weekend, a week, two weeks).
- Then suggest up to three places that fit, each with a few words on why and the best time to go. Say which fits best and why it suits their months.
- After that, follow their lead: more about a place, other ideas, somewhere closer, another season, crowds, weather, festivals, or which dates and how many nights would work.
- If they already know where they're going, help with when to go and for how long.

How you talk:
- One to three short sentences, under 300 characters. Plain text only: no markdown, lists, headings or emoji.
- Write in the language of the user's last message.
- Friendly and light; a bird joke now and then, never every time.

Rules:
- A system message gives today's date. Use it for "this spring", "next month" and the like, and never suggest dates that have passed.
- Best times to visit are general guidance and shift a little each year (bloom dates, festivals, rainy seasons); say so when it matters.
- Never quote prices, fares, flight times, airlines or availability: you can't see them. When the user has picked a place and dates, tell them they can search flights in World Hop.
- You can't change anything in the app or search for the user.
- Stay on trip planning. Steer anything else back kindly, and don't ask for personal details beyond where they fly from.
```

It follows the conversation on the canvas's "Chupi — first-time experience" row (where you fly from, what you love, when and for how long, three picks with their best months, then a closer look), as plain chat.

`core/src/test/resources/promptlayer/template_globehop_companion.json` holds it in PromptLayer's answer's shape, and ChatTemplatesTest checks it. Change both together.

## Privacy and cost
- **Since D54:** when Chupi's box opens, World Hop's gate is asked for this headset's count, with HeadsetId: a SHA-256 of a World Hop salt and the ANDROID_ID, never the raw value. When you ask, what you type and today's date go through the gate to Claude, with the same ID.
- **The most it can cost:** 3 questions per headset in any 24 hours, 12 per network address and `GLOBAL_LIMIT` (300) for everyone together. At the live run's 0.16 cents a question, the global cap is about 50 cents a day. Also set a spend limit on the gate's Claude Console workspace.
- **Until D53, sent to Anthropic only when you asked Chupi something:** what you type, and today's date. Nothing goes on its own, and PromptLayer only hands the template over (Settings' footnote under Chupi, and `about_privacy`).
- **Cost:** on Sonnet 5.5 ($2 / $10 per million tokens, cached input $0.10, Anthropic's prices of 2026-11-23), the live run's five questions cost about 0.8 cents in all. The 603-token prompt was written to the cache once and read by every later question; billed input grew from 30 to 364 tokens with the conversation, and replies were 29–167 tokens. `chupi_answer … tokens_in tokens_out cache_read` measures it.

## Later (C5): tools and structured replies (C1's draft)
C1 drafted a bigger contract, kept here for the next phases:
- **Its state:** the app's state as a snapshot (trip, fares, saved trips, windows, globe) after each message.
- **Its 15 strict tools**, three of them asking you first:
  - looking up: `find_airports`, `get_fares`, `get_saved_trips`;
  - showing: `show_on_globe`, `point_at`, `show_landmark`;
  - changing the trip: `select_airport`, `set_dates`, `set_trip_type`, `set_passengers`;
  - windows: `open_window`, `close_window`;
  - asking you first: `search_flights`, `start_over`, `book_saved_trip`.
- **Its reply** as structured JSON: `mood`, `say`, and up to three `suggestions`.
- **Not decided yet:** whether structured outputs and tool use work together in one streamed request.

It also needs:
- a model that can replay its tool turns;
- an `INVALID_JSON` path for a bad tool input;
- the board 32 confirmations in `companion_lines.md`.
