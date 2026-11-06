# Plan my trip: the PromptLayer prompt (D38)

GlobeHop's Plan my trip tab asks Claude for a day-by-day plan. The prompt lives in PromptLayer's Prompt Registry, so it can change without a new build. This page is the contract between that template and the app. It also has a starter prompt to paste into PromptLayer.

## Where the app looks
- **The template:** `globehop-itinerary`, at the release label `prod`.
  - `.env` can name others: `PROMPTLAYER_PROMPT_NAME` and `PROMPTLAYER_PROMPT_LABEL`. Empty means these defaults.
- **The fetch:** one request, `POST https://api.promptlayer.com/prompt-templates/globehop-itinerary`.
  - Its body is `{"label":"prod","provider":"anthropic"}`.
  - It sends no trip data: the app fills the variables on the device.
- **The cache:** a fetched template serves plans for 10 minutes (`TEMPLATE_TTL_MS`). The free plan has 2,500 requests a month.
  - After the template breaks a rule (below), the next plan fetches it again, so a fix shows at once.
- **The key:** `PROMPTLAYER_API_KEY` opens the whole workspace, so use a workspace that holds only this prompt.

## What the template must be
Each breach fails the plan with the reason `prompt`, and the tab says "GlobeHop's planning prompt isn't ready. Check it in PromptLayer." Logcat's `plan_failed … detail` names the rule.

| Rule | `detail` |
| --- | --- |
| A chat template, not a completion one | `type` |
| The provider is Anthropic | `provider` |
| The effort, if set, is `low`, `medium`, `high`, `xhigh` or `max`. None means `medium` | `effort` |
| At least one system message, which isn't blank once filled in | `no_system` |
| Only system, user and assistant messages | `role` |
| The last message isn't the assistant's: structured outputs refuse a prefill | `prefill` |
| Every variable is one of the ten below | `variable:<name>` |
| f-string (the default) or jinja2 | `format` |
| jinja2 only as plain `{{ name }}`: no `{% %}`, `{# #}` or filters | `jinja` |
| Text blocks only (no images) | `content` |

A user or assistant message that's empty once filled in is skipped. PromptLayer starts every chat template with an empty user message, so it can stay; without another user message, the facts go as JSON.

The app also adjusts three settings:
- **The model** is the template's when it's `claude-sonnet-5-5`, `claude-opus-5-5`, `claude-opus-5` or `claude-fable-5-1`, the models that take structured outputs, effort and the default fallback. Any other, or none, gets `claude-sonnet-5-5`, GlobeHop's choice (2026-11-06), and a replaced model is logged as `plan_model_substituted from to`.
- **`max_tokens`** is raised to at least 8,000, since thinking counts against it, and capped at 64,000. Without one it's 32,000.
- **Other parameters** (temperature, top_p, …) are dropped. API version 2026-10-21 rejects sampling parameters, and these models think on their own.

## The variables
Fill them with f-string's `{name}`. Write a literal brace as `{{` or `}}`; any other brace that isn't a variable stays as it is. With jinja2, use `{{ name }}`. The examples are board 4b's trip: TIJ → SJD, Wed Dec 9 to Wed Dec 16, landing at 9:50.

| Variable | Example | What it is |
| --- | --- | --- |
| `destination` | `San José del Cabo, Mexico` | The city and country |
| `airport` | `SJD (Los Cabos International Airport)` | Where the flight lands |
| `start_date` | `2026-12-09` | Day 1: the day the flight lands, local time |
| `end_date` | `2026-12-16` | The plan's last day |
| `days` | `8` | How many days to plan (1–14) |
| `travellers` | `1` | How many people travel |
| `arrival_time` | `09:50` | The local landing time on Day 1, 24-hour, or `unknown` |
| `last_day_note` | `Day 8 (2026-12-16) is the day you fly home from SJD. The return flight's time isn't known, so keep that day light.` | Empty unless the return date is one of the plan's days |
| `language` | `en-US` | The language to write in (the device's, BCP 47) |
| `places` | `[{"id":"p1","name":"El Arco de Cabo San Lucas","type":"Landmark","categories":["landmarks"],"km":36,"rating":4.8}, …]` | Up to 12 of Things to do's places, as JSON; `[]` when there are none |

**Without a user message,** the app sends these facts as the user message: one JSON object with the same keys, `days` and `travellers` as numbers and `places` as an array. The starter prompt below works this way, so its text has no variables.

## What comes back
- **The app sets the answer's shape** through structured outputs: `{"days":[{"stops":[{"time_of_day","title","note","place_id"}]}]}`. `time_of_day` is one of `early_morning`, `morning`, `late_morning`, `midday`, `afternoon`, `evening` and `night`. `note` and `place_id` can be null.
  - The prompt doesn't need to describe the JSON. It can say what makes a good plan.
- **The app then checks it:**
  - It keeps exactly `days` days. Extra ones are dropped, and missing ones are added empty ("A free day"). The dates are the app's.
  - It adds the flights: the landing on Day 1, and the trip home on the return date's day when that's in the plan. Day 1's stops in slots before the landing are dropped.
  - A day keeps at most 5 stops, the flights included: the AI's first ones.
  - Titles are cut at 60 characters and notes at 40, with an ellipsis.
  - A `place_id` that wasn't sent is dropped. A place stop shows the place's photo and distance and opens it on Google Maps.
- **Stop reasons:** `max_tokens` fails as "That plan ran too long. Try fewer days.", and a refusal, after Anthropic's default fallback model also declines, as "Claude couldn't plan this trip."

## The starter prompt
Paste this as the template's **system** message. Set the model to Anthropic `claude-sonnet-5-5`, GlobeHop's choice (2026-11-06), and `max_tokens` to 32000, then release it as `prod`.

**PromptLayer's defaults** (seen in the first live run, 2026-11-06):
- **The model** starts as `claude-sonnet-4-6`, which the app replaces with `claude-sonnet-5-5`. On 2026-11-06 PromptLayer kept serving `claude-sonnet-4-6` (version 3) after the model was set to Sonnet 5.5, so the app's substitution is what runs Sonnet 5.5.
- **The system message** starts with "You are a helpful assistant." Replace it with the prompt rather than adding the prompt after it.
- **The format** is jinja2, which works: the starter prompt has no braces.
- **The empty user message** can stay; the app skips it.

```text
You plan relaxed, realistic trips for GlobeHop, a flight-search app. The user message is a JSON object with the trip's facts:
- destination: the city and country.
- airport: the airport the flight lands at.
- start_date and end_date: the plan's first and last days; Day 1 is start_date.
- days: how many days to plan.
- travellers: how many people are travelling.
- arrival_time: the local time the flight lands on Day 1, or "unknown".
- last_day_note: a note about the day the trip home leaves, or empty.
- language: the language to write in, as a BCP 47 tag.
- places: places near the airport from the app's Things to do list, each with an id, name, type, categories, km (its distance from the airport) and rating. It can be empty.

Write a day-by-day plan:
- Give exactly the number of days asked for, in order. Give each day two to four stops in the order they happen, each with its time of day. Some days can be lighter than others.
- Day 1 starts when the flight lands. Leave time to get from the airport and settle in, and plan nothing before arrival_time.
- Put places that are near each other on the same day; km tells you how far each one is from the airport.
- Use the listed places where they fit, and give the place's id as place_id. Use a place at most twice in the whole plan. You can also suggest things that aren't listed, like a walk through a neighborhood, a market or a meal, with place_id null.
- Keep each title under 40 characters, like "Brunch at Flora Farms". Use note only for a short, useful detail under 40 characters, like "Thursdays only" or "Book ahead"; otherwise leave it null.
- Don't add stops for the flights; the app shows them.
- Write the titles and notes in the language given.
- Don't state opening hours, prices or availability as facts. Where they matter, a note can suggest checking or booking ahead.
```

**To put the facts in the prompt yourself,** add a user message with the variables, for example `Plan {days} days in {destination} from {start_date}, landing at {arrival_time}. Places: {places}`. The app then sends that message instead of the JSON.

## Privacy and cost
- **What leaves the device.** Anthropic receives the filled-in prompt: the destination, dates, travellers, landing time and Things to do's places. PromptLayer receives only the template's name, label and provider.
- **Nothing is logged on PromptLayer:** the app doesn't use its request logging.
- **Settings → About** says so (`about_privacy`) and credits Claude and PromptLayer (`credit_plans`).
- **Cost.** Each Plan my trip, Plan again or Try again is one streamed Claude request, plus a PromptLayer fetch at most every 10 minutes.
  - The first live plan (TIJ → SEA, 6 days, 12 places, Sonnet 5.5 at medium effort, 2026-11-06) used 2,223 input and 849 output tokens and took 6.7 s.
  - An overload before any text is retried once, after 2 seconds.
  - A trip's plan is kept in its file, so opening the trip again costs nothing.
- **The keys** are compiled into the APK. That's fine for personal builds; a build that leaves the machine needs a server in front (as with D27's SerpApi key).
