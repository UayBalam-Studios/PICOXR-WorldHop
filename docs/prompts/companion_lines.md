# Chupi's lines and sounds (D50, C1 draft for review)

Chupi's own words, the ones the app writes rather than Claude: greetings, suggestions, confirmations, failures, tips and Settings. They're drafts for the human's review (like D43's landmark facts). Claude's answers follow `companion_prompt.md`. Placeholders are in braces. Each line names its sound from the sound list at the end.

## How you reach Chupi
- **Calling it:** pinch Chupi, or the hummingbird button in the controls column (`Talk to Chupi`, spoken label). It flies to its perch, a small window left of the globe holding a branch, lands, chirps a greeting and opens its bubble there.
- **The bubble shows only while Chupi rests on its perch** (the human's choice, 2026-11-22), so anything that sends Chupi elsewhere closes it.
- **The bubble:** what Chupi says, up to three suggestions, and a text field: `Ask Chupi…` with `Send`. Tapping a suggestion sends it as if you'd typed it.
- **No voice** in this version (PROGRESS D50, "Later: voice input").

## Greetings (sound: greeting)
The first time ever:
- "Hi, I'm Chupi! I can find places on the globe, read your fares and keep your trips in mind. Type below or tap an idea."

After that, one at random:
- "Hi! Where shall we fly?"
- "¡Hola! Ready to explore?"
- "I'm here. Ask me anything about your trip."
- "Back again! Somewhere new today?"

## Suggestions
They follow the app's state; the first that applies wins.

| When | Suggestions |
| --- | --- |
| No trip yet | "Somewhere warm this winter" · "A weekend getaway" · "What can you do?" |
| From set, no To | "Where can I fly from {from_city}?" · "Somewhere I can reach nonstop" · "Surprise me" |
| From and To, no dates | "When's the best time to visit {to_city}?" · "Pick dates for me" · "Things to do in {to_city}" |
| Ready to search | "Search these flights" · "Change the dates" · "Things to do in {to_city}" |
| Fares showing | "Which fare is best?" · "Any nonstop flights?" · "Save the cheapest" |
| Trips window open | "Compare my saved trips" · "Remind me what I saved" · "Plan my days in {to_city}" |

Claude's answers bring their own suggestions (up to three); these are for when Chupi first opens.

## Thinking
- The bubble shows three bouncing dots; spoken label "Chupi is thinking". Sound: thinking, looping until the answer comes.

## Asking first (sound: curious; then yes or no)
Chupi asks before anything that costs a search, clears your trip or leaves the app.

| What | Chupi says | Buttons |
| --- | --- | --- |
| A round-trip search | "Search round-trip fares for {from_city} → {to_city}, {dates}? It uses one of your searches." | Not now · Search |
| A one-way search | "Search one-way fares for {from_city} → {to_city} on {date}? It uses one of your searches." | Not now · Search |
| Starting over | "Clear your trip and start over?" | Keep it · Start over |
| Booking a saved trip | "Open this {airline} flight on Google Flights to book it?" | Not now · Open |

- **Yes:** sound yes, and the action runs.
- **No:** sound no, and Chupi says "Okay, I'll leave it." Claude hears you said no.
- **No answer** within CONFIRM_TIMEOUT_MS (30 s): it counts as no, quietly.

## When something fails (sound: oops)
| What | Chupi says |
| --- | --- |
| No internet | "I can't reach the internet right now. Try again in a moment?" |
| Claude is busy (429, overloaded) | "I'm a bit busy. Give me a few seconds and ask again." |
| Claude failed or timed out | "My thoughts got tangled. Could you ask me again?" |
| Claude declined | "I can't help with that one, but I'd love to help you find a trip." |
| The answer ran too long | "That got long! Could you ask a smaller question?" |
| Chat is off (no keys in this build) | "I can't chat in this version, but I'll keep you company." |
| A search failed after Chupi ran it | "The fares didn't come through. Want me to try again?" |

## Tips (sound: attention)
- **When:** at most one every TIP_MIN_GAP_MS (10 minutes), each at most once a day, never during the first-flight tour, and never while a bubble is open.
- **Off switch:** Settings → Chupi's tips. Each tip shows its line and a "Got it" chip.

| When | Tip |
| --- | --- |
| The fares window opens the first time | "Tip: pinch a fare's bookmark to save it to Trips." |
| A trip is saved | "Saved! It's under Trips, on the left." |
| Two minutes at the Globe level with no From | "Pinch a gold dot to pick where you're flying from." |
| You zoom in the first time | "Smaller airports appear as you zoom in." |
| The landmark shelf opens the first time | "Pinch a landmark to see it in 3D." |

## Reactions (sounds only, no bubble)
| What happens | Chupi does | Sound |
| --- | --- | --- |
| From chosen | flies to the globe's edge nearest it and looks | curious |
| To chosen | the same, then a small flip | happy |
| The route draws | a happy flip where it is | excited |
| A search starts | hovers and bobs | thinking (loop) |
| Fares arrive | a quick dart | excited; surprise when the price is low |
| Fares fail | droops | oops |
| A trip is saved | a flip by Trips | excited |
| A landmark preview opens | nods where it is | curious |
| Set as destination | a small flip | happy |
| 2 minutes idle | flies to its perch and preens | playful |
| 5 minutes idle | naps on its perch | sleepy |
| The tour shows a card | stays home, quiet | none |
| Chupi turned off | flies off | goodbye |

## Settings
- **The group:** Chupi.
- **The switches:**
  - **Chupi:** "A hummingbird who helps you explore". On by default.
  - **Chupi's sounds:** "Chirps and wing sounds". On by default.
  - **Chupi's tips:** "A short tip now and then". On by default.
- **The footnote under them:** "When you ask Chupi something, what you type and a summary of your trip, fares and saved trips go to Anthropic's Claude to answer. Nothing is sent until you ask."
- **About → privacy** (`about_privacy`) adds: "What you ask Chupi, with a summary of your trip, goes to Anthropic's Claude."

## Chupi's sounds
Every sound plays from Chupi's position in the room, each expression with 3–6 variants so it never repeats exactly. They're synthesized placeholders (`PH_`) until recorded ones replace them.

| Sound | What it's like | When |
| --- | --- | --- |
| talking | 2–3 chirp syllables a word, while the bubble's words appear; rising at a "?", brighter at a "!" | every bubble |
| greeting | a bright two-note "chee-wee" | Chupi appears or you call it |
| goodbye | a falling two-note | Chupi leaves or is turned off |
| happy | a quick upward trill | a choice it likes, To chosen |
| excited | a cascading trill and a wing flutter | fares arrive, a trip is saved, the route draws |
| curious | a single rising chirp | it asks something, From chosen, a preview opens |
| thinking | soft burbles, looping | waiting for Claude or the fares |
| yes | two quick rising notes | you confirm |
| no | two falling notes | you decline |
| oops | a low, wobbly fall | something fails |
| surprise | a sharp high peep | a low price |
| attention | three quick chips | a tip, or pointing something out |
| playful | a rapid chip-chip-chip | idle |
| sleepy | slow, soft tweets | long idle |
| wing hum | a hummingbird's buzz, looping: louder and higher when darting, soft while hovering | whenever it flies |
| take-off and landing | a short whoosh, a flutter | leaving and reaching a perch |

The `mood` in Claude's answer (`companion_prompt.md`) picks the sound before the talking: `happy`, `excited`, `curious`, `thinking`, `oops`, `surprise` or `neutral` (no extra sound).
