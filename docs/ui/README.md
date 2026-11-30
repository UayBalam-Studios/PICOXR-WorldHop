# World Hop (GlobeHop) UI mockups

Imported on 2026-10-25 from the claude.ai design canvas "GlobeHop Mockups" (https://claude.ai/artifact/DWhike76iSeJQDR3F7z9b9, version 1792955004-09b7, created 2026-10-22). The human chose to use them in place of `docs/ui/01_concept_sketch.png`. PRD §6.6 lists that sketch, but it was never supplied (docs/PROGRESS.md, D1). Wherever docs/PRD.md says to open the concept sketch, open `01_main.png` and the boards below. Every board was refreshed on 2026-10-29 from canvas version 1793304199-022a, when the canvas moved to the Uay Balam brand colors (D33).

The PNGs render each board at its canvas size. Read the ones a phase touches before building SearchWindow, GlobeVolume, the toolbar or Settings. The pages in `mockups/` hold the exact sizes, colors and copy.

| File | Board | Shows | PRD | Phases |
| --- | --- | --- | --- | --- |
| `01_main.png` | In your space — ready to search | The whole app in the room: the search bar ready for TIJ → CUN on Dec 10–17, the globe with pins, route, plane and distance label, its toolbar, and the browser window showing Google Flights. That window belongs to another app (D-27) | SP-01, SP-02, SP-04, UI-01, UI-07, FR-17, D-06 | 1, 2, 5 |
| `02_search_start.png` | Search bar — first launch | Empty fields, From active (globe icon and outline), Search flights disabled, the NO_FROM status line | UI-01, UI-02, UI-05, F1 step 1 | 1, 2 |
| `03_search_typing.png` | Search bar — typing a destination | From = Tijuana (TIJ). To is active with "Can" typed and its clear icon showing. The suggestion popup below the field has 6 rows, one with the hover state | UI-02, SP-07 (SUGGEST_MODE POPUP), FR-02 | 2 (popup probe in 1) |
| `04_search_dates.png` | Search bar — choosing dates | The date dialog with a range picker: Dec 10–17 selected, Cancel and OK | FR-05, UI-04, SP-07 | 2 (date probe in 1) |
| `05_search_ready.png` | Search bar — ready | Every field set. Search flights is enabled (primary, hover state) and the status reads "Ready. Search opens Google Flights in your browser." | UI-04, UI-05, UI-06 | 2 |
| `06_search_recent.png` | Search bar — recent searches | The clock icon's menu with 4 recent searches | UI-10, F5, FR-19 | 3 |
| `07_globe_pick.png` | Globe — Which airport? at Globe level | The globe facing Mexico (T1 dots), the toolbar with Pick From, and the list after a pinch on Tijuana: TIJ, SAN, PSP, SNA, SBD, then "Zoom in here" and Cancel | UI-07, UI-08, FR-10, F1 step 3, F2 | 2 ("Zoom in here" in 4) |
| `08_globe_region.png` | Globe — Region level over London | The Region lens over London: T1 gold dots, T2 white dots and IATA labels. The toolbar shows "Region" with both zoom buttons on. A London list (LHR, LCY, LGW, LTN, STN) is open with "Zoom in here" | FR-09 (L1 cap), FR-13, FR-14, UI-07, UI-08 | 4 |
| `09_globe_route.png` | Globe — route TIJ → CUN | The globe turned to the route's midpoint: FROM · TIJ (blue) and TO · CUN (coral) pins, the arc, the plane and "TIJ → CUN · 3,235 km" | FR-17, FR-15, FR-14, FR-22, UI-11 | 5 (pins and labels in 2) |
| `10_settings.png` | Settings — top | SettingsWindow (720×760) at the top of its scroll: provider, Globe switches, Label size, Distance | UI-09, FR-20, SP-03 | 3 (placeholder in 1) |
| `11_settings_end.png` | Settings — end of scroll | Clear recent searches armed ("Tap again to clear"), and About with the credits | UI-09, FR-20, PRIV-03 | 3 |
| `12_trips_saved.png` | 3 · Save turns the window into Trips, new trip selected | The Trips window (1440×860): the sidebar with 4 saved trips, the new TIJ → SJD selected and tagged New, each with its price line. Tijuana → Los Cabos's Overview has Book and More, the Flights card, Notes, About Los Cabos and When you land, and "Trip saved at $214" with Undo | D30, SP-20, UI-30 to UI-36, FR-30 to FR-39 (About: D31) | Saved trips Part 1 (About and tabs: Part 2) |
| `13_trips_things.png` | 4 · Trips window — Things to do | The same window on Things to do: the All, Beaches, Food and Tours filters (in the app, the trip's own categories) and six place cards with photos, kinds, distances and ratings | D31, UI-37, UI-40, FR-43 | Saved trips Part 2 |
| `15_trips_plan.png` | 4b · Trips window — Plan my trip | The Trips window on its third tab, Plan my trip: the Number of days stepper (8) with "Wed, Dec 9 – Wed, Dec 16 · from your flights" and Plan again; "Your plan · 8 days · 20 stops" with "Days 1–3 of 8" and ‹ ›; day columns of stop cards, Day 1 starting with the pinned "9:50 AM · Your flight / Land at SJD"; a whale-watching stop being dragged to Day 2; and the AI footnote. The page's other view, "How many days are you staying?", asks for the days first | D38 | Plan my trip |
| `14_brand_colors.png` | Brand colors — from the Uay Balam logo | The studio logo, the four brand colors with their uses and contrast, and a strip of them in use: Search flights, the Pick control, a selected trip card, a switch and a date range | D3, D33 | Brand colors |
| `16_v2_space.png` | V2 · In your space — globe first, results open | The V2 layout: the globe large and straight ahead, the controls column on its left (zoom in, the level, zoom out, Reset, Trips with its count, Settings), the search dock under it, and the flight results to its right. The results' restyle is a later round | D41 | V2 round 1 |
| `17_v2_proportions.png` | V2 · Proportions to scale — V1 vs V2 | What fills the view, 8 px a degree: V1's 66° × 16° bar and 11° globe against V2's 36° globe, 37° × 6° dock, 29° × 40° results and 4° × 20° controls | D41 | V2 round 1 |
| `18_v2_icon.png` | V2 · App icon — layered for PICO OS 6 | The World Hop icon: the cobalt back layer and the globe, path and plane front layer, set apart, their four files, the sizes, the app library and the flat icon | D40 | V2 round 1 |
| `19_v2_dock.png` | V2 · Search dock — recent, typing, a hint, ready | The dock's states: an empty field with recent searches above it, typing with matching airports, a hint for a conflict ("From and To are the same airport"), and ready | D41 | V2 round 1 |
| `20_v2_tour_dates.png` | Tour 3 · When? Dates open above the dock | The date panel above the dock: Round trip \| One way, the month, Adults and Done; the dates button outlined, Search dimmed, and the tour card pointing at the panel: "Step 3 of 4", "When are you going?", "Pinch your departure day, then your return. Flying one way? Switch at the top." | D41, D44 | V2 round 1 (the panel), V2 round 3 (the card) |
| `21_v2_landmarks_start.png` | Start screen with landmarks | The landmark shelf right of the globe at launch: Landmarks pressed in the column; the 480 × 720 shelf with "Landmarks", "56 in 22 cities · pinch one to see it in 3D", search, the All · Americas · Europe · Asia · Middle East filter and the city cards ("Los Angeles · LAX +4", a "+1" badge); the dock's hint "Pick a landmark on the right, or pinch an airport on the globe" | D43 | V2 round 2 |
| `22_v2_landmark_preview.png` | Landmark in 3D | A pinch on Seattle's card: the Space Needle on a glass base ("Pinch and drag to turn it") and its card (Back, the name, "Seattle, Washington, USA", SEA, the fact, Place in my room, Set as destination); the globe rings SEA with "Seattle · SEA" | D43 | V2 round 2 |
| `23_v2_landmark_airports.png` | Landmark with several airports | Griffith Observatory: "More in Los Angeles", "Fly into" (LAX, BUR, LGB, SNA, ONT) and "Set LAX as destination"; the globe's chip reads "Los Angeles · 5 airports" | D43 | V2 round 2 |
| `24_v2_landmark_destination.png` | Landmark set as destination | Seattle is the To: the globe's TO · SEA pin, the hint "Seattle is your destination. Now pick where you're flying from." and "Your destination" | D43 | V2 round 2 |
| `25_v2_tour_welcome.png` | Tour 0 · Welcome on first launch | A 480 dp card right of the globe, the dock and the column dimmed: the World Hop icon, "Welcome to World Hop", "Find flights by pinching places on the globe. Let's find your first one together.", the steps 1 From · 2 To · 3 Dates · 4 Search, Skip for now and Show me how, "About a minute. Replay it any time from Settings." | D44 | V2 round 3 |
| `26_v2_tour_from.png` | Tour 1 · Where from? Pinch or type | "Step 1 of 4" with Skip tour, "Where are you flying from?", "Look at your home airport's gold dot and pinch. Prefer typing? Enter a city in From.", the chips Pinch a dot and Type a city, the four-part progress; the From field outlined, the rest of the dock at 45%, Tijuana ringed with a pinch badge | D44 | V2 round 3 |
| `27_v2_tour_to.png` | Tour 2 · Where to? | "Now, where to?", "Pinch where you're going. Tap + on the left to zoom in and find smaller airports.", the chips Pinch a dot and Zoom in; FROM · TIJ pinned, Cancún ringed, the To field outlined | D44 | V2 round 3 |
| `28_v2_tour_search.png` | Tour 4 · Search | Every field set and at 60%, Search glowing, and a card right of the dock pointing at it: "Ready to search", "Pinch Search to see round-trip fares for these dates." | D44 | V2 round 3 |
| `29_v2_tour_done.png` | Tour 5 · First results and tips | The V2 results window right of the globe and a card over the globe pointing at it: "Tour complete", "Here are your flights", three tips, "Replay the tour from Settings." and Done | D44 | V2 round 3 |
| `30_v2_chupi_hello.png` | Chupi · Hello | Chupi hovering right of the globe, clear of its window, with its bubble: "Chupi" and the chirp mark, the first greeting, three ideas ("Somewhere warm this winter", "A weekend getaway", "What can you do?") and the "Ask Chupi…" field; Talk to Chupi pressed in the column, above Landmarks | D50 | Chupi C1 (C3, C4) |
| `31_v2_chupi_shows.png` | Chupi · Shows a place | You asked "Somewhere warm in December?"; Chupi points at Cancún from just outside the globe, which rings it ("Cancún · CUN", D43's gold ring) beside FROM · TIJ; the answer, "Set Cancún as To" first, "Somewhere else", "Things to do there" | D50 | Chupi C1 (C4, C5) |
| `32_v2_chupi_asks.png` | Chupi · Asks before a search | TIJ → CUN with Dec 9 – Dec 16, which Chupi set; the route drawn; Chupi by the dock's end asks "Dates set! Search round-trip fares for Tijuana → Cancún, Dec 9 – 16? It uses one of your searches." with Not now and Search | D50 | Chupi C1 (C5) |
| `33_v2_chupi_settings.png` | Settings · Chupi | Settings (720 × 760) with the Chupi group under Trips: Chupi, Chupi's sounds and Chupi's tips, each with a line under it, and the privacy footnote | D50 | Chupi C1 (C3, C4) |
| `34_v2_onboard_welcome.png` | Onboarding 0 · Chupi welcomes you | First launch: "Plan your trip" above the globe; Chupi on its branch left of the globe, its bubble above it: "Hi, I'm Chupi! Let's plan your next trip together.", the three stages (1 Pick a place · 2 Find a flight · 3 Plan your days, each with an icon and a line), Not now and Let's plan a trip, "About two minutes. Replay it any time from Settings."; the dock and the column at 28% | D51 | V2 round 4 |
| `35_v2_onboard_place.png` | Onboarding 1 · Pick a place | The stage bar on 1, "Where would you like to go?", "Pinch a landmark on the right to see it in 3D, or pinch a gold dot on the globe."; the two-column shelf ("Pick a destination") open with the Space Needle card highlighted; To ringed, the rest of the dock at 45%; Landmarks pressed | D51 | V2 round 4 |
| `36_v2_onboard_flight.png` | Onboarding 2 · Find a flight | The title now "Plan your trip to Seattle"; the TO · SEA pin; the Space Needle's preview with "Your destination"; Chupi: "Seattle, great pick!", "Where are you flying from? Pinch your home airport on the globe, or type it in From.", "Next: your dates, then Search."; From ringed | D51 | V2 round 4 |
| `37_v2_onboard_save.png` | Onboarding 3 · Save your trip | TIJ → SEA drawn with its distance; the results window (Tijuana → Seattle, four made-up fares) with the first fare's bookmark ringed; Chupi: "Here are your flights!", "Pinch the bookmark on one you like to save your trip. Then we'll plan your days." | D51 | V2 round 4 |
| `38_v2_onboard_plan.png` | Onboarding 4 · Plan your days | The saved trip in Trips (one saved, "New"), on Plan my trip's ask card with Plan my trip glowing; the stage bar done; Chupi: "Your trip to Seattle is saved!", "Pinch Plan my trip and I'll lay out your days. Pinch me any time you want ideas.", Done; Trips pressed with "1" | D51 | V2 round 4 |
| `39_v2_shelf_cards.png` | The landmark shelf, two columns | The new shelf (520 × 760: "Pick a destination", the region chips, two columns of 234 dp cards) beside the Eiffel Tower's card at 1.9× with what each part is for: the bigger picture, the name and city, "✈ CDG +1", and small round pictures of the Arc de Triomphe and Notre Dame where "+2" was; today's 140 dp card for comparison | D51 | V2 round 4 |
| `40_v2_chupi_limit.png` | Chupi · Daily questions | Chupi's box in four states, from World Hop's gate: a first visit ("3 of 3 questions left" with three Cobalt dots over Ask Chupi… and Send, no wall); after one question ("2 of 3 questions left"); all 3 used (the field gives way to "That's your 3 questions for now. The next one frees up in 5 h 13 min."); offline (dim dots, "Chupi needs the internet to chat…" and Try again). Under them, the four rules: counted by World Hop's server, kept through a reinstall, the AI keys stay on the server, a cap for everyone | D53, D54 | Chupi's daily limit |
| `45_v2_finder_place.png` | Chupi 1 · Pick a place — Chupi offers to help you choose | Chupi's box on step 1 of the walk-through, in its look (board 35): "CHUPI", the chirp mark and Skip, the stage bar, "Where would you like to go?", "Not sure? Answer four quick questions and I'll suggest a place and the best time to be there.", Help me pick, I know where I'm going and I'll look around, and "Works offline. Pinch me any time to pick again."; the landmark shelf open on the right | D56 | Chupi offline |
| `46_v2_finder_from.png` | Chupi 2 · Where do you fly from? Pinch the globe or tap | Question 1 of 4: "Where do you fly from?", the airports suggested from your time zone and Somewhere else, "Suggested from your time zone. No location needed."; the boards' "Your first trip" panel on the right | D56 | Chupi offline |
| `47_v2_finder_travel.png` | Chupi 3 · Who's coming, and how far would you fly? | Question 2 of 4: "Tijuana, got it! Who's coming, and how far would you fly?", Who's coming (Just me, A couple, Family, Friends), How far you'd fly (Under 4 h, 4 to 8 h, Anywhere), "Flight times are estimated from the distance.", Back and Next; FROM · TIJ pinned and filled in the dock; "Your first trip" on the right | D56 | Chupi offline |
| `48_v2_finder_style.png` | Chupi 4 · What do you love, and what weather? | Question 3 of 4: the six trip styles (pick any) and the weather (Warm, Mild, Cool, Any) | D56 | Chupi offline |
| `49_v2_finder_when.png` | Chupi 5 · When can you go, and for how long? | Question 4 of 4: the twelve months or Any time, and Long weekend, 1 week or 2 weeks | D56 | Chupi offline |
| `50_v2_finder_picks.png` | Chupi 6 · Chupi's picks, from the built-in guide | Chupi's box: "Here are my picks!", "Tokyo's cherry blossoms peak in late March, right when you can go.", Tell me about Tokyo, Show me others and Somewhere closer. The picks window on the right: "Picked by Chupi", "Where to go this spring", Edit answers, the answers as chips, and three cards (Tokyo marked Best match, Mexico City "Shown on the globe", Istanbul), each with its code, distance, line, "Best time" and twelve bars with your months lit; the footnote | D56 | Chupi offline |
| `51_v2_finder_tokyo.png` | Chupi 7 · Tokyo in 3D, with dates for peak bloom | Tokyo Tower's preview opened from the picks, its card with Chupi's dates for the bloom, "Set up Mar 27 – Apr 3" and "Back to my picks" | D56 | Chupi offline |
| `52_v2_finder_ready.png` | Chupi 8 · Trip set up — Save plan, no fare search | The trip filled in and Chupi's Ready card in offline mode: "Your trip is set up!", "Save Tijuana → Tokyo, Mar 27 – Apr 3 to your trips? You can book it from there.", Not now and Save plan, and "Saving works offline. Booking opens Google Flights." The dock's button reads Save plan (redrawn for D57, 2026-11-29) | D56, D57 | Chupi offline, offline mode |
| `53_v2_finder_saved.png` | Chupi 9 · Plan saved — Book opens Google Flights | The Trips window with the new plan selected ("TIJ → HND", New, Plan, "Saved just now"). The tab row offline: Overview and Plan my trip (Things to do needs the internet). Its Flights card says "Not picked yet": the two legs with their dates and "any flight that day", and Book on Google Flights with "Opens Google Flights with these dates in the browser. You pick the flights and pay there." Beside it, Tokyo from Chupi's built-in guide (the pitch, Best time, the bars) and When you land (the weather and the money), and the toast "Plan saved to your trips" with Undo | D57 | Offline mode |
| `54_v2_finder_plan.png` | Chupi 10 · Plan your days — meals and sights from Chupi's guide, offline | Plan my trip on the new plan, made on the headset from Chupi's ideas (D58: the plan the app makes for these dates): the stepper with "Sat, Mar 27 – Sat, Apr 3 · from your dates" and Plan again, "Your plan · 8 days · 37 stops". Day 1: check-in, Harajuku, Shibuya Crossing at night and "Dinner / Wagyu yakiniku in Shibuya". Days 2–3: a sunrise sight, breakfast, lunch, a sight and dinner, each meal card naming its meal ("Breakfast / Melon pan from a stand in Asakusa"), the column fading where it runs past its height. Add a stop, and the footnote "From Chupi's built-in guide · works offline" | D57, D58 | Offline mode |

The mockups set the layout, the states and the copy. Where they differ, the PRD's numbers and PicoTheme win (D-27; §4 UI: "Spatial UI components and PicoTheme tokens; no custom palette except the globe colors in UI-11").

## Known differences from the PRD
Each one is settled in the phase that builds it. Until the human decides otherwise, the PRD wins.
- **Look (settled in Phase 1, D3).** The human chose to follow the mockups' look closely (2026-10-25).
  - Every PicoTheme type role is set in Inter, and IATA codes use DM Mono. The fonts are bundled in `res/font` (SIL OFL 1.1).
  - The mockups' accents are app-owned tokens in `ui/theme/GlobeHopColors`. Since D33 they're the brand colors of `14_brand_colors.png`; see "Brand colors" below.
  - Until D34, text and neutral fills used PicoTheme's adaptive roles on the system glass. Since D34 the windows are dark; see "Dark panels" below.
  - Icons are vector drawables transcribed from the mockups' SVGs (`res/drawable/ic_gh_*`).
- **Dark panels (D34, 2026-10-29).** The human asked to "darken the panels" like the boards and chose an app dark theme.
  - **The windows** turn PICO's glass off and draw the boards' tint: `#1A1C21` at 78%, or `#22242A` at 92% for the date panel. Corners are 32 dp.
  - **The colors** are the boards' light text (`#F5F5F7`, `#EBEBF5` at 72%) and translucent-white fills, as a dark color scheme for every component.
  - **Differences from the boards:**
    - **No blur.** PICO has no dark glass, so the panels are a flat tint and the room shows through them, sharp.
    - **Menus, the suggestion and candidate lists, and the browser dialog** stay on PICO's light glass with dark text. The boards draw them dark (03, 06, 07), but those components can't turn their glass off. The globe toolbar is dark, like 07.
- **Brand colors (D33, 2026-10-29).** The canvas moved every board to the Uay Balam logo's colors. The app follows with these tokens:
  - **Jaguar Cobalt `#094BAB` (`action`):** a ready Search flights, the date panel's OK and chosen days, Copy link, and switches that are on.
  - **Eye Indigo `#1D3E8E`:**
    - at 55% (`selectedFill`): the selected trip card and the armed Clear row;
    - at 85% (`dateRange`): the days between the chosen dates;
    - at 80% (`filterSelected`): the chosen Things to do filter, under white text.
  - **Cobalt Light `#5A98F2` (`activeField`):** the active field's globe icon, a saved fare's bookmark, the armed Delete icon and the chosen provider's checkbox.
  - **Bone `#FFFFFF` with Jaguar Cobalt text:** selected segments (the Pick control, Settings, the Trips tabs) and the badges (the Trips count, New).
  - **The toast:** every snack is Bone with `#000000` text and a Jaguar Cobalt icon and action.
  - **Exact values (the human's choice).** The boards are drawn on dark glass. Until D34 the windows were on PICO's light glass, where Cobalt Light icons were about 2.3:1 and the date panel's numbers about 2:1. Since D34 the windows are dark like the boards.
  - **Not reproduced:**
    - **The chosen dates** stay Jaguar Cobalt circles: 04 draws them white with cobalt numbers, but the picker has no selected-text color.
    - **Outlines and glows** (Search flights' and OK's glow ring, the selected cards' 2 px Cobalt Light outline, the armed row's ring). The verifier forbids app-authored borders.
    - **The hover glows** on list rows stay SpatialUI's own hover.
- **Field captions.** Filled airport fields show a small "From"/"To" caption above the value, and the date buttons show "Departure"/"Return" above the date. UI-02 and UI-04 show only the value. Phase 2 follows the PRD (no captions). 6.1.9's SearchField has no caption slot, and the leading pin and globe icons tell the fields apart. The human kept them out again in the search bar pass (2026-10-26).
- **Dates (settled 2026-10-26).** The date picker follows 04: a panel floating in front of the search bar and hanging below it.
  - It shows "Select dates" over the range being picked, the month grid with month arrows only, then Cancel and OK. The picked days use `action`, and the days between use `dateRange` (D33).
  - It's an Augment, not SpatialUI's `DatePickerDialog`. PICO caps a dialog at its window's height minus 64 dp, which left the dialog 208 dp in the 272 dp bar and cut off its grid and OK (docs/PROGRESS.md, search bar pass).
  - 04's Cancel is a plain text button; GlobeHop's uses SpatialUI's default Button fill, like the other dialogs.
- **Corners.** Since the search bar pass, the date buttons, Search flights and Show globe use the mockups' 22 dp corner, like the fields.
- **Debug builds.** They no longer show the Phase 1 probe chips (Popup, Dates, Browser, WebView, Blend, Hover), which no board has. Their DBG commands run the probes.
- **Swap.** The swap button is disabled on the first-launch board (02). FR-03 lets Swap run at any time; Phase 6 tests a swap with one empty field.
- **Suggestions.** The rows for "Can" (03) are only an example. FR-02's scoring sets the real rows and order.
- **"Zoom in here".** 07 and 08 show it on the candidate list. Phase 2 hid it (FR-10's Phase 2 subset); since Phase 4 it shows below Close-up, with the mockups' magnifier-plus icon (`ic_gh_zoom_in_here`) on the left and Cancel on the right, over a divider. It uses SpatialUI's default Button fill, like Cancel, without the mockups' brighter fill and glow.
- **Status line.** 01 leaves it blank. UI-05 shows the Ready line there, as 05 does.
- **Settings (settled in Phase 3).** The human chose the mockups' "Units" row label (2026-10-25), so the Distance row reads "Units" beside km | mi; UI-09 has only the segment. Three differences stay (docs/PROGRESS.md, D11 and D12):
  - The provider rows lead with PICO's round `Checkbox` (a check mark, Cobalt Light when chosen) instead of the mockups' radio ring and dot. 6.1.9's `Option` is a filled chip that centers its content.
  - The group surfaces have no hairline border.
  - The armed "Tap again to clear" row has `selectedFill` without 11's Cobalt Light ring. SpatialUI has no border API, and the verifier forbids app-authored borders.
- **Labels.** Some icon-button labels differ from the strings in §6.5, which win. The toolbar's "Reset globe" is `reset_view` "Reset view"; "Swap From and To" is `swap` "Swap airports".
- **Globe renders.** The globe images on 01 and 07–09 are concept renders. FR-09, FR-13 to FR-17 and UI-11 set the real geometry, sizes and colors.
- **Saved trips (Part 1, D30; docs/prompts/saved_trips_v2.md).** Board 3 differs in these ways:
  - **No "Trip saved" message.** The human dropped it (2026-10-28); the New badge and "Saved just now" mark the save.
  - **The Flights card shows the outbound only.** The return flight is picked on Google Flights, where Book leads (D30), so there's no return row and no "Change flights".
  - **No Compare trips** (board 5 isn't built).
  - **The selected card** has `selectedFill` without the Cobalt Light outline. The verifier forbids app-authored borders.
  - **The system glass** instead of the dark tint, and **prices with their currency code** ("$214 USD").
  - **"Passenger"**, the app's word, rather than "traveller".
  - **City names come from the airport data:** SJD is "San José del Cabo", not "Los Cabos".
  - **Part 2 (D31)** adds the About card and the tab row. The Weather row isn't planned (D31), and neither is board 4's "See all".
- **Destination details (Part 2, D31).** Boards 3 and 4 differ in these ways:
  - **About** shows the city photo from the fares search, which fake fares don't have. Its name is the fares' city ("San José del Cabo"), else the Wikivoyage article's title. Its country line has the country only, not "Baja California Sur, Mexico". The credit reads "From Wikivoyage · CC BY-SA 4.0".
  - **When you land** has no Weather row (D31). "From the airport" shows one place, the Wikivoyage article's ("San José del Cabo 10 km"), not board 3's two towns.
  - **Things to do** shows Google Maps' places for "Things to do" near the airport, so the real list differs from board 4's six. The kind is Google's ("Tourist attraction"), without board 4's town ("Landmark · Cabo San Lucas"). The rating line adds the review count, "★ 4.8 (21,034)".
  - **Each card line is one line** (ellipsized), so a row's cards line up; board 4's Flora Farms wraps.
  - **The credit line** adds "through SerpApi". Board 4's "See all 40" isn't built.
  - **The filters come from the places** (2026-11-04). Board 4's fixed All, Beaches, Food and Tours became All, then the categories the trip's places are in, from Food, Museums, Landmarks, Parks, Beaches, Tours, Shopping, Nightlife, Entertainment, Hotels and Transit. The one with the most places comes first, and only as many as fit beside the tabs are shown. All the segments share the widest label's width, where board 4 sizes each to its label: SegmentControl shares its width equally.
  - **A card opens the place on Google Maps** in the browser (D36). Board 4 doesn't say what a card does. The app's cards add the link-out arrow at the end of the name, as on Book, and PICO's hover highlight.

- **Plan my trip (D38, board 4b).** The app builds the board's two views, with these differences:
  - **Moving stops (D39, 2026-11-06)** follows the board's drag state: pinch and hold a stop, and it lifts on the board's opaque card, tilted −3° with a shadow, while its column closes up, the day it's over tints, and a "Drop here" slot opens where it would land; the counts show the move. The differences:
    - the lifted card has no 2 px Cobalt Light ring, and the column and the slot have no outlines, since the verifier forbids app-authored borders; the fills carry each state;
    - "+ Add a stop" is 56 dp (the minimum target), not 48, and opens PICO's Sheet ("Add a stop to Day 2": a text field and Things to do's places), which the board doesn't show;
    - while a stop is lifted, the footnote's strip becomes "Drop here to remove", which the board doesn't have;
    - the board's "Moving Whale-watching tour from Day 3 to Day 2" is the hint's spoken live region, as on the board; the hint itself stays on screen;
    - a stop dropped elsewhere keeps its time of day only where its new neighbors allow: the card's first line can change (board 4b's whale-watching tour stays "Morning" at the top of Day 2).
  - **Stops are tied to the time of day,** in the schema's seven slots. The AI keeps a day to at most 5 stops, the flights included; the human's edits can go past that, and the column scrolls.
  - **The trip home** is pinned too, as "Fly home from SJD" on the return date's day. The board shows only the landing.
  - **The stepper** is PICO's NumberField, 56 dp tall in both views; the board draws its own − value + pill, 72 dp on the ask card. At 72 dp, 6.1.9's NumberField drew no value between its buttons on the emulator.
  - **A place stop opens Google Maps,** as a Things to do card does (D36). A stop with no Things to do place has no photo or distance; the board's "Cabo San Lucas · 36 km" without a photo can't happen.
  - **While Claude plans,** a card says "Planning 8 days. This can take a minute." with Cancel. A first plan that fails says why and offers Try again; a Plan again that fails keeps the plan and says why. The board has neither state.
  - **No outlines:** the pinned stop and the day columns keep their fills without the board's hairlines; the verifier forbids app-authored borders.

- **V2 round 1 (D40, D41, 2026-11-16).** The icon and the globe-first layout follow boards 16–20, with these differences:
  - **The icon (18).** Its front layer is opaque, as PICO's layered-icon rules require: the globe's 34 → 10% white fill is one solid tint (`#4378C8`), and the 60% grid a solid light blue (`#B4C9E9`). The system adds the highlights and shadows. The masks are distance fields like the template's, not the board's hard silhouettes. The flat icon is full-bleed; the system masks it. `tools/app_icon/` builds them all.
  - **The distance (17).** PICO opens a window's center 1.75 m away, not the 1.3 m the board assumed, so the globe's volume is 1.42 m (a 1.14 m globe), which keeps the board's 36°.
  - **The dock (19).**
    - It's an Augment of the globe drawn at 1.3× (`UiConfig.DOCK_SCALE`), since an Augment of the fixed-scale volume draws at 0.8 mm a dp.
    - It sits on a plane just in front of the sphere, with its lists, the hint and the date panel above it, so they keep clear of the globe and in view as it grows (`:core`'s GlobeLayout).
    - The fields are SpatialUI TextFields under a caption, the value in `bodyMedium` rather than 18 px semibold, so "Los Angeles" fits.
    - **No outlines:** the focused field gets a brighter fill instead of the board's blue ring and glow, and the active field keeps the accent globe in its caption.
    - The hint pill also carries the globe's "No airports here" and "Link copied".
  - **The date panel (20).** It's today's panel with the board's Trip type and Adults added. It keeps Cancel beside Done.
  - **The controls column (16).** It has no Pick From/To: tapping a dock field makes it the one a pinch fills.
  - **The windows.** Results and Trips open to the globe's right, as on 16, and Settings to its left. The results keep their current look.

- **V2 round 2 (D43, 2026-11-17).** The landmark shelf, its 3D preview, Set as destination and the globe's ring follow boards 21–24, with these differences:
  - **No highlight from a look (21).** PICO OS draws hover itself and never tells the app (gaze hover is private), so the globe can't ring the card you look at. The ring follows a pinch, as on 22. The cards and the model have PICO's own hover highlight.
  - **No outlines.** The pressed Landmarks button is filled (`selectedFill`) without the board's ring. The shown landmark's "More in" chip is filled the same way, and the chosen region and airport are white with cobalt text (`segmentSelected`). The verifier forbids app-authored borders.
  - **The chip (22–23)** has the globe labels' one style, white on 55% black, without the board's gold landmark icon. The ring is drawn as on the board, a white ring in a translucent gold halo, sized from the level's dot radius.
  - **The glass base (22)** is the app's own faint disc: the volume's system base panel only shows while you look at its bottom.
  - **Place in my room isn't built** (the human's choice, 2026-11-17). The card's one button, Set as destination, spans its width.
  - **The preview** is a 0.48 × 0.54 × 0.48 m volume right of the globe, in place of the shelf. Its card is an Augment under it, drawn at 1.3× like the dock.
  - **The pictures** are rendered from the models (`landmark_editor.py thumbs`: three-quarters on, on a transparent background), not the board's photos.
  - **The hints (21, 24) come from the trip,** not timed messages. "Seattle is your destination…" shows for any trip with a To and no From, however the To was chosen.

- **V2 round 3 (D44, 2026-11-18).** The first-flight tour follows boards 25–29 and 20's card, with these differences:
  - **No ring before a pinch (26, 27).** The boards ring the airport you're about to pinch, as your home. PICO keeps gaze from apps and the app doesn't know your home, so nothing is ringed; the FROM and TO pins show after a pinch, as today. The globe faces the device's country at first launch (D-19).
  - **A halo, not an outline (26–28, 20).** The step's control gets a Cobalt Light fill around and behind it (`tourHalo`) in place of the boards' blue outline and glow, which the verifier forbids. The dimming is as drawn.
  - **"Step 1 of 4" and "Tour complete"** are in Cobalt Light, not the boards' lighter #97BEF7, so the palette stays the brand's (D33). The card has no outline either; its pointer is a triangle in the card's color.
  - **The places.** The cards sit on the dock's plane in front of the globe (`:core`'s TourLayout), within 38° of straight ahead: the 480 dp welcome slides about 1° in over the globe's edge, and the last card sits over the globe's upper right, 11° up, so it clears the route's label. Zoomed in, the cards beside the globe slide in over its edge, as the column does.
  - **The last card (29)** ends on today's results window, not the board's V2 results (the human's choice). Its third tip is "Your saved trips are under Trips, on the left." (the window has no sorting or Nonstop only yet). Without fares it says the flights opened in the browser.
  - **The welcome's icon (25)** is the flat World Hop icon, not the board's drawn one.
  - **Not on the boards:** step 3 opens the date panel by itself; the plain hint pill hides under a card; the idle spin holds still; Settings has Help → Replay the tour.

- **Chupi (D50, C1, 2026-11-21).** Boards 30–33 weren't imported from the canvas: they were drawn here in the V2 boards' markup and tokens (`V2ChupiHello`, `V2ChupiShows`, `V2ChupiAsks`, `V2ChupiSettings`), for the human's review. Chupi's lines and sounds are in `docs/prompts/companion_lines.md`, and Claude's side in `docs/prompts/companion_prompt.md`.
  - **Chupi itself** is the detailed hummingbird model rendered in Blender (`assets/chupi_hover.png`, `assets/chupi_point.png`, the second mirrored on 31). In the app it's a 3D bird in the room Stage, about 25 cm across, with its clips.
  - **It stays clear of windows:** on the headset, window content draws over the room Stage even when Chupi is nearer (C0). So Chupi hovers beside the globe and the dock, points from just outside the globe's edge, and moves to the globe's left when a window holds the right. Its places on the boards are examples.
  - **The bubble** (C4, 2026-11-23) is a chat box over Chupi's perch window: an Augment of that window, above it, whose "Ask Chupi…" field takes the system keyboard as the dock's does. C3 moved Chupi's resting place into the perch window, so the box isn't the room panel C0 tried. C4 drops the suggestion chips for now.
  - **No voice:** you type or tap; Chupi chirps. The chirp mark by "Chupi" shows it's chirping.
  - **The column:** Talk to Chupi goes above Landmarks. It shows pressed while Chupi's bubble is open.
  - **Not drawn:** the thinking dots, the failure lines, the tips and the reactions (they're in the lines file).

- **V2 round 4: a trip planner at first sight (D51, 2026-11-25, for the client's review).** Boards 34–39 were drawn here, not imported: `tools/ui_boards/build_onboarding_boards.py` writes their pages (`V2OnboardWelcome`, `V2OnboardPlace`, `V2OnboardFlight`, `V2OnboardSave`, `V2OnboardPlan`, `V2ShelfCards`) in the V2 boards' markup and tokens, and `--render` draws them with headless Edge or Chrome. Chupi's lines for the walk-through are in `docs/prompts/companion_lines.md`.
  - **The frame is 1920 × 1080,** wider than the V2 boards' 1600 × 1000, to fit Chupi's perch on the left and the title above the globe. The older layout (the globe, the column, the dock, the windows on the right) keeps its 1600 coordinates in a layer moved 320 px right and 60 px down, so its markup carries over unchanged.
  - **Chupi on its branch** (`assets/chupi_perch_front.png`) is the perch and the bird rendered together in Blender with a transparent background (`tools/ui_boards/render_perch.py`, Chupi in its `perch_idle` pose). In the app Chupi sits in its perch window left of the globe (C3), and its bubble is an Augment above that window (C4).
  - **The landmark pictures** (`assets/lm_<Model>.png`) are the app's own shelf thumbnails, copied by the generator.
  - **Places are examples:** the perch sits about 35° left of where you sit and the shelf about 45° right, so no camera sees all of a board at once. The Trips window on 38 is drawn at about half its real size.
  - **The fares on 37 are made up,** as on the earlier boards.
  - **The preview on 36** is board 24's without Place in my room, which the app keeps hidden (D43).
  - **Not drawn:** Chupi flying in before the welcome, the dates and Search moments of stage 2, the failure lines, and the welcome as a card beside the globe when Chupi can't appear (they're in the lines file).
  - **Since the headset (2026-11-26), the app differs from every earlier board:** nothing draws over the globe at the Globe level (the human: "The planet should look free"). The dock's panels (the date panel of board 20, the hint pill of boards 19 and 21, the suggestions and the recents) hang under the dock, not above it; the column sits 3.5° off the globe and the title 3° above it; the tour's results card (board 29) hangs under the dock instead of over the globe. PROGRESS's V2 round 4 headset section has the numbers.

- **Chupi's daily questions (D53, 2026-11-26; the human's request: "a maximum daily usage of 3 actions with the companion … the generated interface elements").** Board 40 was drawn here, by the round 4 generator.
  - **One box, four states:** the board shows the box (C4's, boards 30 and 32) side by side in each state. In the app it's the one box above Chupi's perch window, and only one state shows at a time.
  - **"First visit" assumes the gate is deployed with its AI keys** (D54, 2026-11-27: the human asked for no wall at first access). A build without `CHUPI_GATE_URL` shows "Questions to Chupi open soon: 3 every 24 hours." with all three dots dim and no field, D53's first panel.
  - **The rules** are the gate's: it counts and it asks the AI with its own keys. A one-day version with the count on the headset ("timed by Anthropic's clock") was drawn and published as the review page's version 3, then replaced.
  - **The wait** counts down by the minute while the box is open, on the headset's elapsed time from the gate's answer, never its clock.

- **Chupi's offline trip finder (D56, 2026-11-28; the human: "have chupy be available fully offline and without the need of AI capabilities").** Boards 45–52 are the canvas's row "Chupi — offline trip finder", redrawn there in step 1 and imported with the build (D55's boards 41, 42 and 44 are on their own branch). Chupi's lines are in `docs/prompts/companion_lines.md`.
  - **Somewhere else opens a field in the box** (board 46 shows only the chip; the human, 2026-11-28): "Type a city or airport code", with up to three matching airports under it.
  - **No "Your first trip" panel in the build** (boards 46–49; the human's "picks panel only", 2026-11-28). The questions stay in Chupi's box, and a window opens on the right only with the picks.
  - **The picks window is as tall as what it shows** (the human, 2026-11-29). Board 50 draws it at a fixed 780 dp; the build fits it to its content, from 240 to 780 dp. So a place's details, with one or two dates, or fewer picks don't sit over empty panel.
  - **The picks on 50 are an example:** the app picks from its built-in guide (`app/src/main/assets/finder/places.json`, docs/evidence/d56-finder/01_guide.md), and each card's line is the guide's pitch, not the board's.
  - **Outside the walk-through** the box has no stage bar or Skip, but its close button, as C4's did.
  - **In the walk-through** step 1 leaves out board 45's "Works offline. Pinch me any time to pick again.": a pinch while Chupi guides is only a chirp (D51).
  - **Not drawn:** "Your picks are still here" (a pinch after the picks), the detail view for a place without a landmark (the picks window shows it while the globe rings the place), and "Nothing great was that close" (they're in the lines file).

- **Offline mode: Save plan (D57, 2026-11-29; the human: "instead of "Search" it would say "Save Plan" and would skip the departure").** Board 52 is redrawn and 53 added (canvas version 1795980171-3f81), then 53 gets its tab row and 54 is added (version 1795985946-850d). All three are built (D57 step 2).
  - **No live fares on these boards** (the human's answer, 2026-11-29). In offline mode, Save plan replaces Search in Chupi's box and on the dock. Live mode keeps today's Search, fares and results. The mode is Settings' Live services switch, off on a fresh install (the human's choice, 2026-11-29; docs/PROGRESS.md, D57).
  - **The plan's Flights card books through Google Flights' search** for the trip's route and dates: the `q=` link the app builds today, with no API call. No flight is picked, so the card shows the two legs only.
  - **Board 53 shows only what works offline,** drawn here for the first time: Overview and Plan my trip, without Things to do (it needs the internet), and Chupi's guide and its weather in place of Wikivoyage's About and the flight-based local time. The header's Book moved into the Flights card.
  - **Board 54 is Plan my trip offline** (the human: "an offline version of Plan your Days with some premade plans of any suggestions chupy can provide"): the days come from Chupi's ideas for the place, and the board is today's (moving, Add a stop, Plan again). Since D58 (the human: "breakfast, lunch, dinner entries") a full day is breakfast, a morning sight, lunch, an afternoon sight and dinner, with meals near the day's sights; Day 1 starts with check-in and the last day ends with check-out.

## `mockups/`
- **`*.dc.html`.** The canvas's 11 search pages, and 5 of its "Trip planner" pages. The only change from the canvas is that image URLs `/_blob/<id>` now point at `assets/<id>.<ext>`, so the pages open straight from disk (Chrome or the browser pane).
  - **Trip planner pages,** imported on 2026-10-28 from canvas version 1793226009-1226:
    - `FindDates` (board 1, for its Trips pill);
    - `PickFlights` (board 2, for its bookmark icon);
    - `TripsWindowSaved` (board 3);
    - `TripsWindowThings` (board 4).
  - **`BrandColors`** ("Brand colors — from the Uay Balam logo"), imported on 2026-10-29 with the refresh (D33).
  - **`TripPlan`** (board 4b, "Trips window — Plan my trip", 1560×980), imported on 2026-11-05 from the "GlobeHop Mockups" artifact the human pointed at. It isn't in `canvas.json`. Its `view` prop picks "Itinerary" (the default, rendered in `15_trips_plan.png`) or "Ask for days"; without the runtime the page shows the itinerary.
  - The saved-trips prompt names a kit (`GlobeHop_SavedTrips_Kit_v2.zip`) that wasn't supplied, so they came from the canvas the human linked. Its other trip boards (In your space, Compare, the globe) aren't imported.
  - **V2 pages** (the canvas's "Trip planner V2" page), imported on 2026-11-16 from canvas version 1794893504-2c3e: `V2Space`, `V2Proportions`, `V2Icon`, `V2Dock` and `V2TourDates`, rendered as boards 16–20. `canvas.json` is still the 2026-10-29 index.
  - **V2 landmark pages,** imported on 2026-11-17 from canvas version 1794927051-c1e2: `V2LmStart`, `V2LmPreview`, `V2LmAirports` and `V2LmDestination`, rendered as boards 21–24. Their 15 images (the globe views and the landmarks' pictures) are in `assets/`. The page's other boards (Flight results, the rest of the tour) are later rounds and aren't imported.
  - **V2 tour pages,** imported on 2026-11-18 from canvas version 1795069203-7e59: `V2TourWelcome`, `V2TourFrom`, `V2TourTo`, `V2TourSearch` and `V2TourDone`, rendered as boards 25–29 (`V2TourDates`, board 20, hadn't changed). Their three images were already in `assets/`. The page's "V2 · Flight results" board is still a later round.
  - **V2 round 4 pages** (boards 34–39) are generated, not imported: edit `tools/ui_boards/build_onboarding_boards.py` and run it again rather than editing the pages.
  - **`V2ChupiLimit`** (board 40, D53) comes from the same generator: `python -I tools/ui_boards/build_onboarding_boards.py --render --only V2ChupiLimit` draws it alone. Without `--only`, it draws 34–39 again too. The generator writes LF pages, which this PC's `core.autocrlf` shows as changed, so check out the untouched ones again.
  - **V2 finder pages** (D56), imported on 2026-11-28 from canvas version 1795898306-06c3: `V2ChupiFtueHello`, `V2ChupiFtueHome`, `V2ChupiFtueTravel`, `V2ChupiFtueStyle`, `V2ChupiFtueWhen`, `V2ChupiFtuePicks`, `V2ChupiFtueTokyo` and `V2ChupiFtueReady`, rendered as boards 45–52 at 1920 × 1000. Their 7 new images (the landmarks' pictures) are in `assets/`.
  - **D57's pages,** from canvas version 1795980171-3f81 (2026-11-29): `V2ChupiFtueReady` again (board 52) and the new `V2ChupiFtueSaved` (board 53, 1560 × 980); then from version 1795985946-850d, `V2ChupiFtueSaved` with its tab row and the new `V2ChupiFtuePlan` (board 54, 1560 × 980); then from version 1795993967-8373, `V2ChupiFtuePlan` with D58's meals. Their images were already in `assets/`.
- **`canvas.json`.** The canvas index: board titles, sizes and order.
- **`assets/`.**
  - `905ffa83…jpg` is the room photo behind every board (a mockup backdrop only).
  - `3348d81e…webp` is the Globe level facing Mexico.
  - `6e600ed4…webp` is the Region lens over London.
  - `4e633d34…webp` is the TIJ → CUN route.
  - `f5344180…jpg` is board 3's Los Cabos banner.
  - Board 4's six place photos:
    - `4271d0dd…` the arch, `f1be40f9…` the cove, `1601ff2e…` the beach;
    - `c0472304…` the marina, `15781670…` the farm, `2ffea2ab…` the art district.
  - `f89e7150…png` is the Uay Balam Studios logo on the brand board.
  - None of these images ship in the app.

The design runtime (`support.js`) isn't included. The pages render as static markup, and every board looks right that way: the only prop, `room` (show the photo), defaults to true. The browser logs a harmless 404 for `support.js`.

To render a board again after the canvas changes, import its page again, then run this with the size listed in `canvas.json`:

```bash
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 --user-data-dir="$TMPDIR/globehop-chrome" --window-size=1600,1000 --virtual-time-budget=8000 --screenshot="$PWD/docs/ui/01_main.png" "file://$PWD/docs/ui/mockups/Main.dc.html"
```

On the Windows PC (no Chrome there), Edge takes the same flags; boards 30–33 were rendered this way, with `--window-size=920,960` for 33:

```powershell
& "C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe" --headless=new --disable-gpu --hide-scrollbars --force-device-scale-factor=1 --user-data-dir="$env:TEMP\globehop-edge" --window-size=1600,1000 --virtual-time-budget=8000 --screenshot="$PWD\docs\ui\30_v2_chupi_hello.png" "file:///$($PWD -replace '\\','/')/docs/ui/mockups/V2ChupiHello.dc.html"
```
