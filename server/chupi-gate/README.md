# World Hop's gate for Chupi (D53, D54)

The only place that counts Chupi's questions and the only place that holds Chupi's AI keys. Each headset gets at most
**3 questions in any 24 hours**, counted here on the gate's own clock, and the gate asks Claude itself. Nothing on the
headset (its date, its time zone, Clear data, a reinstall, a key pulled out of the APK) gives more questions, and
nothing works offline. The app carries no key for Chupi.

## What it answers (contract version 1)

Every request names its headset in `X-WorldHop-Headset`: 64 lowercase hex characters, the app's `HeadsetId`, a SHA-256
of `worldhop-chupi:v1:` and the headset's ANDROID_ID. The raw ANDROID_ID never leaves the headset. The gate keys its
count on an HMAC of that ID with `HEADSET_ID_SECRET`, so its storage names no headset.

| Request | Answer |
| --- | --- |
| `GET /v1/chupi/quota` | `200` `{"version":1,"open":true,"limit":3,"window_ms":86400000,"used":0,"left":3,"now":…,"next_free_at":null,"paused":false}` |
| `POST /v1/chupi/ask` with `{"version":1,"messages":[…]}` | `200` Claude's answer, streamed as it comes (`text/event-stream`, with `x-chupi-model`) |
| … none left | `429 {"error":"used_up","now":…,"next_free_at":…}` |
| … `PAUSE_ASKS`, the address's or everyone's cap | `503 {"error":"paused"}` |
| … no AI keys on the gate | `403 {"error":"not_open"}`; the quota says `"open":false` |
| … a conversation the app doesn't build | `400 {"error":"bad_conversation","detail":"<rule>"}` |
| … a body over 64 KB | `413 {"error":"too_large"}` |
| … PromptLayer failed | `502 {"error":"prompt","detail":…}`, the question given back |
| … Claude failed before answering | `502 {"error":"claude","status":529,"type":"overloaded_error"}`, the question given back |
| No or malformed headset ID | `400 {"error":"bad_headset"}` |
| No `HEADSET_ID_SECRET`, or a setting out of bounds | `500 {"error":"not_configured"}`: it refuses everything |
| Anything else that breaks | `500 {"error":"gate"}`: it refuses rather than guess |

`contract/` holds one file per answer, the app's ask (`ask_request.json`) and the Claude request the gate builds from it
(`claude_body.json`). The gate's tests check its answers against them, and `:core`'s QuotaCodecTest and GateAskTest
read the same files, so the two sides can't drift apart.

## The failsafes

1. **The keys live only here.** The app sends the conversation and nothing else. The gate picks the prompt
   (`globehop-companion` from PromptLayer), the model (Sonnet or Haiku 5.5, else Sonnet), the effort and the length (at
   most 2,048 tokens). A request can't choose any of them.
2. **Strict input.** Only the conversation ChatConversation builds gets through:
   - questions of at most 400 characters;
   - earlier answers of at most 8,000;
   - at most 31 questions;
   - the roles in the app's order;
   - the only system message allowed is the date line ("Today is Friday, November 27, 2026.");
   - at most 64 KB in all.

   Nothing can turn the gate into a general-purpose AI.
3. **Counted before Claude is asked,** atomically, in three rolling windows (`QuotaWindow` Durable Objects, one request
   at a time each):
   - this headset's (3);
   - its network address's (12);
   - everyone's together (300).

   20 questions at the same instant let exactly 3 through.
4. **Given back only when Claude never took the request:** PromptLayer down, Claude unreachable, or Claude refusing
   before it answers, retried once after 2 s for an overload. A stream that breaks after it started stays counted.
5. **The gate's own clock.** Nothing a request carries says what time it is.
6. **Fails closed.** A missing secret, a setting out of bounds, a storage error or a missing AI key refuses.
7. **A pause switch:** `PAUSE_ASKS = "true"` stops every question at once from the dashboard. Chupi's box then says it's
   resting. The switch can only close the gate, never open it.

### What it can't stop

Without accounts (the PICO account APIs are Unity-only; the Spatial SDK has none), a headset is the closest thing to a
user. Someone who writes their own client can make up headset IDs. The address cap and the everyone cap bound that,
whatever they send, and so does the spend limit you set on the Claude Console workspace whose key the gate holds.

## Settings (`wrangler.toml` `[vars]`)

| Name | Default | Bounds | What |
| --- | --- | --- | --- |
| `HEADSET_LIMIT` | 3 | 1–100 | Questions per headset in any window (the human's choice) |
| `WINDOW_HOURS` | 24 | 1–168 | The rolling window |
| `ADDRESS_LIMIT` | 12 | 1–10,000 | Questions from one network address in any window |
| `GLOBAL_LIMIT` | 300 | 1–100,000 | Questions from every headset together in any window |
| `PROMPT_NAME`, `PROMPT_LABEL` | `globehop-companion`, `prod` | | Chupi's template in PromptLayer |
| `PAUSE_ASKS` | `false` | `true` or anything else | Stops every question at once |

The secrets, never in a file:
- **`HEADSET_ID_SECRET`:** at least 32 random characters. Changing it starts every count over.
- **`ANTHROPIC_API_KEY`:** without it the gate takes no question. Use a Claude Console workspace with a monthly spend limit.
- **`PROMPTLAYER_API_KEY`:** without it the gate takes no question either.

## Test

From this folder, with Node 20 or later and no install:

```
npm test
```

## Deploy (with your Cloudflare account)

The Workers free plan is enough (SQLite-backed Durable Objects).

```
npx wrangler login
npx wrangler secret put HEADSET_ID_SECRET
npx wrangler secret put ANTHROPIC_API_KEY
npx wrangler secret put PROMPTLAYER_API_KEY
npx wrangler deploy
```

Then put the URL wrangler prints into the repo's `.env` as `CHUPI_GATE_URL=https://worldhop-chupi-gate.<account>.workers.dev`
and rebuild the app. Without that URL, Chupi can't chat.
