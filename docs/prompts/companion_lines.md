# Chupi's lines and sounds (D50; C1's draft, C4's simple chat, D56's offline trip finder)

Chupi's own words, the ones the app writes rather than Claude: greetings, suggestions, confirmations, failures, tips and Settings. Claude's answers follow `companion_prompt.md`. Placeholders are in braces. Each line names its sound from the sound list at the end.

**What C4 uses** (the simple chat, 2026-11-23): how you reach Chupi, its one greeting, the thinking state, the failure lines, the reactions, the sounds and the Settings strings below. The suggestions, the confirmations and the tips are C1's drafts for later phases (C5, C6), and the first-time experience isn't in this phase.

**Since D56** (2026-11-28) Chupi works offline and asks no AI: its box holds the trip finder (below), four steps of multiple-choice questions and three picks from World Hop's built-in guide. The chat is switched off (`ChupiChatConfig.CHAT_ON`), its code and lines kept for step 3's sign-in gate, so its greeting, its failure lines and the daily questions don't show.

## How you reach Chupi
- **Calling it:** pinch Chupi. It flies to its perch, a small window left of the globe holding a branch, lands, chirps a greeting and opens its chat box above the window. Or pinch the hummingbird button in the controls column (`Talk to Chupi`, since 2026-11-28), which does the same, and brings Chupi back when it's missing (2026-11-29). It waits while the walk-through runs, unless Chupi is missing.
- **On the perch,** a pinch on Chupi closes the box, and another opens it again with a greeting. The box's close button closes it too.
- **The box shows only while Chupi rests on its perch** (the human's choice, 2026-11-22), so anything that sends Chupi elsewhere closes it:
  - the perch window closing (closed by you, it takes Chupi with it: only Talk to Chupi brings Chupi back, since 2026-11-29);
  - a globe grown over the perch;
  - Settings opening (it opens above the perch);
  - Chupi turned off.

  Since D51 the first-launch walk-through shows in the same box (below), so it no longer closes it.

  While the box is open, Chupi stays on its perch and reacts with a sound only.
- **The box:** "CHUPI" with the chirp mark, the conversation (your questions as pills on the right, Chupi's replies under them), and the field `Ask Chupi…` with `Send`. Sending closes the keyboard so you can read the reply. C1's suggestion chips are for later. Since D56 the box holds the trip finder instead, and takes no keyboard.
- **No voice** in this version (PROGRESS D50, "Later: voice input").

## Greetings (sound: greeting)
**C4's one greeting,** the box's first line, written by the app (no request): "Hi, I'm Chupi! Want help picking a trip? Tell me where you fly from, what you love on a trip and when you could go."

C1's drafts, for later:
- The first time ever: "Hi, I'm Chupi! I can find places on the globe, read your fares and keep your trips in mind. Type below or tap an idea."
- After that, one at random:
  - "Hi! Where shall we fly?"
  - "¡Hola! Ready to explore?"
  - "I'm here. Ask me anything about your trip."
  - "Back again! Somewhere new today?"

## First-launch walk-through (V2 round 4, D51; a draft for the client's review, 2026-11-25)
Chupi replaces D44's tour cards: it's the first thing you see, and it walks you through planning one trip in three stages. Boards 34–38 draw it. All of it is written by the app (no Claude request), in the box above Chupi's perch.

- **Who gets it:** as D44's tour: a fresh install by itself, and anyone from Settings → Help → "Plan a trip with Chupi" (was "Replay the tour").
- **How it opens:** the globe appears with "Plan your trip" above it, the dock and the column waiting at 28%. Chupi flies in from your right, over the globe, chirping (sound: greeting), lands on its branch left of the globe, and its box opens.
- **The stage bar** on every line after the welcome: 1 · Pick a place, 2 · Find a flight, 3 · Plan your days (done ones in Cobalt Light, the current one in white). Skip sits at the top right until the last line.
- **Destination first:** the walk-through asks for To before From, whatever order the search's own check reports.
- **Offline mode** (D57, Settings' Live services off, the default): stage 2 is "2 · Save your trip", there's no search or fares, and Save plan leads straight to the last line. The rows marked offline below replace their live ones.

| When | Chupi says | Buttons | Sound |
| --- | --- | --- | --- |
| The welcome | "Hi, I'm Chupi! Let's plan your next trip together." Then the stages: "1 · Pick a place: A landmark, or any city on the globe", "2 · Find a flight: Fares from your airport, on your dates", "3 · Plan your days: A day-by-day plan for your trip". Under the buttons: "About two minutes. Replay it any time from Settings." | Not now · Let's plan a trip | greeting |
| Not now | "Okay! Pinch me whenever you want help." The box closes after 3 s, the shelf opens, and the dock and the column come back. | none | curious |
| 1 · No To yet | "Where would you like to go?" / "Pinch a landmark on the right to see it in 3D, or pinch a gold dot on the globe." The shelf opens; To is ringed. | Skip | curious |
| 1 · A landmark's preview opens | "{landmark}! Pinch Set as destination to make {city} your trip." | Skip | happy |
| 2 · To set, no From | "{city}, great pick!" / "Where are you flying from? Pinch your home airport on the globe, or type it in From." / "Next: your dates, then Search." From is ringed. | Skip | happy |
| 2 · From set, no dates | "When are you going?" / "Pinch your first day, then your last. Flying one way? Switch at the top." The date panel opens on the right, over the landmark window (since 2026-11-29). | Skip | curious |
| 2 · From and To are the same | "That's the same airport twice. Pick a different one for From." | Skip | oops |
| 2 · Ready | "All set!" / "Pinch Search to find flights to {city}." Search is ringed. | Skip | attention |
| The welcome, offline | The stages read "2 · Save your trip: Keep it in Trips, ready to book" and "3 · Plan your days: A day-by-day plan from Chupi's guide". | Not now · Let's plan a trip | greeting |
| 2 · Ready, offline | "All set!" / "Pinch Save plan to keep {city} in your trips." Save plan is ringed. | Skip | attention |
| 2 · Searching | "Looking for flights…" | none | thinking (loop) |
| 3 · The fares are in | "Here are your flights!" / "Pinch the bookmark on one you like to save your trip. Then we'll plan your days." The first fare's bookmark is ringed. | Skip | excited |
| 3 · The fares failed | "The fares didn't come through this time." / "Pinch Search to try again, or open Google Flights from the results." | Skip | oops |
| 3 · No fares in this build (the browser opened) | "Your flights to {city} are open in your browser." / "Pinch me any time you want ideas for your trip." | Done | curious |
| 3 · A fare saved | "Your trip to {city} is saved!" / "Pinch Plan my trip and I'll lay out your days. Pinch me any time you want ideas." Trips opens on Plan my trip. | Done | excited |
| 3 · A plan saved, offline | "Your trip to {city} is saved!" / "Pinch Plan my trip and I'll lay out your days from my guide. Book your flights from Trips when you're ready." Trips opens on Plan my trip. | Done | excited |
| Skip, at any stage | "Okay! I'll be on my branch if you need me." | none | curious |
| The last card, under its line (2026-11-29, for the client's review) | "Can't see Chupi later? Pinch Talk to Chupi, on the left." with the button's icon (`tour_talk_note`) | as above | none |
| Chupi goes missing, at any stage or after it | Beside Talk to Chupi, not from Chupi: "Oops, seems like Chupi went for a walk! Press Talk to Chupi to summon it back." (`chupi_tip_*`) | Talk to Chupi | none |

- **Done or Skip** ends it (D44's record: done or skipped), and the box becomes the trip finder's offer (D56; C4's chat until then).
- **Step 1 in Chupi's box (D56):** "Where would you like to go?" offers the trip finder below; the card beside the globe keeps the line above.
- **While it runs,** Chupi stays on its perch: its reactions are sounds and perched hops only, and no tip shows.
- **When Chupi can't be there** (switched off, the room Stage refused, its model not loaded): the same lines show in a card beside the globe, where D44's cards sit, with the World Hop icon in place of "CHUPI".
- **The title above the globe** isn't Chupi's: "Plan your trip" until there's a To, then "Plan your trip to {city}". It stays after the walk-through.

## The offline trip finder (D56, 2026-11-28; the canvas row "Chupi — offline trip finder")
Four quick steps of multiple-choice questions, then three places from World Hop's built-in guide (`assets/finder/places.json`, 60 places: docs/evidence/d56-finder/01_guide.md) with their best months. It works with no internet and asks no AI: every line is the app's, and nothing leaves the headset.

- **Where it starts:** step 1 of the walk-through, in Chupi's box; outside the walk-through, any pinch of Chupi or Talk to Chupi.
- **What it keeps:** your answers and picks, while the app runs. A fresh launch starts over, From taken from the trip.
- **Its sounds:** each new line chirps a talk phrase (`TalkPhrases`), as the chat's sentences did.
- **The chips** are single-choice, but for What you love (pick any) and the months.

| When | Chupi says | Buttons |
| --- | --- | --- |
| The offer | "Where would you like to go?" / "Not sure? Answer four quick questions and I'll suggest a place and the best time to be there." Outside the walk-through, under the buttons: "Works offline. Pinch me any time to pick again." | Help me pick · I know where I'm going · I'll look around |
| Picks from earlier, outside the walk-through | "Your picks are still here" | Pick again · See my picks |
| I know where I'm going, or I'll look around, in the walk-through | Step 1's line: "Pinch a landmark on the right to see it in 3D, or pinch a gold dot on the globe." The shelf opens. | Help me pick |
| Question 1 of 4 | "Where do you fly from?" / "Pinch your airport on the globe, or tap one." Two airports from your trip, your recent searches or your time zone ("Tijuana · TIJ"), and Somewhere else, which opens a field in the box (2026-11-28): "Type a city or airport code", with up to three matching airports under it as chips, or "No airport found. Try a city or a 3-letter code." The airport you pick shows as a chip, picked. Under them: "Suggested from your time zone. No location needed." | Next |
| Question 2 of 4 | "Who's coming, and how far would you fly?" Who's coming: Just me, A couple, Family, Friends. How far you'd fly: Under 4 h, 4 to 8 h, Anywhere. "Flight times are estimated from the distance." | Back · Next |
| Question 3 of 4 | "What do you love on a trip, and what weather?" What you love · pick any: Beaches, Big cities, Nature, Food & markets, History & culture, Snow & mountains. Weather: Warm, Mild, Cool, Any. | Back · Next · {n} picked |
| Question 4 of 4 | "When could you go, and for how long?" Months, Jan to Dec, or Any time. How long: Long weekend, 1 week, 2 weeks. | Back · See my picks |
| The picks | "Here are my picks!" / "{city}'s {cherry blossoms} peak in {early} {April}, right when you can go." or "{city} is at its best in {month}." With too few places in reach: "Nothing great was that close, so I looked a little farther." The picks window opens right of the globe. | Tell me about {city} · Show me others · Somewhere closer |
| Tell me about a landmark city | Its 3D preview opens, with "Chupi's dates for you" on its card: the best months, two date choices and Set up. Its Back reads "Back to my picks". | Set up {dates} · Back to my picks |
| Tell me about another place | "Catch the {what} at their peak" or "{city} in {month}" / "I'd go {dates}." When your months can't be booked any more: "Your months are past booking, so here's the next good time." The globe flies there and rings it. | Set up {dates} · Back to my picks |
| Set up, outside the walk-through | "Your trip is set up!" / "Search round-trip fares for {from} → {to}, {dates}? It uses one of your searches." Without fares: "Search {from} → {to}, {dates}? It opens {provider}." Under the buttons: "Searching fares needs the internet. Everything before this works offline." | Not now · Search |
| Set up, in the walk-through | The walk-through goes on to step 2's "All set!" | — |
| Set up, in offline mode (D57, boards 52–53) | "Your trip is set up!" / "Save {from} → {to}, {dates} to your trips? You can book it from there." Under the buttons: "Saving works offline. Booking opens Google Flights." Save plan saves the trip as a plan and opens Trips, with the toast "Plan saved to your trips" and Undo. | Not now · Save plan |

- **The picks window** ("Picked by Chupi"): "Where to go this {spring}", "Where to go in {March and April}" or "Where to go", and Edit answers; your answers as chips; three cards, the first marked Best match, each with "Best time" and twelve bars, your months lit; and the footnote "Picked from World Hop's built-in guide, right on your headset. Taller bars mean a better time to go, and your months are highlighted. Best times shift a little each year."
- **Settings → Chupi's footnote** (`chupi_privacy`): "Chupi works right on this headset, even offline: its questions, your answers and its picks never leave it." About → privacy says "Chupi's trip finder works on this headset and sends nothing."

## Suggestions (later)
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
- The box shows three bouncing dots; spoken label "Chupi is thinking". Sound: thinking, looping until the first words come.
- Then each finished sentence of the reply plays a talk phrase, one after another. Perched, Chupi keeps its folded pose: C2's talk, think and listen clips beat its wings, as for hovering.

## Asking first (later, C5; sound: curious; then yes or no)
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
| Chat is off (no keys in this build) | Until D53: "I can't chat in this version, but I'll keep you company." Since D53 the daily questions' lines below replace it |
| A search failed after Chupi ran it (later, C5) | "The fares didn't come through. Want me to try again?" |

## Daily questions (D53, board 40; no sound)
Not shown since D56: the chat is off, so there's nothing to count.

Chupi answers 3 questions in any 24 hours, counted by World Hop's gate. While a question can be asked, "2 of 3 questions left" sits over the field with a dot per question. Otherwise the field gives way to the dots and one of these lines (`chupi_quota_*`):

| When | The box says |
| --- | --- |
| The build has no gate (`CHUPI_GATE_URL`), or the gate has no AI keys | "Questions to Chupi open soon: 3 every 24 hours." |
| A first visit, the gate deployed (D54) | "3 of 3 questions left" over the field: no wall |
| The count is being checked | "Checking your questions…" |
| All 3 used | "That's your 3 questions for now. The next one frees up in 5 h 13 min." (counted down while the box is open) |
| No internet, or the gate didn't answer in time | "Chupi needs the internet to chat. Check your connection, then try again." with Try again |
| The gate answered with an error | "Chupi couldn't check your questions. Try again in a moment." with Try again |
| Every headset together reached the gate's cap | "Chupi is resting for a while. Try again later." |

## Tips (later, C6; sound: attention)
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
| The walk-through starts (D51) | flies to its perch, where its box shows the walk-through | greeting |
| Chupi turned off | flies off | goodbye |

## Settings
- **The group:** Chupi.
- **The switches:**
  - **Chupi:** "A hummingbird who helps you explore". On by default.
  - **Chupi's sounds:** "Chirps and wing sounds". On by default.
  - **Chupi's tips** (later, C6): "A short tip now and then". On by default.
- **The footnote under them** (`chupi_privacy`): since D56, "Chupi works right on this headset, even offline: its questions, your answers and its picks never leave it." D54's was "Chupi answers up to 3 questions every 24 hours, and only online. When you ask Chupi something, what you type and today's date go through World Hop's own server to Anthropic's Claude, with an ID made for this headset that keeps your count and is used for nothing else. Nothing is sent until you open Chupi's box or ask." Only the date will go with your questions (the human's choice, 2026-11-23); C1's draft sent a summary of your trip, fares and saved trips. C4's footnote was "When you ask Chupi something, what you type and today's date go to Anthropic's Claude to answer. Nothing is sent until you ask."
- **About → privacy** (`about_privacy`, D54) adds: "What you ask Chupi goes through World Hop's own server to Claude with today's date, and Chupi's prompt comes from PromptLayer too; the server keeps Chupi to 3 questions every 24 hours with an ID made for this headset and used for nothing else." C4's sentence was "What you ask Chupi goes to Claude with today's date, and Chupi's prompt comes from PromptLayer too."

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
